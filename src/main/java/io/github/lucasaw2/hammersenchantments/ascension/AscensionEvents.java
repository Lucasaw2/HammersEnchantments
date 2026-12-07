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
import net.neoforged.neoforge.event.entity.player.AnvilCraftEvent;
import io.github.lucasaw2.hammersenchantments.advancement.FeatTrigger;
import io.github.lucasaw2.hammersenchantments.advancement.ModTriggers;

@EventBusSubscriber(modid = HammersEnchantments.MOD_ID)
public final class AscensionEvents {
    private AscensionEvents() {
    }

    /** Advancements: the player took an item raised by an Ascension Tome out of the anvil. */
    @SubscribeEvent
    public static void onAnvilTaken(AnvilCraftEvent.Post event) {
        if (event.getRight().is(Ascension.TOME.get()) && Ascension.count(event.getOutput()) > 0) {
            ModTriggers.feat(event.getEntity(), FeatTrigger.Feat.ASCENSION_TOME, Ascension.count(event.getOutput()));
        }
    }

    @SubscribeEvent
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
