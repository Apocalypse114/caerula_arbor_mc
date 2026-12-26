package net.apocalypse.careunite.entity.model;

import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.constant.DataTickets;

import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;

import net.apocalypse.careunite.entity.FlamarineGolemEntity;

public class FlamarineGolemModel extends GeoModel<FlamarineGolemEntity> {
	@Override
	public ResourceLocation getAnimationResource(FlamarineGolemEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "animations/flamarine_golem.animation.json");
	}

	@Override
	public ResourceLocation getModelResource(FlamarineGolemEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "geo/flamarine_golem.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(FlamarineGolemEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "textures/entity/" + entity.getTexture() + ".png");
	}

	@Override
	public void setCustomAnimations(FlamarineGolemEntity animatable, long instanceId, AnimationState<FlamarineGolemEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("realHead");
		if (head != null) {
			EntityModelData entityData = (EntityModelData) animationState.getData(DataTickets.ENTITY_MODEL_DATA);
			head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
		}

	}
}