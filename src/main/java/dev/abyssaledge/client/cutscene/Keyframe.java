package dev.abyssaledge.client.cutscene;

import net.minecraft.world.phys.Vec3;

/**
 * pos — в системе игрока: x вправо, y вверх, z вперёд (от ног).
 * yaw — относительно взгляда игрока на старте каста.
 */
public record Keyframe(float time, Vec3 pos, float yaw, float pitch, float roll, float fov) {
    /** Камера в точке pos, смотрящая в точку target (обе локальные). */
    public static Keyframe lookAt(float time, Vec3 pos, Vec3 target, float roll, float fov) {
        Vec3 d = target.subtract(pos);
        float yaw = (float) Math.toDegrees(Math.atan2(d.x, d.z));
        float pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)));
        return new Keyframe(time, pos, yaw, pitch, roll, fov);
    }
}
