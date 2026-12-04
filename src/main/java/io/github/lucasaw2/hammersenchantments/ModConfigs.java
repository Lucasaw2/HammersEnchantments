package io.github.lucasaw2.hammersenchantments;

import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Config files:
 * <ul>
 *     <li>client: config/hammersenchantments-client.toml</li>
 *     <li>gameplay (decided by the server, sent to players): config/hammersenchantments-synced.toml
 *     (a world can override it with &lt;world&gt;/serverconfig/hammersenchantments-synced.toml)</li>
 *     <li>startup (read once when the game starts, before the recipes are loaded): config/hammersenchantments-startup.toml</li>
 * </ul>
 */
public final class ModConfigs {
    public static final ModConfigSpec CLIENT_SPEC;
    public static final ModConfigSpec COMMON_SPEC;
    public static final ModConfigSpec STARTUP_SPEC;

    // Client
    public static final ModConfigSpec.BooleanValue DISABLED_DURABILITY_TOOLTIP;
    public static final ModConfigSpec.BooleanValue SHOW_ENCHANTMENT_DESCRIPTIONS;

    // Hammers
    public static final ModConfigSpec.DoubleValue DURABILITY_REPAIR_PERCENTAGE;
    public static final ModConfigSpec.DoubleValue DURABILITY_REPAIR_PERCENTAGE_NETHERITE;
    public static final ModConfigSpec.BooleanValue ALLOW_HAMMER_BREAKING;
    public static final ModConfigSpec.BooleanValue HARDNESS_SAFETY;

    // Enchantments
    public static final ModConfigSpec.IntValue VEIN_MINER_BASE_BLOCKS;
    public static final ModConfigSpec.BooleanValue VEIN_MINER_NAME_DETECTION;
    public static final ModConfigSpec.IntValue LUMBERJACK_BASE_BLOCKS;
    public static final ModConfigSpec.BooleanValue RECOVERY_DISABLED_IN_HARDCORE;
    public static final ModConfigSpec.BooleanValue NIGHTWALKER_DISABLED_IN_HARDCORE;
    public static final ModConfigSpec.IntValue ASCENSION_MAX_PER_ITEM;
    public static final ModConfigSpec.IntValue ASCENSION_XP_COST;
    public static final ModConfigSpec.DoubleValue FORTUNE_LOOTING_XP_BONUS;
    public static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> ASCENSION_EXTRA_LOOT_TABLES;
    public static final ModConfigSpec.DoubleValue ASCENSION_EXTRA_CHANCE;

    // Features that can be turned off (for modpacks)
    public static final ModConfigSpec.BooleanValue ASCENSION_TOME_ENABLED;
    private static final Map<ResourceKey<Enchantment>, ModConfigSpec.BooleanValue> ENCHANTMENTS_ENABLED = new LinkedHashMap<>();
    public static final ModConfigSpec.BooleanValue HAMMERS_ENABLED;

