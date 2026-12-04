package io.github.lucasaw2.hammersenchantments.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import io.github.lucasaw2.hammersenchantments.platform.DamageTracker;
import io.github.lucasaw2.hammersenchantments.platform.ModEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Damage, shield, fall, mob XP and item use hooks, at the same places as NeoForge 1.21.1's events
 * (LivingIncomingDamageEvent, LivingDamageEvent.Post, LivingShieldBlockEvent, LivingFallEvent,
 * LivingExperienceDropEvent, LivingEntityUseItemEvent.Tick).
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements DamageTracker {
    @Shadow
    protected int useItemRemaining;

    @Shadow
    protected @Nullable Player lastHurtByPlayer;

    /** Damage of the current actuallyHurt call, or -1 when the hit did not reach the damage calculation. */
    @Unique
    private float hammersenchantments$inflicted = -1.0F;

    @Shadow
    public abstract float getAbsorptionAmount();

    @Override
    public float hammersenchantments$getInflicted() {
        return this.hammersenchantments$inflicted;
    }

    @Override
    public void hammersenchantments$setInflicted(float damage) {
        this.hammersenchantments$inflicted = damage;
    }

    /** After the invulnerability / fire resistance checks, before the shield and armour: damage bonuses. */
    @Inject(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isSleeping()Z", ordinal = 0))
    private void hammersenchantments$incomingDamage(DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir,
                                                    @Local(argsOnly = true) LocalFloatRef damageRef) {
        damageRef.set(ModEvents.incomingDamage((LivingEntity) (Object) this, source, damageRef.get()));
    }

    /** The shield blocks the hit and is about to take durability damage. */
    @Inject(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hurtCurrentlyUsedShield(F)V"))
    private void hammersenchantments$shieldBlock(DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir,
                                                 @Local(argsOnly = true) LocalFloatRef damageRef) {
        ModEvents.shieldBlock((LivingEntity) (Object) this, source, damageRef.get());
    }

    /**
     * Damage after armour, enchantments and absorption hearts (what the health loses), like NeoForge's
     * LivingDamageEvent.Post#getNewDamage. Players have their own copy of actuallyHurt (PlayerMixin).
     */
    @ModifyExpressionValue(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getDamageAfterMagicAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"))
    private float hammersenchantments$captureInflicted(float damage) {
        this.hammersenchantments$inflicted = Math.max(damage - this.getAbsorptionAmount(), 0.0F);
        return damage;
    }

    /** End of actuallyHurt: the hit really happened (NeoForge fires LivingDamageEvent.Post here too). */
    @Inject(method = "actuallyHurt", at = @At("TAIL"))
    private void hammersenchantments$damagePost(DamageSource source, float damage, CallbackInfo ci) {
        ModEvents.damagePostIfHurt((LivingEntity) (Object) this, source);
    }

    /** Fall damage multiplier (Cushioning), at the start of the fall damage like NeoForge's LivingFallEvent. */
    @Inject(method = "causeFallDamage", at = @At("HEAD"))
    private void hammersenchantments$fall(float fallDistance, float damageModifier, DamageSource source, CallbackInfoReturnable<Boolean> cir,
                                          @Local(argsOnly = true, ordinal = 1) LocalFloatRef modifierRef) {
        modifierRef.set(ModEvents.fall((LivingEntity) (Object) this, fallDistance, modifierRef.get()));
    }

    /** XP dropped by a dead mob (Looting bonus). */
    @ModifyArg(method = "dropExperience", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ExperienceOrb;award(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;I)V"), index = 2)
    private int hammersenchantments$experienceDrop(int experience) {
        return ModEvents.experienceDrop((LivingEntity) (Object) this, this.lastHurtByPlayer, experience);
    }

    /** Every tick while an item is being used (Quickdraw). */
    @Inject(method = "updateUsingItem", at = @At("HEAD"))
    private void hammersenchantments$useItemTick(ItemStack useItem, CallbackInfo ci) {
        if (!useItem.isEmpty()) {
            this.useItemRemaining = ModEvents.useItemTick((LivingEntity) (Object) this, useItem, this.useItemRemaining);
        }
    }
}
