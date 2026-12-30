package dev.abyssaledge.combat;

import dev.abyssaledge.AbyssalEdge;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;

/** Отложенные удары. Отменяются, если игрок умер, вышел или сменил измерение. */
@EventBusSubscriber(modid = AbyssalEdge.MODID)
public final class ServerScheduler {
    private record Task(ServerPlayer player, ServerLevel level, int due, Runnable run) { }
    private static final List<Task> TASKS = new ArrayList<>();

    public static void later(ServerPlayer p, int delay, Runnable run) {
        TASKS.add(new Task(p, p.serverLevel(), p.server.getTickCount() + delay, run));
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post e) {
        int now = e.getServer().getTickCount();
        List<Task> due = TASKS.stream().filter(t -> t.due <= now).toList();
        TASKS.removeAll(due);
        for (Task t : due) {
            if (t.player.isAlive() && !t.player.hasDisconnected() && t.player.serverLevel() == t.level) t.run.run();
        }
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent e) {
        TASKS.clear();
    }
}
