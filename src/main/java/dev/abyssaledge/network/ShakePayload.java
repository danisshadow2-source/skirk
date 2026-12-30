package dev.abyssaledge.network;

import dev.abyssaledge.AbyssalEdge;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ShakePayload(float strength, int ticks) implements CustomPacketPayload {
    public static final Type<ShakePayload> TYPE = new Type<>(AbyssalEdge.id("shake"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ShakePayload> CODEC =
            CustomPacketPayload.codec(ShakePayload::write, ShakePayload::new);

    private ShakePayload(RegistryFriendlyByteBuf b) { this(b.readFloat(), b.readVarInt()); }
    private void write(RegistryFriendlyByteBuf b) { b.writeFloat(strength); b.writeVarInt(ticks); }
    @Override public Type<ShakePayload> type() { return TYPE; }
}
