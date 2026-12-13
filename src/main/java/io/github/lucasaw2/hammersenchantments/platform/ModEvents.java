package io.github.lucasaw2.hammersenchantments.platform;

import io.github.lucasaw2.hammersenchantments.ascension.AscensionEvents;
import io.github.lucasaw2.hammersenchantments.enchantment.ArmorEffects;
import io.github.lucasaw2.hammersenchantments.enchantment.CombatEffects;
import io.github.lucasaw2.hammersenchantments.enchantment.FeatureToggles;
import io.github.lucasaw2.hammersenchantments.enchantment.ShearsEffects;
import io.github.lucasaw2.hammersenchantments.enchantment.ToolEffects;
import io.github.lucasaw2.hammersenchantments.enchantment.XpBonusEffects;
import io.github.lucasaw2.hammersenchantments.mining.MiningEvents;
import io.github.lucasaw2.hammersenchantments.platform.event.AnvilUpdateEvent;
import io.github.lucasaw2.hammersenchantments.platform.event.AttackEntityEvent;
import io.github.lucasaw2.hammersenchantments.platform.event.BlockDropsEvent;
import io.github.lucasaw2.hammersenchantments.platform.event.BreakBlockEvent;
import io.github.lucasaw2.hammersenchantments.platform.event.EntityJoinLevelEvent;
import io.github.lucasaw2.hammersenchantments.platform.event.FarmlandTrampleEvent;
import io.github.lucasaw2.hammersenchantments.platform.event.LivingDamageEvent;
import io.github.lucasaw2.hammersenchantments.platform.event.LivingDeathEvent;
import io.github.lucasaw2.hammersenchantments.platform.event.LivingEntityUseItemEvent;
import io.github.lucasaw2.hammersenchantments.platform.event.LivingExperienceDropEvent;
import io.github.lucasaw2.hammersenchantments.platform.event.LivingFallEvent;
import io.github.lucasaw2.hammersenchantments.platform.event.LivingIncomingDamageEvent;
import io.github.lucasaw2.hammersenchantments.platform.event.LivingShieldBlockEvent;
import io.github.lucasaw2.hammersenchantments.platform.event.PlayerInteractEvent;
import io.github.lucasaw2.hammersenchantments.platform.event.PlayerTickEvent;
import io.github.lucasaw2.hammersenchantments.platform.event.VanillaGameEvent;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The link between Fabric and the mod's effects. The NeoForge version gets these events from NeoForge;
 * here they come from Fabric API callbacks ({@link #register()}) or from this mod's mixins (the other methods),
 * called at the same place in the vanilla code as NeoForge does. Handlers run in the same order as on NeoForge.
 */
public final class ModEvents {
    private ModEvents() {
    }

    /** Fabric API callbacks. */
    public static void register() {
        // NeoForge BreakBlockEvent: a player is about to break a block
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
            ToolEffects.onBreak(new BreakBlockEvent(level, pos, state, player));
            return true;
        });
        // NeoForge EntityJoinLevelEvent (server side)
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> CombatEffects.onArrowSpawn(new EntityJoinLevelEvent(entity, level)));
        // NeoForge LivingDeathEvent
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> CombatEffects.onKill(new LivingDeathEvent(entity, source)));
        // NeoForge BuildCreativeModeTabContentsEvent
        ItemGroupEvents.MODIFY_ENTRIES_ALL.register(FeatureToggles::hideFromCreativeMenu);
    }

    // ------------------------------------------------------------------ Damage

    /** Start of the hit, before the shield and armour (LivingEntity.hurt). Returns the new damage. */
    public static float incomingDamage(LivingEntity entity, DamageSource source, float amount) {
        LivingIncomingDamageEvent event = new LivingIncomingDamageEvent(entity, source, amount);
        CombatEffects.onIncomingDamage(event);
        return event.getAmount();
    }

    /** End of LivingEntity.actuallyHurt / Player.actuallyHurt: fires the Post event if the hit reached the damage calculation. */
    public static void damagePostIfHurt(LivingEntity entity, DamageSource source) {
        DamageTracker tracker = (DamageTracker) entity;
        float inflicted = tracker.hammersenchantments$getInflicted();
        if (inflicted >= 0.0F) {
            tracker.hammersenchantments$setInflicted(-1.0F);
            damagePost(entity, source, inflicted);
        }
    }

    /** A hit that really happened (after armour, enchantments and absorption). */
    public static void damagePost(LivingEntity entity, DamageSource source, float inflictedDamage) {
        LivingDamageEvent.Post event = new LivingDamageEvent.Post(entity, source, inflictedDamage);
        ArmorEffects.onDamaged(event);
        CombatEffects.onDamageDealt(event);
    }

    /** A shield (or anything that blocks attacks) is about to block a hit. */
    public static void shieldBlock(LivingEntity entity, DamageSource source, float blockedDamage) {
        CombatEffects.onShieldBlock(new LivingShieldBlockEvent(entity, source, blockedDamage, true));
    }

    /** Returns the new fall damage multiplier. */
    public static float fall(LivingEntity entity, double distance, float damageMultiplier) {
        LivingFallEvent event = new LivingFallEvent(entity, distance, damageMultiplier);
        ArmorEffects.onFall(event);
        return event.getDamageMultiplier();
    }

    /** Returns the new amount of XP dropped by a dead mob. */
    public static int experienceDrop(LivingEntity entity, @Nullable Player attackingPlayer, int experience) {
        LivingExperienceDropEvent event = new LivingExperienceDropEvent(entity, attackingPlayer, experience);
        XpBonusEffects.onMobXp(event);
        return event.getDroppedExperience();
    }

    // ------------------------------------------------------------------ Players and items

    /** NeoForge PlayerInteractEvent.EntityInteract: a player right-clicks an entity. */
    public static void entityInteract(Player player, Entity target, InteractionHand hand) {
        ShearsEffects.onEntityInteract(new PlayerInteractEvent.EntityInteract(player, target, hand));
    }

    public static void attack(Player player, Entity target) {
        CombatEffects.onAttack(new AttackEntityEvent(player, target));
    }

    public static void playerTickPre(Player player) {
        ToolEffects.onPlayerTick(new PlayerTickEvent.Pre(player));
    }

    public static void playerTickPost(Player player) {
        PlayerTickEvent.Post event = new PlayerTickEvent.Post(player);
        ArmorEffects.onPlayerTick(event);
        ToolEffects.onPlayerTickEnd(event);
    }

    /** Returns the new number of use ticks left. */
    public static int useItemTick(LivingEntity entity, ItemStack item, int duration) {
        LivingEntityUseItemEvent.Tick event = new LivingEntityUseItemEvent.Tick(entity, item, duration);
        ToolEffects.onUseTick(event);
        return event.getDuration();
    }

    public static void anvilUpdate(AnvilUpdateEvent event) {
        AscensionEvents.onAnvil(event);
    }

    // ------------------------------------------------------------------ World

    /** Same order as the NeoForge priorities: XP bonus (HIGH), tool effects (NORMAL), area mining (LOWEST). */
    public static void blockDrops(BlockDropsEvent event) {
        XpBonusEffects.onBlockDrops(event);
        ToolEffects.onBlockDrops(event);
        MiningEvents.onBlockDrops(event);
    }

    /** Returns true when the game event (vibration) must not happen. */
    public static boolean gameEvent(Level level, Holder<GameEvent> gameEvent, Vec3 position, GameEvent.Context context) {
        VanillaGameEvent event = new VanillaGameEvent(level, gameEvent, position, context);
        ArmorEffects.onGameEvent(event);
        return event.isCanceled();
    }

    /** Returns true when the farmland must not be trampled. */
    public static boolean farmlandTrample(Level level, BlockPos pos, Entity entity) {
        FarmlandTrampleEvent event = new FarmlandTrampleEvent(level, pos, entity);
        ArmorEffects.onTrample(event);
        return event.isCanceled();
    }
}
