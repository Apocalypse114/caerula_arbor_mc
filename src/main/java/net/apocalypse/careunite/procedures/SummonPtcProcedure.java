package net.apocalypse.careunite.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class SummonPtcProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity immediatesourceentity) {
		if (immediatesourceentity == null)
			return;
        immediatesourceentity.setNoGravity(true);
		if (immediatesourceentity.tickCount > 160) {
			if (!immediatesourceentity.level().isClientSide())
				immediatesourceentity.discard();
		}
		BulletParticleProcedure.execute(world, x, y, z);
	}
}
