package net.apocalypse.careunite.entity.model;

import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.constant.DataTickets;

import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;

import net.apocalypse.careunite.entity.seaborn.HighmoreEntity;

public class HighmoreModel extends GeoModel<HighmoreEntity> {
	@Override
	public ResourceLocation getAnimationResource(HighmoreEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "animations/highmore.animation.json");
	}

	@Override
	public ResourceLocation getModelResource(HighmoreEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "geo/highmore.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(HighmoreEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "textures/entity/" + entity.getTexture() + ".png");
	}

	@Override
	public void setCustomAnimations(HighmoreEntity animatable, long instanceId, AnimationState<HighmoreEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("core");
		if (head != null) {
			EntityModelData entityData = (EntityModelData) animationState.getData(DataTickets.ENTITY_MODEL_DATA);
			head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
		}

	}
}