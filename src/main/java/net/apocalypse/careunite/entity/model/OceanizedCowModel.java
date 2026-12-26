package net.apocalypse.careunite.entity.model;

import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.constant.DataTickets;

import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;

import net.apocalypse.careunite.entity.converted.OceanizedCowEntity;

public class OceanizedCowModel extends GeoModel<OceanizedCowEntity> {
	@Override
	public ResourceLocation getAnimationResource(OceanizedCowEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "animations/oceanized_cow.animation.json");
	}

	@Override
	public ResourceLocation getModelResource(OceanizedCowEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "geo/oceanized_cow.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(OceanizedCowEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "textures/entity/" + entity.getTexture() + ".png");
	}

	@Override
	public void setCustomAnimations(OceanizedCowEntity animatable, long instanceId, AnimationState<OceanizedCowEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("neck");
		if (head != null) {
			EntityModelData entityData = (EntityModelData) animationState.getData(DataTickets.ENTITY_MODEL_DATA);
			head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
		}

	}
}