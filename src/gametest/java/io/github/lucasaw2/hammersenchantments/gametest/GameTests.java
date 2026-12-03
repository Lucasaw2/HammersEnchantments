package io.github.lucasaw2.hammersenchantments.gametest;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Registry of every test function of the mod (hammers + enchantments).
 * Run them with: gradlew runGameTestServer (or in a dev client world: /test runall)
 */
@SuppressWarnings("removal") // explicit mod bus: works on every NeoForge 21.1 version
@EventBusSubscriber(modid = HammersEnchantments.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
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

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        try {
            event.register(GameTests.class.getDeclaredMethod("generate"));
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException(e);
        }
    }

    /** One test per function, all in the 11x11x11 arena, 100 ticks max. */
    @GameTestGenerator
    public static Collection<TestFunction> generate() {
        ensureLoaded();
        List<TestFunction> tests = new ArrayList<>();
        FUNCTIONS.forEach((name, test) -> tests.add(new TestFunction(
                HammersEnchantments.MOD_ID, HammersEnchantments.MOD_ID + "." + name, ARENA, 100, 0L, true, test)));
        return tests;
    }

    private GameTests() {
    }
}
