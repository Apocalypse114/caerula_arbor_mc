package net.apocalypse.careunite.client.renderer;

import net.apocalypse.careunite.entity.technical.IsharmlaSignEntity;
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
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;


public class IsharmlaSignRenderer extends GeoEntityRenderer<IsharmlaSignEntity> {
	public IsharmlaSignRenderer(EntityRendererProvider.Context renderManager) {
		super(renderManager, new Model());
		this.shadowRadius = 0f;
		this.addRenderLayer(new Layer(this));
	}

	@Override
	public RenderType getRenderType(IsharmlaSignEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityTranslucent(getTextureLocation(animatable));
	}

	@Override
	public void preRender(PoseStack poseStack,IsharmlaSignEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green,
			float blue, float alpha) {
		float scale = 1f;
		this.scaleHeight = scale;
		this.scaleWidth = scale;
		super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
	}


	public static class Model extends GeoModel<IsharmlaSignEntity> {
		private static final ResourceLocation ANIM = new ResourceLocation("caerula_arbor_reunite", "animations/isharmla_sign.animation.json");
		private static final ResourceLocation MODEL = new ResourceLocation("caerula_arbor_reunite", "geo/isharmla_sign.geo.json");
		private static final ResourceLocation TEXTU = new ResourceLocation("caerula_arbor_reunite", "textures/entity/isharmla_sign.png");
		@Override
		public ResourceLocation getAnimationResource(IsharmlaSignEntity entity) {
			return ANIM;
		}
	
		@Override
		public ResourceLocation getModelResource(IsharmlaSignEntity entity) {
			return MODEL;
		}
	
		@Override
		public ResourceLocation getTextureResource(IsharmlaSignEntity entity) {
			return TEXTU;
		}

		@Override
		public void setCustomAnimations(IsharmlaSignEntity animatable, long instanceId, AnimationState animationState) {
			CoreGeoBone head = getAnimationProcessor().getBone("sign");
			if (head != null) {
				float r = animatable.getRan();
				head.setScaleX(r);
				head.setScaleZ(r);
			}
		}
	}

	public static class Layer extends GeoRenderLayer<IsharmlaSignEntity> {
		private static final ResourceLocation LAYER = new ResourceLocation("caerula_arbor_reunite", "textures/entity/isharmla_sign.png");
	
		public Layer(GeoRenderer<IsharmlaSignEntity> entityRenderer) {
			super(entityRenderer);
		}
	
		@Override
		public void render(PoseStack poseStack, IsharmlaSignEntity animatable, BakedGeoModel bakedModel, RenderType renderType,
				MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
			RenderType glowRenderType = RenderType.eyes(LAYER);
			getRenderer().reRender(getDefaultBakedModel(animatable), poseStack, bufferSource, animatable, glowRenderType, 
				bufferSource.getBuffer(glowRenderType), partialTick, packedLight, OverlayTexture.NO_OVERLAY, 
				0.5f, 0.5f, 0.5f, 1);
		}
	}
}

