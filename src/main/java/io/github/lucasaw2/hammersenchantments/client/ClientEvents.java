package io.github.lucasaw2.hammersenchantments.client;

import io.github.lucasaw2.hammersenchantments.ascension.Ascension;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

/** Outline of the blocks a hammer (or Excavator) will break, and the colour of the Ascension Tome. */
public final class ClientEvents {
    /** Purple tint of the enchanted book under the Ascension Tome overlay (layer 0), overlay untouched (layer 1). */
    private static final int TOME_TINT = 0xFFB89CFF;

    private ClientEvents() {
    }

    static void register() {
        // Every frame, just before the vanilla block outline (which is kept: returning true). Unlike BLOCK_OUTLINE this
        // also fires when vanilla hides its own outline (F1...), like NeoForge's RenderLevelStageEvent used on 1.21.1.
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, hitResult) -> {
            SelectionOutlineRender.render(context.world(), context.camera(), context.matrixStack(), context.consumers());
            return true;
        });
        ColorProviderRegistry.ITEM.register((stack, tintIndex) -> tintIndex == 0 ? TOME_TINT : -1, Ascension.TOME.get());
    }
}
