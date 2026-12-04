package io.github.lucasaw2.hammersenchantments.platform.event;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The anvil computed its result (output = what vanilla would give, maybe empty).
 * Handlers can replace the output and its costs.
 */
public final class AnvilUpdateEvent {
    private final ItemStack left;
    private final ItemStack right;
    private final @Nullable String name;
    private final @Nullable Player player;
    private ItemStack output;
    private int xpCost;
    private int materialCost;

    public AnvilUpdateEvent(ItemStack left, ItemStack right, @Nullable String name, ItemStack output, int xpCost, int materialCost, @Nullable Player player) {
        this.left = left;
        this.right = right;
        this.name = name;
        this.output = output;
        this.xpCost = xpCost;
        this.materialCost = materialCost;
        this.player = player;
    }

    public ItemStack getLeft() {
        return left;
    }

    public ItemStack getRight() {
        return right;
    }

    public @Nullable String getName() {
        return name;
    }

    public @Nullable Player getPlayer() {
        return player;
    }

    public ItemStack getOutput() {
        return output;
    }

    public void setOutput(ItemStack output) {
        this.output = output;
    }

    public int getXpCost() {
        return xpCost;
    }

    public void setXpCost(int xpCost) {
        this.xpCost = xpCost;
    }

    public int getMaterialCost() {
        return materialCost;
    }

    public void setMaterialCost(int materialCost) {
        this.materialCost = materialCost;
    }
}
