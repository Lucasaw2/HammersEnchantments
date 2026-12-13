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
import io.github.lucasaw2.hammersenchantments.enchantment.ShearsEffects;
import io.github.lucasaw2.hammersenchantments.mixin.LootContextAccessor;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Global loot modifiers. They work through loot tables, so they also apply when another mod harvests
 * with the player's tool (for example right-click harvest mods).
 * <p>
 * JSON files: data/&lt;namespace&gt;/loot_modifiers/*.json, same place and format as the NeoForge version, except that
 * the NeoForge-only "neoforge:loot_table_id" condition is replaced by an optional "loot_table" field.
 * Like NeoForge's modifiers, they run on the drops of the main loot table only (not on the tables it includes).
 */
public final class ModLootModifiers {
    public static final int DEFAULT_PRIORITY = 1000;
    private static final Identifier UNKNOWN_LOOT_TABLE = Identifier.withDefaultNamespace("unknown_loot_table");
    private static final FileToIdConverter LISTER = FileToIdConverter.json("loot_modifiers");

    private static final Map<Identifier, MapCodec<? extends Modifier>> TYPES = new LinkedHashMap<>();
    public static final MapCodec<BountifulHarvest> BOUNTIFUL_HARVEST = type("bountiful_harvest", BountifulHarvest.CODEC);
    public static final MapCodec<Sifting> SIFTING = type("sifting", Sifting.CODEC);
    public static final MapCodec<Shearing> SHEARING = type("shearing", Shearing.CODEC);
    public static final MapCodec<AddEnchantedBook> ADD_ENCHANTED_BOOK = type("add_enchanted_book", AddEnchantedBook.CODEC);
    public static final MapCodec<AddAscensionTome> ADD_ASCENSION_TOME = type("add_ascension_tome", AddAscensionTome.CODEC);

    private static final Codec<Modifier> CODEC = Identifier.CODEC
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

    private static Identifier typeId(MapCodec<? extends Modifier> codec) {
        for (Map.Entry<Identifier, MapCodec<? extends Modifier>> entry : TYPES.entrySet()) {
            if (entry.getValue() == codec) {
                return entry.getKey();
            }
        }
        throw new IllegalStateException("Unregistered loot modifier type");
    }

    public static void init() {
        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(HammersEnchantments.id("loot_modifiers"), new SimplePreparableReloadListener<List<Modifier>>() {
            @Override
            protected List<Modifier> prepare(ResourceManager manager, ProfilerFiller profiler) {
                return load(manager);
            }

            @Override
            protected void apply(List<Modifier> loaded, ResourceManager manager, ProfilerFiller profiler) {
                modifiers = loaded;
            }
        });

        LootTableEvents.MODIFY_DROPS.register((table, context, drops) -> {
            if (modifiers.isEmpty() || APPLYING.get() || !((LootContextAccessor) context).hammersenchantments$visitedElements().isEmpty()) {
                return; // nothing loaded, our own extra roll, or a table included by another one
            }
            Identifier tableId = table.unwrapKey().map(ResourceKey::identifier).orElse(UNKNOWN_LOOT_TABLE);
            ObjectArrayList<ItemStack> loot = new ObjectArrayList<>(drops);
            APPLYING.set(true);
            try {
                for (Modifier modifier : modifiers) {
                    loot = modifier.apply(loot, context, tableId);
                }
            } finally {
                APPLYING.set(false);
            }
            drops.clear();
            drops.addAll(loot);
        });
    }

    /** Reads every loot_modifiers file. Files of other mods in the same folder (unknown types) are skipped quietly. */
    private static List<Modifier> load(ResourceManager manager) {
        Map<Identifier, Modifier> loaded = new HashMap<>();
        for (Map.Entry<Identifier, Resource> entry : LISTER.listMatchingResources(manager).entrySet()) {
            Identifier id = LISTER.fileToId(entry.getKey());
            try (Reader reader = entry.getValue().openAsReader()) {
                JsonElement json = JsonParser.parseReader(reader);
                if (!(json instanceof JsonObject object) || !object.has("type")) {
                    continue;
                }
                Identifier type = Identifier.tryParse(object.get("type").getAsString());
                if (type == null || !TYPES.containsKey(type)) {
                    continue;
                }
                CODEC.parse(JsonOps.INSTANCE, json)
                        .ifSuccess(modifier -> loaded.put(id, modifier))
                        .ifError(error -> HammersEnchantments.LOGGER.error("Couldn't parse loot modifier {}: {}", id, error.message()));
            } catch (Exception e) {
                HammersEnchantments.LOGGER.error("Couldn't read loot modifier {}", id, e);
            }
        }
        return loaded.values().stream().sorted(Comparator.comparingInt((Modifier modifier) -> -modifier.priority)).toList();
    }

    static int toolLevel(LootContext context, ResourceKey<Enchantment> key) {
        ItemInstance tool = context.getOptionalParameter(LootContextParams.TOOL);
        return tool == null ? 0 : EnchantUtil.level(tool, key);
    }

    /** Base of every modifier: optional loot condition, optional loot table and priority (the fields of NeoForge's LootModifier). */
    public abstract static class Modifier {
        protected final Optional<Holder<LootItemCondition>> condition;
        protected final Optional<Identifier> lootTable;
        protected final int priority;

