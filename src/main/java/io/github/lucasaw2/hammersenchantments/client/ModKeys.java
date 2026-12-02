package io.github.lucasaw2.hammersenchantments.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.network.ToggleAutoSmeltPayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

/** Key bindings of the mod (Options > Controls > Key Binds > Hammers & Enchantments). */
@EventBusSubscriber(modid = HammersEnchantments.MOD_ID, value = Dist.CLIENT)
public final class ModKeys {
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(HammersEnchantments.id("main"));

    /** Turns Auto Smelt on/off for this player. N by default. */
    public static final KeyMapping TOGGLE_AUTO_SMELT = new KeyMapping("key.hammersenchantments.toggle_auto_smelt",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYBOARD, InputConstants.KEY_N, CATEGORY);

    private ModKeys() {
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(TOGGLE_AUTO_SMELT);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (TOGGLE_AUTO_SMELT.consumeClick()) {
            if (Minecraft.getInstance().player != null) {
                ClientPacketDistributor.sendToServer(ToggleAutoSmeltPayload.INSTANCE);
            }
        }
    }
}
