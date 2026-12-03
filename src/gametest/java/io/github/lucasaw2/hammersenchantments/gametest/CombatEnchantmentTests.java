package io.github.lucasaw2.hammersenchantments.gametest;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.enchantment.CombatEffects;
import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;

import static io.github.lucasaw2.hammersenchantments.gametest.TestKit.*;

/** Melee, ranged, shield and trident enchantments. Targets are AI-less iron golems (100 HP, no armour). */
public final class CombatEnchantmentTests {
    static void init() {
        GameTests.add("executioner_finishes_weak_targets", CombatEnchantmentTests::executioner);
        GameTests.add("precision_opens_with_bonus", CombatEnchantmentTests::precision);
        GameTests.add("momentum_builds_up", CombatEnchantmentTests::momentum);
        GameTests.add("vampirism_heals", CombatEnchantmentTests::vampirism);
        GameTests.add("frostbite_slows_on_combo", CombatEnchantmentTests::frostbite);
        GameTests.add("stagger_slows_target", CombatEnchantmentTests::stagger);
        GameTests.add("retaliation_empowers_next_hit", CombatEnchantmentTests::retaliation);
        GameTests.add("counterguard_empowers_next_hit", CombatEnchantmentTests::counterguard);
        GameTests.add("reaper_repairs_on_kill", CombatEnchantmentTests::reaper);
        GameTests.add("looting_gives_more_xp", CombatEnchantmentTests::lootingXp);
        GameTests.add("undertow_slows_wet_targets", CombatEnchantmentTests::undertow);
        GameTests.add("frostshot_arrows_slow", CombatEnchantmentTests::frostshot);
        GameTests.add("longshot_far_arrows_hit_harder", CombatEnchantmentTests::longshot);
        GameTests.add("hunters_mark_stacks", CombatEnchantmentTests::huntersMark);
        GameTests.add("salvage_recovers_arrows", CombatEnchantmentTests::salvage);
        GameTests.add("steady_aim_tightens_multishot", CombatEnchantmentTests::steadyAim);
    }

    private static ItemStack sword(GameTestHelper helper, net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> key, int level) {
        return enchanted(helper, Items.DIAMOND_SWORD, key, level);
    }

    static void executioner(GameTestHelper helper) {
        IronGolem plain = golem(helper, 1, 8);
        IronGolem target = golem(helper, 8, 8);
        plain.setHealth(25);
        target.setHealth(25);
        ServerPlayer player = fakePlayer(helper, 5, 1, 4);
        float normal = melee(player, plain, new ItemStack(Items.DIAMOND_SWORD));
        float boosted = melee(player, target, sword(helper, ModEnchantments.EXECUTIONER, 3));
        HammersEnchantments.LOGGER.info("[GameTest] Executioner III on a weak target: {} -> {}", normal, boosted);
        check(helper, boosted >= normal * 1.25F, "Executioner III: " + boosted + " vs " + normal);
        helper.succeed();
    }

    static void precision(GameTestHelper helper) {
        IronGolem plain = golem(helper, 1, 8);
        IronGolem target = golem(helper, 8, 8);
        ServerPlayer player = fakePlayer(helper, 5, 1, 4);
        float normal = melee(player, plain, new ItemStack(Items.DIAMOND_SWORD));
        float boosted = melee(player, target, sword(helper, ModEnchantments.PRECISION, 3));
        check(helper, boosted >= normal * 1.25F, "Precision III: " + boosted + " vs " + normal);
        float second = melee(player, target, sword(helper, ModEnchantments.PRECISION, 3));
        check(helper, second < boosted, "Precision should only boost the first hit on a full-health target");
        helper.succeed();
    }

    static void momentum(GameTestHelper helper) {
        IronGolem target = golem(helper, 5, 8);
        ServerPlayer player = fakePlayer(helper, 5, 1, 5);
        ItemStack weapon = sword(helper, ModEnchantments.MOMENTUM, 3);
        float first = melee(player, target, weapon);
        melee(player, target, weapon);
        float third = melee(player, target, weapon);
        HammersEnchantments.LOGGER.info("[GameTest] Momentum III: hit 1 = {}, hit 3 = {}", first, third);
        check(helper, third > first + 0.5F, "Momentum III did not build up: " + first + " -> " + third);
        helper.succeed();
    }

