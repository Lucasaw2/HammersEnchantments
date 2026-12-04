package io.github.lucasaw2.hammersenchantments.enchantment.loot;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.ModConfigs;
import io.github.lucasaw2.hammersenchantments.ascension.Ascension;
import io.github.lucasaw2.hammersenchantments.enchantment.EnchantUtil;
import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import io.github.lucasaw2.hammersenchantments.mixin.LootContextAccessor;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;

import java.io.Reader;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Global loot modifiers. They work through loot tables, so they also apply when another mod harvests
 * with the player's tool (for example right-click harvest mods).
 * <p>
 * JSON files: data/&lt;namespace&gt;/loot_modifiers/*.json, same place and format as the NeoForge 1.21.1 version, except that
 * the NeoForge-only "neoforge:loot_table_id" condition is replaced by an optional "loot_table" field, and that every file
 * there is loaded (no global_loot_modifiers.json list).
 * Like NeoForge's modifiers, they run on the drops of the main loot table only (not on the tables it includes):
 * {@code mixin/LootTableMixin} calls {@link #generate} where NeoForge applies its modifiers.
 */
public final class ModLootModifiers {
    public static final int DEFAULT_PRIORITY = 1000;
    private static final ResourceLocation UNKNOWN_LOOT_TABLE = ResourceLocation.withDefaultNamespace("unknown_loot_table");
    private static final FileToIdConverter LISTER = FileToIdConverter.json("loot_modifiers");

    private static final Map<ResourceLocation, MapCodec<? extends Modifier>> TYPES = new LinkedHashMap<>();
    public static final MapCodec<BountifulHarvest> BOUNTIFUL_HARVEST = type("bountiful_harvest", BountifulHarvest.CODEC);
    public static final MapCodec<Sifting> SIFTING = type("sifting", Sifting.CODEC);
    public static final MapCodec<AddEnchantedBook> ADD_ENCHANTED_BOOK = type("add_enchanted_book", AddEnchantedBook.CODEC);
    public static final MapCodec<AddAscensionTome> ADD_ASCENSION_TOME = type("add_ascension_tome", AddAscensionTome.CODEC);

    private static final Codec<Modifier> CODEC = ResourceLocation.CODEC
            .validate(id -> TYPES.containsKey(id) ? DataResult.success(id) : DataResult.error(() -> "Unknown loot modifier type " + id))
            .dispatch("type", Modifier::type, TYPES::get);

    /** Loaded modifiers, highest priority first. */
    private static volatile List<Modifier> modifiers = List.of();
    /** True while our modifiers run (Sifting rolls another loot table, which must not be modified again). */
    private static final ThreadLocal<Boolean> APPLYING = ThreadLocal.withInitial(() -> false);

    private ModLootModifiers() {
    }

    private static <T extends Modifier> MapCodec<T> type(String name, MapCodec<T> codec) {
        TYPES.put(HammersEnchantments.id(name), codec);
        return codec;
    }

    private static ResourceLocation typeId(MapCodec<? extends Modifier> codec) {
        for (Map.Entry<ResourceLocation, MapCodec<? extends Modifier>> entry : TYPES.entrySet()) {
            if (entry.getValue() == codec) {
                return entry.getKey();
            }
        }
        throw new IllegalStateException("Unregistered loot modifier type");
    }

    public static void init() {
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(HammersEnchantments.id("loot_modifiers"), Loader::new);
    }

    /**
     * Rolls a loot table for one of the vanilla entry points (block drops, chests, mob drops...) and applies the
     * modifiers to the result, like NeoForge does.
     *
     * @param roll the vanilla roll of the table (LootTable.getRandomItemsRaw)
     */
    public static void generate(LootTable table, LootContext context, Consumer<ItemStack> output, BiConsumer<LootContext, Consumer<ItemStack>> roll) {
        if (modifiers.isEmpty() || APPLYING.get() || !((LootContextAccessor) context).hammersenchantments$visitedElements().isEmpty()) {
            roll.accept(context, output); // nothing loaded, our own extra roll, or a table rolled from inside another one
            return;
        }
        ObjectArrayList<ItemStack> loot = new ObjectArrayList<>();
        roll.accept(context, loot::add);
        ResourceLocation tableId = context.getLevel().getServer().reloadableRegistries().get()
                .registryOrThrow(Registries.LOOT_TABLE).getResourceKey(table).map(ResourceKey::location).orElse(UNKNOWN_LOOT_TABLE);
        APPLYING.set(true);
        try {
            for (Modifier modifier : modifiers) {
                loot = modifier.apply(loot, context, tableId);
            }
        } finally {
            APPLYING.set(false);
        }
        loot.forEach(output);
    }

    /** Reads every loot_modifiers file. Files of other mods in the same folder (unknown types) are skipped quietly. */
    private static final class Loader extends SimplePreparableReloadListener<List<Modifier>> implements IdentifiableResourceReloadListener {
        private final HolderLookup.Provider registries;

