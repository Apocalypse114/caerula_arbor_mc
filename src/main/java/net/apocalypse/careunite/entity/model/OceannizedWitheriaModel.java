package net.apocalypse.careunite.entity.model;

import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.constant.DataTickets;

import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;

import net.apocalypse.careunite.entity.converted.OceannizedWitheriaEntity;

public class OceannizedWitheriaModel extends GeoModel<OceannizedWitheriaEntity> {
	@Override
	public ResourceLocation getAnimationResource(OceannizedWitheriaEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "animations/oceanzied_witheria.animation.json");
	}

	@Override
	public ResourceLocation getModelResource(OceannizedWitheriaEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "geo/oceanzied_witheria.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(OceannizedWitheriaEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "textures/entity/" + entity.getTexture() + ".png");
	}

	@Override
	public void setCustomAnimations(OceannizedWitheriaEntity animatable, long instanceId, AnimationState<OceannizedWitheriaEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("Head");
		if (head != null) {
			EntityModelData entityData = (EntityModelData) animationState.getData(DataTickets.ENTITY_MODEL_DATA);
			head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
		}

	}
}