    static void vampirism(GameTestHelper helper) {
        IronGolem target = golem(helper, 5, 8);
        ServerPlayer player = fakePlayer(helper, 5, 1, 5);
        player.setHealth(10);
        melee(player, target, sword(helper, ModEnchantments.VAMPIRISM, 3));
        check(helper, player.getHealth() >= 12.9F, "Vampirism III should heal 3 HP, health is " + player.getHealth());
        melee(player, target, sword(helper, ModEnchantments.VAMPIRISM, 3));
        check(helper, player.getHealth() < 13.1F, "Vampirism ignored its 3 s cooldown");
        helper.succeed();
    }

    static void frostbite(GameTestHelper helper) {
        IronGolem target = golem(helper, 5, 8);
        ServerPlayer player = fakePlayer(helper, 5, 1, 5);
        ItemStack weapon = sword(helper, ModEnchantments.FROSTBITE, 2);
        melee(player, target, weapon);
        check(helper, !target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Frostbite should need two hits in a row");
        melee(player, target, weapon);
        var effect = target.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
        check(helper, effect != null && effect.getAmplifier() == 1, "Frostbite II should give Slowness II on the second hit");
        helper.succeed();
    }

    static void stagger(GameTestHelper helper) {
        IronGolem target = golem(helper, 5, 8);
        ServerPlayer player = fakePlayer(helper, 5, 1, 5);
        melee(player, target, sword(helper, ModEnchantments.STAGGER, 1));
        check(helper, target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && target.hasEffect(MobEffects.DIG_SLOWDOWN), "Stagger did not slow the target");
        helper.succeed();
    }

    static void retaliation(GameTestHelper helper) {
        IronGolem plain = golem(helper, 1, 8);
        IronGolem target = golem(helper, 8, 8);
        Husk attacker = helper.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(5, 1, 2));
        ServerPlayer player = fakePlayer(helper, 5, 1, 4);
        ItemStack weapon = sword(helper, ModEnchantments.RETALIATION, 3);
        float normal = melee(player, plain, weapon);
        player.setItemInHand(InteractionHand.MAIN_HAND, weapon);
        DamageContainer hit = new DamageContainer(helper.getLevel().damageSources().mobAttack(attacker), 3.0F);
        CombatEffects.onDamageDealt(new LivingDamageEvent.Post(player, hit));
        float boosted = melee(player, target, weapon);
        check(helper, boosted >= normal + 4.0F, "Retaliation III should add 4.5 damage: " + normal + " -> " + boosted);
        helper.succeed();
    }

