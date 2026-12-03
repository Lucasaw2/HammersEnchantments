package io.github.lucasaw2.hammersenchantments.hammer;

import io.github.lucasaw2.hammersenchantments.ModConfigs;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * A hammer: a pickaxe that mines an area. The area breaking itself lives in
 * {@link io.github.lucasaw2.hammersenchantments.mining.MiningHooks}.
 * <p>
 * Forked from Just Hammers by ErrorMikey / Nanite (GPLv3).
 */
public class HammerItem extends PickaxeItem {
    private final int depth;
    private final int radius;

    public HammerItem(Item.Properties rootProperties, Tier tier, int radius, int depth, int level) {
        super(new WrappedTier(tier, computeDurability(tier, level)), computeProperties(tier, rootProperties));

        this.depth = depth;
        this.radius = radius;
    }

    private static Item.Properties computeProperties(Tier tier, Item.Properties properties) {
        properties.attributes(PickaxeItem.createAttributes(tier, 1.0F, -2.8F));

        if (tier == Tiers.NETHERITE) {
            properties.fireResistant();
        }

        return properties;
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext tooltipContext, List<Component> tooltip, TooltipFlag tooltipFlag) {
        tooltip.add(Component.translatable("hammersenchantments.tooltip.size", this.radius, this.radius, this.depth).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("hammersenchantments.tooltip.sneak").withStyle(ChatFormatting.DARK_GRAY));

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

        tooltip.add(percentComponent);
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

    private static int computeDurability(Tier tier, int level) {
        var baseModified = 0;
        if (level > 1) {
            // If we're above level 1 then the durability should be AT LEAST the durability of the netherite hammer
            baseModified = Tiers.NETHERITE.getUses();
        }
        return baseModified + ((int) (tier.getUses() * 2.5F) + (200 * level)) * level;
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

    /** The vanilla tier with the hammer's own (much higher) durability. */
    private record WrappedTier(Tier tier, int durability) implements Tier {
        @Override
        public int getUses() {
            return durability;
        }

        @Override
        public float getSpeed() {
            return tier.getSpeed();
        }

        @Override
        public float getAttackDamageBonus() {
            return tier.getAttackDamageBonus();
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return tier.getIncorrectBlocksForDrops();
        }

        @Override
        public int getEnchantmentValue() {
            return tier.getEnchantmentValue();
        }

        @Override
        public Ingredient getRepairIngredient() {
            return tier.getRepairIngredient();
        }
    }
}
