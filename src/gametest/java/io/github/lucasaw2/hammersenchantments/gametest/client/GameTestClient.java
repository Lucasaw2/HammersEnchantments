package io.github.lucasaw2.hammersenchantments.gametest.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

/** Client entrypoint of the test mod: plugs the automated client test and the clip recorder into the game. */
public final class GameTestClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            ClientAutoTest.onTick();
            ClipRecorder.onTick();
        });
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> ClientAutoTest.onChat(message));
        ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, receptionTimestamp) -> ClientAutoTest.onChat(message));
    }
}
