package io.github.lucasaw2.hammersenchantments.mixin;

import io.github.lucasaw2.hammersenchantments.mining.MiningHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hooks right before the player's block is actually removed (after Fabric's break event passed),
 * so hammers, Excavator, Vein Miner and Lumberjack can break their extra blocks.
 * Idea from Just Hammers (ErrorMikey / Nanite, GPLv3).
 */
@Mixin(ServerPlayerGameMode.class)
public class ServerPlayerGameModeMixin {
    @Shadow
    @Final
    protected ServerPlayer player;

    /** Survival and creative: vanilla removes the block with this single call. */
    @Inject(method = "destroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z", ordinal = 0))
    private void hammersenchantments$beforeRemoveBlock(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        MiningHooks.beforeMine(this.player, pos);
    }
}
