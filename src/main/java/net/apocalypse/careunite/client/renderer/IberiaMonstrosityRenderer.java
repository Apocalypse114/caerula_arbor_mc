package net.apocalypse.careunite.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.apocalypse.careunite.entity.IberiaMonstrosityEntity;
import net.apocalypse.careunite.entity.layer.IberiaMonstrosityLayer;
import net.apocalypse.careunite.entity.model.IberiaMonstrosityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class IberiaMonstrosityRenderer extends GeoEntityRenderer<IberiaMonstrosityEntity> {
    public IberiaMonstrosityRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new IberiaMonstrosityModel());
        this.shadowRadius = 2f;
        this.addRenderLayer(new IberiaMonstrosityLayer(this));
    }

    @Override
    public RenderType getRenderType(IberiaMonstrosityEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(getTextureLocation(animatable));
    }

    @Override
    public void preRender(PoseStack poseStack, IberiaMonstrosityEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red,
                          float green, float blue, float alpha) {
        float scale = 1f;
        this.scaleHeight = scale;
        this.scaleWidth = scale;
        super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }

    @Override
    protected float getDeathMaxRotation(IberiaMonstrosityEntity entityLivingBaseIn) {
        return 0.0F;
    }
}
