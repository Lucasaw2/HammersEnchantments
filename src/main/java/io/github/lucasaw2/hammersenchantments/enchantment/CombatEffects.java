package io.github.lucasaw2.hammersenchantments.enchantment;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.advancement.FeatTrigger;
import io.github.lucasaw2.hammersenchantments.advancement.ModTriggers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;

import java.util.Comparator;

import static io.github.lucasaw2.hammersenchantments.enchantment.EnchantUtil.level;

/**
 * Melee, ranged and shield enchantments that need Java:
 * Vampirism, Executioner, Frostbite, Momentum, Reaper, Stagger, Retaliation, Precision,
 * Hunter's Mark, Ricochet, Longshot, Salvage, Counterguard.
 */
@EventBusSubscriber(modid = HammersEnchantments.MOD_ID)
public final class CombatEffects {
    private static final int COMBO_WINDOW = 60;          // 3 s between two hits of the same combo
    private static final int MARK_WINDOW = 200;          // 10 s between two arrows of Hunter's Mark
    private static final int VAMPIRISM_COOLDOWN = 60;    // 3 s
    private static final int RETALIATION_WINDOW = 100;   // 5 s
    private static final int COUNTERGUARD_WINDOW = 60;   // 3 s
    private static final double LONGSHOT_MIN_DISTANCE = 15.0D;

    private CombatEffects() {
    }

    private static ModAttachments.State state(Entity entity) {
        return entity.getData(ModAttachments.STATE);
    }

