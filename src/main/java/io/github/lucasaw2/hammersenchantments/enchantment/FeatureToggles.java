package io.github.lucasaw2.hammersenchantments.enchantment;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.ModConfigs;
import io.github.lucasaw2.hammersenchantments.ascension.Ascension;
import io.github.lucasaw2.hammersenchantments.hammer.HammerItem;
import io.github.lucasaw2.hammersenchantments.hammer.HammerItems;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;

import java.util.List;

/**
 * Applies the [features] section of the config (and the startup "hammers" option):
 * <ul>
 *     <li>disabled enchantments have no effect: their level reads as 0 for the vanilla effect components
 *     (this event) and for this mod's own effects ({@link EnchantUtil});</li>
 *     <li>they cannot be obtained: the enchanting table, villagers, loot and mob equipment skip them
 *     (mixins on EnchantmentHelper, EnchantRandomlyFunction and the librarian book trade), and so do the Ascension Tomes;</li>
 *     <li>disabled things are hidden from the creative menu, and therefore from JEI.</li>
 * </ul>
 * Items that already have a disabled enchantment keep it (nothing is deleted from a world): it simply does nothing,
 * and works again if the enchantment is turned back on.
 */
@EventBusSubscriber(modid = HammersEnchantments.MOD_ID)
public final class FeatureToggles {
    private FeatureToggles() {
    }

    @SubscribeEvent
    public static void onEnchantmentLevel(GetEnchantmentLevelEvent event) {
        ItemEnchantments.Mutable enchantments = event.getEnchantments();
        for (Holder<Enchantment> enchantment : List.copyOf(enchantments.keySet())) {
            if (!ModEnchantments.isEnabled(enchantment)) {
                enchantments.set(enchantment, 0); // 0 removes it
            }
        }
    }

    /** The creative menu event is fired on the mod bus in NeoForge 21.1. */
    @SuppressWarnings("removal") // explicit mod bus: works on every NeoForge 21.1 version
    @EventBusSubscriber(modid = HammersEnchantments.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
    public static final class ModBusEvents {
        private ModBusEvents() {
        }

        @SubscribeEvent
        public static void hideFromCreativeMenu(BuildCreativeModeTabContentsEvent event) {
            // NeoForge 21.1 has no removeIf: list the hidden entries first, then remove them from each list
            for (ItemStack stack : List.copyOf(event.getParentEntries())) {
                if (isHidden(stack)) {
                    event.remove(stack, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
                }
            }
            for (ItemStack stack : List.copyOf(event.getSearchEntries())) {
                if (isHidden(stack)) {
                    event.remove(stack, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
                }
            }
        }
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
