package dev.abyssaledge.client.cutscene;

import dev.abyssaledge.AbyssalEdge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;

public final class PostFx {
    private static final String NAME = AbyssalEdge.id("shaders/post/spatial_rupture.json").toString();

    public static void enable() {
        Minecraft.getInstance().gameRenderer.loadEffect(AbyssalEdge.id("shaders/post/spatial_rupture.json"));
    }

    private static PostChain ours() {
        PostChain chain = Minecraft.getInstance().gameRenderer.currentEffect();
        return chain != null && chain.getName().equals(NAME) ? chain : null;
    }

    public static void disable() {
        if (ours() != null) Minecraft.getInstance().gameRenderer.shutdownEffect();
    }

    public static void update(float intensity, float time) {
        PostChain chain = ours();
        if (chain == null) return;
        for (PostPass pass : chain.passes) {
            pass.getEffect().safeGetUniform("Intensity").set(intensity);
            pass.getEffect().safeGetUniform("Time").set(time);
        }
    }
}
