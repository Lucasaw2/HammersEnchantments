package io.github.lucasaw2.hammersenchantments.gametest;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Registry of every test function of the mod (hammers + enchantments), and "fabric-gametest" entrypoint of the
 * test mod (src/gametest, dev only: never in the released jar). Run the tests with: gradlew runGameTestServer
 * (or in a dev client world: /test runall).
 */
public final class GameTests {
    static final Map<String, Consumer<GameTestHelper>> FUNCTIONS = new LinkedHashMap<>();
    static final String ARENA = HammersEnchantments.id("test_arena").toString();

    static void add(String name, Consumer<GameTestHelper> test) {
        FUNCTIONS.put(name, test);
    }

    private static boolean loaded;

    /** Declares every test once. */
    static synchronized void ensureLoaded() {
        if (!loaded) {
            loaded = true;
            HammerGameTests.init();
            EnchantmentGameTests.init();
        }
    }

    /** One test per function, all in the 11x11x11 arena, 100 ticks max. */
    @GameTestGenerator
    public Collection<TestFunction> generate() {
        ensureLoaded();
        List<TestFunction> tests = new ArrayList<>();
        FUNCTIONS.forEach((name, test) -> tests.add(new TestFunction(
                HammersEnchantments.MOD_ID, HammersEnchantments.MOD_ID + "." + name, ARENA, 100, 0L, true, test)));
        return tests;
    }

    /** Created by Fabric (entrypoint) and by the vanilla test registry (to call {@link #generate()}). */
    public GameTests() {
    }
}
