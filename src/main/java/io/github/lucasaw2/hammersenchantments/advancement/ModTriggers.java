package io.github.lucasaw2.hammersenchantments.advancement;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The mod's advancement triggers (the advancements themselves are in data/hammersenchantments/advancement). */
public final class ModTriggers {
    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS = DeferredRegister.create(Registries.TRIGGER_TYPE, HammersEnchantments.MOD_ID);
    public static final DeferredHolder<CriterionTrigger<?>, FeatTrigger> FEAT = TRIGGERS.register("feat", FeatTrigger::new);

    private ModTriggers() {
    }

    /** Reports a feat for the advancements; does nothing on the client side. */
    public static void feat(Player player, FeatTrigger.Feat feat, int amount) {
        if (player instanceof ServerPlayer serverPlayer) {
            FEAT.get().trigger(serverPlayer, feat, amount);
        }
    }
}
