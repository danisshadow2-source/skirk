package dev.abyssaledge.client.cutscene;

public final class CameraShake {
    private static float strength;
    private static int duration, left;

    public static void add(float s, int ticks) {
        if (left > 0 && strength * left / duration > s) return;
        strength = s;
        duration = left = ticks;
    }

    public static void tick() { if (left > 0) left--; }
    public static void clear() { left = 0; }

    /** Смещение угла в градусах; axis разводит фазы yaw/pitch/roll. */
    public static float offset(double time, int axis) {
        if (left <= 0) return 0;
        float fade = (float) left / duration;
        return (float) (Math.sin(time * (2.7 + axis) + axis * 1.7) * Math.cos(time * 1.3 + axis))
                * strength * fade * fade * 2f;
    }
}
