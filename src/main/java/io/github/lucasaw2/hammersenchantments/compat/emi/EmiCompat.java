package io.github.lucasaw2.hammersenchantments.compat.emi;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiStack;
import io.github.lucasaw2.hammersenchantments.ascension.Ascension;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * Optional EMI integration (only loaded when EMI is installed): each Ascension Tome is shown separately in the
 * item list, one per enchantment, like vanilla enchanted books. Same behaviour as the JEI integration.
 */
@EmiEntrypoint
public class EmiCompat implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        // The tome's target enchantment makes each tome a different entry
        registry.setDefaultComparison(EmiStack.of(Ascension.TOME.get()), Comparison.compareData(stack -> {
            Holder<Enchantment> target = Ascension.target(stack.getItemStack());
            return target == null ? null : target.unwrapKey().orElse(null);
        }));
    }

    /** For the automated client test: how many Ascension Tomes the EMI item list shows. */
    public static long tomesInIndex() {
        return EmiApi.getIndexStacks().stream().filter(stack -> stack.getItemStack().is(Ascension.TOME.get())).count();
    }
}
