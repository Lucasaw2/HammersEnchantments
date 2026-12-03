package io.github.lucasaw2.hammersenchantments.mining;

import io.github.lucasaw2.hammersenchantments.enchantment.EnchantUtil;
import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import io.github.lucasaw2.hammersenchantments.hammer.HammerItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Called (through a mixin) right before a player breaks a block, while the block is still there.
 * <ul>
 *     <li>not sneaking + hammer: area mining (3x3 ... 5x5x5),</li>
 *     <li>not sneaking + shovel with Excavator: 3x3,</li>
 *     <li>sneaking + Vein Miner on an ore: whole vein,</li>
 *     <li>sneaking + Lumberjack on a log: whole tree.</li>
 * </ul>
 */
public final class MiningHooks {
    private MiningHooks() {
    }

    public static void beforeMine(ServerPlayer player, BlockPos pos) {
        if (AreaMining.isActive(player)) {
            return; // one of our own extra blocks: never chain
        }

        ServerLevel level = player.serverLevel();
        BlockState state = level.getBlockState(pos);
        ItemStack tool = player.getMainHandItem();

        if (player.isShiftKeyDown()) {
            int vein = EnchantUtil.level(tool, ModEnchantments.VEIN_MINER);
            if (vein > 0 && VeinMiner.isOre(state) && tool.isCorrectToolForDrops(state)) {
                AreaMining.breakAll(player, pos, VeinMiner.findVein(level, pos, state, tool, VeinMiner.maxBlocks(vein)), AreaMining.Kind.VEIN, true);
                return;
            }

            int lumber = EnchantUtil.level(tool, ModEnchantments.LUMBERJACK);
            if (lumber > 0 && Lumberjack.isLog(state)) {
                AreaMining.breakAll(player, pos, Lumberjack.findTree(level, pos, state, Lumberjack.maxBlocks(lumber)), AreaMining.Kind.LUMBERJACK, true);
            }
            return;
        }

        int radius;
        int depth;
        AreaMining.Kind kind;
        if (tool.getItem() instanceof HammerItem hammer) {
            radius = hammer.getRadius();
            depth = hammer.getDepth();
            kind = AreaMining.Kind.HAMMER;
        } else if (EnchantUtil.level(tool, ModEnchantments.EXCAVATOR) > 0) {
            radius = 3;
            depth = 1;
            kind = AreaMining.Kind.EXCAVATOR;
        } else {
            return;
        }

        Direction face = HammerAoe.targetedFace(player, pos);
        AreaMining.breakAll(player, pos, HammerAoe.targets(level, pos, state, face, tool, radius, depth), kind, false);
    }
}
