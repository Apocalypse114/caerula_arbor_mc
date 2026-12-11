
package net.apocalypse.careunite.client.renderer;

import net.apocalypse.careunite.entity.OpForFinEntity;
import net.apocalypse.careunite.entity.layer.OpForFinLayer;
import net.apocalypse.careunite.entity.model.OpForFinModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.cache.object.BakedGeoModel;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;

public class OpForFinRenderer extends GeoEntityRenderer<OpForFinEntity> {
	public OpForFinRenderer(EntityRendererProvider.Context renderManager) {
		super(renderManager, new OpForFinModel());
		this.shadowRadius = 1f;
		this.addRenderLayer(new OpForFinLayer(this));
	}

	@Override
	public RenderType getRenderType(OpForFinEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityTranslucent(getTextureLocation(animatable));
	}

	@Override
	public void preRender(PoseStack poseStack, OpForFinEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green,
			float blue, float alpha) {
		float scale = 1f;
		this.scaleHeight = scale;
		this.scaleWidth = scale;
		super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
	}

	@Override
	protected float getDeathMaxRotation(OpForFinEntity entityLivingBaseIn) {
		return 0.0F;
	}
}
