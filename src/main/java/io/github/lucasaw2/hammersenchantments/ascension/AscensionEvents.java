package io.github.lucasaw2.hammersenchantments.ascension;

import io.github.lucasaw2.hammersenchantments.ModConfigs;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import io.github.lucasaw2.hammersenchantments.platform.event.AnvilUpdateEvent;
import io.github.lucasaw2.hammersenchantments.advancement.FeatTrigger;
import io.github.lucasaw2.hammersenchantments.advancement.ModTriggers;
import net.minecraft.world.entity.player.Player;

public final class AscensionEvents {
    private AscensionEvents() {
    }

    /** Advancements: the player took an item raised by an Ascension Tome out of the anvil (called by AnvilMenuMixin). */
    public static void onAnvilTaken(Player player, ItemStack right, ItemStack output) {
        if (right.is(Ascension.TOME.get()) && Ascension.count(output) > 0) {
            ModTriggers.feat(player, FeatTrigger.Feat.ASCENSION_TOME, Ascension.count(output));
        }
    }

    public static void onAnvil(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();

        // Tome in the right slot: raise the enchantment
        if (right.is(Ascension.TOME.get())) {
            ItemStack result = Ascension.apply(left, right);
            event.setOutput(result);
            event.setXpCost(result.isEmpty() ? 0 : ModConfigs.getInt(ModConfigs.ASCENSION_XP_COST));
            event.setMaterialCost(result.isEmpty() ? 0 : 1);
            return;
        }

        // Anything else: vanilla clamps levels to the maximum when combining, which would undo an ascension.
        ItemStack output = event.getOutput();
        if (output.isEmpty() || Ascension.count(left) <= 0) {
            return;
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
        if (changed) {
            ItemStack fixed = output.copy();
            fixed.set(DataComponents.ENCHANTMENTS, after.toImmutable());
            event.setOutput(fixed);
        }
    }
}
