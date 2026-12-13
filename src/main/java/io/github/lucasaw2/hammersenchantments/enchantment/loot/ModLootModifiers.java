package io.github.lucasaw2.hammersenchantments.enchantment.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.enchantment.EnchantUtil;
import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import io.github.lucasaw2.hammersenchantments.enchantment.ShearsEffects;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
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
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Global loot modifiers. They work through loot tables, so they also apply when another mod harvests
 * with the player's tool (for example right-click harvest mods).
 * JSON files: data/hammersenchantments/loot_modifiers/
 */
public final class ModLootModifiers {
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, HammersEnchantments.MOD_ID);

    public static final Supplier<MapCodec<BountifulHarvest>> BOUNTIFUL_HARVEST = SERIALIZERS.register("bountiful_harvest", () -> BountifulHarvest.CODEC);
    public static final Supplier<MapCodec<Sifting>> SIFTING = SERIALIZERS.register("sifting", () -> Sifting.CODEC);
    public static final Supplier<MapCodec<Shearing>> SHEARING = SERIALIZERS.register("shearing", () -> Shearing.CODEC);
    public static final Supplier<MapCodec<AddEnchantedBook>> ADD_ENCHANTED_BOOK = SERIALIZERS.register("add_enchanted_book", () -> AddEnchantedBook.CODEC);
    public static final Supplier<MapCodec<AddAscensionTome>> ADD_ASCENSION_TOME = SERIALIZERS.register("add_ascension_tome", () -> AddAscensionTome.CODEC);

    private ModLootModifiers() {
    }

    static int toolLevel(LootContext context, ResourceKey<Enchantment> key) {
        ItemInstance tool = context.getOptional(LootContextParams.TOOL);
        return tool == null ? 0 : EnchantUtil.level(tool, key);
    }

    /** Bountiful Harvest: a mature crop may give one more of its main product (20 / 40 / 60 %). */
    public static final class BountifulHarvest extends LootModifier {
        public static final MapCodec<BountifulHarvest> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, BountifulHarvest::new));

        public BountifulHarvest(Optional<Holder<LootItemCondition>> condition, int priority) {
            super(condition, priority);
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
            int level = toolLevel(context, ModEnchantments.BOUNTIFUL_HARVEST);
            BlockState state = context.getOptional(LootContextParams.BLOCK_STATE);
            Vec3 origin = context.getOptional(LootContextParams.ORIGIN);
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
        public MapCodec<? extends IGlobalLootModifier> codec() {
            return CODEC;
        }
    }

    /** Abundance and Rainbow on the wool of a sheared sheep (loot table minecraft:shearing/sheep). */
    public static final class Shearing extends LootModifier {
        public static final MapCodec<Shearing> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, Shearing::new));

        public Shearing(Optional<Holder<LootItemCondition>> condition, int priority) {
            super(condition, priority);
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
            ItemInstance tool = context.getOptional(LootContextParams.TOOL);
            if (tool == null) {
                return loot;
            }
            List<ItemStack> result = ShearsEffects.modifyWool(loot, tool, context.getRandom());
            return result == loot ? loot : new ObjectArrayList<>(result);
        }

        @Override
        public MapCodec<? extends IGlobalLootModifier> codec() {
            return CODEC;
        }
    }

    /** Sifting: digging dirt, sand or gravel with a shovel may give a small bonus (4 / 8 / 12 %). */
    public static final class Sifting extends LootModifier {
        public static final TagKey<Block> SIFTABLE = TagKey.create(Registries.BLOCK, HammersEnchantments.id("siftable"));
        public static final MapCodec<Sifting> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance)
                .and(ResourceKey.codec(Registries.LOOT_TABLE).fieldOf("table").forGetter(modifier -> modifier.table))
                .apply(instance, Sifting::new));

        private final ResourceKey<LootTable> table;

        public Sifting(Optional<Holder<LootItemCondition>> condition, int priority, ResourceKey<LootTable> table) {
            super(condition, priority);
            this.table = table;
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
            int level = toolLevel(context, ModEnchantments.SIFTING);
            BlockState state = context.getOptional(LootContextParams.BLOCK_STATE);
            if (level <= 0 || state == null || !state.is(SIFTABLE) || context.getRandom().nextFloat() >= 0.04F * level) {
                return loot;
            }
            context.getResolver().get(this.table).ifPresent(holder -> holder.value().getRandomItemsRaw(context, loot::add));
            return loot;
        }

        @Override
        public MapCodec<? extends IGlobalLootModifier> codec() {
            return CODEC;
        }
    }

    /** Adds an enchanted book to a loot table with a chance (Nightwalker in Ancient City chests). */
    public static final class AddEnchantedBook extends LootModifier {
        public static final MapCodec<AddEnchantedBook> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance)
                .and(ResourceKey.codec(Registries.ENCHANTMENT).fieldOf("enchantment").forGetter(modifier -> modifier.enchantment))
                .and(Codec.INT.optionalFieldOf("level", 1).forGetter(modifier -> modifier.level))
                .and(Codec.FLOAT.fieldOf("chance").forGetter(modifier -> modifier.chance))
                .apply(instance, AddEnchantedBook::new));

        private final ResourceKey<Enchantment> enchantment;
        private final int level;
        private final float chance;

        public AddEnchantedBook(Optional<Holder<LootItemCondition>> condition, int priority, ResourceKey<Enchantment> enchantment, int level, float chance) {
            super(condition, priority);
            this.enchantment = enchantment;
            this.level = level;
            this.chance = chance;
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
            if (ModEnchantments.isEnabled(this.enchantment) && context.getRandom().nextFloat() < this.chance) {
                context.getResolver().get(this.enchantment)
                        .ifPresent(holder -> loot.add(EnchantmentHelper.createBook(new EnchantmentInstance(holder, this.level))));
            }
            return loot;
        }

        @Override
        public MapCodec<? extends IGlobalLootModifier> codec() {
            return CODEC;
        }
    }

    /** Adds an Ascension Tome for a random enchantment to some chest loot tables (and the ones listed in the config). */
    public static final class AddAscensionTome extends LootModifier {
        public static final MapCodec<AddAscensionTome> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance)
                .and(Codec.unboundedMap(net.minecraft.resources.Identifier.CODEC, Codec.FLOAT).fieldOf("chances").forGetter(modifier -> modifier.chances))
                .apply(instance, AddAscensionTome::new));

        private final java.util.Map<net.minecraft.resources.Identifier, Float> chances;

        public AddAscensionTome(Optional<Holder<LootItemCondition>> condition, int priority, java.util.Map<net.minecraft.resources.Identifier, Float> chances) {
            super(condition, priority);
            this.chances = chances;
        }

        
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
            if (!io.github.lucasaw2.hammersenchantments.ascension.Ascension.enabled()) {
                return loot; // turned off in the config
            }
            var table = context.getQueriedLootTableId();
            float chance = this.chances.getOrDefault(table, 0.0F);
            if (chance <= 0 && io.github.lucasaw2.hammersenchantments.ModConfigs.ASCENSION_EXTRA_LOOT_TABLES.get().contains(table.toString())) {
                chance = (float) io.github.lucasaw2.hammersenchantments.ModConfigs.get(io.github.lucasaw2.hammersenchantments.ModConfigs.ASCENSION_EXTRA_CHANCE);
            }
            if (chance <= 0 || context.getRandom().nextFloat() >= chance) {
                return loot;
            }
            var candidates = io.github.lucasaw2.hammersenchantments.ascension.Ascension.ascendable(context.getLevel().registryAccess());
            if (!candidates.isEmpty()) {
                loot.add(io.github.lucasaw2.hammersenchantments.ascension.Ascension.tome(candidates.get(context.getRandom().nextInt(candidates.size()))));
            }
            return loot;
        }

        @Override
        public MapCodec<? extends IGlobalLootModifier> codec() {
            return CODEC;
        }
    }
}
