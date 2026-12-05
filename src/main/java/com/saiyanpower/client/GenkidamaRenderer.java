package com.saiyanpower.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.saiyanpower.entity.GenkidamaEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Draws the Genkidama: a huge pulsing blue sphere with a white-hot core and orbiting energy motes. */
public class GenkidamaRenderer extends EntityRenderer<GenkidamaEntity> {
    public GenkidamaRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(GenkidamaEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public ResourceLocation getTextureLocation(GenkidamaEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    @Override
    public void render(GenkidamaEntity entity, float yaw, float pt, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = entity.tickCount + pt;
        float grow = Mth.clamp(age / 10.0F, 0.0F, 1.0F);
        float fade = Mth.clamp((GenkidamaEntity.MAX_AGE - age) / 10.0F, 0.0F, 1.0F);
        float pulse = 1.0F + 0.06F * Mth.sin(age * 0.8F);
        float radius = 2.6F * grow * pulse;
        if (radius < 0.05F) return;

        pose.pushPose();
        pose.translate(0.0, 0.5, 0.0);
        VertexConsumer vc = buffers.getBuffer(RenderType.lightning());

        // inner -> outer
        EnergyRender.sphere(pose, vc, radius * 0.55F, 1.0F, 1.0F, 1.0F, 0.95F * fade, 10, 16);
        EnergyRender.sphere(pose, vc, radius * 0.78F, 0.75F, 0.9F, 1.0F, 0.6F * fade, 10, 16);
        EnergyRender.sphere(pose, vc, radius, 0.3F, 0.6F, 1.0F, 0.4F * fade, 10, 16);
        EnergyRender.sphere(pose, vc, radius * 1.2F, 0.15F, 0.4F, 1.0F, 0.2F * fade, 10, 16);
        EnergyRender.sphere(pose, vc, radius * 1.5F, 0.1F, 0.3F, 1.0F, 0.1F * fade, 8, 12);

        // orbiting energy motes
        for (int i = 0; i < 8; i++) {
            float ang = age * 0.15F + i * ((float) Math.PI * 2.0F / 8.0F);
            float ox = Mth.cos(ang) * radius * 1.35F;
            float oz = Mth.sin(ang) * radius * 1.35F;
            float oy = Mth.sin(age * 0.1F + i) * radius * 0.5F;
            pose.pushPose();
            pose.translate(ox, oy, oz);
            EnergyRender.sphere(pose, vc, 0.18F * grow, 0.8F, 0.95F, 1.0F, 0.9F * fade, 5, 8);
            pose.popPose();
        }
        pose.popPose();
    }
}
