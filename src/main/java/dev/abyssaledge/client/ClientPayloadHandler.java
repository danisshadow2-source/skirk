package dev.abyssaledge.client;

import dev.abyssaledge.client.cutscene.CameraShake;
import dev.abyssaledge.client.cutscene.CutsceneManager;
import dev.abyssaledge.client.cutscene.Cutscenes;
import dev.abyssaledge.network.CutscenePayload;
import dev.abyssaledge.network.ShakePayload;
import dev.abyssaledge.network.SyncStatePayload;

public final class ClientPayloadHandler {
    public static void sync(SyncStatePayload p) { ClientSkirkData.put(p); }

    public static void cutscene(CutscenePayload p) {
        CutsceneManager.play(p.extinction() ? Cutscenes.extinction() : Cutscenes.ruin(), p.yaw());
    }

    public static void shake(ShakePayload p) { CameraShake.add(p.strength(), p.ticks()); }
}
