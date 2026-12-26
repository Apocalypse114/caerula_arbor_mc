package net.apocalypse.careunite.entity.model;

import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.constant.DataTickets;

import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;

import net.apocalypse.careunite.entity.TideChimeraEntity;

public class TideChimeraModel extends GeoModel<TideChimeraEntity> {
	@Override
	public ResourceLocation getAnimationResource(TideChimeraEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "animations/super_apocata.animation.json");
	}

	@Override
	public ResourceLocation getModelResource(TideChimeraEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "geo/super_apocata.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(TideChimeraEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "textures/entity/" + entity.getTexture() + ".png");
	}

	@Override
	public void setCustomAnimations(TideChimeraEntity animatable, long instanceId, AnimationState<TideChimeraEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("forHead");
		if (head != null) {
			EntityModelData entityData = (EntityModelData) animationState.getData(DataTickets.ENTITY_MODEL_DATA);
			head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
		}

	}
}