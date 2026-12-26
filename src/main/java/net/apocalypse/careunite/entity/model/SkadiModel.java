package net.apocalypse.careunite.entity.model;

import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.constant.DataTickets;

import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;

import net.apocalypse.careunite.entity.SkadiEntity;

public class SkadiModel extends GeoModel<SkadiEntity> {
	@Override
	public ResourceLocation getAnimationResource(SkadiEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "animations/skadi.animation.json");
	}

	@Override
	public ResourceLocation getModelResource(SkadiEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "geo/skadi.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(SkadiEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "textures/entity/" + entity.getTexture() + ".png");
	}

	@Override
	public void setCustomAnimations(SkadiEntity animatable, long instanceId, AnimationState<SkadiEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("neck");
		if (head != null) {
			EntityModelData entityData = (EntityModelData) animationState.getData(DataTickets.ENTITY_MODEL_DATA);
			head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
		}

	}
}