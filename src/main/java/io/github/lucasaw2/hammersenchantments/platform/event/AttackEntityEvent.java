package io.github.lucasaw2.hammersenchantments.platform.event;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** A player starts a melee attack (before vanilla resets the attack strength). */
public final class AttackEntityEvent {
    private final Player player;
    private final Entity target;

    public AttackEntityEvent(Player player, Entity target) {
        this.player = player;
        this.target = target;
    }

    public Player getEntity() {
        return player;
    }

    public Entity getTarget() {
        return target;
    }
}
