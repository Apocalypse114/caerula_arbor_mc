package net.apocalypse.careunite.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.apocalypse.careunite.client.model.TypheousSignModel;
import net.apocalypse.careunite.entity.TypheousSignEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class TypheousSignRenderer extends EntityRenderer<TypheousSignEntity> {
    private static final ResourceLocation texture = new ResourceLocation("caerula_arbor_reunite:textures/entities/typheous_sign.png");
    private final TypheousSignModel model;

    public TypheousSignRenderer(EntityRendererProvider.Context context) {
        super(context);
        model = new TypheousSignModel(context.bakeLayer(TypheousSignModel.LAYER_LOCATION));
    }

    @Override
    public void render(TypheousSignEntity entityIn, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferIn, int packedLightIn) {
        VertexConsumer vb = bufferIn.getBuffer(RenderType.entityCutout(this.getTextureLocation(entityIn)));
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(2 * (entityIn.tickCount + partialTicks)));
        //poseStack.mulPose(Axis.ZP.rotationDegrees(90));
        model.renderToBuffer(poseStack, vb, 0x0f00f0, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        poseStack.popPose();
        super.render(entityIn, entityYaw, partialTicks, poseStack, bufferIn, packedLightIn);
    }

    @Override
    public ResourceLocation getTextureLocation(TypheousSignEntity entity) {
        return texture;
    }
}
