package io.github.lucasaw2.hammersenchantments.mining;

import io.github.lucasaw2.hammersenchantments.ModConfigs;
import io.github.lucasaw2.hammersenchantments.hammer.HammerItem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import io.github.lucasaw2.hammersenchantments.platform.event.BlockDropsEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Breaks extra blocks (hammer area, vein, tree...) exactly like a player mining them one by one:
 * every block goes through the vanilla {@code destroyBlock} code, so XP, Fortune, Silk Touch,
 * Unbreaking, protection mods and every other enchantment apply to each block.
 */
public final class AreaMining {
    public enum Kind { HAMMER, EXCAVATOR, VEIN, LUMBERJACK }

    /** What is being mined right now by a player (server thread only). */
    public record Context(ServerPlayer player, BlockPos origin, Kind kind, boolean gatherDrops) {
    }

    private static final int MAX_PARTICLE_EVENTS = 64;
    private static final Map<UUID, Context> ACTIVE = new HashMap<>();

    private AreaMining() {
    }

    public static @Nullable Context current(Player player) {
        return ACTIVE.get(player.getUUID());
    }

    public static boolean isActive(Player player) {
        return ACTIVE.containsKey(player.getUUID());
    }

    /**
     * Breaks every position in order (closest first is expected) as the player.
     *
     * @param gatherDrops move items and XP of the extra blocks to the origin block (vein miner / lumberjack)
     * @return how many blocks were broken
     */
    public static int breakAll(ServerPlayer player, BlockPos origin, List<BlockPos> targets, Kind kind, boolean gatherDrops) {
        if (targets.isEmpty() || isActive(player)) {
            return 0;
        }

        ServerLevel level = player.serverLevel();
        ItemStack tool = player.getMainHandItem();
        ACTIVE.put(player.getUUID(), new Context(player, origin.immutable(), kind, gatherDrops));
        int broken = 0;
        try {
            for (BlockPos pos : targets) {
                if (!canKeepMining(player, tool) || player.getMainHandItem() != tool) {
                    break;
                }

                BlockState state = level.getBlockState(pos);
                if (state.isAir()) {
                    continue;
                }

                if (player.gameMode.destroyBlock(pos) && level.getBlockState(pos) != state) {
                    // The player only sees their own targeted block break: show the others too (particles, no sound spam)
                    if (broken < MAX_PARTICLE_EVENTS && player.connection != null) {
                        player.connection.send(new ClientboundLevelEventPacket(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state), false));
                    }
                    broken++;
                }
            }
        } finally {
            ACTIVE.remove(player.getUUID());
        }
        return broken;
    }

    /** Never break the tool: keep one point for the origin block and one so the tool survives. */
    public static boolean canKeepMining(ServerPlayer player, ItemStack tool) {
        if (player.isCreative() || !tool.isDamageableItem()) {
            return true;
        }

        int remaining = tool.getMaxDamage() - tool.getDamageValue();
        if (tool.getItem() instanceof HammerItem && ModConfigs.get(ModConfigs.ALLOW_HAMMER_BREAKING)) {
            return remaining > 1;
        }
        return remaining > 2;
    }

    /** Called from {@link BlockDropsEvent}: brings the drops and XP of a vein / tree back to the first block. */
    public static void gatherDrops(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof ServerPlayer player)) {
            return;
        }

        Context context = current(player);
        if (context == null || !context.gatherDrops() || event.getPos().equals(context.origin())) {
            return;
        }

        Vec3 target = Vec3.atCenterOf(context.origin());
        for (ItemEntity item : event.getDrops()) {
            item.setPos(target.x, target.y, target.z);
            item.setDeltaMovement(Vec3.ZERO);
        }

        int xp = event.getDroppedExperience();
        if (xp > 0) {
            event.setDroppedExperience(0);
            ExperienceOrb.award(event.getLevel(), target, xp);
        }
    }
}
