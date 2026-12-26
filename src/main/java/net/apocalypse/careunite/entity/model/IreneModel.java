package net.apocalypse.careunite.entity.model;

import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.constant.DataTickets;

import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;

import net.apocalypse.careunite.entity.IreneEntity;

public class IreneModel extends GeoModel<IreneEntity> {
	@Override
	public ResourceLocation getAnimationResource(IreneEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "animations/irene.animation.json");
	}

	@Override
	public ResourceLocation getModelResource(IreneEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "geo/irene.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(IreneEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "textures/entity/" + entity.getTexture() + ".png");
	}

	@Override
	public void setCustomAnimations(IreneEntity animatable, long instanceId, AnimationState<IreneEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("Head");
		if (head != null) {
			EntityModelData entityData = (EntityModelData) animationState.getData(DataTickets.ENTITY_MODEL_DATA);
			head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
		}

	}
}