    static {
        var client = new ModConfigSpec.Builder();
        DISABLED_DURABILITY_TOOLTIP = client
                .comment("Set to true to disable the durability tooltip on hammers")
                .define("disabledDurabilityTooltip", false);
        SHOW_ENCHANTMENT_DESCRIPTIONS = client
                .comment("Show a short description of this mod's enchantments in item tooltips")
                .define("showEnchantmentDescriptions", true);
        CLIENT_SPEC = client.build();

        var common = new ModConfigSpec.Builder();
        common.push("hammers");
        DURABILITY_REPAIR_PERCENTAGE = common
                .comment("The percentage of durability restored per repair item")
                .defineInRange("durabilityRepairPercentage", 33.33D, 0.01D, 100D);
        DURABILITY_REPAIR_PERCENTAGE_NETHERITE = common
                .comment("The percentage of durability restored per repair item for netherite hammers")
                .defineInRange("durabilityRepairPercentageNetherite", 100D, 0.01D, 100D);
        ALLOW_HAMMER_BREAKING = common
                .comment("Set to true to allow hammers to break when running out of durability")
                .define("allowHammerBreaking", false);
        HARDNESS_SAFETY = common
                .comment("Safety rule: blocks much harder than the targeted block are not broken around it",
                        "(aiming at stone keeps the obsidian next to it; aiming at obsidian still mines all the obsidian).",
                        "Also applies to the Excavator enchantment.")
                .define("hardnessSafety", true);
        common.pop();

        common.push("enchantments");
        VEIN_MINER_BASE_BLOCKS = common
                .comment("Vein Miner: extra blocks mined at level I (doubled at each level: 8 / 16 / 32 by default)")
                .defineInRange("veinMinerBaseBlocks", 8, 1, 256);
        VEIN_MINER_NAME_DETECTION = common
                .comment("Vein Miner: also treat blocks whose id looks like an ore (xxx_ore, ore_xxx) as ores, for mods that forget the #c:ores tag")
                .define("veinMinerNameDetection", true);
        LUMBERJACK_BASE_BLOCKS = common
                .comment("Lumberjack: extra logs felled at level I (doubled at each level: 16 / 32 / 64 by default)")
                .defineInRange("lumberjackBaseBlocks", 16, 1, 512);
        RECOVERY_DISABLED_IN_HARDCORE = common
                .comment("Recovery has no effect in hardcore worlds")
                .define("recoveryDisabledInHardcore", true);
        NIGHTWALKER_DISABLED_IN_HARDCORE = common
                .comment("Nightwalker has no effect in hardcore worlds")
                .define("nightwalkerDisabledInHardcore", false);
        ASCENSION_MAX_PER_ITEM = common
                .comment("Ascension Tome: how many tomes can be applied to the same item")
                .defineInRange("ascensionMaxPerItem", 2, 0, 10);
        ASCENSION_XP_COST = common
                .comment("Ascension Tome: experience level cost in the anvil")
                .defineInRange("ascensionXpCost", 25, 1, 39);
        ASCENSION_EXTRA_LOOT_TABLES = common
                .comment("Ascension Tome: extra loot tables (e.g. chests of modded structures) that can contain a tome.",
                        "Vanilla: Ancient City 4 %, End City 6 %, Bastion treasure 8 %, Woodland Mansion 5 %, Stronghold library 5 %.",
                        "Example: [\"somemod:chests/dungeon_treasure\"]")
                .defineList("ascensionExtraLootTables", java.util.List.of(), () -> "modid:chests/example", value -> value instanceof String s && net.minecraft.resources.Identifier.tryParse(s) != null);
        ASCENSION_EXTRA_CHANCE = common
                .comment("Ascension Tome: chance per chest for the extra loot tables above")
                .defineInRange("ascensionExtraChance", 0.05D, 0.0D, 1.0D);
        FORTUNE_LOOTING_XP_BONUS = common
                .comment("Fortune (blocks) and Looting (mobs) give this much more XP per level: 0.15 = +15 % per level, 0 = vanilla")
                .defineInRange("fortuneLootingXpBonus", 0.15D, 0.0D, 1.0D);
        common.pop();

        common.comment("Turn parts of the mod off, for example in a modpack that already has some of these features.",
                        "A disabled enchantment can no longer be obtained (enchanting table, villagers, loot, mob equipment, Ascension Tomes),",
                        "is hidden from the creative menu and JEI, and has no effect, even on items that already have it.",
                        "To remove the hammers, see config/hammersenchantments-startup.toml.")
                .push("features");
        ASCENSION_TOME_ENABLED = common
                .comment("Ascension Tome: false = no more tomes in loot, and the tomes that already exist cannot be used in the anvil")
                .define("ascensionTome", true);
        common.comment("One line per enchantment of this mod: false = disabled").push("enchantments");
        for (ResourceKey<Enchantment> key : ModEnchantments.ALL) {
            ENCHANTMENTS_ENABLED.put(key, common.define(key.identifier().getPath(), true));
        }
        common.pop(2);
        COMMON_SPEC = common.build();

        var startup = new ModConfigSpec.Builder();
        HAMMERS_ENABLED = startup
                .comment("Set to false for a pack that only wants the enchantments: every hammer and hammer core recipe is removed",
                        "and they are hidden from the creative menu and JEI (hammers that already exist keep working).",
                        "Read when the game starts: restart the game after changing it, and use the same value on the server and on the players' computers.")
                .define("hammers", true);
        STARTUP_SPEC = startup.build();
    }

    /** False when the enchantment was turned off in the [features.enchantments] section (always true for other mods). */
    public static boolean enchantmentEnabled(ResourceKey<Enchantment> key) {
        ModConfigSpec.BooleanValue value = ENCHANTMENTS_ENABLED.get(key);
        return value == null || get(value);
    }

    /** Test helper: turns one enchantment on or off without touching the file. */
    public static void setEnchantmentEnabled(ResourceKey<Enchantment> key, boolean enabled) {
        ENCHANTMENTS_ENABLED.get(key).set(enabled);
    }

    public static boolean hammersEnabled() {
        return STARTUP_SPEC.isLoaded() ? HAMMERS_ENABLED.getAsBoolean() : HAMMERS_ENABLED.getDefault();
    }

    /** Reads a synced value, falling back to its default when no world is loaded (main menu, tooltips...). */
    public static boolean get(ModConfigSpec.BooleanValue value) {
        return isLoaded(value) ? value.getAsBoolean() : value.getDefault();
    }

    public static double get(ModConfigSpec.DoubleValue value) {
        return isLoaded(value) ? value.getAsDouble() : value.getDefault();
    }

    public static int getInt(ModConfigSpec.IntValue value) {
        return isLoaded(value) ? value.getAsInt() : value.getDefault();
    }

    private static boolean isLoaded(ModConfigSpec.ConfigValue<?> value) {
        return value == DISABLED_DURABILITY_TOOLTIP || value == SHOW_ENCHANTMENT_DESCRIPTIONS ? CLIENT_SPEC.isLoaded() : COMMON_SPEC.isLoaded();
    }

    private ModConfigs() {
    }
}
