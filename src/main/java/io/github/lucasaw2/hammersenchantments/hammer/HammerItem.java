package io.github.lucasaw2.hammersenchantments.hammer;

import io.github.lucasaw2.hammersenchantments.ModConfigs;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Consumer;

/**
 * A hammer: a pickaxe that mines an area. The area breaking itself lives in
 * {@link io.github.lucasaw2.hammersenchantments.mining.MiningHooks}.
 * <p>
 * Forked from Just Hammers by ErrorMikey / Nanite (GPLv3).
 */
public class HammerItem extends Item {
    private final int depth;
    private final int radius;

    public HammerItem(Item.Properties rootProperties, ToolMaterial tier, int radius, int depth, int level) {
        super(computeProperties(tier, rootProperties, level));

        this.depth = depth;
        this.radius = radius;
    }

    private static Item.Properties computeProperties(ToolMaterial tier, Item.Properties properties, int level) {
        properties.pickaxe(wrapMaterial(tier, computeDurability(tier, level)), 1.0F, -2.8F);

        if (tier == ToolMaterial.NETHERITE) {
            properties.fireResistant();
        }

        return properties;
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext tooltipContext, TooltipDisplay tooltipDisplay, Consumer<Component> consumer, TooltipFlag tooltipFlag) {
        consumer.accept(Component.translatable("hammersenchantments.tooltip.size", this.radius, this.radius, this.depth).withStyle(ChatFormatting.GRAY));
        consumer.accept(Component.translatable("hammersenchantments.tooltip.sneak").withStyle(ChatFormatting.DARK_GRAY));

        if (ModConfigs.get(ModConfigs.DISABLED_DURABILITY_TOOLTIP)) {
            return;
        }

        int damage = Math.max(0, itemStack.getDamageValue());
        int maxDamage = itemStack.getMaxDamage();
        int durabilityPercentage = (int) (((float) (maxDamage - damage) / (float) maxDamage) * 100);

        // Start the color at green and go to red as the durability decreases
        var color = ChatFormatting.GREEN;
        if (durabilityPercentage <= 50) {
            if (durabilityPercentage <= 25) {
                color = ChatFormatting.RED;
            } else {
                color = ChatFormatting.YELLOW;
            }
        }

        int remaining = Math.max(0, durabilityPercentage / 20);
        var percentComponent = Component.literal(prettyDurability(maxDamage - damage) + "/" + prettyDurability(maxDamage) + " ")
                .append(Component.literal("*".repeat(remaining)).withStyle(color))
                .append(Component.literal("*".repeat(5 - remaining)).withStyle(ChatFormatting.GRAY))
                .append(Component.literal(" (" + durabilityPercentage + "%)").withStyle(ChatFormatting.GRAY));

        consumer.accept(percentComponent);
    }

    private static String prettyDurability(int durability) {
        String[] units = {"", "k", "m"};
        double displayDurability = durability;

        int unitIndex = durability > 0 ? (int) (Math.log10(durability) / 3) : 0;
        if (unitIndex >= units.length) {
            unitIndex = units.length - 1;
        }

        displayDurability /= Math.pow(1000, unitIndex);

        var output = String.format("%.2f", displayDurability);
        // Remove trailing .00
        if (output.endsWith(".00")) {
            output = output.substring(0, output.length() - 3);
        }

        return output + units[unitIndex];
    }

    private static int computeDurability(ToolMaterial tier, int level) {
        var baseModified = 0;
        if (level > 1) {
            // If we're above level 1 then the durability should be AT LEAST the durability of the netherite hammer
            baseModified = ToolMaterial.NETHERITE.durability();
        }
        return baseModified + ((int) (tier.durability() * 2.5F) + (200 * level)) * level;
    }

    /** A hammer at its last durability point stops mining instead of breaking (unless the config allows it). */
    @Override
    public float getDestroySpeed(ItemStack itemStack, BlockState blockState) {
        if (ModConfigs.get(ModConfigs.ALLOW_HAMMER_BREAKING)) {
            return super.getDestroySpeed(itemStack, blockState);
        }

        if (itemStack.getMaxDamage() - itemStack.getDamageValue() <= 1) {
            return -1f;
        }

        return super.getDestroySpeed(itemStack, blockState);
    }

    public int getDepth() {
        return depth;
    }

    public int getRadius() {
        return radius;
    }

    private static ToolMaterial wrapMaterial(ToolMaterial toolMaterial, int durability) {
        return new ToolMaterial(
                toolMaterial.incorrectBlocksForDrops(),
                durability,
                toolMaterial.speed(),
                toolMaterial.attackDamageBonus(),
                toolMaterial.enchantmentValue(),
                toolMaterial.repairItems()
        );
    }
}