        protected Modifier(Optional<Holder<LootItemCondition>> condition, Optional<Identifier> lootTable, int priority) {
            this.condition = condition;
            this.lootTable = lootTable;
            this.priority = priority;
        }

        protected static <T extends Modifier> Products.P3<RecordCodecBuilder.Mu<T>, Optional<Holder<LootItemCondition>>, Optional<Identifier>, Integer> codecStart(RecordCodecBuilder.Instance<T> instance) {
            return instance.group(
                    LootItemCondition.CODEC.optionalFieldOf("condition").forGetter(modifier -> modifier.condition),
                    Identifier.CODEC.optionalFieldOf("loot_table").forGetter(modifier -> modifier.lootTable),
                    Codec.INT.optionalFieldOf("priority", DEFAULT_PRIORITY).forGetter(modifier -> modifier.priority));
        }

        final ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> loot, LootContext context, Identifier tableId) {
            if (this.lootTable.isPresent() && !this.lootTable.get().equals(tableId)) {
                return loot;
            }
            if (this.condition.isPresent() && !this.condition.get().value().test(context)) {
                return loot;
            }
            return this.doApply(loot, context, tableId);
        }

        protected abstract ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context, Identifier tableId);

        protected abstract MapCodec<? extends Modifier> codec();

        final Identifier type() {
            return typeId(this.codec());
        }
    }

    /** Bountiful Harvest: a mature crop may give one more of its main product (20 / 40 / 60 %). */
    public static final class BountifulHarvest extends Modifier {
        public static final MapCodec<BountifulHarvest> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, BountifulHarvest::new));

        public BountifulHarvest(Optional<Holder<LootItemCondition>> condition, Optional<Identifier> lootTable, int priority) {
            super(condition, lootTable, priority);
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context, Identifier tableId) {
            int level = toolLevel(context, ModEnchantments.BOUNTIFUL_HARVEST);
            BlockState state = context.getOptionalParameter(LootContextParams.BLOCK_STATE);
            Vec3 origin = context.getOptionalParameter(LootContextParams.ORIGIN);
            if (level <= 0 || state == null || origin == null || loot.isEmpty()
                    || !(state.getBlock() instanceof CropBlock crop) || !crop.isMaxAge(state)
                    || context.getRandom().nextFloat() >= 0.2F * level) {
                return loot;
            }

            Item seed = state.getCloneItemStack(context.getLevel(), BlockPos.containing(origin), false).getItem();
            ItemStack product = loot.stream().filter(stack -> !stack.is(seed)).findFirst().orElse(loot.getFirst());
            loot.add(product.copyWithCount(1));
            return loot;
        }

        @Override
        protected MapCodec<? extends Modifier> codec() {
            return CODEC;
        }
    }

    /** Abundance and Rainbow on the wool of a sheared sheep (loot table minecraft:shearing/sheep). */
    public static final class Shearing extends Modifier {
        public static final MapCodec<Shearing> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, Shearing::new));

        public Shearing(Optional<Holder<LootItemCondition>> condition, Optional<Identifier> lootTable, int priority) {
            super(condition, lootTable, priority);
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context, Identifier tableId) {
            ItemInstance tool = context.getOptionalParameter(LootContextParams.TOOL);
            if (tool == null) {
                return loot;
            }
            List<ItemStack> result = ShearsEffects.modifyWool(loot, tool, context.getRandom());
            return result == loot ? loot : new ObjectArrayList<>(result);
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

        public Sifting(Optional<Holder<LootItemCondition>> condition, Optional<Identifier> lootTable, int priority, ResourceKey<LootTable> table) {
            super(condition, lootTable, priority);
            this.table = table;
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context, Identifier tableId) {
            int level = toolLevel(context, ModEnchantments.SIFTING);
            BlockState state = context.getOptionalParameter(LootContextParams.BLOCK_STATE);
            if (level <= 0 || state == null || !state.is(SIFTABLE) || context.getRandom().nextFloat() >= 0.04F * level) {
                return loot;
            }
            context.getResolver().get(this.table).ifPresent(holder -> holder.value().getRandomItemsRaw(context, loot::add));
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

        public AddEnchantedBook(Optional<Holder<LootItemCondition>> condition, Optional<Identifier> lootTable, int priority,
                                ResourceKey<Enchantment> enchantment, int level, float chance) {
            super(condition, lootTable, priority);
            this.enchantment = enchantment;
            this.level = level;
            this.chance = chance;
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context, Identifier tableId) {
            if (ModEnchantments.isEnabled(this.enchantment) && context.getRandom().nextFloat() < this.chance) {
                context.getResolver().get(this.enchantment)
                        .ifPresent(holder -> loot.add(EnchantmentHelper.createBook(new EnchantmentInstance(holder, this.level))));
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
                .and(Codec.unboundedMap(Identifier.CODEC, Codec.FLOAT).fieldOf("chances").forGetter(modifier -> modifier.chances))
                .apply(instance, AddAscensionTome::new));

        private final Map<Identifier, Float> chances;

        public AddAscensionTome(Optional<Holder<LootItemCondition>> condition, Optional<Identifier> lootTable, int priority, Map<Identifier, Float> chances) {
            super(condition, lootTable, priority);
            this.chances = chances;
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context, Identifier tableId) {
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
