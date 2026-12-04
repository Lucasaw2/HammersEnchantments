package io.github.lucasaw2.hammersenchantments.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import io.github.lucasaw2.hammersenchantments.platform.DamageTracker;
import io.github.lucasaw2.hammersenchantments.platform.ModEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Damage, shield, fall, mob XP and item use hooks, at the same places as NeoForge's events
 * (LivingIncomingDamageEvent, LivingDamageEvent.Post, LivingShieldBlockEvent, LivingFallEvent,
 * LivingExperienceDropEvent, LivingEntityUseItemEvent.Tick).
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements DamageTracker {
    @Shadow
    protected int useItemRemaining;

    @Unique
    private float hammersenchantments$inflicted;

    @Shadow
    public abstract @Nullable Player getLastHurtByPlayer();

    @Override
    public float hammersenchantments$getInflicted() {
        return this.hammersenchantments$inflicted;
    }

    @Override
    public void hammersenchantments$setInflicted(float damage) {
        this.hammersenchantments$inflicted = damage;
    }

    /** After the invulnerability / fire resistance checks, before armour: damage bonuses. */
    @Inject(method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isSleeping()Z", ordinal = 0))
    private void hammersenchantments$incomingDamage(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir,
                                                    @Local(argsOnly = true) LocalFloatRef damageRef) {
        damageRef.set(ModEvents.incomingDamage((LivingEntity) (Object) this, source, damageRef.get()));
    }

    /** Remembers the damage really dealt by this hit (set by the getDamageAfterMagicAbsorb hooks). */
    @WrapOperation(method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;actuallyHurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)V"))
    private void hammersenchantments$trackInflicted(LivingEntity self, ServerLevel level, DamageSource source, float damage, Operation<Void> original,
                                                    @Share("inflicted") LocalFloatRef inflicted) {
        this.hammersenchantments$inflicted = 0.0F;
        original.call(self, level, source, damage);
        inflicted.set(this.hammersenchantments$inflicted);
    }

    /** End of a hit that went through (the early "return false" exits do not reach this point). */
    @Inject(method = "hurtServer", at = @At("TAIL"))
    private void hammersenchantments$damagePost(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir,
                                                @Share("inflicted") LocalFloatRef inflicted) {
        ModEvents.damagePost((LivingEntity) (Object) this, source, inflicted.get());
    }

    /** Damage after armour and enchantments, before absorption hearts. Players have their own copy of actuallyHurt (PlayerMixin). */
    @ModifyExpressionValue(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getDamageAfterMagicAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"))
    private float hammersenchantments$captureInflicted(float damage) {
        this.hammersenchantments$inflicted = damage;
        return damage;
    }

    /** The shield is about to block the hit (and take durability damage). */
    @WrapOperation(method = "applyItemBlocking", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/component/BlocksAttacks;hurtBlockingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;F)V"))
    private void hammersenchantments$shieldBlock(BlocksAttacks blocksAttacks, Level level, ItemStack item, LivingEntity user, InteractionHand hand, float blocked,
                                                 Operation<Void> original, @Local(argsOnly = true) DamageSource source) {
        ModEvents.shieldBlock(user, source, blocked);
        original.call(blocksAttacks, level, item, user, hand, blocked);
    }

    /** Fall damage multiplier (Cushioning). */
    @Inject(method = "causeFallDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;causeFallDamage(DFLnet/minecraft/world/damagesource/DamageSource;)Z"))
    private void hammersenchantments$fall(double fallDistance, float damageModifier, DamageSource source, CallbackInfoReturnable<Boolean> cir,
                                          @Local(argsOnly = true) LocalFloatRef modifierRef) {
        modifierRef.set(ModEvents.fall((LivingEntity) (Object) this, fallDistance, modifierRef.get()));
    }

    /** XP dropped by a dead mob (Looting bonus). */
    @ModifyArg(method = "dropExperience", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ExperienceOrb;award(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;I)V"), index = 2)
    private int hammersenchantments$experienceDrop(int experience) {
        return ModEvents.experienceDrop((LivingEntity) (Object) this, this.getLastHurtByPlayer(), experience);
    }

    /** Every tick while an item is being used (Quickdraw). */
    @Inject(method = "updateUsingItem", at = @At("HEAD"))
    private void hammersenchantments$useItemTick(ItemStack useItem, CallbackInfo ci) {
        if (!useItem.isEmpty()) {
            this.useItemRemaining = ModEvents.useItemTick((LivingEntity) (Object) this, useItem, this.useItemRemaining);
        }
    }
}
