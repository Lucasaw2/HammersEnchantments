package io.github.lucasaw2.hammersenchantments.gametest;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.enchantment.ArmorEffects;
import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Husk;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.concurrent.atomic.AtomicReference;

import static io.github.lucasaw2.hammersenchantments.gametest.TestKit.*;

/** Armour, boots and elytra enchantments. */
public final class ArmorEnchantmentTests {
    static void init() {
        GameTests.add("last_stand_saves_at_low_health", ArmorEnchantmentTests::lastStand);
        GameTests.add("second_wind_after_big_hit", ArmorEnchantmentTests::secondWind);
        GameTests.add("molten_skin_burns_attackers", ArmorEnchantmentTests::moltenSkin);
        GameTests.add("frostguard_reduces_freezing", ArmorEnchantmentTests::frostguard);
        GameTests.add("cushioning_reduces_wall_hits", ArmorEnchantmentTests::cushioning);
        GameTests.add("steadfast_and_vitality_attributes", ArmorEnchantmentTests::attributes);
        GameTests.add("recovery_regenerates", ArmorEnchantmentTests::recovery);
        GameTests.add("featherstep_hides_steps", ArmorEnchantmentTests::featherstep);
        GameTests.add("surefooted_cobwebs", ArmorEnchantmentTests::surefooted);
        GameTests.add("delicate_touch_protects_farmland", ArmorEnchantmentTests::delicateTouch);
        GameTests.add("nightwalker_only_in_ancient_cities", ArmorEnchantmentTests::nightwalkerLoot);
    }

    private static void hurt(ServerPlayer player, DamageSource source, float amount) {
        // Fake players cannot take real damage, so the damage and its event are simulated
        player.setHealth(player.getHealth() - amount);
        DamageContainer container = new DamageContainer(source, amount);
        container.captureInflictedDamage();
        ArmorEffects.onDamaged(new LivingDamageEvent.Post(player, container));
    }

    static void lastStand(GameTestHelper helper) {
        ServerPlayer player = fakePlayer(helper, 5, 1, 5);
        player.setItemSlot(EquipmentSlot.CHEST, enchanted(helper, Items.IRON_CHESTPLATE, ModEnchantments.LAST_STAND, 3));
        hurt(player, helper.getLevel().damageSources().generic(), 4.0F);
        check(helper, !player.hasEffect(MobEffects.RESISTANCE), "Last Stand triggered at high health");
        hurt(player, helper.getLevel().damageSources().generic(), 12.0F);
        var effect = player.getEffect(MobEffects.RESISTANCE);
        check(helper, effect != null && effect.getAmplifier() == 0 && effect.getDuration() > 100, "Last Stand III should give 8 s of Resistance I: " + effect);
        player.removeEffect(MobEffects.RESISTANCE);
        hurt(player, helper.getLevel().damageSources().generic(), 1.0F);
        check(helper, !player.hasEffect(MobEffects.RESISTANCE), "Last Stand ignored its cooldown");
        helper.succeed();
    }

    static void secondWind(GameTestHelper helper) {
        ServerPlayer player = fakePlayer(helper, 5, 1, 5);
        player.setItemSlot(EquipmentSlot.LEGS, enchanted(helper, Items.IRON_LEGGINGS, ModEnchantments.SECOND_WIND, 2));
        hurt(player, helper.getLevel().damageSources().generic(), 2.0F);
        check(helper, !player.hasEffect(MobEffects.SPEED), "Second Wind triggered on a small hit");
        hurt(player, helper.getLevel().damageSources().generic(), 5.0F);
        var effect = player.getEffect(MobEffects.SPEED);
        check(helper, effect != null && effect.getAmplifier() == 1, "Second Wind II should give Speed II: " + effect);
        helper.succeed();
    }

    static void moltenSkin(GameTestHelper helper) {
        Husk attacker = helper.spawnWithNoFreeWill(EntityTypes.HUSK, new BlockPos(3, 1, 5));
        Husk victim = helper.spawnWithNoFreeWill(EntityTypes.HUSK, new BlockPos(4, 1, 5));
        victim.setItemSlot(EquipmentSlot.CHEST, enchanted(helper, Items.IRON_CHESTPLATE, ModEnchantments.MOLTEN_SKIN, 2));
        for (int i = 0; i < 20 && !attacker.isOnFire(); i++) {
            resetInvulnerability(victim);
            victim.setHealth(victim.getMaxHealth());
            attacker.doHurtTarget(helper.getLevel(), victim);
        }
        check(helper, attacker.isOnFire(), "Molten Skin II never set the attacker on fire in 20 hits");
        helper.succeed();
    }

