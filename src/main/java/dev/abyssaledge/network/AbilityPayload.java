package dev.abyssaledge.network;

import dev.abyssaledge.AbyssalEdge;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Клиент -> сервер: только намерение. Всё проверяет сервер. */
public record AbilityPayload(Action action) implements CustomPacketPayload {
    public enum Action { ATTACK, SKILL_TAP, DASH_START, DASH_END, BURST }

    public static final Type<AbilityPayload> TYPE = new Type<>(AbyssalEdge.id("ability"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AbilityPayload> CODEC =
            CustomPacketPayload.codec(AbilityPayload::write, AbilityPayload::new);

    private AbilityPayload(RegistryFriendlyByteBuf buf) { this(buf.readEnum(Action.class)); }
    private void write(RegistryFriendlyByteBuf buf) { buf.writeEnum(action); }
    @Override public Type<AbilityPayload> type() { return TYPE; }
}