        Loader(HolderLookup.Provider registries) {
            this.registries = registries;
        }

        @Override
        public ResourceLocation getFabricId() {
            return HammersEnchantments.id("loot_modifiers");
        }

        @Override
        protected List<Modifier> prepare(ResourceManager manager, ProfilerFiller profiler) {
            Map<ResourceLocation, Modifier> loaded = new LinkedHashMap<>();
            RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, this.registries);
            for (Map.Entry<ResourceLocation, Resource> entry : LISTER.listMatchingResources(manager).entrySet()) {
                ResourceLocation id = LISTER.fileToId(entry.getKey());
                try (Reader reader = entry.getValue().openAsReader()) {
                    JsonElement json = JsonParser.parseReader(reader);
                    if (!(json instanceof JsonObject object) || !object.has("type")) {
                        continue;
                    }
                    ResourceLocation type = ResourceLocation.tryParse(object.get("type").getAsString());
                    if (type == null || !TYPES.containsKey(type)) {
                        continue;
                    }
                    CODEC.parse(ops, json)
                            .ifSuccess(modifier -> loaded.put(id, modifier))
                            .ifError(error -> HammersEnchantments.LOGGER.error("Couldn't parse loot modifier {}: {}", id, error.message()));
                } catch (Exception e) {
                    HammersEnchantments.LOGGER.error("Couldn't read loot modifier {}", id, e);
                }
            }
            // Highest priority first, then by file name (stable order)
            return loaded.entrySet().stream()
                    .sorted(Comparator.comparingInt((Map.Entry<ResourceLocation, Modifier> e) -> -e.getValue().priority)
                            .thenComparing(e -> e.getKey().toString()))
                    .map(Map.Entry::getValue)
                    .toList();
        }

