package net.apocalypse.careunite.entity.model;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.entity.PathfinderFinsEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class PathfinderFinsModel extends GeoModel<PathfinderFinsEntity> {
	private static final ResourceLocation MODEL = new ResourceLocation(CaerulaArborMod.MODID, "geo/pathfinder_fins.geo.json");
	private static final ResourceLocation TEXTURE = new ResourceLocation(CaerulaArborMod.MODID, "textures/entities/pathfinder_fins.png");
	private static final ResourceLocation ANIMATION = new ResourceLocation(CaerulaArborMod.MODID, "animations/pathfinder_fins.animation.json");

	@Override
	public ResourceLocation getModelResource(PathfinderFinsEntity entity) {
		return MODEL;
	}

	@Override
	public ResourceLocation getTextureResource(PathfinderFinsEntity entity) {
		return TEXTURE;
	}

	@Override
	public ResourceLocation getAnimationResource(PathfinderFinsEntity entity) {
		return ANIMATION;
	}
}
