package net.apocalypse.careunite.entity.model;

import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.constant.DataTickets;

import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;

import net.apocalypse.careunite.entity.seaborn.FlyFishEntity;

public class FlyFishModel extends GeoModel<FlyFishEntity> {
	@Override
	public ResourceLocation getAnimationResource(FlyFishEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "animations/flyfish.animation.json");
	}

	@Override
	public ResourceLocation getModelResource(FlyFishEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "geo/flyfish.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(FlyFishEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "textures/entity/" + entity.getTexture() + ".png");
	}

	@Override
	public void setCustomAnimations(FlyFishEntity animatable, long instanceId, AnimationState<FlyFishEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("body");
		if (head != null) {
			EntityModelData entityData = (EntityModelData) animationState.getData(DataTickets.ENTITY_MODEL_DATA);
			head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
		}

	}
}