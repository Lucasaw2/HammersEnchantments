package io.github.lucasaw2.hammersenchantments.mining;

import io.github.lucasaw2.hammersenchantments.ModConfigs;
import io.github.lucasaw2.hammersenchantments.enchantment.EnchantUtil;
import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import io.github.lucasaw2.hammersenchantments.hammer.HammerTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Which blocks a hammer (or an Excavator shovel) breaks around the targeted block.
 * Shared by the server (mining) and the client (outline preview) so both always agree.
 */
public final class HammerAoe {
    private HammerAoe() {
    }

    /** Face of the targeted block the player is looking at. */
    public static Direction targetedFace(Player player, BlockPos target) {
        HitResult hit = player.pick(player.blockInteractionRange() + 1.0D, 0.0F, false);
        if (hit instanceof BlockHitResult blockHit && blockHit.getType() == HitResult.Type.BLOCK && blockHit.getBlockPos().equals(target)) {
            return blockHit.getDirection();
        }
        Vec3 look = player.getLookAngle();
        return Direction.getApproximateNearest(look.x, look.y, look.z).getOpposite();
    }

    /** Area of effect (from Just Hammers): radius x radius on the face, depth blocks deep. */
    public static BoundingBox area(BlockPos pos, Direction direction, int radius, int depth) {
        int size = radius / 2;
        int offset = size - 1;

        return switch (direction) {
            case DOWN, UP -> new BoundingBox(pos.getX() - size, pos.getY() - (direction == Direction.UP ? depth - 1 : 0), pos.getZ() - size,
                    pos.getX() + size, pos.getY() + (direction == Direction.DOWN ? depth - 1 : 0), pos.getZ() + size);
            case NORTH, SOUTH -> new BoundingBox(pos.getX() - size, pos.getY() - size + offset, pos.getZ() - (direction == Direction.SOUTH ? depth - 1 : 0),
                    pos.getX() + size, pos.getY() + size + offset, pos.getZ() + (direction == Direction.NORTH ? depth - 1 : 0));
            case WEST, EAST -> new BoundingBox(pos.getX() - (direction == Direction.EAST ? depth - 1 : 0), pos.getY() - size + offset, pos.getZ() - size,
                    pos.getX() + (direction == Direction.WEST ? depth - 1 : 0), pos.getY() + size + offset, pos.getZ() + size);
        };
    }

    /** Can this tool start an area break on this block at all? */
    public static boolean canStartOn(BlockGetter level, BlockPos origin, BlockState originState, ItemStack tool) {
        return !originState.isAir()
                && originState.getDestroySpeed(level, origin) > 0
                && tool.isCorrectToolForDrops(originState)
                && !originState.is(HammerTags.HAMMER_NO_SMASHY);
    }

    /** Every extra block to break, closest first. Does not include the origin. */
    public static List<BlockPos> targets(BlockGetter level, BlockPos origin, BlockState originState, Direction face, ItemStack tool, int radius, int depth) {
        List<BlockPos> result = new ArrayList<>();
        if (!canStartOn(level, origin, originState, tool)) {
            return result;
        }

        for (BlockPos pos : (Iterable<BlockPos>) BlockPos.betweenClosedStream(area(origin, face, radius, depth))::iterator) {
            if (!pos.equals(origin) && isValidTarget(level, pos, level.getBlockState(pos), origin, originState, tool)) {
                result.add(pos.immutable());
            }
        }
        result.sort(Comparator.comparingDouble(pos -> pos.distSqr(origin)));
        return result;
    }

    public static boolean isValidTarget(BlockGetter level, BlockPos pos, BlockState state, BlockPos origin, BlockState originState, ItemStack tool) {
        if (state.isAir() || state.is(HammerTags.HAMMER_NO_SMASHY) || level.getBlockEntity(pos) != null) {
            return false;
        }

        float hardness = state.getDestroySpeed(level, pos);
        if (hardness <= 0 || !tool.isCorrectToolForDrops(state)) {
            return false;
        }

        // Selective: only the same block as the one aimed at
        if (EnchantUtil.level(tool, ModEnchantments.SELECTIVE) > 0 && !state.is(originState.getBlock())) {
            return false;
        }

        // Safety rule: aiming at stone must not one-shot the obsidian next to it.
        // Aiming at obsidian itself still mines the whole obsidian area.
        if (ModConfigs.get(ModConfigs.HARDNESS_SAFETY)) {
            float originHardness = originState.getDestroySpeed(level, origin);
            float limit = Math.max(originHardness * 4.0F, originHardness + 3.0F);
            return hardness <= limit;
        }
        return true;
    }
}
