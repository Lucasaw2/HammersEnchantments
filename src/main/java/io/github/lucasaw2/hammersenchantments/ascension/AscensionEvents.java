package io.github.lucasaw2.hammersenchantments.ascension;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.ModConfigs;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.entity.player.AnvilRepairEvent;
import io.github.lucasaw2.hammersenchantments.advancement.FeatTrigger;
import io.github.lucasaw2.hammersenchantments.advancement.ModTriggers;

@EventBusSubscriber(modid = HammersEnchantments.MOD_ID)
public final class AscensionEvents {
    private AscensionEvents() {
    }

    /** Advancements: the player took an item raised by an Ascension Tome out of the anvil. */
    @SubscribeEvent
    public static void onAnvilTaken(AnvilRepairEvent event) {
        if (event.getRight().is(Ascension.TOME.get()) && Ascension.count(event.getOutput()) > 0) {
            ModTriggers.feat(event.getEntity(), FeatTrigger.Feat.ASCENSION_TOME, Ascension.count(event.getOutput()));
        }
    }

    /** Tome in the right slot: raise the enchantment (or refuse, with no vanilla result either). */
    @SubscribeEvent
    public static void onAnvil(AnvilUpdateEvent event) {
        ItemStack right = event.getRight();
        if (!right.is(Ascension.TOME.get())) {
            return;
        }
        ItemStack result = Ascension.apply(event.getLeft(), right);
        if (result.isEmpty()) {
            event.setCanceled(true);
            return;
        }
        event.setOutput(result);
        event.setCost(ModConfigs.getInt(ModConfigs.ASCENSION_XP_COST));
        event.setMaterialCost(1);
    }

    /**
     * Anything else: vanilla clamps levels to the maximum when combining, which would undo an ascension.
     * Called by AnvilMenuMixin after vanilla computed its result.
     *
     * @return the fixed result, or the same stack if nothing had to change
     */
    public static ItemStack keepAscendedLevels(ItemStack left, ItemStack right, ItemStack output) {
        if (output.isEmpty() || right.is(Ascension.TOME.get()) || Ascension.count(left) <= 0) {
            return output;
        }
        ItemEnchantments before = left.getEnchantments();
        ItemEnchantments.Mutable after = new ItemEnchantments.Mutable(output.getEnchantments());
        boolean changed = false;
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : before.entrySet()) {
            Holder<Enchantment> enchantment = entry.getKey();
            int ascended = entry.getIntValue();
            if (ascended > enchantment.value().getMaxLevel() && after.getLevel(enchantment) < ascended) {
                after.set(enchantment, ascended);
                changed = true;
            }
        }
        if (!changed) {
            return output;
        }
        ItemStack fixed = output.copy();
        fixed.set(DataComponents.ENCHANTMENTS, after.toImmutable());
        return fixed;
    }
}
