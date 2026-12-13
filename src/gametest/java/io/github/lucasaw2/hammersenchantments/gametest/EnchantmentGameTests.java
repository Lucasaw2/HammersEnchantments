package io.github.lucasaw2.hammersenchantments.gametest;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.enchantment.ModEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static io.github.lucasaw2.hammersenchantments.gametest.TestKit.check;

/** Enchantment tests. Each enchantment effect also gets its own test further down. */
public final class EnchantmentGameTests {
    static void init() {
        GameTests.add("all_enchantments_load", EnchantmentGameTests::allEnchantmentsLoad);
        ToolEnchantmentTests.init();
        ShearsEnchantmentTests.init();
        CombatEnchantmentTests.init();
        ArmorEnchantmentTests.init();
        AscensionTests.init();
        ToggleTests.init();
        AdvancementTests.init();
    }

    /** Every key declared in ModEnchantments has a JSON that the game parsed successfully. */
    static void allEnchantmentsLoad(GameTestHelper helper) {
        var registry = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        List<String> missing = new ArrayList<>();
        int found = 0;
        for (ResourceKey<Enchantment> key : allKeys()) {
            if (registry.get(key).isPresent()) {
                found++;
            } else {
                missing.add(key.identifier().getPath());
            }
        }
        HammersEnchantments.LOGGER.info("[GameTest] {} enchantments loaded, missing: {}", found, missing);
        check(helper, missing.isEmpty(), "Enchantments not loaded: " + missing);
        helper.succeed();
    }

    @SuppressWarnings("unchecked")
    static List<ResourceKey<Enchantment>> allKeys() {
        List<ResourceKey<Enchantment>> keys = new ArrayList<>();
        for (Field field : ModEnchantments.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType() == ResourceKey.class) {
                try {
                    keys.add((ResourceKey<Enchantment>) field.get(null));
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException(e);
                }
            }
        }
        return keys;
    }

    static Holder<Enchantment> holder(GameTestHelper helper, ResourceKey<Enchantment> key) {
        return helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
    }

    private EnchantmentGameTests() {
    }
}
