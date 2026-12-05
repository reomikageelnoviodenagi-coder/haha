package com.saiyanpower.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.saiyanpower.entity.KiBlastEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Draws a ki ball: a white-hot core inside a yellow-orange glow, stretched a bit along its flight path. */
public class KiBlastRenderer extends EntityRenderer<KiBlastEntity> {
    public KiBlastRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(KiBlastEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    @Override
    public void render(KiBlastEntity entity, float yaw, float pt, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = entity.tickCount + pt;
        float pulse = 1.0F + 0.12F * Mth.sin(age * 1.7F);

        pose.pushPose();
        pose.translate(0.0, 0.2, 0.0);
        pose.mulPose(Axis.YP.rotationDegrees(Mth.lerp(pt, entity.yRotO, entity.getYRot())));
        pose.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(pt, entity.xRotO, entity.getXRot())));
        pose.scale(1.0F, 1.0F, 1.7F);

        VertexConsumer vc = buffers.getBuffer(RenderType.lightning());
        EnergyRender.sphere(pose, vc, 0.14F * pulse, 1.0F, 1.0F, 1.0F, 0.95F, 6, 10);
        EnergyRender.sphere(pose, vc, 0.24F * pulse, 1.0F, 0.95F, 0.4F, 0.7F, 6, 10);
        EnergyRender.sphere(pose, vc, 0.36F * pulse, 1.0F, 0.7F, 0.1F, 0.35F, 6, 10);
        EnergyRender.sphere(pose, vc, 0.5F * pulse, 1.0F, 0.5F, 0.0F, 0.15F, 6, 10);
        pose.popPose();
    }
}
