package io.github.lucasaw2.hammersenchantments.gametest;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.registry.DynamicRegistrySetupCallback;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Registry of every test function of the mod (hammers + enchantments), and entrypoint of the test mod
 * (src/gametest, dev only: never in the released jar). Run the tests with: gradlew runGameTestServer
 * (or in a dev client world: /test runall).
 */
public final class GameTests implements ModInitializer {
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

    @Override
    public void onInitialize() {
        ensureLoaded();
        // The code of each test
        FUNCTIONS.forEach((id, test) -> Registry.register(BuiltInRegistries.TEST_FUNCTION, id, test));
        // The tests themselves live in a datapack registry: add them each time the datapack registries are loaded
        DynamicRegistrySetupCallback.EVENT.register(registries -> {
            var environments = registries.getOptional(Registries.TEST_ENVIRONMENT);
            var instances = registries.getOptional(Registries.TEST_INSTANCE);
            if (environments.isEmpty() || instances.isEmpty()) {
                return;
            }
            // Clear weather, or the rain could trigger rain-based effects (Undertow) where the tests expect none
            Holder<TestEnvironmentDefinition<?>> env = Registry.<TestEnvironmentDefinition<?>, TestEnvironmentDefinition<?>>registerForHolder(environments.get(), HammersEnchantments.id("default"),
                    new TestEnvironmentDefinition.Weather(TestEnvironmentDefinition.Weather.Type.CLEAR));
            FUNCTIONS.keySet().forEach(id -> Registry.register(instances.get(), id, (GameTestInstance) new FunctionGameTestInstance(
                    ResourceKey.create(Registries.TEST_FUNCTION, id),
                    new TestData<>(env, ARENA, 100, 0, true))));
        });
    }
}
