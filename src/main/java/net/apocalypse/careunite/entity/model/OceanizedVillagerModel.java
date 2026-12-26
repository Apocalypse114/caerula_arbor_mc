package net.apocalypse.careunite.entity.model;

import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.constant.DataTickets;

import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;

import net.apocalypse.careunite.entity.converted.OceanizedVillagerEntity;

public class OceanizedVillagerModel extends GeoModel<OceanizedVillagerEntity> {
	@Override
	public ResourceLocation getAnimationResource(OceanizedVillagerEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "animations/oceanized_villager.animation.json");
	}

	@Override
	public ResourceLocation getModelResource(OceanizedVillagerEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "geo/oceanized_villager.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(OceanizedVillagerEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "textures/entity/" + entity.getTexture() + ".png");
	}

	@Override
	public void setCustomAnimations(OceanizedVillagerEntity animatable, long instanceId, AnimationState<OceanizedVillagerEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("head");
		if (head != null) {
			EntityModelData entityData = (EntityModelData) animationState.getData(DataTickets.ENTITY_MODEL_DATA);
			head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
		}

	}
}