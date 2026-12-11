
package net.apocalypse.careunite.client.renderer;

import net.apocalypse.careunite.entity.layer.OpfoFinShadowLayer;
import net.apocalypse.careunite.entity.model.OpfoFinShadowModel;
import net.apocalypse.careunite.entity.technical.OpfoFinShadowEntity;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.cache.object.BakedGeoModel;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;

public class OpfoFinShadowRenderer extends GeoEntityRenderer<OpfoFinShadowEntity> {
	public OpfoFinShadowRenderer(EntityRendererProvider.Context renderManager) {
		super(renderManager, new OpfoFinShadowModel());
		this.shadowRadius = 0f;
		this.addRenderLayer(new OpfoFinShadowLayer(this));
	}

	@Override
	public RenderType getRenderType(OpfoFinShadowEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityTranslucent(getTextureLocation(animatable));
	}

	@Override
	public void preRender(PoseStack poseStack, OpfoFinShadowEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green,
			float blue, float alpha) {
		float scale = 1f;
		this.scaleHeight = scale;
		this.scaleWidth = scale;
		super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
	}
}
