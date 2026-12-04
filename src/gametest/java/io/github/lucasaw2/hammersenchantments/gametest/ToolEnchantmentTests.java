package io.github.lucasaw2.hammersenchantments.gametest;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import io.github.lucasaw2.hammersenchantments.enchantment.ToolEffects;
import io.github.lucasaw2.hammersenchantments.hammer.HammerItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.phys.Vec3;

import static io.github.lucasaw2.hammersenchantments.gametest.TestKit.*;

/** Mining, farming and hammer-only enchantments. */
public final class ToolEnchantmentTests {
    static void init() {
        GameTests.add("vein_miner_mines_connected_ores", ToolEnchantmentTests::veinMiner);
        GameTests.add("lumberjack_fells_natural_tree", ToolEnchantmentTests::lumberjackTree);
        GameTests.add("lumberjack_spares_log_houses", ToolEnchantmentTests::lumberjackHouse);
        GameTests.add("excavator_digs_3x3", ToolEnchantmentTests::excavator);
        GameTests.add("auto_smelt_gives_ingots_and_xp", ToolEnchantmentTests::autoSmelt);
        GameTests.add("auto_smelt_works_with_fortune", ToolEnchantmentTests::autoSmeltFortune);
        GameTests.add("auto_smelt_no_xp_from_stone", ToolEnchantmentTests::autoSmeltNoXpFromStone);
        GameTests.add("auto_smelt_can_be_turned_off", ToolEnchantmentTests::autoSmeltTurnedOff);
        GameTests.add("fortune_gives_more_xp", ToolEnchantmentTests::fortuneXp);
        GameTests.add("crushing_turns_stone_into_gravel", ToolEnchantmentTests::crushing);
        GameTests.add("disposal_deletes_junk_around", ToolEnchantmentTests::disposal);
        GameTests.add("selective_only_breaks_same_block", ToolEnchantmentTests::selective);
        GameTests.add("replenish_replants_crops", ToolEnchantmentTests::replenish);
        GameTests.add("bountiful_harvest_gives_more_wheat", ToolEnchantmentTests::bountifulHarvest);
        GameTests.add("sifting_finds_bonus_items", ToolEnchantmentTests::sifting);
        GameTests.add("endurance_saves_durability", ToolEnchantmentTests::endurance);
        GameTests.add("magnetism_pulls_items", ToolEnchantmentTests::magnetism);
    }

    /** Sneak + Vein Miner: the whole connected vein (diagonals, deepslate variant) comes out, drops at the first block. */
    static void veinMiner(GameTestHelper helper) {
        BlockPos[] vein = {CENTER.offset(1, 0, 0), CENTER.offset(2, 1, 0), CENTER.offset(0, 1, 0), CENTER.offset(0, 2, 1)};
        helper.setBlock(CENTER, Blocks.IRON_ORE);
        helper.setBlock(vein[0], Blocks.IRON_ORE);
        helper.setBlock(vein[1], Blocks.IRON_ORE);            // diagonal
        helper.setBlock(vein[2], Blocks.DEEPSLATE_IRON_ORE);  // other block, same #c:ores/iron
        helper.setBlock(vein[3], Blocks.DEEPSLATE_IRON_ORE);  // diagonal
        BlockPos alone = CENTER.offset(-3, 0, 0);
        helper.setBlock(alone, Blocks.IRON_ORE);
        ServerPlayer player = playerLookingAtCenter(helper, enchanted(helper, Items.IRON_PICKAXE, ModEnchantments.VEIN_MINER, 1));
        player.setShiftKeyDown(true);

        mineCenter(helper, player);
        for (BlockPos pos : vein) {
            check(helper, helper.getBlockState(pos).isAir(), "Vein block at " + pos + " was not mined");
        }
        check(helper, helper.getBlockState(alone).is(Blocks.IRON_ORE), "A disconnected ore was mined");
        int rawIron = 0;
        for (ItemEntity item : helper.getEntities(EntityTypes.ITEM, CENTER, 1.5D)) {
            if (item.getItem().is(Items.RAW_IRON)) {
                rawIron += item.getItem().getCount();
            }
        }
        check(helper, rawIron == 5, "Expected the 5 raw iron gathered at the first block, got " + rawIron);
        helper.succeed();
    }

