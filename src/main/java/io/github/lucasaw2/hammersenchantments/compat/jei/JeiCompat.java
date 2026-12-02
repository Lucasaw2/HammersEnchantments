package io.github.lucasaw2.hammersenchantments.compat.jei;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.ascension.Ascension;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * Optional JEI integration (only loaded when JEI is installed): each Ascension Tome is shown separately in the
 * item list, one per enchantment, like vanilla enchanted books.
 */
@JeiPlugin
public class JeiCompat implements IModPlugin {
    private static @Nullable IJeiRuntime runtime;

    @Override
    public Identifier getPluginUid() {
        return HammersEnchantments.id("jei");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        // The tome's target enchantment makes each tome a different entry
        registration.registerFromDataComponentTypes(Ascension.TOME.get(), Ascension.TARGET.get());
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
    }

    /** For the automated client test. */
    public static @Nullable IJeiRuntime runtime() {
        return runtime;
    }
}
