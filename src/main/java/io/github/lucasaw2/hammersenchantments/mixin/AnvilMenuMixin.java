package io.github.lucasaw2.hammersenchantments.mixin;

import io.github.lucasaw2.hammersenchantments.ascension.AscensionEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ascension: vanilla clamps enchantment levels to their maximum when combining two items in the anvil,
 * which would undo an Ascension Tome. NeoForge 21.1 has no event after the vanilla result, hence this mixin.
 */
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {
    private AnvilMenuMixin(MenuType<?> type, int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(type, containerId, inventory, access);
    }

    @Inject(method = "createResult", at = @At("RETURN"))
    private void hammersenchantments$keepAscendedLevels(CallbackInfo ci) {
        ItemStack output = this.resultSlots.getItem(0);
        ItemStack fixed = AscensionEvents.keepAscendedLevels(this.inputSlots.getItem(0), this.inputSlots.getItem(1), output);
        if (fixed != output) {
            this.resultSlots.setItem(0, fixed);
        }
    }
}
