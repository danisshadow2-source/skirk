package dev.abyssaledge.client.cutscene;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public final class Cutscenes {
    private static final Vec3 FACE = new Vec3(0, 1.6, 0);
    private static final Vec3 CHEST = new Vec3(0, 1.1, 0);

    /** 4.6 c: наезд на лицо, облёт, отлёт в широкий план. */
    public static Cutscene ruin() {
        List<Keyframe> k = new ArrayList<>();
        k.add(Keyframe.lookAt(0, new Vec3(0.6, 1.9, 3.5), FACE, 0, 70));
        k.add(Keyframe.lookAt(12, new Vec3(0.25, 1.65, 1.2), FACE, -4, 45));
        k.add(Keyframe.lookAt(22, new Vec3(0, 1.6, 1.1), FACE, -6, 40));
        for (int i = 1; i <= 8; i++) { // быстрый облёт на 360°
            double a = i * Math.PI / 4;
            k.add(Keyframe.lookAt(22 + i * 2.75f, new Vec3(Math.sin(a) * 2.2, 1.4, Math.cos(a) * 2.2),
                    CHEST, i == 8 ? 0 : 8, 65));
        }
        Vec3 rupture = new Vec3(0, 1.2, 4);
        k.add(Keyframe.lookAt(56, new Vec3(5.5, 3.5, -3.5), rupture, 6, 80));
        k.add(Keyframe.lookAt(74, new Vec3(6.5, 4.0, -4.0), rupture, -3, 72));
        k.add(Keyframe.lookAt(80, new Vec3(7.5, 4.5, -5.0), rupture, 5, 95));
        k.add(Keyframe.lookAt(92, new Vec3(7.5, 4.5, -5.0), rupture, 0, 80));
        return new Cutscene(k, 92, 40, 76);
    }

    /** 1.2 c. */
    public static Cutscene extinction() {
        return new Cutscene(List.of(
                Keyframe.lookAt(0, new Vec3(-1.2, 1.8, 3.0), FACE, 0, 70),
                Keyframe.lookAt(7, new Vec3(-0.5, 1.65, 1.3), FACE, -10, 42),
                Keyframe.lookAt(16, new Vec3(-0.3, 1.6, 1.2), FACE, -12, 38),
                Keyframe.lookAt(24, new Vec3(-2.5, 2.4, -3.0), CHEST, 0, 90)
        ), 24, 8, 16);
    }
}
