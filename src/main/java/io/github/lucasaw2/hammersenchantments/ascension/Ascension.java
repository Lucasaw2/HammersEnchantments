package io.github.lucasaw2.hammersenchantments.ascension;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.ModConfigs;
import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Ascension Tome: a rare tome found in end-game vanilla structures. In an anvil it raises ONE enchantment
 * of an item by one level, even above the vanilla maximum (Efficiency V -> VI). An item can receive at most
 * 2 tomes (config). Enchantments with a single level and those in #hammersenchantments:ascension_blacklist
 * (Protection by default) cannot be raised.
 */
public final class Ascension {
    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, HammersEnchantments.MOD_ID);

    /** Which enchantment a tome raises. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Holder<Enchantment>>> TARGET = COMPONENTS.registerComponentType("ascension_target",
            builder -> builder.persistent(Enchantment.CODEC).networkSynchronized(Enchantment.STREAM_CODEC));

    /** How many tomes were applied to an item. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> COUNT = COMPONENTS.registerComponentType("ascensions",
            builder -> builder.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final TagKey<Enchantment> BLACKLIST = TagKey.create(Registries.ENCHANTMENT, HammersEnchantments.id("ascension_blacklist"));

    public static final DeferredItem<AscensionTomeItem> TOME = HammersEnchantments.ITEMS.registerItem("ascension_tome", AscensionTomeItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));

    private Ascension() {
    }

    public static void init() {
    }

    /** False when the tome was turned off in the config ([features] ascensionTome). */
    public static boolean enabled() {
        return ModConfigs.get(ModConfigs.ASCENSION_TOME_ENABLED);
    }

    public static boolean canAscend(Holder<Enchantment> enchantment) {
        return enchantment.value().getMaxLevel() > 1 && !enchantment.is(BLACKLIST) && ModEnchantments.isEnabled(enchantment);
    }

    public static ItemStack tome(Holder<Enchantment> target) {
        ItemStack stack = new ItemStack(TOME.get());
        stack.set(TARGET.get(), target);
        return stack;
    }

    public static @Nullable Holder<Enchantment> target(ItemStack tome) {
        return tome.is(TOME.get()) ? tome.get(TARGET.get()) : null;
    }

    public static int count(ItemStack stack) {
        return stack.getOrDefault(COUNT.get(), 0);
    }

    /** Every enchantment a tome can exist for (one tome per enchantment in the creative tab). */
    public static List<Holder.Reference<Enchantment>> ascendable(HolderLookup.Provider registries) {
        return registries.lookupOrThrow(Registries.ENCHANTMENT).listElements().filter(Ascension::canAscend).toList();
    }

    /**
     * Result of applying the tome to the item, or EMPTY if it is not allowed:
     * the item must already have the enchantment, must not be a book, and must have room for another tome.
     */
    public static ItemStack apply(ItemStack item, ItemStack tome) {
        Holder<Enchantment> target = target(tome);
        if (!enabled() || target == null || item.isEmpty() || item.is(Items.ENCHANTED_BOOK) || item.is(Items.BOOK) || !canAscend(target)) {
            return ItemStack.EMPTY;
        }
        int current = item.getEnchantments().getLevel(target);
        if (current <= 0 || count(item) >= ModConfigs.getInt(ModConfigs.ASCENSION_MAX_PER_ITEM)) {
            return ItemStack.EMPTY;
        }

        ItemStack result = item.copyWithCount(1);
        ItemEnchantments.Mutable enchantments = new ItemEnchantments.Mutable(result.getEnchantments());
        enchantments.set(target, current + 1);
        result.set(DataComponents.ENCHANTMENTS, enchantments.toImmutable());
        result.set(COUNT.get(), count(item) + 1);
        return result;
    }
}
