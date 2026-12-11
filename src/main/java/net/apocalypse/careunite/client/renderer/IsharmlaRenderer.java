package net.apocalypse.careunite.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.apocalypse.careunite.entity.seaborn.IsharmlaEntity;
import net.apocalypse.careunite.entity.layer.IsharmlaLayer;
import net.apocalypse.careunite.entity.model.IsharmlaModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class IsharmlaRenderer extends GeoEntityRenderer<IsharmlaEntity> {
    public IsharmlaRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new IsharmlaModel());
        this.shadowRadius = 1f;
        this.addRenderLayer(new IsharmlaLayer(this));
    }

    @Override
    public RenderType getRenderType(IsharmlaEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(getTextureLocation(animatable));
    }

    @Override
    public void render(
            IsharmlaEntity entity, float entityYaw, float partialTick,
            PoseStack poseStack, MultiBufferSource bufferSource, int packedLight
    ){
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        float t = entity.tickSinceTexiao() + partialTick;
        if (t <= 15){
            float h = (t <= 10 ? t * 0.1f: (15 - t) * 0.2f) * 6f;
            float w = (t <= 10 ? 3: (15 - t) * 0.6f);
            renderTexiao(poseStack, bufferSource, w, h);
        }
    }

    public void renderTexiao(PoseStack poseStack, MultiBufferSource bufferSource, float w, float h){
        //12E0FF
        ThirsterRenderer.renderPrism(poseStack, bufferSource,
                w, h,
                0.75f, 0.33f,
                (float)0x12/255f, (float)0xe0/255f, (float)0xff/255f, LightTexture.FULL_BRIGHT, 0);
    }

    @Override
    public void preRender(PoseStack poseStack, IsharmlaEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green,
                          float blue, float alpha) {
        float scale = 1f;
        this.scaleHeight = scale;
        this.scaleWidth = scale;
        super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }

    @Override
    protected float getDeathMaxRotation(IsharmlaEntity entityLivingBaseIn) {
        return 0.0F;
    }
}