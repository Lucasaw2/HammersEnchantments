package io.github.lucasaw2.hammersenchantments.enchantment;

import io.github.lucasaw2.hammersenchantments.ModConfigs;
import io.github.lucasaw2.hammersenchantments.ascension.Ascension;
import io.github.lucasaw2.hammersenchantments.hammer.HammerItem;
import io.github.lucasaw2.hammersenchantments.hammer.HammerItems;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroupEntries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.jetbrains.annotations.Nullable;

/**
 * Applies the [features] section of the config (and the startup "hammers" option):
 * <ul>
 *     <li>disabled enchantments have no effect: their level reads as 0 for the vanilla effect components
 *     (EnchantmentHelper mixin) and for this mod's own effects ({@link EnchantUtil});</li>
 *     <li>they cannot be obtained: the enchanting table, villagers, loot and mob equipment skip them
 *     (mixins on EnchantmentHelper, EnchantRandomlyFunction and the librarian book trade), and so do the Ascension Tomes;</li>
 *     <li>disabled things are hidden from the creative menu, and therefore from JEI.</li>
 * </ul>
 * Items that already have a disabled enchantment keep it (nothing is deleted from a world): it simply does nothing,
 * and works again if the enchantment is turned back on.
 */
public final class FeatureToggles {
    private FeatureToggles() {
    }

    /**
     * The enchantments of an item as gameplay sees them: disabled ones are removed (called by the EnchantmentHelper mixin).
     * Returns the same object when nothing is disabled.
     */
    public static @Nullable ItemEnchantments gameplayEnchantments(@Nullable ItemEnchantments enchantments) {
        if (enchantments == null || enchantments.isEmpty()) {
            return enchantments;
        }
        ItemEnchantments.Mutable filtered = null;
        for (Holder<Enchantment> enchantment : enchantments.keySet()) {
            if (!ModEnchantments.isEnabled(enchantment)) {
                if (filtered == null) {
                    filtered = new ItemEnchantments.Mutable(enchantments);
                }
                filtered.set(enchantment, 0); // 0 removes it
            }
        }
        return filtered == null ? enchantments : filtered.toImmutable();
    }

    public static void hideFromCreativeMenu(CreativeModeTab tab, FabricItemGroupEntries output) {
        output.getDisplayStacks().removeIf(FeatureToggles::isHidden);
        output.getSearchTabStacks().removeIf(FeatureToggles::isHidden);
    }

    /** Disabled hammers, cores, Ascension Tomes and enchanted books of disabled enchantments. */
    public static boolean isHidden(ItemStack stack) {
        if (stack.is(Ascension.TOME.get())) {
            Holder<Enchantment> target = Ascension.target(stack);
            return !Ascension.enabled() || target != null && !ModEnchantments.isEnabled(target);
        }
        if (stack.getItem() instanceof HammerItem || HammerItems.isCore(stack)) {
            return !ModConfigs.hammersEnabled();
        }
        ItemEnchantments stored = stack.get(DataComponents.STORED_ENCHANTMENTS);
        if (stored != null) {
            for (Holder<Enchantment> enchantment : stored.keySet()) {
                if (!ModEnchantments.isEnabled(enchantment)) {
                    return true;
                }
            }
        }
        return false;
    }
}
