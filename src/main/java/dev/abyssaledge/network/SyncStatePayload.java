package dev.abyssaledge.network;

import dev.abyssaledge.AbyssalEdge;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SyncStatePayload(int entityId, int points, int stanceTicks, int witherStacks,
                               boolean dashing, int skillCooldown, int burstCooldown) implements CustomPacketPayload {
    public static final Type<SyncStatePayload> TYPE = new Type<>(AbyssalEdge.id("sync_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncStatePayload> CODEC =
            CustomPacketPayload.codec(SyncStatePayload::write, SyncStatePayload::new);

    private SyncStatePayload(RegistryFriendlyByteBuf b) {
        this(b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readBoolean(), b.readVarInt(), b.readVarInt());
    }
    private void write(RegistryFriendlyByteBuf b) {
        b.writeVarInt(entityId); b.writeVarInt(points); b.writeVarInt(stanceTicks); b.writeVarInt(witherStacks);
        b.writeBoolean(dashing); b.writeVarInt(skillCooldown); b.writeVarInt(burstCooldown);
    }
    @Override public Type<SyncStatePayload> type() { return TYPE; }
}
