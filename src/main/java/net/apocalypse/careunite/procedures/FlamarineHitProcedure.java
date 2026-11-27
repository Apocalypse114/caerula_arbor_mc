package net.apocalypse.careunite.procedures;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

import net.apocalypse.careunite.entity.FlamarineStatueEntity;
import net.apocalypse.careunite.entity.FlamarineGolemEntity;

import java.util.List;
import java.util.Comparator;

public class FlamarineHitProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
		if (entity == null || sourceentity == null)
			return;
		double sklp = 0;
		if (entity.isAlive()) {
			sklp = entity instanceof FlamarineGolemEntity _datEntI ? _datEntI.getEntityData().get(FlamarineGolemEntity.DATA_skillP1) : 0;
			if (sklp > 0) {
				if (entity instanceof FlamarineGolemEntity _datEntSetI)
					_datEntSetI.getEntityData().set(FlamarineGolemEntity.DATA_skillP1, (int) (sklp - 1));
			}
		}
		if (!(sourceentity instanceof FlamarineGolemEntity || sourceentity instanceof FlamarineStatueEntity)) {
            final Vec3 _center = new Vec3(x, y, z);
            List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(32 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
            for (Entity entityiterator : _entfound) {
                if (entityiterator instanceof FlamarineStatueEntity entity1) {
                    if (sourceentity instanceof LivingEntity _ent)
                        entity1.setTarget(_ent);
                }
            }
        }
	}
}