    private static float damageTaken(GameTestHelper helper, Husk husk, DamageSource source, float amount) {
        float before = husk.getHealth();
        resetInvulnerability(husk);
        husk.hurtServer(helper.getLevel(), source, amount);
        return before - husk.getHealth();
    }

    private static void armor(Husk husk, Item helmet, Item chest, Item legs, Item boots, GameTestHelper helper, boolean enchanted) {
        Item[] items = {helmet, chest, legs, boots};
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < 4; i++) {
            husk.setItemSlot(slots[i], enchanted ? enchanted(helper, items[i], ModEnchantments.FROSTGUARD, 2) : new ItemStack(items[i]));
        }
    }

    static void frostguard(GameTestHelper helper) {
        Husk plain = helper.spawnWithNoFreeWill(EntityTypes.HUSK, new BlockPos(2, 1, 5));
        Husk guarded = helper.spawnWithNoFreeWill(EntityTypes.HUSK, new BlockPos(8, 1, 5));
        armor(plain, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS, helper, false);
        armor(guarded, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS, helper, true);
        float normal = damageTaken(helper, plain, helper.getLevel().damageSources().freeze(), 10.0F);
        float reduced = damageTaken(helper, guarded, helper.getLevel().damageSources().freeze(), 10.0F);
        HammersEnchantments.LOGGER.info("[GameTest] Frostguard II (4 pieces): freezing {} -> {}", normal, reduced);
        check(helper, normal > 0 && reduced <= normal * 0.5F, "Frostguard: " + normal + " -> " + reduced);
        helper.succeed();
    }

    static void cushioning(GameTestHelper helper) {
        Husk plain = helper.spawnWithNoFreeWill(EntityTypes.HUSK, new BlockPos(2, 1, 5));
        Husk cushioned = helper.spawnWithNoFreeWill(EntityTypes.HUSK, new BlockPos(8, 1, 5));
        plain.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.ELYTRA));
        cushioned.setItemSlot(EquipmentSlot.CHEST, enchanted(helper, Items.ELYTRA, ModEnchantments.CUSHIONING, 3));
        float normal = damageTaken(helper, plain, helper.getLevel().damageSources().flyIntoWall(), 10.0F);
        float reduced = damageTaken(helper, cushioned, helper.getLevel().damageSources().flyIntoWall(), 10.0F);
        HammersEnchantments.LOGGER.info("[GameTest] Cushioning III: wall hit {} -> {}", normal, reduced);
        check(helper, normal > 0 && reduced <= normal * 0.5F, "Cushioning: " + normal + " -> " + reduced);
        helper.succeed();
    }

    private static double modifier(ItemStack stack, EquipmentSlot slot, Holder<Attribute> attribute) {
        double[] total = {0};
        EnchantmentHelper.forEachModifier(stack, slot, (holder, modifier) -> {
            if (holder.equals(attribute)) {
                total[0] += modifier.amount();
            }
        });
        return total[0];
    }

    static void attributes(GameTestHelper helper) {
        double knockback = modifier(enchanted(helper, Items.IRON_LEGGINGS, ModEnchantments.STEADFAST, 3), EquipmentSlot.LEGS, Attributes.KNOCKBACK_RESISTANCE);
        double health = modifier(enchanted(helper, Items.IRON_CHESTPLATE, ModEnchantments.VITALITY, 2), EquipmentSlot.CHEST, Attributes.MAX_HEALTH);
        check(helper, Math.abs(knockback - 0.3D) < 0.001D, "Steadfast III knockback resistance = " + knockback);
        check(helper, Math.abs(health - 4.0D) < 0.001D, "Vitality II max health = " + health);
        helper.succeed();
    }

    static void recovery(GameTestHelper helper) {
        ServerPlayer player = fakePlayer(helper, 5, 1, 5);
        player.setItemSlot(EquipmentSlot.HEAD, enchanted(helper, Items.IRON_HELMET, ModEnchantments.RECOVERY, 3));
        player.setHealth(10);
        player.getFoodData().setFoodLevel(20);
        for (int i = 0; i < 81; i++) {
            ArmorEffects.onPlayerTick(new PlayerTickEvent.Post(player));
        }
        check(helper, player.getHealth() >= 11.0F, "Recovery III did not heal in 4 s: " + player.getHealth());
        helper.succeed();
    }

    static void featherstep(GameTestHelper helper) {
        ServerPlayer player = fakePlayer(helper, 5, 1, 5);
        player.setItemSlot(EquipmentSlot.FEET, enchanted(helper, Items.IRON_BOOTS, ModEnchantments.FEATHERSTEP, 3));
        int hidden = 0;
        for (int i = 0; i < 200; i++) {
            var event = new VanillaGameEvent(helper.getLevel(), GameEvent.STEP, player.position(), GameEvent.Context.of(player));
            if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
                hidden++;
            }
        }
        HammersEnchantments.LOGGER.info("[GameTest] Featherstep III hid {} / 200 steps (expected ~150)", hidden);
        check(helper, hidden >= 110 && hidden <= 185, "Featherstep III hid " + hidden + " / 200 steps");
        helper.succeed();
    }

    static void surefooted(GameTestHelper helper) {
        ServerPlayer player = fakePlayer(helper, 5, 1, 5);
        player.setItemSlot(EquipmentSlot.FEET, enchanted(helper, Items.IRON_BOOTS, ModEnchantments.SUREFOOTED, 2));
        player.makeStuckInBlock(Blocks.COBWEB.defaultBlockState(), new Vec3(0.25D, 0.05D, 0.25D));
        try {
            Vec3 multiplier = (Vec3) STUCK_SPEED.get(player);
            check(helper, multiplier.x > 0.6D, "Surefooted II cobweb speed = " + multiplier.x + " (vanilla 0.25)");
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
        helper.succeed();
    }

    static void delicateTouch(GameTestHelper helper) {
        BlockPos careful = new BlockPos(2, 1, 5);
        BlockPos clumsy = new BlockPos(8, 1, 5);
        helper.setBlock(careful, Blocks.FARMLAND);
        helper.setBlock(clumsy, Blocks.FARMLAND);
        ServerPlayer withBoots = fakePlayer(helper, 2.5, 2, 5.5);
        withBoots.setItemSlot(EquipmentSlot.FEET, enchanted(helper, Items.IRON_BOOTS, ModEnchantments.DELICATE_TOUCH, 1));
        ServerPlayer without = fakePlayer(helper, 8.5, 2, 5.5);
        Blocks.FARMLAND.fallOn(helper.getLevel(), helper.getBlockState(careful), helper.absolutePos(careful), withBoots, 3.0D);
        Blocks.FARMLAND.fallOn(helper.getLevel(), helper.getBlockState(clumsy), helper.absolutePos(clumsy), without, 3.0D);
        check(helper, helper.getBlockState(careful).is(Blocks.FARMLAND), "Delicate Touch did not protect the farmland");
        check(helper, helper.getBlockState(clumsy).is(Blocks.DIRT), "Control: farmland should be trampled without the enchantment");
        helper.succeed();
    }

    /** Nightwalker is never in the enchanting table and only appears in Ancient City chests (3 % each). */
    static void nightwalkerLoot(GameTestHelper helper) {
        var level = helper.getLevel();
        var table = level.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.ANCIENT_CITY);
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                .create(LootContextParamSets.CHEST);
        int books = 0;
        AtomicReference<Integer> found = new AtomicReference<>(0);
        for (int i = 0; i < 400; i++) {
            table.getRandomItems(params, stack -> {
                ItemEnchantments stored = stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
                for (var entry : stored.keySet()) {
                    if (entry.is(ModEnchantments.NIGHTWALKER)) {
                        found.set(found.get() + 1);
                    }
                }
            });
        }
        books = found.get();
        HammersEnchantments.LOGGER.info("[GameTest] Nightwalker books in 400 Ancient City chests: {} (expected ~12)", books);
        check(helper, books >= 1 && books <= 40, "Nightwalker books in 400 Ancient City chests: " + books);
        var table2 = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                .getOrThrow(ModEnchantments.NIGHTWALKER);
        check(helper, !table2.is(net.minecraft.tags.EnchantmentTags.IN_ENCHANTING_TABLE), "Nightwalker must not be in the enchanting table");
        helper.succeed();
    }

    private ArmorEnchantmentTests() {
    }
}
