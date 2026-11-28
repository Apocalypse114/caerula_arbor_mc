package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;
import net.minecraft.world.level.LevelAccessor;

public class BulletParticleProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z) {
		world.addParticle(CaerulaArborModParticleTypes.SEA_SPLASH.get(), x, y, z, 0, 0, 0);
	}
}
