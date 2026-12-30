package dev.abyssaledge.client.cutscene;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Кейфреймовая камера (Catmull-Rom). Всегда восстанавливает настройки игрока. */
public final class CutsceneManager {
    public record View(Vec3 pos, float yaw, float pitch, float roll, float fov) { }

    private static Cutscene active;
    private static float baseYaw;
    private static int age;
    private static CameraType oldCamera;
    private static boolean oldHideGui;
    private static Object level;

    public static boolean isActive() { return active != null; }

    public static void play(Cutscene scene, float yaw) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (active == null) { // не перезаписывать сохранённое при повторном вызове
            oldCamera = mc.options.getCameraType();
            oldHideGui = mc.options.hideGui;
        }
        active = scene;
        baseYaw = yaw;
        age = 0;
        level = mc.level;
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); // чтобы модель игрока рисовалась
        mc.options.hideGui = true;
        PostFx.enable();
    }

    public static void tick() {
        if (active == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !mc.player.isAlive() || mc.level != level) { stop(); return; }
        if (mc.isPaused()) return;
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        if (++age >= active.duration()) stop();
    }

    public static void stop() {
        if (active == null) return;
        Minecraft mc = Minecraft.getInstance();
        active = null;
        mc.options.setCameraType(oldCamera);
        mc.options.hideGui = oldHideGui;
        PostFx.disable();
    }

    /** Интенсивность пост-эффекта 0..1. */
    public static float fxIntensity(float partial) {
        if (active == null) return 0;
        float t = age + partial;
        if (t < active.fxStart()) return 0;
        if (t < active.fxPeak()) return 0.6f * (t - active.fxStart()) / (active.fxPeak() - active.fxStart());
        return Mth.clamp(1f - (t - active.fxPeak()) / (active.duration() - active.fxPeak()), 0, 1);
    }

    public static View sample(float partial) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (active == null || player == null) return null;
        List<Keyframe> k = active.frames();
        float t = Math.min(age + partial, active.duration());
        int i = 0;
        while (i < k.size() - 2 && t > k.get(i + 1).time()) i++;
        Keyframe p0 = k.get(Math.max(i - 1, 0)), p1 = k.get(i), p2 = k.get(i + 1),
                p3 = k.get(Math.min(i + 2, k.size() - 1));
        float u = Mth.clamp((t - p1.time()) / (p2.time() - p1.time()), 0, 1);

        Vec3 local = new Vec3(
                spline(p0.pos().x, p1.pos().x, p2.pos().x, p3.pos().x, u),
                spline(p0.pos().y, p1.pos().y, p2.pos().y, p3.pos().y, u),
                spline(p0.pos().z, p1.pos().z, p2.pos().z, p3.pos().z, u));
        double rad = Math.toRadians(baseYaw);
        Vec3 fwd = new Vec3(-Math.sin(rad), 0, Math.cos(rad));
        Vec3 right = new Vec3(-Math.cos(rad), 0, -Math.sin(rad));
        Vec3 feet = player.getPosition(partial);
        Vec3 pos = feet.add(right.scale(local.x)).add(0, local.y, 0).add(fwd.scale(local.z));

        // углы интерполируем по кратчайшей дуге; локальный yaw: + значит вправо, как в игре
        float yaw = baseYaw + Mth.rotLerp(u, p1.yaw(), p2.yaw());
        float pitch = Mth.lerp(u, p1.pitch(), p2.pitch());
        float roll = Mth.lerp(u, p1.roll(), p2.roll());
        float fov = (float) spline(p0.fov(), p1.fov(), p2.fov(), p3.fov(), u);

        // плавный вход и выход к глазам игрока
        float w = Mth.clamp(Math.min((t + 1) / 5f, (active.duration() - t) / 8f), 0, 1);
        w = w * w * (3 - 2 * w);
        Vec3 eye = player.getEyePosition(partial);
        pos = eye.lerp(pos, w);
        yaw = Mth.rotLerp(w, player.getViewYRot(partial), yaw);
        pitch = Mth.lerp(w, player.getViewXRot(partial), pitch);

        // не даём камере уйти в стену
        HitResult wall = player.level().clip(new ClipContext(eye, pos,
                ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player));
        if (wall.getType() != HitResult.Type.MISS) pos = eye.lerp(wall.getLocation(), 0.85);

        return new View(pos, yaw, pitch, roll * w,
                Mth.lerp(w, Minecraft.getInstance().options.fov().get(), fov));
    }

    private static double spline(double a, double b, double c, double d, float t) {
        return 0.5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t
                + (3 * b - a - 3 * c + d) * t * t * t);
    }
}
