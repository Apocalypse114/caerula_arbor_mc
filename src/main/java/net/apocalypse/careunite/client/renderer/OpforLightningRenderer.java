package net.apocalypse.careunite.client.renderer;

import net.apocalypse.careunite.entity.technical.OpforLightningEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.cache.object.BakedGeoModel;

public class OpforLightningRenderer extends GeoEntityRenderer<OpforLightningEntity> {
	public OpforLightningRenderer(EntityRendererProvider.Context renderManager) {
		super(renderManager, new Model());
		this.shadowRadius = 0f;
		this.addRenderLayer(new Layer(this));
	}

	@Override
	public RenderType getRenderType(OpforLightningEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityTranslucent(getTextureLocation(animatable));
	}

	@Override
	public void preRender(PoseStack poseStack, OpforLightningEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green,
			float blue, float alpha) {
		float scale = 1f;
		this.scaleHeight = scale;
		this.scaleWidth = scale;
		super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
	}


	public static class Model extends GeoModel<OpforLightningEntity> {
		private static final ResourceLocation ANIM = new ResourceLocation("caerula_arbor_reunite", "animations/aceel_lightning.animation.json");
		private static final ResourceLocation MODEL = new ResourceLocation("caerula_arbor_reunite", "geo/aceel_lightning.geo.json");
		private static final ResourceLocation TEXTU = new ResourceLocation("caerula_arbor_reunite", "textures/entity/aceel_lightning.png");
		@Override
		public ResourceLocation getAnimationResource(OpforLightningEntity entity) {
			return ANIM;
		}
	
		@Override
		public ResourceLocation getModelResource(OpforLightningEntity entity) {
			return MODEL;
		}
	
		@Override
		public ResourceLocation getTextureResource(OpforLightningEntity entity) {
			return TEXTU;
		}
	}

	public static class Layer extends GeoRenderLayer<OpforLightningEntity> {
		private static final ResourceLocation LAYER = new ResourceLocation("caerula_arbor_reunite", "textures/entity/aceel_light_glow.png");
	
		public Layer(GeoRenderer<OpforLightningEntity> entityRenderer) {
			super(entityRenderer);
		}
	
		@Override
		public void render(PoseStack poseStack,OpforLightningEntity animatable, BakedGeoModel bakedModel, RenderType renderType, 
				MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
			RenderType glowRenderType = RenderType.eyes(LAYER);
			getRenderer().reRender(getDefaultBakedModel(animatable), poseStack, bufferSource, animatable, glowRenderType, 
				bufferSource.getBuffer(glowRenderType), partialTick, packedLight, OverlayTexture.NO_OVERLAY, 
				1f, 1f, 1f, 1);
		}
	}
}
