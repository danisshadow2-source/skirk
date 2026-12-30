package dev.abyssaledge.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.abyssaledge.entity.CrystalSpearEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Вращающийся вытянутый кристалл вдоль направления полёта. */
public class CrystalSpearRenderer extends EntityRenderer<CrystalSpearEntity> {
    public CrystalSpearRenderer(EntityRendererProvider.Context context) { super(context); }

    @Override
    public void render(CrystalSpearEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        Vec3 v = e.getDeltaMovement().normalize();
        pose.pushPose();
        pose.translate(0, e.getBbHeight() / 2, 0);
        pose.mulPose(Axis.YP.rotation((float) Mth.atan2(v.x, v.z)));
        pose.mulPose(Axis.XP.rotation((float) -Math.asin(Mth.clamp(v.y, -1, 1))));
        pose.mulPose(Axis.ZP.rotationDegrees((e.tickCount + partial) * 45));
        VertexConsumer b = buffers.getBuffer(RenderType.lightning());
        float r = 0.22f;
        float[][] ring = {{r, 0, 0}, {0, r, 0}, {-r, 0, 0}, {0, -r, 0}};
        float[] tip = {0, 0, 1.4f}, tail = {0, 0, -0.9f};
        for (int i = 0; i < 4; i++) {
            float[] a = ring[i], c = ring[(i + 1) % 4];
            int color = i % 2 == 0 ? 0x5FC8FF : 0x6A35E0;
            Glow.quad(b, pose.last().pose(), new float[][]{a, c, tip, tip}, color, 200);
            Glow.quad(b, pose.last().pose(), new float[][]{a, c, tail, tail}, color, 140);
        }
        pose.popPose();
        super.render(e, yaw, partial, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(CrystalSpearEntity e) { return TextureAtlas.LOCATION_BLOCKS; }
}
