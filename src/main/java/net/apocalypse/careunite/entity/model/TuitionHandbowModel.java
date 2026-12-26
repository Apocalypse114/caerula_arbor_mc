package net.apocalypse.careunite.entity.model;

import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.constant.DataTickets;

import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;

import net.apocalypse.careunite.entity.TuitionHandbowEntity;

public class TuitionHandbowModel extends GeoModel<TuitionHandbowEntity> {
	@Override
	public ResourceLocation getAnimationResource(TuitionHandbowEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "animations/tuition_handbow.animation.json");
	}

	@Override
	public ResourceLocation getModelResource(TuitionHandbowEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "geo/tuition_handbow.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(TuitionHandbowEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "textures/entity/" + entity.getTexture() + ".png");
	}

	@Override
	public void setCustomAnimations(TuitionHandbowEntity animatable, long instanceId, AnimationState<TuitionHandbowEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("axis");
		if (head != null) {
			EntityModelData entityData = (EntityModelData) animationState.getData(DataTickets.ENTITY_MODEL_DATA);
			head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
		}

	}
}