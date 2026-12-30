package dev.abyssaledge.network;

import dev.abyssaledge.AbyssalEdge;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record CutscenePayload(boolean extinction, float yaw) implements CustomPacketPayload {
    public static final Type<CutscenePayload> TYPE = new Type<>(AbyssalEdge.id("cutscene"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CutscenePayload> CODEC =
            CustomPacketPayload.codec(CutscenePayload::write, CutscenePayload::new);

    private CutscenePayload(RegistryFriendlyByteBuf b) { this(b.readBoolean(), b.readFloat()); }
    private void write(RegistryFriendlyByteBuf b) { b.writeBoolean(extinction); b.writeFloat(yaw); }
    @Override public Type<CutscenePayload> type() { return TYPE; }
}
