package net.apocalypse.careunite.entity.model;

import net.apocalypse.careunite.entity.tidelinked.TidelinkedBishopEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class TidelinkedBishopModel extends GeoModel<TidelinkedBishopEntity> {
	@Override
	public ResourceLocation getAnimationResource(TidelinkedBishopEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "animations/tidelinked_bishop.animation.json");
	}

	@Override
	public ResourceLocation getModelResource(TidelinkedBishopEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "geo/tidelinked_bishop.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(TidelinkedBishopEntity entity) {
		return new ResourceLocation("caerula_arbor_reunite", "textures/entity/" + entity.getTexture() + ".png");
	}

	@Override
	public void setCustomAnimations(TidelinkedBishopEntity animatable, long instanceId, AnimationState<TidelinkedBishopEntity> animationState) {
		CoreGeoBone head = getAnimationProcessor().getBone("Head");
		if (head != null) {
			EntityModelData entityData = (EntityModelData) animationState.getData(DataTickets.ENTITY_MODEL_DATA);
			head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
		}

	}
}