package io.github.lucasaw2.hammersenchantments.platform.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/** An entity is about to trample farmland into dirt. Cancel it to keep the farmland. */
public final class FarmlandTrampleEvent extends CancellableEvent {
    private final Level level;
    private final BlockPos pos;
    private final Entity entity;

    public FarmlandTrampleEvent(Level level, BlockPos pos, Entity entity) {
        this.level = level;
        this.pos = pos;
        this.entity = entity;
    }

    public Level getLevel() {
        return level;
    }

    public BlockPos getPos() {
        return pos;
    }

    public Entity getEntity() {
        return entity;
    }
}
