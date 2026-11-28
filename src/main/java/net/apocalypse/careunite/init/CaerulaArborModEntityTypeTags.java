package net.apocalypse.careunite.init;

import net.apocalypse.careunite.CaerulaArborMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public final class CaerulaArborModEntityTypeTags {
	private CaerulaArborModEntityTypeTags() {
	}

	/** 海嗣宠物。 */
	public static final TagKey<EntityType<?>> OCEAN_PET = create("oceanpet");

	private static TagKey<EntityType<?>> create(String path) {
		return TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(CaerulaArborMod.MODID, path));
	}
}
