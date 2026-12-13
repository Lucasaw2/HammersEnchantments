package io.github.lucasaw2.hammersenchantments.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.lucasaw2.hammersenchantments.enchantment.ShearsEffects;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Abundance and Rainbow on the wool of a sheared sheep (1.21.1 has no shearing loot table).
 * A player shears a sheep in Sheep.mobInteract: the shears are given to {@link ShearsEffects} there
 * (dispensers: {@link ShearsDispenseItemBehaviorMixin}).
 */
@Mixin(Sheep.class)
public abstract class SheepMixin {
    @WrapOperation(method = "mobInteract", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/animal/Sheep;shear(Lnet/minecraft/sounds/SoundSource;)V"))
    private void hammersenchantments$shearWithTool(Sheep sheep, SoundSource source, Operation<Void> original,
                                                   @Local(argsOnly = true) Player player, @Local(argsOnly = true) InteractionHand hand) {
        ShearsEffects.withTool(player.getItemInHand(hand), () -> {
            original.call(sheep, source);
            return null;
        });
    }

    @ModifyVariable(method = "shear", at = @At("STORE"), ordinal = 0)
    private int hammersenchantments$abundance(int count) {
        return ShearsEffects.woolCount(count, ((Sheep) (Object) this).getRandom());
    }

    @ModifyArg(method = "shear", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/animal/Sheep;spawnAtLocation(Lnet/minecraft/world/level/ItemLike;I)Lnet/minecraft/world/entity/item/ItemEntity;"),
            index = 0)
    private ItemLike hammersenchantments$rainbow(ItemLike wool) {
        return ShearsEffects.woolItem(wool, ((Sheep) (Object) this).getRandom());
    }
}
