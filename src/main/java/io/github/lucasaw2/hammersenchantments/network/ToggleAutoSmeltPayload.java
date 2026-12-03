package io.github.lucasaw2.hammersenchantments.network;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.enchantment.ToolEffects;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Sent by the client when the player presses the "Toggle Auto Smelt" key. No data: the server just flips the setting. */
@SuppressWarnings("removal") // explicit mod bus: works on every NeoForge 21.1 version
@EventBusSubscriber(modid = HammersEnchantments.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public record ToggleAutoSmeltPayload() implements CustomPacketPayload {
    public static final ToggleAutoSmeltPayload INSTANCE = new ToggleAutoSmeltPayload();
    public static final Type<ToggleAutoSmeltPayload> TYPE = new Type<>(HammersEnchantments.id("toggle_auto_smelt"));
    public static final StreamCodec<ByteBuf, ToggleAutoSmeltPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) {
                ToolEffects.toggleAutoSmelt(player);
            }
        });
    }
}
