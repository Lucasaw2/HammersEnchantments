package io.github.lucasaw2.hammersenchantments.enchantment;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.ModConfigs;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Keys of every enchantment of the mod. The enchantments themselves are data-driven:
 * see data/hammersenchantments/enchantment/*.json. Effects that cannot be expressed in JSON
 * are implemented in the *Effects classes of this package.
 */
public final class ModEnchantments {
    private static final List<ResourceKey<Enchantment>> KEYS = new ArrayList<>();
    /** Every enchantment of the mod, in this file's order (also the order of the config file). */
    public static final List<ResourceKey<Enchantment>> ALL = Collections.unmodifiableList(KEYS);

    // Melee
    public static final ResourceKey<Enchantment> VAMPIRISM = key("vampirism");
    public static final ResourceKey<Enchantment> EXECUTIONER = key("executioner");
    public static final ResourceKey<Enchantment> FROSTBITE = key("frostbite");
    public static final ResourceKey<Enchantment> MOMENTUM = key("momentum");
    public static final ResourceKey<Enchantment> REAPER = key("reaper");
    public static final ResourceKey<Enchantment> STAGGER = key("stagger");
    public static final ResourceKey<Enchantment> RETALIATION = key("retaliation");
    public static final ResourceKey<Enchantment> PRECISION = key("precision");
    // Ranged
    public static final ResourceKey<Enchantment> HUNTERS_MARK = key("hunters_mark");
    public static final ResourceKey<Enchantment> RICOCHET = key("ricochet");
    public static final ResourceKey<Enchantment> LONGSHOT = key("longshot");
    public static final ResourceKey<Enchantment> FROSTSHOT = key("frostshot");
    public static final ResourceKey<Enchantment> SALVAGE = key("salvage");
    public static final ResourceKey<Enchantment> QUICKDRAW = key("quickdraw");
    public static final ResourceKey<Enchantment> STEADY_AIM = key("steady_aim");
    // Armour
    public static final ResourceKey<Enchantment> LAST_STAND = key("last_stand");
    public static final ResourceKey<Enchantment> SECOND_WIND = key("second_wind");
    public static final ResourceKey<Enchantment> MOLTEN_SKIN = key("molten_skin");
    public static final ResourceKey<Enchantment> FROSTGUARD = key("frostguard");
    public static final ResourceKey<Enchantment> CUSHIONING = key("cushioning");
    public static final ResourceKey<Enchantment> STEADFAST = key("steadfast");
    public static final ResourceKey<Enchantment> VITALITY = key("vitality");
    public static final ResourceKey<Enchantment> RECOVERY = key("recovery");
    public static final ResourceKey<Enchantment> FEATHERSTEP = key("featherstep");
    public static final ResourceKey<Enchantment> SUREFOOTED = key("surefooted");
    // Tools
    public static final ResourceKey<Enchantment> VEIN_MINER = key("vein_miner");
    public static final ResourceKey<Enchantment> AUTO_SMELT = key("auto_smelt");
    public static final ResourceKey<Enchantment> MAGNETISM = key("magnetism");
    public static final ResourceKey<Enchantment> REPLENISH = key("replenish");
    public static final ResourceKey<Enchantment> EXCAVATOR = key("excavator");
    public static final ResourceKey<Enchantment> LUMBERJACK = key("lumberjack");
    public static final ResourceKey<Enchantment> DELICATE_TOUCH = key("delicate_touch");
    public static final ResourceKey<Enchantment> BOUNTIFUL_HARVEST = key("bountiful_harvest");
    public static final ResourceKey<Enchantment> SIFTING = key("sifting");
    public static final ResourceKey<Enchantment> ENDURANCE = key("endurance");
    // Shears
    public static final ResourceKey<Enchantment> ABUNDANCE = key("abundance");
    public static final ResourceKey<Enchantment> AREA_SHEARING = key("area_shearing");
    public static final ResourceKey<Enchantment> RAINBOW = key("rainbow");
    public static final ResourceKey<Enchantment> SHEPHERDS_WISDOM = key("shepherds_wisdom");
    // Movement
    public static final ResourceKey<Enchantment> TRAILBLAZER = key("trailblazer");
    public static final ResourceKey<Enchantment> WALL_GRIP = key("wall_grip");
    public static final ResourceKey<Enchantment> NIGHTWALKER = key("nightwalker");
    public static final ResourceKey<Enchantment> GLIDER = key("glider");
    // Shield and trident
    public static final ResourceKey<Enchantment> COUNTERGUARD = key("counterguard");
    public static final ResourceKey<Enchantment> UNDERTOW = key("undertow");
    // Hammers only
    public static final ResourceKey<Enchantment> CRUSHING = key("crushing");
    public static final ResourceKey<Enchantment> DISPOSAL = key("disposal");
    public static final ResourceKey<Enchantment> SELECTIVE = key("selective");

    private static ResourceKey<Enchantment> key(String name) {
        ResourceKey<Enchantment> key = ResourceKey.create(Registries.ENCHANTMENT, HammersEnchantments.id(name));
        KEYS.add(key);
        return key;
    }

    /** False when the enchantment was turned off in the config (enchantments of other mods are always enabled). */
    public static boolean isEnabled(ResourceKey<Enchantment> key) {
        return ModConfigs.enchantmentEnabled(key);
    }

    public static boolean isEnabled(Holder<Enchantment> enchantment) {
        return enchantment.unwrapKey().map(ModEnchantments::isEnabled).orElse(true);
    }

    private ModEnchantments() {
    }
}
