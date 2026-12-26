package net.apocalypse.careunite.entity.model;

import net.apocalypse.careunite.entity.OpForFinEntity;
import software.bernie.geckolib.model.GeoModel;

import net.minecraft.resources.ResourceLocation;

import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;

public class OpForFinModel extends GeoModel<OpForFinEntity> {
	public static final ResourceLocation anim = new ResourceLocation("caerula_arbor_reunite", "animations/opfor_fin.animation.json");
	public static final ResourceLocation model = new ResourceLocation("caerula_arbor_reunite", "geo/opfor_fin.geo.json");


	@Override
	public ResourceLocation getAnimationResource(OpForFinEntity entity) {
		return anim;
	}

	@Override
	public ResourceLocation getModelResource(OpForFinEntity entity) {
		return model;
	}

	@Override
	public ResourceLocation getTextureResource(OpForFinEntity entity) {
		return entity.getTextureLoc();
	}

	@Override
	public void setCustomAnimations(OpForFinEntity animatable, long instanceId, AnimationState<OpForFinEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("shield");
		if (head != null) {
			head.setHidden(!animatable.hasShield());
		}
	}


}
