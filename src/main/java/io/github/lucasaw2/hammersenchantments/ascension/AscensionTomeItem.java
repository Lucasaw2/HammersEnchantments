package io.github.lucasaw2.hammersenchantments.ascension;

import io.github.lucasaw2.hammersenchantments.ModConfigs;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.function.Consumer;

/** The Ascension Tome item: its own texture, always glowing, named after the enchantment it raises. */
public class AscensionTomeItem extends Item {
    public AscensionTomeItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        Holder<Enchantment> target = Ascension.target(stack);
        if (target == null) {
            return super.getName(stack);
        }
        return Component.translatable("item.hammersenchantments.ascension_tome.named", target.value().description());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        Holder<Enchantment> target = Ascension.target(stack);
        if (target != null) {
            tooltip.accept(Component.translatable("hammersenchantments.tooltip.ascension_tome.raises", target.value().description()).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        tooltip.accept(Component.translatable("hammersenchantments.tooltip.ascension_tome.how",
                ModConfigs.getInt(ModConfigs.ASCENSION_MAX_PER_ITEM)).withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("hammersenchantments.tooltip.ascension_tome.cost",
                ModConfigs.getInt(ModConfigs.ASCENSION_XP_COST)).withStyle(ChatFormatting.DARK_GRAY));
    }
}