    static void counterguard(GameTestHelper helper) {
        IronGolem plain = golem(helper, 1, 8);
        IronGolem target = golem(helper, 8, 8);
        Husk attacker = helper.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(5, 1, 2));
        ServerPlayer player = fakePlayer(helper, 5, 1, 4);
        player.setItemInHand(InteractionHand.OFF_HAND, enchanted(helper, Items.SHIELD, ModEnchantments.COUNTERGUARD, 2));
        float normal = melee(player, plain, new ItemStack(Items.DIAMOND_SWORD));
        CombatEffects.onShieldBlock(new LivingShieldBlockEvent(player,
                new DamageContainer(helper.getLevel().damageSources().mobAttack(attacker), 3.0F), true));
        float boosted = melee(player, target, new ItemStack(Items.DIAMOND_SWORD));
        check(helper, boosted >= normal + 3.5F, "Counterguard II should add 4 damage: " + normal + " -> " + boosted);
        helper.succeed();
    }

    static void reaper(GameTestHelper helper) {
        Husk husk = helper.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(5, 1, 8));
        husk.setHealth(1);
        ServerPlayer player = fakePlayer(helper, 5, 1, 6);
        ItemStack weapon = sword(helper, ModEnchantments.REAPER, 3);
        weapon.setDamageValue(20);
        melee(player, husk, weapon);
        check(helper, !husk.isAlive(), "The husk did not die");
        check(helper, weapon.getDamageValue() <= 16, "Reaper III should repair 6 durability, damage is " + weapon.getDamageValue());
        helper.succeed();
    }

    /** A husk gives 5 XP; with Looting III (+45 %) it gives 7.25 on average (7 or 8). */
    static void lootingXp(GameTestHelper helper) {
        Husk husk = helper.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(5, 1, 8));
        ServerPlayer plain = fakePlayer(helper, 5, 1, 4);
        ServerPlayer looter = fakePlayer(helper, 5, 1, 4);
        plain.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_SWORD));
        looter.setItemInHand(InteractionHand.MAIN_HAND, sword(helper, Enchantments.LOOTING, 3));
        int normal = 0;
        int looted = 0;
        for (int i = 0; i < 200; i++) {
            normal += NeoForge.EVENT_BUS.post(new LivingExperienceDropEvent(husk, plain, 5)).getDroppedExperience();
            looted += NeoForge.EVENT_BUS.post(new LivingExperienceDropEvent(husk, looter, 5)).getDroppedExperience();
        }
        HammersEnchantments.LOGGER.info("[GameTest] Husk XP over 200 kills: {} normally, {} with Looting III", normal, looted);
        check(helper, normal == 1000, "Without Looting the XP changed: " + normal);
        check(helper, looted >= 1360 && looted <= 1540, "Looting III should give about 1450 XP over 200 kills, got " + looted);
        helper.succeed();
    }

    private static int xpNear(GameTestHelper helper, BlockPos pos) {
        int total = 0;
        for (ExperienceOrb orb : helper.getEntities(EntityType.EXPERIENCE_ORB, pos, 3.0D)) {
            try {
                total += orb.getValue() * TestKit.field(ExperienceOrb.class, "count").getInt(orb);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }
        return total;
    }

    static void undertow(GameTestHelper helper) {
        // Golems fall to y = 0 (the floor of the 1.21.1 test area): the water must be at their feet
        helper.setBlock(new BlockPos(5, 0, 8), Blocks.WATER);
        helper.setBlock(new BlockPos(5, 1, 8), Blocks.WATER);
        IronGolem wet = golem(helper, 5, 8);
        IronGolem dry = golem(helper, 1, 8);
        ServerPlayer player = fakePlayer(helper, 4, 1, 5);
        ItemStack trident = enchanted(helper, Items.TRIDENT, ModEnchantments.UNDERTOW, 2);
        helper.startSequence().thenIdle(3).thenExecute(() -> {
            melee(player, wet, trident.copy());
            melee(player, dry, trident.copy());
            var effect = wet.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
            check(helper, effect != null && effect.getAmplifier() == 1, "Undertow II should give Slowness II to a target in water");
            check(helper, !dry.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Undertow slowed a dry target (no rain)");
        }).thenSucceed();
    }

    /** Fires an arrow straight down onto the target, as if shot by the player with this bow. */
    private static Arrow shootDown(GameTestHelper helper, ServerPlayer shooter, LivingEntity target, ItemStack bow) {
        Arrow arrow = new Arrow(helper.getLevel(), shooter, new ItemStack(Items.ARROW), bow);
        arrow.setPos(target.getX(), target.getY() + target.getBbHeight() + 1.5D, target.getZ());
        arrow.shoot(0.0D, -1.0D, 0.0D, 3.0F, 0.0F);
        arrow.setCritArrow(false);
        helper.getLevel().addFreshEntity(arrow);
        return arrow;
    }

    static void frostshot(GameTestHelper helper) {
        IronGolem target = golem(helper, 5, 8);
        ServerPlayer player = fakePlayer(helper, 5, 1, 3);
        shootDown(helper, player, target, enchanted(helper, Items.BOW, ModEnchantments.FROSTSHOT, 1));
        helper.succeedWhen(() -> check(helper, target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Not slowed yet"));
    }

    static void longshot(GameTestHelper helper) {
        IronGolem plain = golem(helper, 2, 8);
        IronGolem target = golem(helper, 8, 8);
        ServerPlayer player = fakePlayer(helper, 5, 1, -25); // shot from far away
        shootDown(helper, player, plain, new ItemStack(Items.BOW));
        shootDown(helper, player, target, enchanted(helper, Items.BOW, ModEnchantments.LONGSHOT, 3));
        helper.succeedWhen(() -> {
            float normal = plain.getMaxHealth() - plain.getHealth();
            float boosted = target.getMaxHealth() - target.getHealth();
            check(helper, normal > 0 && boosted > 0, "Arrows did not hit yet");
            HammersEnchantments.LOGGER.info("[GameTest] Longshot III from ~30 blocks: {} -> {}", normal, boosted);
            check(helper, boosted >= normal + 1.0F, "Longshot III: " + boosted + " vs " + normal);
        });
    }

    static void huntersMark(GameTestHelper helper) {
        IronGolem target = golem(helper, 5, 8);
        ServerPlayer player = fakePlayer(helper, 5, 1, 3);
        ItemStack bow = enchanted(helper, Items.BOW, ModEnchantments.HUNTERS_MARK, 3);
        float[] health = new float[4];
        health[0] = target.getHealth();
        helper.startSequence()
                .thenExecute(() -> shootDown(helper, player, target, bow))
                .thenExecuteAfter(15, () -> { health[1] = target.getHealth(); shootDown(helper, player, target, bow); })
                .thenExecuteAfter(15, () -> { health[2] = target.getHealth(); shootDown(helper, player, target, bow); })
                .thenExecuteAfter(15, () -> {
                    health[3] = target.getHealth();
                    float first = health[0] - health[1];
                    float third = health[2] - health[3];
                    HammersEnchantments.LOGGER.info("[GameTest] Hunter's Mark III: arrow 1 = {}, arrow 3 = {}", first, third);
                    check(helper, first > 0 && third >= first + 0.5F, "Hunter's Mark did not stack: " + first + " -> " + third);
                })
                .thenSucceed();
    }

    /** 10 pigs, one arrow each, Salvage III (75 %): about 7 arrows come back. */
    static void salvage(GameTestHelper helper) {
        ServerPlayer player = fakePlayer(helper, 5, 1, 0);
        ItemStack bow = enchanted(helper, Items.BOW, ModEnchantments.SALVAGE, 3);
        for (int i = 0; i < 10; i++) {
            Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(1 + (i % 5) * 2, 1, 3 + (i / 5) * 4));
            shootDown(helper, player, pig, bow);
        }
        helper.runAfterDelay(20, () -> {
            int arrows = 0;
            for (ItemEntity item : entities(helper, EntityType.ITEM)) {
                if (item.getItem().is(Items.ARROW)) {
                    arrows += item.getItem().getCount();
                }
            }
            HammersEnchantments.LOGGER.info("[GameTest] Salvage III: {} arrows recovered out of 10", arrows);
            check(helper, arrows >= 1, "Salvage III recovered no arrow out of 10");
            helper.succeed();
        });
    }

    static void steadyAim(GameTestHelper helper) {
        ServerPlayer player = fakePlayer(helper, 5, 1, 5);
        ItemStack plain = enchanted(helper, Items.CROSSBOW, Enchantments.MULTISHOT, 1);
        ItemStack steady = enchanted(helper, Items.CROSSBOW, Enchantments.MULTISHOT, 1);
        enchant(helper, steady, ModEnchantments.STEADY_AIM, 3);
        float normal = EnchantmentHelper.processProjectileSpread(helper.getLevel(), plain, player, 0.0F);
        float tight = EnchantmentHelper.processProjectileSpread(helper.getLevel(), steady, player, 0.0F);
        check(helper, Math.abs(normal - 10.0F) < 0.01F && Math.abs(tight - 2.5F) < 0.01F, "Spread " + normal + " -> " + tight + " (expected 10 -> 2.5)");
        helper.succeed();
    }

    private CombatEnchantmentTests() {
    }
}
