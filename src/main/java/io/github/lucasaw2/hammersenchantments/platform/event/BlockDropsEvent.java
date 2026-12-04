package io.github.lucasaw2.hammersenchantments.platform.event;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** A block is broken and is about to drop its items and XP: both can still be changed. */
public final class BlockDropsEvent {
    private final ServerLevel level;
    private final BlockPos pos;
    private final BlockState state;
    private final @Nullable BlockEntity blockEntity;
    private final List<ItemEntity> drops;
    private final @Nullable Entity breaker;
    private final ItemStack tool;
    private int experience;

    public BlockDropsEvent(ServerLevel level, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, List<ItemEntity> drops,
                           @Nullable Entity breaker, ItemStack tool, int experience) {
        this.level = level;
        this.pos = pos;
        this.state = state;
        this.blockEntity = blockEntity;
        this.drops = drops;
        this.breaker = breaker;
        this.tool = tool;
        this.experience = experience;
    }

    public ServerLevel getLevel() {
        return level;
    }

    public BlockPos getPos() {
        return pos;
    }

    public BlockState getState() {
        return state;
    }

    public @Nullable BlockEntity getBlockEntity() {
        return blockEntity;
    }

    /** The item entities that will be added to the world (not added yet): change, move or remove them freely. */
    public List<ItemEntity> getDrops() {
        return drops;
    }

    public @Nullable Entity getBreaker() {
        return breaker;
    }

    public ItemStack getTool() {
        return tool;
    }

    public int getDroppedExperience() {
        return experience;
    }

    public void setDroppedExperience(int experience) {
        this.experience = Math.max(0, experience);
    }
}
