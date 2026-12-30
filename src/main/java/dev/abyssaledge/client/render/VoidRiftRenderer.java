package dev.abyssaledge.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.abyssaledge.entity.VoidRiftEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Рваная вертикальная трещина, всегда повёрнута к камере. */
public class VoidRiftRenderer extends EntityRenderer<VoidRiftEntity> {
    public VoidRiftRenderer(EntityRendererProvider.Context context) { super(context); }

    @Override
    public void render(VoidRiftEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = e.tickCount + partial;
        float open = Mth.clamp(age / 8f, 0, 1);
        pose.pushPose();
        pose.translate(0, 0.8 + Mth.sin(age * 0.1f) * 0.1, 0);
        pose.mulPose(entityRenderDispatcher.cameraOrientation());
        pose.mulPose(Axis.ZP.rotationDegrees(15));
        VertexConsumer b = buffers.getBuffer(RenderType.lightning());
        for (int layer = 0; layer < 3; layer++) { // широкое фиолетовое гало -> белое ядро
            float width = open * (0.45f - layer * 0.15f);
            int color = layer == 0 ? 0x3A0A8C : layer == 1 ? 0x6A45FF : 0xCFF4FF;
            float prevY = -0.9f, prevW = 0, prevX = 0;
            for (int i = 1; i <= 8; i++) {
                float y = -0.9f + i * 0.225f;
                float w = width * Mth.sin(i / 8f * Mth.PI) * (0.7f + 0.3f * Mth.sin(age * 0.5f + i * 2));
                float x = i == 8 ? 0 : Mth.sin(i * 12.9f + e.getId()) * 0.16f;
                Glow.quad(b, pose.last().pose(), new float[][]{
                        {prevX - prevW, prevY, 0}, {prevX + prevW, prevY, 0}, {x + w, y, 0}, {x - w, y, 0}},
                        color, 90 + layer * 60);
                prevX = x; prevY = y; prevW = w;
            }
        }
        pose.popPose();
        super.render(e, yaw, partial, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(VoidRiftEntity e) { return TextureAtlas.LOCATION_BLOCKS; }
}
