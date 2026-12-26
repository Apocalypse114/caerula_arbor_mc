package net.apocalypse.careunite.entity.model;

import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.constant.DataTickets;

import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;

import net.apocalypse.careunite.entity.PromotedAxolotlEntity;

public class PromotedAxolotlModel extends GeoModel<PromotedAxolotlEntity> {
	@Override
	public ResourceLocation getAnimationResource(PromotedAxolotlEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "animations/promoted_axolotl.animation.json");
	}

	@Override
	public ResourceLocation getModelResource(PromotedAxolotlEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "geo/promoted_axolotl.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(PromotedAxolotlEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "textures/entity/" + entity.getTexture() + ".png");
	}

	@Override
	public void setCustomAnimations(PromotedAxolotlEntity animatable, long instanceId, AnimationState<PromotedAxolotlEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("headAxis");
		if (head != null) {
			EntityModelData entityData = (EntityModelData) animationState.getData(DataTickets.ENTITY_MODEL_DATA);
			head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
		}

		CoreGeoBone eye = getAnimationProcessor().getBone("eyeLids");
		if (eye != null) {
			eye.setHidden(!animatable.shouldBlink());
		}
	}
}