package dev.abyssaledge.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;

/** Двусторонний светящийся четырёхугольник для RenderType.lightning(). */
final class Glow {
    static void quad(VertexConsumer b, Matrix4f m, float[][] p, int rgb, int alpha) {
        for (int i = 0; i < 4; i++) vertex(b, m, p[i], rgb, alpha);
        for (int i = 3; i >= 0; i--) vertex(b, m, p[i], rgb, alpha);
    }

    private static void vertex(VertexConsumer b, Matrix4f m, float[] p, int rgb, int alpha) {
        b.addVertex(m, p[0], p[1], p[2]).setColor((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, alpha);
    }
}
