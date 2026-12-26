package net.apocalypse.careunite.entity.model;

import net.apocalypse.careunite.entity.tidelinked.TidelinkedImmortalEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class TidelinkedImmortalModel extends GeoModel<TidelinkedImmortalEntity> {
	@Override
	public ResourceLocation getAnimationResource(TidelinkedImmortalEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "animations/tidelinked_immortal.animation.json");
	}

	@Override
	public ResourceLocation getModelResource(TidelinkedImmortalEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "geo/tidelinked_immortal.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(TidelinkedImmortalEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "textures/entity/" + entity.getTexture() + ".png");
	}

	@Override
	public void setCustomAnimations(TidelinkedImmortalEntity animatable, long instanceId, AnimationState<TidelinkedImmortalEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("Head");
		if (head != null) {
			EntityModelData entityData = (EntityModelData) animationState.getData(DataTickets.ENTITY_MODEL_DATA);
			head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
		}

	}
}