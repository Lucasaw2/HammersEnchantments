package io.github.lucasaw2.hammersenchantments.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.network.ToggleAutoSmeltPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;

/** Key bindings of the mod (Options > Controls > Key Binds > Hammers & Enchantments). */
public final class ModKeys {
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(HammersEnchantments.id("main"));

    /** Turns Auto Smelt on/off for this player. N by default. */
    public static final KeyMapping TOGGLE_AUTO_SMELT = new KeyMapping("key.hammersenchantments.toggle_auto_smelt",
            InputConstants.Type.KEYBOARD, InputConstants.KEY_N, CATEGORY);

    private ModKeys() {
    }

    static void register() {
        KeyMappingHelper.registerKeyMapping(TOGGLE_AUTO_SMELT, KeyMappingContext.IN_GAME);
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            while (TOGGLE_AUTO_SMELT.consumeClick()) {
                if (minecraft.player != null && ClientPlayNetworking.canSend(ToggleAutoSmeltPayload.TYPE)) {
                    ClientPlayNetworking.send(ToggleAutoSmeltPayload.INSTANCE);
                }
            }
        });
    }
}
