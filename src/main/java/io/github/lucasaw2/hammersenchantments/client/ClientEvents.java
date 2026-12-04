package io.github.lucasaw2.hammersenchantments.client;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import io.github.lucasaw2.hammersenchantments.HammersEnchantments;

@EventBusSubscriber(modid = HammersEnchantments.MOD_ID, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void collectCustomGeometryEvent(SubmitCustomGeometryEvent event) {
        Minecraft instance = Minecraft.getInstance();
        SelectionOutlineRender.render(
                instance.level,
                Minecraft.getInstance().gameRenderer.getMainCamera(),
                event.getPoseStack(),
                event.getSubmitNodeCollector()
         );
    }
}
