package io.github.lucasaw2.hammersenchantments.platform;

import io.github.lucasaw2.hammersenchantments.platform.event.BlockDropsEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Replaces vanilla {@code Block.dropResources} (through a mixin) so the drops and the XP of a broken block can be
 * changed before they appear, like NeoForge's BlockDropsEvent: the items are created exactly like vanilla
 * {@code popResource} does, the XP that the block would drop is collected, then {@link BlockDropsEvent} runs,
 * then what is left is spawned.
 */
public final class BlockDrops {
    /** XP collected from Block.popExperience while a block is being dropped (null = not collecting). */
    private static final ThreadLocal<int[]> CAPTURED_XP = new ThreadLocal<>();

    private BlockDrops() {
    }

    public static void drop(ServerLevel level, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity,
                            List<ItemStack> stacks, @Nullable Entity breaker, ItemStack tool) {
        boolean blockDrops = level.getGameRules().get(GameRules.BLOCK_DROPS);
        List<ItemEntity> drops = new ArrayList<>();
        if (blockDrops) {
            for (ItemStack stack : stacks) {
                if (!stack.isEmpty()) {
                    drops.add(itemEntity(level, pos, stack));
                }
            }
        }

        // Vanilla drops the XP (ores, sculk...) from spawnAfterBreak: collect it instead of spawning it.
        int[] previous = CAPTURED_XP.get();
        int[] xp = new int[1];
        CAPTURED_XP.set(xp);
        try {
            state.spawnAfterBreak(level, pos, tool, true, breaker);
        } finally {
            CAPTURED_XP.set(previous);
        }

        BlockDropsEvent event = new BlockDropsEvent(level, pos, state, blockEntity, drops, breaker, tool, xp[0]);
        ModEvents.blockDrops(event);

        for (ItemEntity entity : event.getDrops()) {
            level.addFreshEntity(entity);
        }
        if (event.getDroppedExperience() > 0 && blockDrops) {
            ExperienceOrb.award(level, Vec3.atCenterOf(pos), event.getDroppedExperience());
        }
    }

    /**
     * Called by the mixin at the start of Block.popExperience.
     * @return true when the XP was collected (vanilla must not spawn it)
     */
    public static boolean captureExperience(int amount) {
        int[] xp = CAPTURED_XP.get();
        if (xp == null) {
            return false;
        }
        xp[0] += amount;
        return true;
    }

    /** Same position, motion and pickup delay as vanilla Block.popResource. */
    private static ItemEntity itemEntity(ServerLevel level, BlockPos pos, ItemStack stack) {
        double halfHeight = EntityTypes.ITEM.getHeight() / 2.0D;
        RandomSource random = level.getRandom();
        double x = pos.getX() + 0.5D + Mth.nextDouble(random, -0.25D, 0.25D);
        double y = pos.getY() + 0.5D + Mth.nextDouble(random, -0.25D, 0.25D) - halfHeight;
        double z = pos.getZ() + 0.5D + Mth.nextDouble(random, -0.25D, 0.25D);
        ItemEntity entity = new ItemEntity(level, x, y, z, stack);
        entity.setDefaultPickUpDelay();
        return entity;
    }
}
