package io.github.lucasaw2.hammersenchantments.mixin;

import io.github.lucasaw2.hammersenchantments.ascension.AscensionEvents;
import io.github.lucasaw2.hammersenchantments.platform.ModEvents;
import io.github.lucasaw2.hammersenchantments.platform.event.AnvilUpdateEvent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * After vanilla computed the anvil result, the mod can replace it (Ascension Tome, ascended levels kept when combining),
 * like NeoForge's AnvilUpdateEvent.
 */
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {
    @Shadow
    private int repairItemCountCost;
    @Shadow
    private @Nullable String itemName;
    @Shadow
    @Final
    private DataSlot cost;

    private AnvilMenuMixin(@Nullable MenuType<?> menuType, int containerId, Inventory inventory, ContainerLevelAccess access, ItemCombinerMenuSlotDefinition slots) {
        super(menuType, containerId, inventory, access, slots);
    }

    @Inject(method = "createResult", at = @At("RETURN"))
    private void hammersenchantments$anvilUpdate(CallbackInfo ci) {
        ItemStack left = this.inputSlots.getItem(0);
        if (left.isEmpty()) {
            return;
        }
        AnvilUpdateEvent event = new AnvilUpdateEvent(left.copy(), this.inputSlots.getItem(1).copy(), this.itemName,
                this.resultSlots.getItem(0).copy(), this.cost.get(), this.repairItemCountCost, this.player);
        ModEvents.anvilUpdate(event);
        this.resultSlots.setItem(0, event.getOutput());
        this.cost.set(event.getXpCost());
        this.repairItemCountCost = event.getMaterialCost();
    }

    /** Advancements: the player takes the result, before the inputs are used up (like NeoForge's AnvilCraftEvent). */
    @Inject(method = "onTake", at = @At("HEAD"))
    private void hammersenchantments$anvilTaken(Player player, ItemStack carried, CallbackInfo ci) {
        AscensionEvents.onAnvilTaken(player, this.inputSlots.getItem(1), carried);
    }
}
