package dev.abyssaledge.network;

import dev.abyssaledge.client.ClientPayloadHandler;
import dev.abyssaledge.combat.SkirkSkills;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar("1");
        r.playToServer(AbilityPayload.TYPE, AbilityPayload.CODEC, (p, ctx) -> {
            if (ctx.player() instanceof ServerPlayer sp) SkirkSkills.handle(sp, p.action());
        });
        // лямбды, а не ссылки на методы: клиентский класс не грузится на выделенном сервере
        r.playToClient(SyncStatePayload.TYPE, SyncStatePayload.CODEC, (p, ctx) -> ClientPayloadHandler.sync(p));
        r.playToClient(CutscenePayload.TYPE, CutscenePayload.CODEC, (p, ctx) -> ClientPayloadHandler.cutscene(p));
        r.playToClient(ShakePayload.TYPE, ShakePayload.CODEC, (p, ctx) -> ClientPayloadHandler.shake(p));
    }
}
