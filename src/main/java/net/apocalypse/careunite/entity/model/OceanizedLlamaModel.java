package net.apocalypse.careunite.entity.model;

import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.constant.DataTickets;

import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;

import net.apocalypse.careunite.entity.converted.OceanizedLlamaEntity;

public class OceanizedLlamaModel extends GeoModel<OceanizedLlamaEntity> {
	@Override
	public ResourceLocation getAnimationResource(OceanizedLlamaEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "animations/oceanized_llama.animation.json");
	}

	@Override
	public ResourceLocation getModelResource(OceanizedLlamaEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "geo/oceanized_llama.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(OceanizedLlamaEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "textures/entity/" + entity.getTexture() + ".png");
	}

	@Override
	public void setCustomAnimations(OceanizedLlamaEntity animatable, long instanceId, AnimationState<OceanizedLlamaEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("Head");
		if (head != null) {
			EntityModelData entityData = (EntityModelData) animationState.getData(DataTickets.ENTITY_MODEL_DATA);
			head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
		}

	}
}