package net.apocalypse.careunite.entity.model;

import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.constant.DataTickets;

import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;

import net.apocalypse.careunite.entity.TiderageDireswineEntity;

public class TiderageDireswineModel extends GeoModel<TiderageDireswineEntity> {
	@Override
	public ResourceLocation getAnimationResource(TiderageDireswineEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "animations/sea_fierce_pig.animation.json");
	}

	@Override
	public ResourceLocation getModelResource(TiderageDireswineEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "geo/sea_fierce_pig.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(TiderageDireswineEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "textures/entity/" + entity.getTexture() + ".png");
	}

	@Override
	public void setCustomAnimations(TiderageDireswineEntity animatable, long instanceId, AnimationState<TiderageDireswineEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("HeadAxis");
		if (head != null) {
			EntityModelData entityData = (EntityModelData) animationState.getData(DataTickets.ENTITY_MODEL_DATA);
			head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
		}

	}
}