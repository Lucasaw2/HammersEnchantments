package io.github.lucasaw2.hammersenchantments.gametest;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.hammer.HammerItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.function.Consumer;

import static io.github.lucasaw2.hammersenchantments.gametest.TestKit.*;

/**
 * Hammer tests. Run them with: gradlew runGameTestServer
 * (or in a dev client world: /test runall)
 */
@EventBusSubscriber(modid = HammersEnchantments.MOD_ID)
public final class HammerGameTests {

    @SubscribeEvent
    public static void registerFunctions(RegisterEvent event) {
        GameTests.ensureLoaded();
        event.register(Registries.TEST_FUNCTION, helper -> GameTests.FUNCTIONS.forEach(helper::register));
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        GameTests.registerAll(event);
    }

    static void init() {
        GameTests.add("hammer_mines_3x3", HammerGameTests::hammerMines3x3);
        GameTests.add("impact_hammer_mines_3x3x3", HammerGameTests::impactHammerMines3x3x3);
        GameTests.add("hammer_shift_mines_one_block", HammerGameTests::shiftMinesOneBlock);
        GameTests.add("hammer_gives_xp_for_every_block", HammerGameTests::xpForEveryBlock);
        GameTests.add("hammer_silk_touch_gives_no_xp", HammerGameTests::silkTouchNoXp);
        GameTests.add("hammer_fortune_on_every_block", HammerGameTests::fortuneEveryBlock);
        GameTests.add("hammer_safety_keeps_obsidian", HammerGameTests::safetyKeepsObsidian);
        GameTests.add("hammer_mines_obsidian_when_aimed", HammerGameTests::minesObsidianWhenAimed);
        GameTests.add("hammer_never_breaks", HammerGameTests::neverBreaks);
        GameTests.add("hammer_skips_block_entities", HammerGameTests::skipsBlockEntities);
    }

    /** Iron hammer on a 3x3 stone wall: all 9 blocks break and drop 9 cobblestone. */
    static void hammerMines3x3(GameTestHelper helper) {
        wall(helper, Blocks.STONE.defaultBlockState(), 3, 1);
        ServerPlayer player = playerLookingAtCenter(helper, new ItemStack(HammerItems.IRON_HAMMER.get()));

        check(helper, mineCenter(helper, player), "destroyBlock returned false");
        int left = countBlocks(helper, Blocks.STONE, 3, 1);
        check(helper, left == 0, "Expected the whole 3x3 to be mined, " + left + " stone left");
        int cobble = countDrops(helper, Items.COBBLESTONE);
        check(helper, cobble == 9, "Expected 9 cobblestone drops, got " + cobble);
        helper.succeed();
    }

    /** Impact hammer: 3x3 face, 3 deep = 27 blocks. */
    static void impactHammerMines3x3x3(GameTestHelper helper) {
        wall(helper, Blocks.STONE.defaultBlockState(), 3, 3);
        ServerPlayer player = playerLookingAtCenter(helper, new ItemStack(HammerItems.IRON_IMPACT_HAMMER.get()));

        mineCenter(helper, player);
        int left = countBlocks(helper, Blocks.STONE, 3, 3);
        check(helper, left == 0, "Expected 27 blocks mined, " + left + " stone left");
        helper.succeed();
    }

    /** Sneaking disables the area effect. */
    static void shiftMinesOneBlock(GameTestHelper helper) {
        wall(helper, Blocks.STONE.defaultBlockState(), 3, 1);
        ServerPlayer player = playerLookingAtCenter(helper, new ItemStack(HammerItems.IRON_HAMMER.get()));
        player.setShiftKeyDown(true);

        mineCenter(helper, player);
        int left = countBlocks(helper, Blocks.STONE, 3, 1);
        check(helper, left == 8, "Sneaking should mine only 1 block, " + left + " stone left (expected 8)");
        helper.succeed();
    }

    /**
     * Diamond ore gives 3-7 XP each. 9 ores must give between 27 and 63 XP:
     * less means only some blocks gave XP, more means XP was given twice.
     */
    static void xpForEveryBlock(GameTestHelper helper) {
        wall(helper, Blocks.DIAMOND_ORE.defaultBlockState(), 3, 1);
        ServerPlayer player = playerLookingAtCenter(helper, new ItemStack(HammerItems.IRON_HAMMER.get()));

        mineCenter(helper, player);
        int xp = totalXp(helper);
        HammersEnchantments.LOGGER.info("[GameTest] 9 diamond ores mined with a hammer gave {} XP (expected 27-63)", xp);
        check(helper, xp >= 27 && xp <= 63, "9 diamond ores gave " + xp + " XP, expected 27-63");
        helper.succeed();
    }

