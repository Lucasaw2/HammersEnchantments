package io.github.lucasaw2.hammersenchantments.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import io.github.lucasaw2.hammersenchantments.platform.ModEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Farmland trampling can be cancelled (Delicate Touch), like NeoForge's FarmlandTrampleEvent. */
@Mixin(FarmlandBlock.class)
public abstract class FarmlandBlockMixin {
    // In 26.2 the vanilla method is the static turnToDirt (turnToBaseBlock in 26.3)
    @WrapWithCondition(method = "fallOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/FarmlandBlock;turnToDirt(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"))
    private boolean hammersenchantments$trample(@Nullable Entity entity, BlockState state, Level level, BlockPos pos) {
        return entity == null || !ModEvents.farmlandTrample(level, pos, entity);
    }
}
