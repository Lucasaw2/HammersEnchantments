package io.github.lucasaw2.hammersenchantments.hammer;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Every hammer and core item of the mod.
 * Forked from Just Hammers (ErrorMikey / Nanite, GPLv3).
 */
public final class HammerItems {
    public static final List<DeferredItem<HammerItem>> HAMMERS = new ArrayList<>();

    public static final DeferredItem<HammerItem> STONE_HAMMER = registerHammer("stone", ToolMaterial.STONE, SizeOption.THREE_THREE, 1);
    public static final DeferredItem<HammerItem> IRON_HAMMER = registerHammer("iron", ToolMaterial.IRON, SizeOption.THREE_THREE, 1);
    public static final DeferredItem<HammerItem> GOLD_HAMMER = registerHammer("gold", ToolMaterial.GOLD, SizeOption.THREE_THREE, 1);
    public static final DeferredItem<HammerItem> DIAMOND_HAMMER = registerHammer("diamond", ToolMaterial.DIAMOND, SizeOption.THREE_THREE, 1);
    public static final DeferredItem<HammerItem> NETHERITE_HAMMER = registerHammer("netherite", ToolMaterial.NETHERITE, SizeOption.THREE_THREE, 1);

    public static final DeferredItem<HammerItem> STONE_IMPACT_HAMMER = registerHammer("stone_impact", ToolMaterial.STONE, SizeOption.THREE_THREE_THREE, 2);
    public static final DeferredItem<HammerItem> IRON_IMPACT_HAMMER = registerHammer("iron_impact", ToolMaterial.IRON, SizeOption.THREE_THREE_THREE, 2);
    public static final DeferredItem<HammerItem> GOLD_IMPACT_HAMMER = registerHammer("gold_impact", ToolMaterial.GOLD, SizeOption.THREE_THREE_THREE, 2);
    public static final DeferredItem<HammerItem> DIAMOND_IMPACT_HAMMER = registerHammer("diamond_impact", ToolMaterial.DIAMOND, SizeOption.THREE_THREE_THREE, 2);
    public static final DeferredItem<HammerItem> NETHERITE_IMPACT_HAMMER = registerHammer("netherite_impact", ToolMaterial.NETHERITE, SizeOption.THREE_THREE_THREE, 2);

    public static final DeferredItem<HammerItem> STONE_FIVE_HAMMER = registerHammer("stone_reinforced", ToolMaterial.STONE, SizeOption.FIVE_FIVE, 3);
    public static final DeferredItem<HammerItem> IRON_FIVE_HAMMER = registerHammer("iron_reinforced", ToolMaterial.IRON, SizeOption.FIVE_FIVE, 3);
    public static final DeferredItem<HammerItem> GOLD_FIVE_HAMMER = registerHammer("gold_reinforced", ToolMaterial.GOLD, SizeOption.FIVE_FIVE, 3);
    public static final DeferredItem<HammerItem> DIAMOND_FIVE_HAMMER = registerHammer("diamond_reinforced", ToolMaterial.DIAMOND, SizeOption.FIVE_FIVE, 3);
    public static final DeferredItem<HammerItem> NETHERITE_FIVE_HAMMER = registerHammer("netherite_reinforced", ToolMaterial.NETHERITE, SizeOption.FIVE_FIVE, 3);

    public static final DeferredItem<HammerItem> STONE_FIVE_IMPACT_HAMMER = registerHammer("stone_reinforced_impact", ToolMaterial.STONE, SizeOption.FIVE_FIVE_THREE, 4);
    public static final DeferredItem<HammerItem> IRON_FIVE_IMPACT_HAMMER = registerHammer("iron_reinforced_impact", ToolMaterial.IRON, SizeOption.FIVE_FIVE_THREE, 4);
    public static final DeferredItem<HammerItem> GOLD_FIVE_IMPACT_HAMMER = registerHammer("gold_reinforced_impact", ToolMaterial.GOLD, SizeOption.FIVE_FIVE_THREE, 4);
    public static final DeferredItem<HammerItem> DIAMOND_FIVE_IMPACT_HAMMER = registerHammer("diamond_reinforced_impact", ToolMaterial.DIAMOND, SizeOption.FIVE_FIVE_THREE, 4);
    public static final DeferredItem<HammerItem> NETHERITE_FIVE_IMPACT_HAMMER = registerHammer("netherite_reinforced_impact", ToolMaterial.NETHERITE, SizeOption.FIVE_FIVE_THREE, 4);

    public static final DeferredItem<HammerItem> STONE_FIVE_DESTROY_HAMMER = registerHammer("stone_destructor", ToolMaterial.STONE, SizeOption.FIVE_FIVE_FIVE, 5);
    public static final DeferredItem<HammerItem> IRON_FIVE_DESTROY_HAMMER = registerHammer("iron_destructor", ToolMaterial.IRON, SizeOption.FIVE_FIVE_FIVE, 5);
    public static final DeferredItem<HammerItem> GOLD_FIVE_DESTROY_HAMMER = registerHammer("gold_destructor", ToolMaterial.GOLD, SizeOption.FIVE_FIVE_FIVE, 5);
    public static final DeferredItem<HammerItem> DIAMOND_FIVE_DESTROY_HAMMER = registerHammer("diamond_destructor", ToolMaterial.DIAMOND, SizeOption.FIVE_FIVE_FIVE, 5);
    public static final DeferredItem<HammerItem> NETHERITE_FIVE_DESTROY_HAMMER = registerHammer("netherite_destructor", ToolMaterial.NETHERITE, SizeOption.FIVE_FIVE_FIVE, 5);

    public static final DeferredItem<Item> IMPACT_CORE = HammersEnchantments.ITEMS.registerSimpleItem("impact_core");
    public static final DeferredItem<Item> REINFORCED_CORE = HammersEnchantments.ITEMS.registerSimpleItem("reinforced_core");
    public static final DeferredItem<Item> REINFORCED_IMPACT_CORE = HammersEnchantments.ITEMS.registerSimpleItem("reinforced_impact_core");
    public static final DeferredItem<Item> DESTRUCTOR_CORE = HammersEnchantments.ITEMS.registerSimpleItem("destructor_core");

    public static boolean isCore(ItemStack stack) {
        return stack.is(IMPACT_CORE.get()) || stack.is(REINFORCED_CORE.get()) || stack.is(REINFORCED_IMPACT_CORE.get()) || stack.is(DESTRUCTOR_CORE.get());
    }

    public static void init() {
    }

    private static DeferredItem<HammerItem> registerHammer(String name, ToolMaterial material, SizeOption size, int level) {
        DeferredItem<HammerItem> hammer = HammersEnchantments.ITEMS.registerItem(name + "_hammer",
                properties -> new HammerItem(properties, material, size.radius, size.depth, level));
        HAMMERS.add(hammer);
        return hammer;
    }

    enum SizeOption {
        THREE_THREE(3, 1),
        FIVE_FIVE(5, 1),
        THREE_THREE_THREE(3, 3),
        FIVE_FIVE_THREE(5, 3),
        FIVE_FIVE_FIVE(5, 5);

        final int radius;
        final int depth;

        SizeOption(int radius, int depth) {
            this.radius = radius;
            this.depth = depth;
        }
    }

    private HammerItems() {
    }
}
