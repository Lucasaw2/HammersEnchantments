package io.github.lucasaw2.hammersenchantments.mixin;

import io.github.lucasaw2.hammersenchantments.platform.BlockDrops;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Block drops go through {@link BlockDrops}, so Auto Smelt, Crushing, Disposal, the Fortune XP bonus and the
 * Vein Miner / Lumberjack drop gathering can change them (NeoForge does the same in these three methods).
 */
@Mixin(Block.class)
public abstract class BlockMixin {
    @Inject(method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V",
            at = @At("HEAD"), cancellable = true)
    private static void hammersenchantments$dropResources(BlockState state, Level level, BlockPos pos, CallbackInfo ci) {
        if (level instanceof ServerLevel serverLevel) {
            BlockDrops.drop(serverLevel, pos, state, null, Block.getDrops(state, serverLevel, pos, null, null, ItemStack.EMPTY), null, ItemStack.EMPTY);
            ci.cancel();
        }
    }

    @Inject(method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;)V",
            at = @At("HEAD"), cancellable = true)
    private static void hammersenchantments$dropResources(BlockState state, LevelAccessor level, BlockPos pos, @Nullable BlockEntity blockEntity, CallbackInfo ci) {
        if (level instanceof ServerLevel serverLevel) {
            BlockDrops.drop(serverLevel, pos, state, blockEntity, Block.getDrops(state, serverLevel, pos, blockEntity, null, ItemStack.EMPTY), null, ItemStack.EMPTY);
            ci.cancel();
        }
    }

    @Inject(method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD"), cancellable = true)
    private static void hammersenchantments$dropResources(BlockState state, Level level, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Entity breaker,
                                                          ItemStack tool, CallbackInfo ci) {
        if (level instanceof ServerLevel serverLevel) {
            BlockDrops.drop(serverLevel, pos, state, blockEntity, Block.getDrops(state, serverLevel, pos, blockEntity, breaker, tool), breaker, tool);
            ci.cancel();
        }
    }

    /** While {@link BlockDrops} runs spawnAfterBreak, the block's XP is collected instead of spawned. */
    @Inject(method = "popExperience", at = @At("HEAD"), cancellable = true)
    private void hammersenchantments$captureExperience(ServerLevel level, BlockPos pos, int amount, CallbackInfo ci) {
        if (BlockDrops.captureExperience(amount)) {
            ci.cancel();
        }
    }
}
