package net.apocalypse.careunite.entity.model;

import net.apocalypse.careunite.entity.technical.OpfoFinShadowEntity;
import software.bernie.geckolib.model.GeoModel;

import net.minecraft.resources.ResourceLocation;

import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;

public class OpfoFinShadowModel extends GeoModel<OpfoFinShadowEntity> {

	public static final ResourceLocation anim = new ResourceLocation("caerula_arbor_reunite", "animations/opfor_fin.animation.json");
	public static final ResourceLocation model = new ResourceLocation("caerula_arbor_reunite", "geo/opfor_fin.geo.json");
	public static final ResourceLocation ttt = new ResourceLocation("caerula_arbor_reunite", "textures/entity/empty_texture.png");


	@Override
	public ResourceLocation getAnimationResource(OpfoFinShadowEntity entity) {
		return anim;
	}

	@Override
	public ResourceLocation getModelResource(OpfoFinShadowEntity entity) {
		return model;
	}

	@Override
	public ResourceLocation getTextureResource(OpfoFinShadowEntity entity) {
		return ttt;
	}

	@Override
	public void setCustomAnimations(OpfoFinShadowEntity animatable, long instanceId, AnimationState<OpfoFinShadowEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("shield");
		if (head != null) {
			head.setHidden(true);
		}

	}

}
