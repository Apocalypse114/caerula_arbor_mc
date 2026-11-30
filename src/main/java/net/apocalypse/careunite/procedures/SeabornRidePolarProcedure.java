package net.apocalypse.careunite.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Entity;
import net.apocalypse.careunite.entity.converted.OceanizedHoglinEntity;
import net.apocalypse.careunite.entity.converted.OceanizedHorseEntity;
import net.apocalypse.careunite.entity.converted.OceanizedPolarBearEntity;
import net.minecraft.world.phys.AABB;

public class SeabornRidePolarProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
		Entity ravager = null;
		if (!entity.isAlive()) {
			return;
		}
		if (entity.isPassenger()) {
			return;
		}
		if (entity.tickCount % 40 == 10 && Math.random() < 0.33) {
			ravager = nearestRidableHorse(world, x, y, z, entity, 12);
			if (!(ravager == null) && ravager.isAlive()) {
				if (!ravager.isVehicle()) {
					if (entity instanceof Mob _entity)
						_entity.getNavigation().moveTo((ravager.getX()), (ravager.getY()), (ravager.getZ()), 1);
				}
			}
		}
		if (entity.tickCount % 20 == 10) {
			ravager = nearestRidableHorse(world, x, y, z, entity, 3);
			if (!(ravager == null) && ravager.isAlive()) {
				if (ravager.isVehicle()) {
					return;
				}
				entity.startRiding(ravager);
			}
		}
	}

	private static Entity nearestRidableHorse(LevelAccessor world, double x, double y, double z, Entity entity, double distLimit) {
		if (entity == null)
			return null;
		Entity enemy = null;
		double minDist = 0;
		double d = 0;
		minDist = 999;
		for (Entity entityiterator : world.getEntities(entity, new AABB((x + distLimit), (y + distLimit), (z + distLimit), (x - distLimit), (y - distLimit), (z - distLimit)))) {
			if (!(entityiterator instanceof OceanizedHorseEntity || entityiterator instanceof OceanizedPolarBearEntity || entityiterator instanceof OceanizedHoglinEntity)) {
				continue;
			}
			if (entityiterator.isVehicle()) {
				continue;
			}
			if ((entity instanceof Mob _mobEnt ? (Entity) _mobEnt.getTarget() : null) == entityiterator || (entityiterator instanceof Mob _mobEnt ? (Entity) _mobEnt.getTarget() : null) == entity) {
				continue;
			}
			d = entity.distanceTo(entityiterator);
			if (d < minDist && d < distLimit) {
				minDist = d;
				enemy = entityiterator;
			}
		}
		return enemy;
	}
}