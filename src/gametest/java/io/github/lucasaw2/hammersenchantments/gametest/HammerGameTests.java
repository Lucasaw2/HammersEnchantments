package io.github.lucasaw2.hammersenchantments.gametest;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.hammer.HammerItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
        event.register(Registries.TEST_FUNCTION, helper -> GameTests.FUNCTIONS.forEach(helper::register));
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        GameTests.registerAll(event);
    }

    static {
        GameTests.add("hammer_mines_3x3", HammerGameTests::hammerMines3x3);
        GameTests.add("impact_hammer_mines_3x3x3", HammerGameTests::impactHammerMines3x3x3);
        GameTests.add("hammer_shift_mines_one_block", HammerGameTests::shiftMinesOneBlock);
        GameTests.add("hammer_gives_xp_for_every_block", HammerGameTests::xpForEveryBlock);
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

    private HammerGameTests() {
    }
}
