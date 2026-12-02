package io.github.lucasaw2.hammersenchantments.gametest;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Registry of every test function of the mod (hammers + enchantments). */
public final class GameTests {
    static final Map<Identifier, Consumer<GameTestHelper>> FUNCTIONS = new LinkedHashMap<>();
    static final Identifier ARENA = HammersEnchantments.id("test_arena");

    static void add(String name, Consumer<GameTestHelper> test) {
        FUNCTIONS.put(HammersEnchantments.id(name), test);
    }

    private static boolean loaded;

    /** Declares every test once, before the functions and the test instances are registered. */
    static synchronized void ensureLoaded() {
        if (!loaded) {
            loaded = true;
            HammerGameTests.init();
            EnchantmentGameTests.init();
        }
    }

    static void registerAll(RegisterGameTestsEvent event) {
        ensureLoaded();

        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(HammersEnchantments.id("default"));
        FUNCTIONS.keySet().forEach(id -> event.registerTest(id, new FunctionGameTestInstance(
                ResourceKey.create(Registries.TEST_FUNCTION, id),
                new TestData<>(env, ARENA, 100, 0, true))));
    }

    private GameTests() {
    }
}
