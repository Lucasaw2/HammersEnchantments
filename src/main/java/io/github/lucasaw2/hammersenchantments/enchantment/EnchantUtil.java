package io.github.lucasaw2.hammersenchantments.enchantment;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

/** Small helpers to read enchantment levels without needing registry access. Disabled enchantments read as 0. */
public final class EnchantUtil {
    private EnchantUtil() {
    }

    public static int level(ItemStack stack, ResourceKey<Enchantment> key) {
        return stack.isEmpty() ? 0 : level((DataComponentGetter) stack, key);
    }

    /** Works for anything that has components, e.g. the loot "tool" parameter. */
    public static int level(DataComponentGetter item, ResourceKey<Enchantment> key) {
        if (!ModEnchantments.isEnabled(key)) {
            return 0; // turned off in the config
        }
        ItemEnchantments enchantments = item.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
            if (entry.getKey().is(key)) {
                return entry.getIntValue();
            }
        }
        return 0;
    }

    public static int level(LivingEntity entity, EquipmentSlot slot, ResourceKey<Enchantment> key) {
        return level(entity.getItemBySlot(slot), key);
    }

    /** Highest level of the enchantment on any armour piece. */
    public static int armorLevel(LivingEntity entity, ResourceKey<Enchantment> key) {
        int best = 0;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.isArmor()) {
                best = Math.max(best, level(entity, slot, key));
            }
        }
        return best;
    }

    /** Highest level in main hand or off hand. */
    public static int handLevel(LivingEntity entity, ResourceKey<Enchantment> key) {
        return Math.max(level(entity.getMainHandItem(), key), level(entity.getOffhandItem(), key));
    }
}
