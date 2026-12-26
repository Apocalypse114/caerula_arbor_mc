package net.apocalypse.careunite.entity.model;

import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.constant.DataTickets;

import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;

import net.apocalypse.careunite.entity.converted.OceanizedWanderingTraderEntity;

public class OceanizedWanderingTraderModel extends GeoModel<OceanizedWanderingTraderEntity> {
	@Override
	public ResourceLocation getAnimationResource(OceanizedWanderingTraderEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "animations/oceanized_wandering_trader.animation.json");
	}

	@Override
	public ResourceLocation getModelResource(OceanizedWanderingTraderEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "geo/oceanized_wandering_trader.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(OceanizedWanderingTraderEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "textures/entity/" + entity.getTexture() + ".png");
	}

	@Override
	public void setCustomAnimations(OceanizedWanderingTraderEntity animatable, long instanceId, AnimationState<OceanizedWanderingTraderEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("headAxis");
		if (head != null) {
			EntityModelData entityData = (EntityModelData) animationState.getData(DataTickets.ENTITY_MODEL_DATA);
			head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
		}

		CoreGeoBone board = getAnimationProcessor().getBone("sign");
		if (board != null) {
			board.setHidden(animatable.isSignHidden());
		}
	}
}