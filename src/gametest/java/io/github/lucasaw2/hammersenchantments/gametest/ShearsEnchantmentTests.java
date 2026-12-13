package io.github.lucasaw2.hammersenchantments.gametest;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

import static io.github.lucasaw2.hammersenchantments.gametest.TestKit.*;

/** Shears enchantments: Abundance, Rainbow, Shepherd's Wisdom and Area Shearing. */
public final class ShearsEnchantmentTests {
    static void init() {
        GameTests.add("abundance_gives_more_wool", ShearsEnchantmentTests::abundance);
        GameTests.add("rainbow_colors_the_wool", ShearsEnchantmentTests::rainbow);
        GameTests.add("shepherds_wisdom_gives_xp", ShearsEnchantmentTests::shepherdsWisdom);
        GameTests.add("area_shearing_shears_the_flock", ShearsEnchantmentTests::areaShearing);
    }

    private static Sheep sheep(GameTestHelper helper, double x, double z) {
        Sheep sheep = helper.spawnWithNoFreeWill(EntityType.SHEEP, new Vec3(x, 1.0D, z));
        sheep.setColor(DyeColor.WHITE);
        return sheep;
    }

    private static int wool(GameTestHelper helper) {
        int total = 0;
        for (ItemEntity entity : helper.getEntities(EntityType.ITEM)) {
            if (entity.getItem().is(ItemTags.WOOL)) {
                total += entity.getItem().getCount();
            }
        }
        return total;
    }

    /** 30 sheep: 1-3 wool each without the enchantment (60 on average), plus 0-3 with Abundance III (about 105). */
    static void abundance(GameTestHelper helper) {
        ItemStack shears = enchanted(helper, Items.SHEARS, ModEnchantments.ABUNDANCE, 3);
        for (int i = 0; i < 30; i++) {
            Sheep sheep = sheep(helper, 1.5D + i % 6, 1.5D + i / 6);
            shear(helper, sheep, shears);
        }
        int wool = wool(helper);
        HammersEnchantments.LOGGER.info("[GameTest] Abundance III: 30 sheep gave {} wool", wool);
        check(helper, wool >= 80, "Abundance III gave only " + wool + " wool from 30 sheep");
        helper.succeed();
    }

    /** White sheep sheared with Rainbow give wool of several colours. */
    static void rainbow(GameTestHelper helper) {
        ItemStack shears = enchanted(helper, Items.SHEARS, ModEnchantments.RAINBOW, 1);
        for (int i = 0; i < 10; i++) {
            Sheep sheep = sheep(helper, 1.5D + i % 5, 1.5D + i / 5);
            shear(helper, sheep, shears);
        }
        Set<Item> colors = new HashSet<>();
        for (ItemEntity entity : helper.getEntities(EntityType.ITEM)) {
            if (entity.getItem().is(ItemTags.WOOL)) {
                colors.add(entity.getItem().getItem());
            }
        }
        HammersEnchantments.LOGGER.info("[GameTest] Rainbow: {} wool colours from 10 white sheep", colors.size());
        check(helper, colors.size() >= 3, "Rainbow gave only " + colors + " from white sheep");
        helper.succeed();
    }

    /** A player shears a sheep with Shepherd's Wisdom II: 2-4 XP, and the sheep is sheared normally. */
    static void shepherdsWisdom(GameTestHelper helper) {
        Sheep sheep = sheep(helper, 5.5D, 5.5D);
        ServerPlayer player = playerNextTo(helper, sheep, enchanted(helper, Items.SHEARS, ModEnchantments.SHEPHERDS_WISDOM, 2));
        player.interactOn(sheep, InteractionHand.MAIN_HAND);
        int xp = totalXp(helper);
        check(helper, sheep.isSheared(), "The sheep was not sheared");
        check(helper, xp >= 2 && xp <= 4, "Shepherd's Wisdom II gave " + xp + " XP instead of 2-4");
        helper.succeed();
    }

    /** Area Shearing I: the 4 sheep next to the targeted one are sheared too (1 durability each), not the far one. */
    static void areaShearing(GameTestHelper helper) {
        Sheep target = sheep(helper, 5.5D, 5.5D);
        Sheep[] near = {sheep(helper, 4.5D, 5.5D), sheep(helper, 6.5D, 5.5D), sheep(helper, 5.5D, 4.5D), sheep(helper, 5.5D, 6.5D)};
        Sheep far = sheep(helper, 1.5D, 1.5D);
        ItemStack shears = enchanted(helper, Items.SHEARS, ModEnchantments.AREA_SHEARING, 1);
        ServerPlayer player = playerNextTo(helper, target, shears);
        player.interactOn(target, InteractionHand.MAIN_HAND);
        check(helper, target.isSheared(), "The targeted sheep was not sheared");
        for (Sheep sheep : near) {
            check(helper, sheep.isSheared(), "A sheep next to the target was not sheared");
        }
        check(helper, !far.isSheared(), "A sheep 5 blocks away was sheared by Area Shearing I");
        ItemStack held = player.getMainHandItem();
        check(helper, held.getDamageValue() == 5, "The shears lost " + held.getDamageValue() + " durability instead of 5");
        helper.succeed();
    }

    /** Shears the sheep like a dispenser does (NeoForge IShearable). */
    private static void shear(GameTestHelper helper, Sheep sheep, ItemStack shears) {
        BlockPos pos = sheep.blockPosition();
        sheep.onSheared(null, shears, helper.getLevel(), pos).forEach(drop -> sheep.spawnShearedDrop(helper.getLevel(), pos, drop));
    }

    /** A survival player standing next to the sheep, holding `tool`. */
    private static ServerPlayer playerNextTo(GameTestHelper helper, Sheep sheep, ItemStack tool) {
        ServerPlayer player = playerLookingAtCenter(helper, tool);
        BlockPos pos = sheep.blockPosition();
        player.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() - 1.5D);
        return player;
    }

    private ShearsEnchantmentTests() {
    }
}
