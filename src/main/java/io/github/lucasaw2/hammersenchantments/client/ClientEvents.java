package io.github.lucasaw2.hammersenchantments.client;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;

/** Draws the outline of the blocks a hammer (or Excavator) will break. */
public final class ClientEvents {
    private ClientEvents() {
    }

    static void register() {
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
            Minecraft minecraft = Minecraft.getInstance();
            SelectionOutlineRender.render(
                    minecraft.level,
                    minecraft.gameRenderer.mainCamera(),
                    context.poseStack(),
                    context.submitNodeCollector()
            );
        });
    }
}
