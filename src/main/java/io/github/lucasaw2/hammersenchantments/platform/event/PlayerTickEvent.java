package io.github.lucasaw2.hammersenchantments.platform.event;

import net.minecraft.world.entity.player.Player;

/** Start (Pre) and end (Post) of a player tick, on both the server and the client. */
public abstract class PlayerTickEvent {
    private final Player player;

    protected PlayerTickEvent(Player player) {
        this.player = player;
    }

    public Player getEntity() {
        return player;
    }

    public static final class Pre extends PlayerTickEvent {
        public Pre(Player player) {
            super(player);
        }
    }

    public static final class Post extends PlayerTickEvent {
        public Post(Player player) {
            super(player);
        }
    }
}
