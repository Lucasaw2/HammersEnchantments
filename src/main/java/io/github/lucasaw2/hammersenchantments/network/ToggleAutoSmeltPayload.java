package io.github.lucasaw2.hammersenchantments.network;

import io.github.lucasaw2.hammersenchantments.HammersEnchantments;
import io.github.lucasaw2.hammersenchantments.enchantment.ToolEffects;
import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Sent by the client when the player presses the "Toggle Auto Smelt" key. No data: the server just flips the setting. */
public record ToggleAutoSmeltPayload() implements CustomPacketPayload {
    public static final ToggleAutoSmeltPayload INSTANCE = new ToggleAutoSmeltPayload();
    public static final Type<ToggleAutoSmeltPayload> TYPE = new Type<>(HammersEnchantments.id("toggle_auto_smelt"));
    public static final StreamCodec<ByteBuf, ToggleAutoSmeltPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(TYPE, STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(TYPE, (payload, context) -> ToolEffects.toggleAutoSmelt(context.player()));
    }
}
