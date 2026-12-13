package io.github.lucasaw2.hammersenchantments.platform.event;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Player interactions, like NeoForge's PlayerInteractEvent. */
public final class PlayerInteractEvent {
    private PlayerInteractEvent() {
    }

    /** A player right-clicks an entity, before the entity and the held item react (both sides). */
    public static final class EntityInteract {
        private final Player player;
        private final Entity target;
        private final InteractionHand hand;

        public EntityInteract(Player player, Entity target, InteractionHand hand) {
            this.player = player;
            this.target = target;
            this.hand = hand;
        }

        public Player getEntity() {
            return player;
        }

        public Entity getTarget() {
            return target;
        }

        public InteractionHand getHand() {
            return hand;
        }

        public ItemStack getItemStack() {
            return player.getItemInHand(hand);
        }

        public Level getLevel() {
            return player.level();
        }
    }
}
