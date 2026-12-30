package dev.abyssaledge.client;

import dev.abyssaledge.network.SyncStatePayload;

import java.util.HashMap;
import java.util.Map;

/** Копия состояния с сервера. Без клиентских импортов: используется и миксином. */
public final class ClientSkirkData {
    private static final Map<Integer, SyncStatePayload> STATES = new HashMap<>();

    public static void put(SyncStatePayload p) { STATES.put(p.entityId(), p); }
    public static SyncStatePayload get(int id) { return STATES.get(id); }
    public static void clear() { STATES.clear(); }
    public static boolean isDashing(int id) {
        SyncStatePayload s = STATES.get(id);
        return s != null && s.dashing();
    }
}
