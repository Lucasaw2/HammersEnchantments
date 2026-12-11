package io.github.lucasaw2.hammersenchantments.enchantment;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.advancement.FeatTrigger;
import io.github.lucasaw2.hammersenchantments.advancement.ModTriggers;
import io.github.lucasaw2.hammersenchantments.ModConfigs;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import static io.github.lucasaw2.hammersenchantments.enchantment.EnchantUtil.level;

/**
 * Armour enchantments that need Java:
 * Last Stand, Second Wind, Frostguard (slower freezing), Cushioning (landing after a flight),
 * Recovery, Featherstep, Delicate Touch.
 */
@EventBusSubscriber(modid = HammersEnchantments.MOD_ID)
public final class ArmorEffects {
    private static final float CRITICAL_HEALTH = 6.0F;  // 3 hearts
    private static final float BIG_HIT = 4.0F;          // 2 hearts
    private static final int SECOND_WIND_COOLDOWN = 400;
    private static final int GLIDE_MEMORY = 60;         // landing up to 3 s after gliding counts

    private ArmorEffects() {
    }

    @SubscribeEvent
    public static void onDamaged(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof Player player) || !(player.level() instanceof ServerLevel level) || !player.isAlive()) {
            return;
        }
        long now = level.getGameTime();

        // Last Stand: at critical health, a short Resistance I. Level III lasts twice as long.
        int lastStand = level(player, EquipmentSlot.CHEST, ModEnchantments.LAST_STAND);
        if (lastStand > 0 && player.getHealth() <= CRITICAL_HEALTH && now >= player.getData(ModAttachments.LAST_STAND_READY_AT)) {
            int duration = lastStand >= 3 ? 160 : 80;
            int cooldown = lastStand >= 2 ? 4800 : 6000;
            player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, duration, 0));
            player.setData(ModAttachments.LAST_STAND_READY_AT, now + cooldown);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.4F, 1.6F);
            player.sendOverlayMessage(Component.translatable("hammersenchantments.message.last_stand"));
            ModTriggers.feat(player, FeatTrigger.Feat.LAST_STAND, lastStand);
        }

        // Second Wind: a big hit gives a short burst of speed.
        int secondWind = level(player, EquipmentSlot.LEGS, ModEnchantments.SECOND_WIND);
        ModAttachments.State state = player.getData(ModAttachments.STATE);
        if (secondWind > 0 && event.getInflictedDamage() >= BIG_HIT && now >= state.secondWindReadyAt) {
            player.addEffect(new MobEffectInstance(MobEffects.SPEED, 60, secondWind - 1));
            state.secondWindReadyAt = now + SECOND_WIND_COOLDOWN;
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        ModAttachments.State state = player.getData(ModAttachments.STATE);
        long now = player.level().getGameTime();

        if (player.isFallFlying()) {
            state.lastGlideTick = now;
        }

        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }

        // Frostguard: freezing builds up slower (I) or not at all (II).
        int frostguard = EnchantUtil.armorLevel(player, ModEnchantments.FROSTGUARD);
        if (frostguard > 0 && player.isInPowderSnow && player.getTicksFrozen() > 0 && (frostguard >= 2 || now % 2 == 0)) {
            player.setTicksFrozen(Math.max(0, player.getTicksFrozen() - 1));
        }

        // Recovery: extra natural regeneration when well fed. Disabled in hardcore worlds by default.
        int recovery = level(player, EquipmentSlot.HEAD, ModEnchantments.RECOVERY);
        boolean hurt = player.getHealth() > 0.0F && player.getHealth() < player.getMaxHealth();
        if (recovery > 0 && hurt && player.getFoodData().getFoodLevel() >= 18
                && level.getGameRules().get(GameRules.NATURAL_HEALTH_REGENERATION)
                && !(ModConfigs.get(ModConfigs.RECOVERY_DISABLED_IN_HARDCORE) && level.getLevelData().isHardcore())) {
            int interval = 200 - 40 * recovery; // 160 / 120 / 80 ticks
            if (++state.recoveryTicks >= interval) {
                state.recoveryTicks = 0;
                player.heal(1.0F);
                player.causeFoodExhaustion(6.0F);
            }
        }
    }

    /** Cushioning also softens the landing right after an elytra flight. */
    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        LivingEntity entity = event.getEntity();
        int cushioning = level(entity, EquipmentSlot.CHEST, ModEnchantments.CUSHIONING);
        if (cushioning > 0 && entity.level().getGameTime() - entity.getData(ModAttachments.STATE).lastGlideTick <= GLIDE_MEMORY) {
            event.setDamageMultiplier(event.getDamageMultiplier() * Math.max(0.0F, 1.0F - 0.2F * cushioning));
        }
    }

    /** Featherstep: some footsteps do not create vibrations (sculk sensors, wardens). */
    @SubscribeEvent
    public static void onGameEvent(VanillaGameEvent event) {
        if (!(event.getCause() instanceof LivingEntity entity) || event.getLevel().isClientSide()) {
            return;
        }
        Holder<GameEvent> gameEvent = event.getVanillaEvent();
        if (!gameEvent.is(GameEvent.STEP) && !gameEvent.is(GameEvent.HIT_GROUND) && !gameEvent.is(GameEvent.SWIM)) {
            return;
        }
        int featherstep = level(entity, EquipmentSlot.FEET, ModEnchantments.FEATHERSTEP);
        if (featherstep > 0 && entity.getRandom().nextFloat() < 0.25F * featherstep) {
            event.setCanceled(true);
        }
    }

    /** Delicate Touch: farmland is never trampled. */
    @SubscribeEvent
    public static void onTrample(BlockEvent.FarmlandTrampleEvent event) {
        if (event.getEntity() instanceof LivingEntity entity && level(entity, EquipmentSlot.FEET, ModEnchantments.DELICATE_TOUCH) > 0) {
            event.setCanceled(true);
        }
    }
}
