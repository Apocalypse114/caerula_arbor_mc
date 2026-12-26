package net.apocalypse.careunite.entity.model;

import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.constant.DataTickets;

import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;

import net.apocalypse.careunite.entity.converted.OceanizedEndermanEntity;

public class OceanizedEndermanModel extends GeoModel<OceanizedEndermanEntity> {
	@Override
	public ResourceLocation getAnimationResource(OceanizedEndermanEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "animations/oceanzied_enderman.animation.json");
	}

	@Override
	public ResourceLocation getModelResource(OceanizedEndermanEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "geo/oceanzied_enderman.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(OceanizedEndermanEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "textures/entity/" + entity.getTexture() + ".png");
	}

	@Override
	public void setCustomAnimations(OceanizedEndermanEntity animatable, long instanceId, AnimationState<OceanizedEndermanEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("head");
		if (head != null) {
			EntityModelData entityData = (EntityModelData) animationState.getData(DataTickets.ENTITY_MODEL_DATA);
			head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
		}

	}
}