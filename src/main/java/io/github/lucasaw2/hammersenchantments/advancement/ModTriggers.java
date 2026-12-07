package io.github.lucasaw2.hammersenchantments.advancement;

import io.github.lucasaw2.hammersenchantments.registry.ModRegistry;
import io.github.lucasaw2.hammersenchantments.registry.RegistryEntry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** The mod's advancement triggers. */
public final class ModTriggers {
    public static final RegistryEntry<FeatTrigger> FEAT = ModRegistry.register(BuiltInRegistries.TRIGGER_TYPES, "feat", FeatTrigger::new);

    private ModTriggers() {
    }

    /** Loads this class, which registers the triggers (called once while the mod initialises). */
    public static void init() {
    }

    /** Reports a feat for the advancements (does nothing on the client side). */
    public static void feat(Player player, FeatTrigger.Feat feat, int amount) {
        if (player instanceof ServerPlayer serverPlayer) {
            FEAT.get().trigger(serverPlayer, feat, amount);
        }
    }
}
