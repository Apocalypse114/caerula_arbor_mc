package net.apocalypse.careunite.client.renderer;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import net.apocalypse.careunite.entity.ShotOceanArrowEntity;

import net.minecraft.client.renderer.entity.ArrowRenderer;

public class ShotOceanArrowRenderer extends ArrowRenderer<ShotOceanArrowEntity> {
	private static final ResourceLocation texture = new ResourceLocation("caerula_arbor_reunite:textures/entities/oceanarrow_model.png");

	public ShotOceanArrowRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public ResourceLocation getTextureLocation(ShotOceanArrowEntity entity) {
		return texture;
	}
}
