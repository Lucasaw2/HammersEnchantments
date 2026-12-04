package io.github.lucasaw2.hammersenchantments.client;

import net.fabricmc.api.ClientModInitializer;

/** Client side of the mod: Fabric calls {@link #onInitializeClient()} once, on the game client only. */
public final class HammersEnchantmentsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModKeys.register();
        ClientEvents.register();
        TooltipEvents.register();
    }
}
