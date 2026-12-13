package io.github.lucasaw2.hammersenchantments.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.lucasaw2.hammersenchantments.enchantment.ShearsEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.ShearsDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Abundance and Rainbow also work with shears in a dispenser: gives the dispensed shears to {@link ShearsEffects}. */
@Mixin(ShearsDispenseItemBehavior.class)
public abstract class ShearsDispenseItemBehaviorMixin {
    @WrapOperation(method = "execute", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/core/dispenser/ShearsDispenseItemBehavior;tryShearLivingEntity(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)Z"))
    private boolean hammersenchantments$shearWithTool(ServerLevel level, BlockPos pos, Operation<Boolean> original,
                                                      @Local(argsOnly = true) ItemStack shears) {
        return ShearsEffects.withTool(shears, () -> original.call(level, pos));
    }
}