    private static void tree(GameTestHelper helper, boolean withLeaves) {
        for (int y = 0; y <= 4; y++) {
            helper.setBlock(CENTER.above(y), Blocks.OAK_LOG);
        }
        if (withLeaves) {
            var leaves = Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, false);
            helper.setBlock(CENTER.offset(1, 4, 0), leaves);
            helper.setBlock(CENTER.offset(-1, 4, 0), leaves);
            helper.setBlock(CENTER.offset(0, 5, 0), leaves);
        }
    }

    static void lumberjackTree(GameTestHelper helper) {
        tree(helper, true);
        ServerPlayer player = playerLookingAtCenter(helper, enchanted(helper, Items.IRON_AXE, ModEnchantments.LUMBERJACK, 1));
        player.setShiftKeyDown(true);
        mineCenter(helper, player);
        for (int y = 0; y <= 4; y++) {
            check(helper, helper.getBlockState(CENTER.above(y)).isAir(), "Log at height " + y + " was not felled");
        }
        helper.succeed();
    }

    static void lumberjackHouse(GameTestHelper helper) {
        tree(helper, false);
        ServerPlayer player = playerLookingAtCenter(helper, enchanted(helper, Items.IRON_AXE, ModEnchantments.LUMBERJACK, 1));
        player.setShiftKeyDown(true);
        mineCenter(helper, player);
        check(helper, helper.getBlockState(CENTER.above()).is(Blocks.OAK_LOG), "Logs without leaves (a house) were felled");
        helper.succeed();
    }

    static void excavator(GameTestHelper helper) {
        wall(helper, Blocks.DIRT.defaultBlockState(), 3, 1);
        ServerPlayer player = playerLookingAtCenter(helper, enchanted(helper, Items.IRON_SHOVEL, ModEnchantments.EXCAVATOR, 1));
        mineCenter(helper, player);
        int left = countBlocks(helper, Blocks.DIRT, 3, 1);
        check(helper, left == 0, left + " dirt left, expected 0");
        helper.succeed();
    }

    /** Iron ore gives 0 XP normally: any XP here is the furnace XP (0.7 per ingot). */
    static void autoSmelt(GameTestHelper helper) {
        wall(helper, Blocks.IRON_ORE.defaultBlockState(), 3, 1);
        ServerPlayer player = playerLookingAtCenter(helper, enchanted(helper, HammerItems.IRON_HAMMER.get(), ModEnchantments.AUTO_SMELT, 1));
        mineCenter(helper, player);
        int ingots = countDrops(helper, Items.IRON_INGOT);
        int raw = countDrops(helper, Items.RAW_IRON);
        int xp = totalXp(helper);
        HammersEnchantments.LOGGER.info("[GameTest] Auto Smelt: 9 iron ores -> {} ingots, {} raw iron, {} XP", ingots, raw, xp);
        check(helper, ingots == 9 && raw == 0, "Expected 9 iron ingots and no raw iron, got " + ingots + " ingots / " + raw + " raw");
        check(helper, xp >= 2 && xp <= 9, "Expected the smelting XP (about 6), got " + xp);
        helper.succeed();
    }

    /** Fortune multiplies the raw iron first, then everything is smelted, with XP for every ingot. */
    static void autoSmeltFortune(GameTestHelper helper) {
        wall(helper, Blocks.IRON_ORE.defaultBlockState(), 3, 1);
        ItemStack hammer = enchanted(helper, HammerItems.IRON_HAMMER.get(), ModEnchantments.AUTO_SMELT, 1);
        enchant(helper, hammer, Enchantments.FORTUNE, 3);
        ServerPlayer player = playerLookingAtCenter(helper, hammer);
        mineCenter(helper, player);
        int ingots = countDrops(helper, Items.IRON_INGOT);
        int xp = totalXp(helper);
        HammersEnchantments.LOGGER.info("[GameTest] Auto Smelt + Fortune III: 9 iron ores -> {} ingots, {} XP", ingots, xp);
        check(helper, ingots >= 12, "Fortune did not multiply the smelted ingots: " + ingots);
        check(helper, xp >= ingots / 3, "Smelting XP does not follow the number of ingots: " + xp + " XP for " + ingots);
        helper.succeed();
    }

    /** With Auto Smelt turned off (toggle key), iron ore drops raw iron again. */
    static void autoSmeltTurnedOff(GameTestHelper helper) {
        wall(helper, Blocks.IRON_ORE.defaultBlockState(), 3, 1);
        ServerPlayer player = playerLookingAtCenter(helper, enchanted(helper, HammerItems.IRON_HAMMER.get(), ModEnchantments.AUTO_SMELT, 1));
        player.setAttached(io.github.lucasaw2.hammersenchantments.enchantment.ModAttachments.AUTO_SMELT_DISABLED, true);
        mineCenter(helper, player);
        int raw = countDrops(helper, Items.RAW_IRON);
        int ingots = countDrops(helper, Items.IRON_INGOT);
        check(helper, raw == 9 && ingots == 0, "Auto Smelt turned off: expected 9 raw iron and no ingot, got " + raw + " raw / " + ingots + " ingots");
        helper.succeed();
    }

    /** Stone is smelted too (cobblestone -> stone), but only ores give the furnace XP. */
    static void autoSmeltNoXpFromStone(GameTestHelper helper) {
        wall(helper, Blocks.STONE.defaultBlockState(), 3, 1);
        ServerPlayer player = playerLookingAtCenter(helper, enchanted(helper, HammerItems.IRON_HAMMER.get(), ModEnchantments.AUTO_SMELT, 1));
        mineCenter(helper, player);
        int stone = countDrops(helper, Items.STONE);
        int xp = totalXp(helper);
        check(helper, stone == 9 && countDrops(helper, Items.COBBLESTONE) == 0, "Expected 9 smelted stone, got " + stone);
        check(helper, xp == 0, "Smelting stone gave " + xp + " XP, expected 0 (only ores give XP)");
        helper.succeed();
    }

    /** +15 % XP per Fortune level: 27 diamond ores give ~135 XP normally, ~196 with Fortune III. */
    static void fortuneXp(GameTestHelper helper) {
        wall(helper, Blocks.DIAMOND_ORE.defaultBlockState(), 3, 3);
        ItemStack hammer = enchanted(helper, HammerItems.IRON_IMPACT_HAMMER.get(), Enchantments.FORTUNE, 3);
        ServerPlayer player = playerLookingAtCenter(helper, hammer);
        mineCenter(helper, player);
        int xp = totalXp(helper);
        HammersEnchantments.LOGGER.info("[GameTest] Fortune III: 27 diamond ores gave {} XP (vanilla average 135)", xp);
        check(helper, xp >= 165, "Fortune III XP bonus missing: " + xp + " XP for 27 diamond ores");
        helper.succeed();
    }

    static void crushing(GameTestHelper helper) {
        wall(helper, Blocks.STONE.defaultBlockState(), 3, 1);
        ServerPlayer player = playerLookingAtCenter(helper, enchanted(helper, HammerItems.IRON_HAMMER.get(), ModEnchantments.CRUSHING, 1));
        mineCenter(helper, player);
        int gravel = countDrops(helper, Items.GRAVEL);
        check(helper, gravel == 9 && countDrops(helper, Items.COBBLESTONE) == 0, "Expected 9 gravel, got " + gravel);
        helper.succeed();
    }

    static void disposal(GameTestHelper helper) {
        wall(helper, Blocks.STONE.defaultBlockState(), 3, 1);
        ServerPlayer player = playerLookingAtCenter(helper, enchanted(helper, HammerItems.IRON_HAMMER.get(), ModEnchantments.DISPOSAL, 1));
        mineCenter(helper, player);
        int cobble = countDrops(helper, Items.COBBLESTONE);
        check(helper, cobble == 1, "Expected only the targeted block's cobblestone, got " + cobble);
        check(helper, countBlocks(helper, Blocks.STONE, 3, 1) == 0, "The area was not mined");
        helper.succeed();
    }

    static void selective(GameTestHelper helper) {
        wall(helper, Blocks.STONE.defaultBlockState(), 3, 1);
        helper.setBlock(CENTER.offset(1, 0, 0), Blocks.COBBLESTONE);
        helper.setBlock(CENTER.offset(-1, 1, 0), Blocks.ANDESITE);
        ServerPlayer player = playerLookingAtCenter(helper, enchanted(helper, HammerItems.IRON_HAMMER.get(), ModEnchantments.SELECTIVE, 1));
        mineCenter(helper, player);
        check(helper, helper.getBlockState(CENTER.offset(1, 0, 0)).is(Blocks.COBBLESTONE), "Selective broke the cobblestone");
        check(helper, helper.getBlockState(CENTER.offset(-1, 1, 0)).is(Blocks.ANDESITE), "Selective broke the andesite");
        check(helper, countBlocks(helper, Blocks.STONE, 3, 1) == 0, "Selective did not mine the stone");
        helper.succeed();
    }

    static void replenish(GameTestHelper helper) {
        helper.setBlock(CENTER.below(), Blocks.FARMLAND);
        helper.setBlock(CENTER, ((CropBlock) Blocks.WHEAT).getStateForAge(7));
        ServerPlayer player = playerLookingAtCenter(helper, enchanted(helper, Items.IRON_HOE, ModEnchantments.REPLENISH, 1));
        player.getInventory().add(new ItemStack(Items.WHEAT_SEEDS, 1));
        mineCenter(helper, player);
        var state = helper.getBlockState(CENTER);
        check(helper, state.is(Blocks.WHEAT) && ((CropBlock) Blocks.WHEAT).getAge(state) == 0, "The wheat was not replanted: " + state);
        check(helper, countDrops(helper, Items.WHEAT) >= 1, "No wheat was harvested");
        helper.succeed();
    }

    /** 20 mature wheat with Bountiful Harvest III (60 %): about 32 wheat instead of 20. */
    static void bountifulHarvest(GameTestHelper helper) {
        ServerPlayer player = playerLookingAtCenter(helper, enchanted(helper, Items.IRON_HOE, ModEnchantments.BOUNTIFUL_HARVEST, 3));
        for (int i = 0; i < 20; i++) {
            BlockPos pos = new BlockPos(i % 10, 2, 1 + i / 10);
            helper.setBlock(pos.below(), Blocks.FARMLAND);
            helper.setBlock(pos, ((CropBlock) Blocks.WHEAT).getStateForAge(7));
            player.gameMode.destroyBlock(helper.absolutePos(pos));
        }
        int wheat = countDrops(helper, Items.WHEAT);
        HammersEnchantments.LOGGER.info("[GameTest] Bountiful Harvest III: 20 wheat crops gave {} wheat", wheat);
        check(helper, wheat >= 25, "Bountiful Harvest III gave only " + wheat + " wheat from 20 crops");
        helper.succeed();
    }

    /** 60 dirt blocks with Sifting III (12 %): about 7 bonus items. */
    static void sifting(GameTestHelper helper) {
        ServerPlayer player = playerLookingAtCenter(helper, enchanted(helper, Items.IRON_SHOVEL, ModEnchantments.SIFTING, 3));
        for (int i = 0; i < 60; i++) {
            BlockPos pos = new BlockPos(i % 10, 1 + i / 30, 1 + (i / 10) % 3);
            helper.setBlock(pos, Blocks.DIRT);
            player.gameMode.destroyBlock(helper.absolutePos(pos));
        }
        int bonus = 0;
        for (ItemEntity item : helper.getEntities(EntityTypes.ITEM)) {
            if (!item.getItem().is(Items.DIRT)) {
                bonus += item.getItem().getCount();
            }
        }
        HammersEnchantments.LOGGER.info("[GameTest] Sifting III: 60 dirt gave {} bonus items", bonus);
        check(helper, bonus >= 1, "Sifting III found nothing in 60 dirt blocks");
        helper.succeed();
    }

    /** 40 stone in a row with Endurance III: about 26 durability lost instead of 40. */
    static void endurance(GameTestHelper helper) {
        ItemStack pickaxe = enchanted(helper, Items.DIAMOND_PICKAXE, ModEnchantments.ENDURANCE, 3);
        ServerPlayer player = playerLookingAtCenter(helper, pickaxe);
        for (int i = 0; i < 40; i++) {
            BlockPos pos = new BlockPos(i % 10, 1 + i / 20, 1 + (i / 10) % 2);
            helper.setBlock(pos, Blocks.STONE);
            player.gameMode.destroyBlock(helper.absolutePos(pos));
        }
        int damage = player.getMainHandItem().getDamageValue();
        HammersEnchantments.LOGGER.info("[GameTest] Endurance III: 40 stone cost {} durability (40 without)", damage);
        check(helper, damage <= 34, "Endurance III saved too little: " + damage + " durability for 40 blocks");
        helper.succeed();
    }

    static void magnetism(GameTestHelper helper) {
        ServerPlayer player = playerLookingAtCenter(helper, enchanted(helper, Items.IRON_PICKAXE, ModEnchantments.MAGNETISM, 3));
        Vec3 itemPos = player.position().add(4.0D, 0.5D, 0.0D);
        ItemEntity item = new ItemEntity(helper.getLevel(), itemPos.x, itemPos.y, itemPos.z, new ItemStack(Items.DIAMOND));
        item.setDeltaMovement(Vec3.ZERO);
        helper.getLevel().addFreshEntity(item);
        ToolEffects.magnetism(player);
        check(helper, item.getDeltaMovement().x < -0.05D, "The item is not pulled towards the player: " + item.getDeltaMovement());
        helper.succeed();
    }

    private ToolEnchantmentTests() {
    }
}
