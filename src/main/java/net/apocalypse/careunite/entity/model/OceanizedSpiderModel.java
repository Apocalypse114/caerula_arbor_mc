package net.apocalypse.careunite.entity.model;

import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.constant.DataTickets;

import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;

import net.apocalypse.careunite.entity.converted.OceanizedSpiderEntity;

public class OceanizedSpiderModel extends GeoModel<OceanizedSpiderEntity> {
	@Override
	public ResourceLocation getAnimationResource(OceanizedSpiderEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "animations/oceanized_spider.animation.json");
	}

	@Override
	public ResourceLocation getModelResource(OceanizedSpiderEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "geo/oceanized_spider.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(OceanizedSpiderEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "textures/entity/" + entity.getTexture() + ".png");
	}

	@Override
	public void setCustomAnimations(OceanizedSpiderEntity animatable, long instanceId, AnimationState<OceanizedSpiderEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("head");
		if (head != null) {
			EntityModelData entityData = (EntityModelData) animationState.getData(DataTickets.ENTITY_MODEL_DATA);
			head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
		}

	}
}