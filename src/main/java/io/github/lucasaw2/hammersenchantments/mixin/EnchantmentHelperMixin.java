package io.github.lucasaw2.hammersenchantments.mixin;

import io.github.lucasaw2.hammersenchantments.enchantment.FeatureToggles;
import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.stream.Stream;

/**
 * Applies the [features.enchantments] config to vanilla code:
 * <ul>
 *     <li>disabled enchantments are never offered: this is the list used by the enchanting table,
 *     "enchant_with_levels" loot, mob equipment and enchanted equipment sold by villagers;</li>
 *     <li>disabled enchantments have no effect: the methods that read levels for gameplay (enchantment effect
 *     components, Fortune, Efficiency...) see them as absent, like NeoForge's GetEnchantmentLevelEvent.</li>
 * </ul>
 */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
    @ModifyVariable(method = "getAvailableEnchantmentResults", at = @At("HEAD"), argsOnly = true)
    private static Stream<Holder<Enchantment>> hammersenchantments$skipDisabled(Stream<Holder<Enchantment>> source) {
        return source.filter(ModEnchantments::isEnabled);
    }

    @ModifyVariable(method = "getItemEnchantmentLevel", at = @At("STORE"))
    private static ItemEnchantments hammersenchantments$levelGameplay(ItemEnchantments enchantments) {
        return FeatureToggles.gameplayEnchantments(enchantments);
    }

    @ModifyVariable(method = "runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentVisitor;)V", at = @At("STORE"))
    private static ItemEnchantments hammersenchantments$iterationGameplay(ItemEnchantments enchantments) {
        return FeatureToggles.gameplayEnchantments(enchantments);
    }

    @ModifyVariable(method = "runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentInSlotVisitor;)V", at = @At("STORE"))
    private static @Nullable ItemEnchantments hammersenchantments$slotIterationGameplay(@Nullable ItemEnchantments enchantments) {
        return FeatureToggles.gameplayEnchantments(enchantments);
    }

    @ModifyVariable(method = "hasTag", at = @At("STORE"))
    private static ItemEnchantments hammersenchantments$tagGameplay(ItemEnchantments enchantments) {
        return FeatureToggles.gameplayEnchantments(enchantments);
    }
}