    /** Silk Touch: ores drop themselves and, like vanilla, give no XP (the old code gave XP anyway). */
    static void silkTouchNoXp(GameTestHelper helper) {
        wall(helper, Blocks.DIAMOND_ORE.defaultBlockState(), 3, 1);
        ItemStack hammer = new ItemStack(HammerItems.IRON_HAMMER.get());
        enchant(helper, hammer, Enchantments.SILK_TOUCH, 1);
        ServerPlayer player = playerLookingAtCenter(helper, hammer);

        mineCenter(helper, player);
        int xp = totalXp(helper);
        int ores = countDrops(helper, Items.DIAMOND_ORE);
        check(helper, xp == 0, "Silk Touch hammer gave " + xp + " XP, expected 0");
        check(helper, ores == 9, "Silk Touch hammer dropped " + ores + " diamond ore blocks, expected 9");
        helper.succeed();
    }

    /** Fortune III applies to every block: 9 diamond ores give on average ~20 diamonds (never 9). */
    static void fortuneEveryBlock(GameTestHelper helper) {
        wall(helper, Blocks.DIAMOND_ORE.defaultBlockState(), 3, 1);
        ItemStack hammer = new ItemStack(HammerItems.IRON_HAMMER.get());
        enchant(helper, hammer, Enchantments.FORTUNE, 3);
        ServerPlayer player = playerLookingAtCenter(helper, hammer);

        mineCenter(helper, player);
        int diamonds = countDrops(helper, Items.DIAMOND);
        HammersEnchantments.LOGGER.info("[GameTest] Fortune III hammer: 9 diamond ores gave {} diamonds", diamonds);
        check(helper, diamonds >= 12, "Fortune III hammer gave only " + diamonds + " diamonds from 9 ores");
        helper.succeed();
    }

    /** Safety rule: aiming at stone does not break the obsidian next to it. */
    static void safetyKeepsObsidian(GameTestHelper helper) {
        wall(helper, Blocks.STONE.defaultBlockState(), 3, 1);
        helper.setBlock(CENTER.offset(1, 1, 0), Blocks.OBSIDIAN);
        ServerPlayer player = playerLookingAtCenter(helper, new ItemStack(HammerItems.DIAMOND_HAMMER.get()));

        mineCenter(helper, player);
        check(helper, helper.getBlockState(CENTER.offset(1, 1, 0)).is(Blocks.OBSIDIAN), "The obsidian next to the stone was broken");
        int left = countBlocks(helper, Blocks.STONE, 3, 1);
        check(helper, left == 0, left + " stone left, expected 0");
        helper.succeed();
    }

    /** Aiming at obsidian with a diamond hammer still mines the whole obsidian area. */
    static void minesObsidianWhenAimed(GameTestHelper helper) {
        wall(helper, Blocks.OBSIDIAN.defaultBlockState(), 3, 1);
        ServerPlayer player = playerLookingAtCenter(helper, new ItemStack(HammerItems.DIAMOND_HAMMER.get()));

        mineCenter(helper, player);
        int left = countBlocks(helper, Blocks.OBSIDIAN, 3, 1);
        check(helper, left == 0, left + " obsidian left, expected 0");
        helper.succeed();
    }

    /** A nearly broken hammer stops at 1 durability instead of breaking. */
    static void neverBreaks(GameTestHelper helper) {
        wall(helper, Blocks.STONE.defaultBlockState(), 3, 1);
        ItemStack hammer = new ItemStack(HammerItems.IRON_HAMMER.get());
        hammer.setDamageValue(hammer.getMaxDamage() - 5);
        ServerPlayer player = playerLookingAtCenter(helper, hammer);

        mineCenter(helper, player);
        ItemStack held = player.getMainHandItem();
        check(helper, !held.isEmpty() && held.is(HammerItems.IRON_HAMMER.get()), "The hammer broke");
        int remaining = held.getMaxDamage() - held.getDamageValue();
        check(helper, remaining >= 1, "Remaining durability " + remaining);
        int left = countBlocks(helper, Blocks.STONE, 3, 1);
        check(helper, left == 5, "Expected 4 blocks mined (3 around + target), " + left + " stone left");
        helper.succeed();
    }

    /** Chests, furnaces... (blocks with a block entity) are never broken by the area. */
    static void skipsBlockEntities(GameTestHelper helper) {
        wall(helper, Blocks.STONE.defaultBlockState(), 3, 1);
        helper.setBlock(CENTER.offset(1, 0, 0), Blocks.FURNACE);
        ServerPlayer player = playerLookingAtCenter(helper, new ItemStack(HammerItems.IRON_HAMMER.get()));

        mineCenter(helper, player);
        check(helper, helper.getBlockState(CENTER.offset(1, 0, 0)).is(Blocks.FURNACE), "The furnace was broken by the hammer");
        helper.succeed();
    }

    private HammerGameTests() {
    }
}
