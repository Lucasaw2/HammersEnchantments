package io.github.lucasaw2.hammersenchantments;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Config files: client = config/hammersenchantments-client.toml, gameplay = <world>/serverconfig/hammersenchantments-synced.toml
 */
public final class ModConfigs {
    public static final ModConfigSpec CLIENT_SPEC;
    public static final ModConfigSpec COMMON_SPEC;

    // Client
    public static final ModConfigSpec.BooleanValue DISABLED_DURABILITY_TOOLTIP;

    // Common
    public static final ModConfigSpec.DoubleValue DURABILITY_REPAIR_PERCENTAGE;
    public static final ModConfigSpec.DoubleValue DURABILITY_REPAIR_PERCENTAGE_NETHERITE;
    public static final ModConfigSpec.BooleanValue ALLOW_HAMMER_BREAKING;

    static {
        var client = new ModConfigSpec.Builder();
        DISABLED_DURABILITY_TOOLTIP = client
                .comment("Set to true to disable the durability tooltip on hammers")
                .define("disabledDurabilityTooltip", false);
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
        common.pop();
        COMMON_SPEC = common.build();
    }

    /** Reads a synced value, falling back to its default when no world is loaded (main menu, tooltips...). */
    public static boolean get(ModConfigSpec.BooleanValue value) {
        return COMMON_SPEC.isLoaded() ? value.getAsBoolean() : value.getDefault();
    }

    public static double get(ModConfigSpec.DoubleValue value) {
        return COMMON_SPEC.isLoaded() ? value.getAsDouble() : value.getDefault();
    }

    private ModConfigs() {
    }
}
