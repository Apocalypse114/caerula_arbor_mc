package net.apocalypse.careunite.entity.model;

import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.constant.DataTickets;

import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;

import net.apocalypse.careunite.entity.SuperBigCatEntity;

public class SuperBigCatModel extends GeoModel<SuperBigCatEntity> {
	@Override
	public ResourceLocation getAnimationResource(SuperBigCatEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "animations/oceanized_cat.animation.json");
	}

	@Override
	public ResourceLocation getModelResource(SuperBigCatEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "geo/oceanized_cat.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(SuperBigCatEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "textures/entity/" + entity.getTexture() + ".png");
	}

	@Override
	public void setCustomAnimations(SuperBigCatEntity animatable, long instanceId, AnimationState<SuperBigCatEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("head");
		if (head != null) {
			EntityModelData entityData = (EntityModelData) animationState.getData(DataTickets.ENTITY_MODEL_DATA);
			head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
		}

	}
}