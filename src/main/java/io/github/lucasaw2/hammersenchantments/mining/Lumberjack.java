package io.github.lucasaw2.hammersenchantments.mining;

import io.github.lucasaw2.hammersenchantments.ModConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * Lumberjack: sneak + chop a log to fell the whole tree.
 * Only natural trees are felled (the logs must touch natural leaves), so log houses are safe.
 */
public final class Lumberjack {
    private Lumberjack() {
    }

    public static int maxBlocks(int level) {
        return ModConfigs.getInt(ModConfigs.LUMBERJACK_BASE_BLOCKS) << Math.max(0, level - 1);
    }

    public static boolean isLog(BlockState state) {
        return state.is(BlockTags.LOGS);
    }

    /** Logs of the same type above/around the origin, closest first; empty if it is not a natural tree. */
    public static List<BlockPos> findTree(BlockGetter level, BlockPos origin, BlockState originState, int max) {
        Block log = originState.getBlock();
        List<BlockPos> logs = VeinMiner.search(level, origin, max, (pos, state) -> state.is(log), true);

        List<BlockPos> whole = new ArrayList<>(logs);
        whole.add(origin);
        for (BlockPos pos : whole) {
            if (touchesNaturalLeaves(level, pos)) {
                return logs;
            }
        }
        return List.of();
    }

    private static boolean touchesNaturalLeaves(BlockGetter level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockState state = level.getBlockState(pos.relative(direction));
            if (state.getBlock() instanceof LeavesBlock && state.hasProperty(LeavesBlock.PERSISTENT) && !state.getValue(LeavesBlock.PERSISTENT)) {
                return true;
            }
        }
        return false;
    }
}
