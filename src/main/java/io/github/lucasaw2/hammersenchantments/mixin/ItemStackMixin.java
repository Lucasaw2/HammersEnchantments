package io.github.lucasaw2.hammersenchantments.mixin;

import io.github.lucasaw2.hammersenchantments.enchantment.ToolEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.Consumer;

/** Endurance: reduces durability loss while mining the same block over and over. */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @ModifyVariable(method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int hammersenchantments$endurance(int amount, int originalAmount, ServerLevel level, @Nullable ServerPlayer player, Consumer<Item> onBreak) {
        if (player != null) {
            return ToolEffects.applyEndurance((ItemStack) (Object) this, amount, player);
        }
        return amount;
    }
}
