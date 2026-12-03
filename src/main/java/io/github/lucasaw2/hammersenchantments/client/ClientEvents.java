package io.github.lucasaw2.hammersenchantments.client;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.ascension.Ascension;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(modid = HammersEnchantments.MOD_ID, value = Dist.CLIENT)
public class ClientEvents {
    /** Purple tint of the enchanted book under the Ascension Tome overlay (layer 0), overlay untouched (layer 1). */
    private static final int TOME_TINT = 0xFFB89CFF;

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) {
            return;
        }
        Minecraft instance = Minecraft.getInstance();
        SelectionOutlineRender.render(
                instance.level,
                event.getCamera(),
                event.getPoseStack(),
                instance.renderBuffers().bufferSource()
        );
    }

    @SuppressWarnings("removal") // explicit mod bus: works on every NeoForge 21.1 version
        @EventBusSubscriber(modid = HammersEnchantments.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class ModBusEvents {
        private ModBusEvents() {
        }

        @SubscribeEvent
        public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
            event.register((stack, tintIndex) -> tintIndex == 0 ? TOME_TINT : -1, Ascension.TOME.get());
        }
    }
}
