package io.github.lucasaw2.hammersenchantments.platform.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/** A dying entity is about to drop its XP: the amount can be changed. */
public final class LivingExperienceDropEvent {
    private final LivingEntity entity;
    private final @Nullable Player attackingPlayer;
    private int droppedExperience;

    public LivingExperienceDropEvent(LivingEntity entity, @Nullable Player attackingPlayer, int droppedExperience) {
        this.entity = entity;
        this.attackingPlayer = attackingPlayer;
        this.droppedExperience = droppedExperience;
    }

    public LivingEntity getEntity() {
        return entity;
    }

    public @Nullable Player getAttackingPlayer() {
        return attackingPlayer;
    }

    public int getDroppedExperience() {
        return droppedExperience;
    }

    public void setDroppedExperience(int droppedExperience) {
        this.droppedExperience = droppedExperience;
    }
}
