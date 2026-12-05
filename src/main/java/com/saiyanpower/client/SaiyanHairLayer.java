package com.saiyanpower.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.saiyanpower.SaiyanMod;
import com.saiyanpower.data.ClientData;
import com.saiyanpower.data.PlayerStats;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Draws the glowing aura (gold for Super Saiyan, red for Kaioken) and the golden hair. */
public class SaiyanHairLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(SaiyanMod.MODID, "textures/entity/ssj_hair.png");
    private final ModelPart hair;

    public SaiyanHairLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, EntityModelSet models) {
        super(parent);
        this.hair = models.bakeLayer(HairModel.LAYER);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (player.isInvisible()) return;
        int form = ClientData.getForm(player.getUUID());
        if (form == PlayerStats.FORM_NONE) return;
        boolean ssj = form == PlayerStats.FORM_SSJ;

        if (ssj) {
            hair.copyFrom(getParentModel().head);
            VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
            hair.render(pose, vc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }

        // Aura: two soft glowing shells around the whole body
        float cr = 1.0F;
        float cg = ssj ? 0.8F : 0.12F;
        float cb = ssj ? 0.15F : 0.05F;
        float pulse = 1.0F + 0.06F * Mth.sin(ageInTicks * 0.9F);
        VertexConsumer glow = buffer.getBuffer(RenderType.lightning());
        pose.pushPose();
        pose.translate(0.0F, 0.5F, 0.0F);
        pose.scale(0.8F * pulse, 1.15F * pulse, 0.8F * pulse);
        EnergyRender.sphere(pose, glow, 1.0F, cr, cg, cb, 0.16F, 8, 12);
        pose.scale(1.18F, 1.12F, 1.18F);
        EnergyRender.sphere(pose, glow, 1.0F, cr, cg, cb, 0.09F, 8, 12);
        pose.popPose();
    }
}
