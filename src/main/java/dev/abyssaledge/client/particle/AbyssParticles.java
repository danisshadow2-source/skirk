package dev.abyssaledge.client.particle;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class AbyssParticles {
    /** Аддитивное смешивание: свечение поверх мира. */
    static final ParticleRenderType ADDITIVE = new ParticleRenderType() {
        @Override
        public BufferBuilder begin(Tesselator tesselator, TextureManager textures) {
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);
            return tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        }
        @Override public String toString() { return "ABYSSAL_ADDITIVE"; }
    };

    /** Полумесяц, лежащий в мире (не повёрнут к камере). */
    public static class Slash extends TextureSheetParticle {
        private final float yaw, roll, size;

        Slash(ClientLevel level, double x, double y, double z, double yaw, double roll, double size, SpriteSet sprites) {
            super(level, x, y, z);
            this.yaw = (float) yaw;
            this.roll = (float) roll;
            this.size = (float) size;
            lifetime = 7;
            xd = yd = zd = 0;
            setSize(this.size * 2, this.size * 2);
            pickSprite(sprites);
        }

        @Override
        public void render(VertexConsumer buffer, Camera camera, float partial) {
            float t = (age + partial) / lifetime;
            if (t >= 1) return;
            Vec3 cam = camera.getPosition();
            Vector3f right = new Vector3f((float) -Math.cos(yaw), 0, (float) -Math.sin(yaw));
            Vector3f fwd = new Vector3f((float) -Math.sin(yaw), 0, (float) Math.cos(yaw));
            right.rotateAxis(roll, fwd.x, fwd.y, fwd.z);
            float s = size * (0.7f + 0.5f * t);
            Vector3f c = new Vector3f((float) (x - cam.x), (float) (y - cam.y), (float) (z - cam.z));
            Vector3f[] q = {
                    new Vector3f(c).sub(new Vector3f(right).mul(s)).sub(new Vector3f(fwd).mul(s)),
                    new Vector3f(c).sub(new Vector3f(right).mul(s)).add(new Vector3f(fwd).mul(s)),
                    new Vector3f(c).add(new Vector3f(right).mul(s)).add(new Vector3f(fwd).mul(s)),
                    new Vector3f(c).add(new Vector3f(right).mul(s)).sub(new Vector3f(fwd).mul(s))};
            float[][] uv = {{getU0(), getV1()}, {getU0(), getV0()}, {getU1(), getV0()}, {getU1(), getV1()}};
            float alpha = 1 - t * t;
            for (int i = 0; i < 4; i++) vertex(buffer, q[i], uv[i], alpha);
            for (int i = 3; i >= 0; i--) vertex(buffer, q[i], uv[i], alpha); // обратная сторона
        }

        private void vertex(VertexConsumer b, Vector3f p, float[] uv, float a) {
            b.addVertex(p.x, p.y, p.z).setUv(uv[0], uv[1]).setColor(1f, 1f, 1f, a).setLight(LightTexture.FULL_BRIGHT);
        }

        @Override public ParticleRenderType getRenderType() { return ADDITIVE; }

        public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
            @Override
            public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                           double yaw, double roll, double size) {
                return new Slash(level, x, y, z, yaw, roll, size, sprites);
            }
        }
    }

    /** Осколок стекла/льда: летит, вращается, падает. */
    public static class Shard extends TextureSheetParticle {
        private final float spin;

        Shard(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites) {
            super(level, x, y, z);
            xd = dx; yd = dy; zd = dz;
            gravity = 0.7f;
            friction = 0.92f;
            lifetime = 20 + random.nextInt(20);
            quadSize = 0.08f + random.nextFloat() * 0.18f;
            spin = (random.nextFloat() - 0.5f) * 0.8f;
            pickSprite(sprites);
        }

        @Override
        public void tick() {
            oRoll = roll;
            roll += spin;
            alpha = 1f - (float) age / lifetime;
            super.tick();
        }

        @Override protected int getLightColor(float partial) { return LightTexture.FULL_BRIGHT; }
        @Override public ParticleRenderType getRenderType() { return ADDITIVE; }

        public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
            @Override
            public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                           double dx, double dy, double dz) {
                return new Shard(level, x, y, z, dx, dy, dz, sprites);
            }
        }
    }

    /** Мягкий тёмно-фиолетовый огонёк. */
    public static class Mote extends TextureSheetParticle {
        Mote(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites) {
            super(level, x, y, z);
            xd = dx; yd = dy; zd = dz;
            gravity = 0;
            lifetime = 8 + random.nextInt(8);
            quadSize = 0.1f + random.nextFloat() * 0.08f;
            pickSprite(sprites);
        }

        @Override
        public void tick() {
            alpha = 1f - (float) age / lifetime;
            super.tick();
        }

        @Override protected int getLightColor(float partial) { return LightTexture.FULL_BRIGHT; }
        @Override public ParticleRenderType getRenderType() { return ADDITIVE; }

        public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
            @Override
            public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                           double dx, double dy, double dz) {
                return new Mote(level, x, y, z, dx, dy, dz, sprites);
            }
        }
    }
}
