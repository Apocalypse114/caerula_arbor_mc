package net.apocalypse.careunite.client.renderer;

import net.apocalypse.careunite.entity.PathfinderFinsEntity;
import net.apocalypse.careunite.entity.layer.PathfinderFinsLayer;
import net.apocalypse.careunite.entity.model.PathfinderFinsModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class PathfinderFinsRenderer extends GeoEntityRenderer<PathfinderFinsEntity> {
	public PathfinderFinsRenderer(EntityRendererProvider.Context context) {
		super(context, new PathfinderFinsModel());
		this.withScale(0.85F);
		this.shadowRadius = 0.2975F;
		this.addRenderLayer(new PathfinderFinsLayer(this));
	}
}
