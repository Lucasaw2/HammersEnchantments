package io.github.lucasaw2.hammersenchantments.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.network.ToggleAutoSmeltPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;

/** Key bindings of the mod (Options > Controls > Key Binds > Hammers & Enchantments). */
public final class ModKeys {
    public static final String CATEGORY = "key.category." + HammersEnchantments.MOD_ID + ".main";

    /** Turns Auto Smelt on/off for this player. N by default. */
    public static final KeyMapping TOGGLE_AUTO_SMELT = new KeyMapping("key.hammersenchantments.toggle_auto_smelt",
            InputConstants.Type.KEYSYM, InputConstants.KEY_N, CATEGORY);

    private ModKeys() {
    }

    static void register() {
        KeyBindingHelper.registerKeyBinding(TOGGLE_AUTO_SMELT);
        // Key presses are only counted while playing (no screen open), like NeoForge's IN_GAME context
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            while (TOGGLE_AUTO_SMELT.consumeClick()) {
                if (minecraft.player != null && ClientPlayNetworking.canSend(ToggleAutoSmeltPayload.TYPE)) {
                    ClientPlayNetworking.send(ToggleAutoSmeltPayload.INSTANCE);
                }
            }
        });
    }
}
