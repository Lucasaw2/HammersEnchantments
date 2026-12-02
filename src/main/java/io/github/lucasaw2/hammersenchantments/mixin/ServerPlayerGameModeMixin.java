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
 * Hooks right before the player's block is actually removed (after the break event passed),
 * so hammers, Excavator, Vein Miner and Lumberjack can break their extra blocks.
 * Injection points come from Just Hammers (ErrorMikey / Nanite, GPLv3).
 */
@Mixin(ServerPlayerGameMode.class)
public class ServerPlayerGameModeMixin {
    @Shadow
    @Final
    protected ServerPlayer player;

    /** Creative mode (no drops) */
    @Inject(method = "destroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayerGameMode;removeBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;ZLnet/minecraft/world/item/ItemStack;)Z", ordinal = 0, shift = At.Shift.BEFORE))
    private void hammersenchantments$beforeRemoveBlock(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        MiningHooks.beforeMine(this.player, pos);
    }

    /** Survival mode */
    @Inject(method = "destroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;mineBlock(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;)V", ordinal = 0, shift = At.Shift.BEFORE))
    private void hammersenchantments$beforeMineBlock(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        MiningHooks.beforeMine(this.player, pos);
    }
}
