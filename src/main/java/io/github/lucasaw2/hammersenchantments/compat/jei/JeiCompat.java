package io.github.lucasaw2.hammersenchantments.compat.jei;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.ascension.Ascension;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.Nullable;

/**
 * Optional JEI integration (only loaded when JEI is installed): each Ascension Tome is shown separately in the
 * item list, one per enchantment, like vanilla enchanted books.
 */
@JeiPlugin
public class JeiCompat implements IModPlugin {
    private static @Nullable IJeiRuntime runtime;

    @Override
    public ResourceLocation getPluginUid() {
        return HammersEnchantments.id("jei");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        // The tome's target enchantment makes each tome a different entry
        registration.registerSubtypeInterpreter(Ascension.TOME.get(), new ISubtypeInterpreter<ItemStack>() {
            @Override
            public @Nullable Object getSubtypeData(ItemStack stack, UidContext context) {
                Holder<Enchantment> target = Ascension.target(stack);
                return target == null ? null : target.unwrapKey().orElse(null);
            }

            @Override
            public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
                Holder<Enchantment> target = Ascension.target(stack);
                return target == null ? "" : target.unwrapKey().map(key -> key.location().toString()).orElse("");
            }
        });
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
