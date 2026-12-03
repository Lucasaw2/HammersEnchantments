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
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;

/** Key bindings of the mod (Options > Controls > Key Binds > Hammers & Enchantments). */
public final class ModKeys {
    public static final String CATEGORY = "key.category." + HammersEnchantments.MOD_ID + ".main";

    /** Turns Auto Smelt on/off for this player. N by default. */
    public static final KeyMapping TOGGLE_AUTO_SMELT = new KeyMapping("key.hammersenchantments.toggle_auto_smelt",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, InputConstants.KEY_N, CATEGORY);

    private ModKeys() {
    }

    @SuppressWarnings("removal") // explicit mod bus: works on every NeoForge 21.1 version
        @EventBusSubscriber(modid = HammersEnchantments.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        public static void register(RegisterKeyMappingsEvent event) {
            event.register(TOGGLE_AUTO_SMELT);
        }
    }

    @EventBusSubscriber(modid = HammersEnchantments.MOD_ID, value = Dist.CLIENT)
    public static final class Ticks {
        private Ticks() {
        }

        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            while (TOGGLE_AUTO_SMELT.consumeClick()) {
                if (Minecraft.getInstance().player != null) {
                    PacketDistributor.sendToServer(ToggleAutoSmeltPayload.INSTANCE);
                }
            }
        }
    }
}
