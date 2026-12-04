package io.github.lucasaw2.hammersenchantments.client;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.ModConfigs;
import io.github.lucasaw2.hammersenchantments.ascension.Ascension;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.List;

/** Extra tooltip lines: number of Ascension Tomes on an item, and short descriptions of this mod's enchantments. */
public final class TooltipEvents {
    private TooltipEvents() {
    }

    static void register() {
        ItemTooltipCallback.EVENT.register((stack, context, flag, tooltip) -> onTooltip(stack, tooltip));
    }

    private static void onTooltip(ItemStack stack, List<Component> tooltip) {
        int ascensions = Ascension.count(stack);
        if (ascensions > 0) {
            tooltip.add(Component.translatable("hammersenchantments.tooltip.ascensions", ascensions,
                    ModConfigs.getInt(ModConfigs.ASCENSION_MAX_PER_ITEM)).withStyle(ChatFormatting.GOLD));
        }

        // Descriptions on enchanted books (the "Enchantment Descriptions" mod already does it if installed)
        if (!ModConfigs.get(ModConfigs.SHOW_ENCHANTMENT_DESCRIPTIONS) || FabricLoader.getInstance().isModLoaded("enchdesc")) {
            return;
        }
        ItemEnchantments stored = stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        for (Holder<Enchantment> enchantment : stored.keySet()) {
            enchantment.unwrapKey()
                    .filter(key -> key.identifier().getNamespace().equals(HammersEnchantments.MOD_ID))
                    .ifPresent(key -> tooltip.add(Component.translatable("enchantment." + HammersEnchantments.MOD_ID + "." + key.identifier().getPath() + ".desc")
                            .withStyle(ChatFormatting.DARK_GRAY)));
        }
    }
}