        @Override
        protected void apply(List<Modifier> loaded, ResourceManager manager, ProfilerFiller profiler) {
            modifiers = loaded;
        }
    }

    static int toolLevel(LootContext context, ResourceKey<Enchantment> key) {
        ItemStack tool = context.getParamOrNull(LootContextParams.TOOL);
        return tool == null ? 0 : EnchantUtil.level(tool, key);
    }

    /** Base of every modifier: loot conditions (the fields of NeoForge's LootModifier), optional loot table and priority. */
    public abstract static class Modifier {
        private static final Codec<List<LootItemCondition>> CONDITIONS_CODEC = LootItemCondition.DIRECT_CODEC.listOf();

        protected final List<LootItemCondition> conditions;
        protected final Optional<ResourceLocation> lootTable;
        protected final int priority;

        protected Modifier(List<LootItemCondition> conditions, Optional<ResourceLocation> lootTable, int priority) {
            this.conditions = conditions;
            this.lootTable = lootTable;
            this.priority = priority;
        }

        protected static <T extends Modifier> Products.P3<RecordCodecBuilder.Mu<T>, List<LootItemCondition>, Optional<ResourceLocation>, Integer> codecStart(RecordCodecBuilder.Instance<T> instance) {
            return instance.group(
                    CONDITIONS_CODEC.optionalFieldOf("conditions", List.of()).forGetter(modifier -> modifier.conditions),
                    ResourceLocation.CODEC.optionalFieldOf("loot_table").forGetter(modifier -> modifier.lootTable),
                    Codec.INT.optionalFieldOf("priority", DEFAULT_PRIORITY).forGetter(modifier -> modifier.priority));
        }

        final ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> loot, LootContext context, ResourceLocation tableId) {
            if (this.lootTable.isPresent() && !this.lootTable.get().equals(tableId)) {
                return loot;
            }
            for (LootItemCondition condition : this.conditions) {
                if (!condition.test(context)) {
                    return loot;
                }
            }
            return this.doApply(loot, context, tableId);
        }

        protected abstract ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context, ResourceLocation tableId);

        protected abstract MapCodec<? extends Modifier> codec();

        final ResourceLocation type() {
            return typeId(this.codec());
        }
    }

    /** Bountiful Harvest: a mature crop may give one more of its main product (20 / 40 / 60 %). */
    public static final class BountifulHarvest extends Modifier {
        public static final MapCodec<BountifulHarvest> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, BountifulHarvest::new));

        public BountifulHarvest(List<LootItemCondition> conditions, Optional<ResourceLocation> lootTable, int priority) {
            super(conditions, lootTable, priority);
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context, ResourceLocation tableId) {
            int level = toolLevel(context, ModEnchantments.BOUNTIFUL_HARVEST);
            BlockState state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
            Vec3 origin = context.getParamOrNull(LootContextParams.ORIGIN);
            if (level <= 0 || state == null || origin == null || loot.isEmpty()
                    || !(state.getBlock() instanceof CropBlock crop) || !crop.isMaxAge(state)
                    || context.getRandom().nextFloat() >= 0.2F * level) {
                return loot;
            }

            Item seed = state.getBlock().getCloneItemStack(context.getLevel(), BlockPos.containing(origin), state).getItem();
            ItemStack product = loot.stream().filter(stack -> !stack.is(seed)).findFirst().orElse(loot.getFirst());
            loot.add(product.copyWithCount(1));
            return loot;
        }

        @Override
        protected MapCodec<? extends Modifier> codec() {
            return CODEC;
        }
    }

    /** Sifting: digging dirt, sand or gravel with a shovel may give a small bonus (4 / 8 / 12 %). */
    public static final class Sifting extends Modifier {
        public static final TagKey<Block> SIFTABLE = TagKey.create(Registries.BLOCK, HammersEnchantments.id("siftable"));
        public static final MapCodec<Sifting> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance)
                .and(ResourceKey.codec(Registries.LOOT_TABLE).fieldOf("table").forGetter(modifier -> modifier.table))
                .apply(instance, Sifting::new));

        private final ResourceKey<LootTable> table;

        public Sifting(List<LootItemCondition> conditions, Optional<ResourceLocation> lootTable, int priority, ResourceKey<LootTable> table) {
            super(conditions, lootTable, priority);
            this.table = table;
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context, ResourceLocation tableId) {
            int level = toolLevel(context, ModEnchantments.SIFTING);
            BlockState state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
            if (level <= 0 || state == null || !state.is(SIFTABLE) || context.getRandom().nextFloat() >= 0.04F * level) {
                return loot;
            }
            context.getResolver().get(Registries.LOOT_TABLE, this.table).ifPresent(holder -> holder.value().getRandomItemsRaw(context, loot::add));
            return loot;
        }

        @Override
        protected MapCodec<? extends Modifier> codec() {
            return CODEC;
        }
    }

    /** Adds an enchanted book to a loot table with a chance (Nightwalker in Ancient City chests). */
    public static final class AddEnchantedBook extends Modifier {
        public static final MapCodec<AddEnchantedBook> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance)
                .and(ResourceKey.codec(Registries.ENCHANTMENT).fieldOf("enchantment").forGetter(modifier -> modifier.enchantment))
                .and(Codec.INT.optionalFieldOf("level", 1).forGetter(modifier -> modifier.level))
                .and(Codec.FLOAT.fieldOf("chance").forGetter(modifier -> modifier.chance))
                .apply(instance, AddEnchantedBook::new));

        private final ResourceKey<Enchantment> enchantment;
        private final int level;
        private final float chance;

        public AddEnchantedBook(List<LootItemCondition> conditions, Optional<ResourceLocation> lootTable, int priority,
                                ResourceKey<Enchantment> enchantment, int level, float chance) {
            super(conditions, lootTable, priority);
            this.enchantment = enchantment;
            this.level = level;
            this.chance = chance;
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context, ResourceLocation tableId) {
            if (ModEnchantments.isEnabled(this.enchantment) && context.getRandom().nextFloat() < this.chance) {
                context.getResolver().get(Registries.ENCHANTMENT, this.enchantment)
                        .ifPresent(holder -> loot.add(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(holder, this.level))));
            }
            return loot;
        }

        @Override
        protected MapCodec<? extends Modifier> codec() {
            return CODEC;
        }
    }

    /** Adds an Ascension Tome for a random enchantment to some chest loot tables (and the ones listed in the config). */
    public static final class AddAscensionTome extends Modifier {
        public static final MapCodec<AddAscensionTome> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance)
                .and(Codec.unboundedMap(ResourceLocation.CODEC, Codec.FLOAT).fieldOf("chances").forGetter(modifier -> modifier.chances))
                .apply(instance, AddAscensionTome::new));

        private final Map<ResourceLocation, Float> chances;

        public AddAscensionTome(List<LootItemCondition> conditions, Optional<ResourceLocation> lootTable, int priority, Map<ResourceLocation, Float> chances) {
            super(conditions, lootTable, priority);
            this.chances = chances;
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context, ResourceLocation tableId) {
            if (!Ascension.enabled()) {
                return loot; // turned off in the config
            }
            float chance = this.chances.getOrDefault(tableId, 0.0F);
            if (chance <= 0 && ModConfigs.ASCENSION_EXTRA_LOOT_TABLES.get().contains(tableId.toString())) {
                chance = (float) ModConfigs.get(ModConfigs.ASCENSION_EXTRA_CHANCE);
            }
            if (chance <= 0 || context.getRandom().nextFloat() >= chance) {
                return loot;
            }
            var candidates = Ascension.ascendable(context.getLevel().registryAccess());
            if (!candidates.isEmpty()) {
                loot.add(Ascension.tome(candidates.get(context.getRandom().nextInt(candidates.size()))));
            }
            return loot;
        }

        @Override
        protected MapCodec<? extends Modifier> codec() {
            return CODEC;
        }
    }
}
