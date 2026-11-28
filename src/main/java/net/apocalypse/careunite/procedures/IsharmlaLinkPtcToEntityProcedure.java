package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class IsharmlaLinkPtcToEntityProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity tgt) {
		if (tgt == null)
			return;
        double vx = 0;
        double vy = 0;
        double vz = 0;
        double size = 0;
        vx = tgt.getX() - (x + 0.5);
        vy = tgt.getY() - (y + 0.5);
        vz = tgt.getZ() - (z + 0.5);
        size = Math.max(Math.min(Math.round(Math.sqrt(Math.pow(vx, 2) + Math.pow(vy, 2) + Math.pow(vz, 2))), 32), 1);
        for (int index0 = 0; index0 < (int) size; index0++) {
            if (world instanceof ServerLevel _level)
                _level.sendParticles(CaerulaArborModParticleTypes.ISHARMLA_CURSE_PARTICLE.get(), (x + 0.5 + (vx / size) * index0), (y + 0.5 + (vy / size) * index0 + 0.5), (z + 0.5 + (vz / size) * index0), 5, 0.32, 0.5, 0.32, 0.05);
        }
    }
}
