package net.apocalypse.careunite.procedures;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public class IsSeabornBossProcedure {
	public static final TagKey<EntityType<?>> SEABORN = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:bossoffspring"));
	
	public static boolean execute(Entity entity) {
		return entity !=null && entity.getType().is(SEABORN);
	}
}
