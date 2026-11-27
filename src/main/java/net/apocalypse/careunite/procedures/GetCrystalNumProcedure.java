package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.entity.OceanizedEnderinaEntity;
import net.minecraft.world.entity.Entity;

public class GetCrystalNumProcedure {
	public static double execute(Entity entity) {
		if (entity instanceof OceanizedEnderinaEntity enderina)
{
			return enderina.crystals.size();
		}
		return 0;
	}
}