    /** Remember whether the attack was fully charged before vanilla resets the attack strength. */
    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        Player player = event.getEntity();
        ModAttachments.State state = state(player);
        state.chargedAttack = player.getAttackStrengthScale(0.5F) > 0.9F;
        state.chargedAttackTick = player.level().getGameTime();
    }

    private static boolean wasCharged(Player player) {
        ModAttachments.State state = state(player);
        return state.chargedAttack && player.level().getGameTime() - state.chargedAttackTick <= 1;
    }

    /** Damage bonuses (applied before armour, like Sharpness). */
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        DamageSource source = event.getSource();
        if (target.level().isClientSide()) {
            return;
        }

        // ---- Melee: the direct attacker is the player itself
        if (source.getDirectEntity() instanceof Player player && source.getEntity() == player) {
            ItemStack weapon = player.getMainHandItem();
            long now = player.level().getGameTime();
            ModAttachments.State state = state(player);
            float amount = event.getAmount();
            float multiplier = 1.0F;
            float flat = 0.0F;

            boolean sameTarget = target.getUUID().equals(state.lastTarget) && now - state.lastHitTick <= COMBO_WINDOW;
            int previousHits = sameTarget ? state.consecutiveHits : 0;

            int executioner = level(weapon, ModEnchantments.EXECUTIONER);
            if (executioner > 0 && target.getHealth() < target.getMaxHealth() * 0.3F) {
                multiplier += 0.10F * executioner;
            }

            int precision = level(weapon, ModEnchantments.PRECISION);
            if (precision > 0 && wasCharged(player) && target.getHealth() >= target.getMaxHealth()) {
                multiplier += 0.10F * precision;
            }

            int momentum = level(weapon, ModEnchantments.MOMENTUM);
            if (momentum > 0 && previousHits > 0) {
                multiplier += 0.02F * momentum * Math.min(previousHits, 5);
            }

            if (state.retaliationLevel > 0 && now <= state.retaliationUntil) {
                flat += 1.5F * state.retaliationLevel;
                state.retaliationLevel = 0;
            }

            if (state.counterguardLevel > 0 && now <= state.counterguardUntil) {
                flat += 2.0F * state.counterguardLevel;
                state.counterguardLevel = 0;
            }

            if (multiplier != 1.0F || flat != 0.0F) {
                event.setAmount(amount * multiplier + flat);
            }

            // Combo bookkeeping (Momentum, Frostbite)
            state.lastTarget = target.getUUID();
            state.lastHitTick = now;
            state.consecutiveHits = previousHits + 1;
            return;
        }

        // ---- Arrows shot by a player
        if (source.getDirectEntity() instanceof AbstractArrow arrow && source.getEntity() instanceof Player shooter) {
            ItemStack weapon = arrow.getWeaponItem();
            if (weapon == null || weapon.isEmpty()) {
                return;
            }
            float multiplier = 1.0F;
            long now = target.level().getGameTime();

            int mark = level(weapon, ModEnchantments.HUNTERS_MARK);
            if (mark > 0) {
                ModAttachments.State victim = state(target);
                boolean marked = shooter.getUUID().equals(victim.markedBy) && now - victim.markTick <= MARK_WINDOW;
                int stacks = marked ? victim.markStacks : 0;
                multiplier += 0.10F * mark * Math.min(stacks, 3) / 3.0F;
                victim.markedBy = shooter.getUUID();
                victim.markStacks = stacks + 1;
                victim.markTick = now;
            }

            int longshot = level(weapon, ModEnchantments.LONGSHOT);
            Vec3 from = arrow.getData(ModAttachments.ARROW).shotFrom;
            if (longshot > 0 && from != null) {
                double distance = from.distanceTo(target.position());
                if (distance > LONGSHOT_MIN_DISTANCE) {
                    multiplier += (float) Math.min((distance - LONGSHOT_MIN_DISTANCE) * 0.02D, 0.10D * longshot);
                }
            }

            if (multiplier != 1.0F) {
                event.setAmount(event.getAmount() * multiplier);
            }
        }
    }

    /** Effects after the damage was really dealt. */
    @SubscribeEvent
    public static void onDamageDealt(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        if (!(target.level() instanceof ServerLevel level) || event.getInflictedDamage() <= 0) {
            return;
        }
        DamageSource source = event.getSource();
        long now = level.getGameTime();

        // ---- The victim is a player: Retaliation (from the weapon in hand)
        if (target instanceof Player victimPlayer && source.getEntity() instanceof LivingEntity && source.getEntity() != victimPlayer) {
            int retaliation = level(victimPlayer.getMainHandItem(), ModEnchantments.RETALIATION);
            if (retaliation > 0) {
                ModAttachments.State state = state(victimPlayer);
                state.retaliationLevel = retaliation;
                state.retaliationUntil = now + RETALIATION_WINDOW;
            }
        }

        // ---- Melee hit by a player
        if (source.getDirectEntity() instanceof Player player && source.getEntity() == player) {
            ItemStack weapon = player.getMainHandItem();
            ModAttachments.State state = state(player);
            boolean charged = wasCharged(player);

            int vampirism = level(weapon, ModEnchantments.VAMPIRISM);
            if (vampirism > 0 && charged && now >= state.vampirismReadyAt && player.getHealth() < player.getMaxHealth()) {
                player.heal(1.0F * vampirism);
                state.vampirismReadyAt = now + VAMPIRISM_COOLDOWN;
                level.sendParticles(ParticleTypes.HEART, player.getX(), player.getEyeY() + 0.3D, player.getZ(), 1, 0.2D, 0.1D, 0.2D, 0.0D);
                ModTriggers.feat(player, FeatTrigger.Feat.VAMPIRISM, vampirism);
            }

            int frostbite = level(weapon, ModEnchantments.FROSTBITE);
            if (frostbite > 0 && state.consecutiveHits >= 2) {
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, frostbite - 1), player);
                target.setTicksFrozen(Math.max(target.getTicksFrozen(), 100));
                level.sendParticles(ParticleTypes.SNOWFLAKE, target.getX(), target.getY(0.6D), target.getZ(), 8, 0.3D, 0.4D, 0.3D, 0.01D);
            }

            int stagger = level(weapon, ModEnchantments.STAGGER);
            if (stagger > 0 && charged) {
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, stagger - 1), player);
                target.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 30, stagger - 1), player);
            }
            return;
        }

        // ---- Arrow hit
        if (source.getDirectEntity() instanceof AbstractArrow arrow && source.getEntity() instanceof Player shooter) {
            ItemStack weapon = arrow.getWeaponItem();
            if (weapon == null || weapon.isEmpty()) {
                return;
            }

            int salvage = level(weapon, ModEnchantments.SALVAGE);
            if (salvage > 0 && arrow.pickup == AbstractArrow.Pickup.ALLOWED && level.getRandom().nextFloat() < 0.25F * salvage) {
                ItemStack recovered = arrow.getPickupItemStackOrigin().copyWithCount(1);
                if (!recovered.isEmpty()) {
                    target.spawnAtLocation(level, recovered);
                }
            }

            int ricochet = level(weapon, ModEnchantments.RICOCHET);
            if (ricochet > 0 && !arrow.getData(ModAttachments.ARROW).ricochet && level.getRandom().nextFloat() < 0.25F * ricochet) {
                ricochet(level, shooter, target, arrow, weapon);
            }
        }
    }

    /** Ricochet: a weaker copy of the arrow flies from the victim to the closest other monster. */
    private static void ricochet(ServerLevel level, Player shooter, LivingEntity hit, AbstractArrow original, ItemStack weapon) {
        var next = level.getEntitiesOfClass(LivingEntity.class, hit.getBoundingBox().inflate(8.0D),
                        e -> e != hit && e != shooter && e instanceof Enemy && e.isAlive() && hit.hasLineOfSight(e))
                .stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(hit)));
        if (next.isEmpty()) {
            return;
        }

        LivingEntity target = next.get();
        Arrow bounce = new Arrow(level, shooter, original.getPickupItemStackOrigin().copyWithCount(1), weapon);
        bounce.setPos(hit.getX(), hit.getEyeY(), hit.getZ());
        Vec3 aim = target.getEyePosition().subtract(bounce.position());
        bounce.shoot(aim.x, aim.y, aim.z, 1.6F, 0.0F);
        bounce.setBaseDamage(1.0D); // half of a normal arrow (Power still applies through the bow)
        bounce.pickup = AbstractArrow.Pickup.DISALLOWED;
        bounce.getData(ModAttachments.ARROW).ricochet = true;
        level.addFreshEntity(bounce);
        level.playSound(null, hit.getX(), hit.getY(), hit.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 0.6F, 1.6F);
    }

    /** Remember where each player arrow was shot from (Longshot). */
    @SubscribeEvent
    public static void onArrowSpawn(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof AbstractArrow arrow && arrow.getOwner() instanceof Player shooter) {
            ModAttachments.ArrowInfo info = arrow.getData(ModAttachments.ARROW);
            if (info.shotFrom == null) {
                info.shotFrom = shooter.position();
            }
        }
    }

    /** Reaper: killing a monster repairs the weapon a little. */
    @SubscribeEvent
    public static void onKill(LivingDeathEvent event) {
        if (event.getEntity() instanceof Enemy && event.getSource().getDirectEntity() instanceof Player player) {
            ItemStack weapon = player.getMainHandItem();
            int reaper = level(weapon, ModEnchantments.REAPER);
            if (reaper > 0 && weapon.isDamaged()) {
                weapon.setDamageValue(Math.max(0, weapon.getDamageValue() - 2 * reaper));
            }
        }
    }

    /** Counterguard: blocking a melee hit with the shield empowers the next attack. */
    @SubscribeEvent
    public static void onShieldBlock(LivingShieldBlockEvent event) {
        if (event.getEntity() instanceof Player player && event.getBlocked() && event.getDamageSource().isDirect()
                && event.getDamageSource().getEntity() instanceof LivingEntity) {
            int counterguard = Math.max(level(player.getItemBySlot(EquipmentSlot.OFFHAND), ModEnchantments.COUNTERGUARD),
                    level(player.getItemBySlot(EquipmentSlot.MAINHAND), ModEnchantments.COUNTERGUARD));
            if (counterguard > 0) {
                ModAttachments.State state = state(player);
                state.counterguardLevel = counterguard;
                state.counterguardUntil = player.level().getGameTime() + COUNTERGUARD_WINDOW;
            }
        }
    }
}
