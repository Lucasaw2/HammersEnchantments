package io.github.lucasaw2.hammersenchantments.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.lucasaw2.hammersenchantments.platform.DamageTracker;
import io.github.lucasaw2.hammersenchantments.platform.ModEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Player tick, interaction, attack and damage hooks, at the same places as NeoForge's PlayerTickEvent, EntityInteract and AttackEntityEvent. */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void hammersenchantments$tickPre(CallbackInfo ci) {
        ModEvents.playerTickPre((Player) (Object) this);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void hammersenchantments$tickPost(CallbackInfo ci) {
        ModEvents.playerTickPost((Player) (Object) this);
    }

    @Inject(method = "interactOn", at = @At("HEAD"))
    private void hammersenchantments$interactOn(Entity entity, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> cir) {
        Player player = (Player) (Object) this;
        if (!player.isSpectator()) {
            ModEvents.entityInteract(player, entity, hand);
        }
    }

    @Inject(method = "attack", at = @At("HEAD"))
    private void hammersenchantments$attack(Entity target, CallbackInfo ci) {
        ModEvents.attack((Player) (Object) this, target);
    }

    /** Players do not call LivingEntity.actuallyHurt: same capture as in LivingEntityMixin. */
    @ModifyExpressionValue(method = "actuallyHurt", at = @At(value = "INVOKE", target = "getDamageAfterMagicAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"))
    private float hammersenchantments$captureInflicted(float damage) {
        ((DamageTracker) this).hammersenchantments$setInflicted(damage);
        return damage;
    }
}
