package net.apocalypse.careunite.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.apocalypse.careunite.entity.converted.OceanizedWardenEntity;
import net.apocalypse.careunite.entity.layer.OceanizedWardenLayer;
import net.apocalypse.careunite.entity.model.OceanizedWardenModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class OceanizedWardenRenderer extends GeoEntityRenderer<OceanizedWardenEntity> {
    public OceanizedWardenRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new OceanizedWardenModel());
        this.shadowRadius = 1f;
        this.addRenderLayer(new OceanizedWardenLayer(this));
    }

    @Override
    public RenderType getRenderType(OceanizedWardenEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(getTextureLocation(animatable));
    }

    @Override
    public void preRender(PoseStack poseStack, OceanizedWardenEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red,
                          float green, float blue, float alpha) {
        float scale = 1f;
        this.scaleHeight = scale;
        this.scaleWidth = scale;
        super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }

    @Override
    protected float getDeathMaxRotation(OceanizedWardenEntity entityLivingBaseIn) {
        return 0.0F;
    }
}