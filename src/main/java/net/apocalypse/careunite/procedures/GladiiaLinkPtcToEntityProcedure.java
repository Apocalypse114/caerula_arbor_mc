package net.apocalypse.careunite.procedures;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.Entity;

public class GladiiaLinkPtcToEntityProcedure {
	public static void execute(LevelAccessor world, Entity entity, Entity tgt) {
		if (entity == null || tgt == null)
			return;
        double fromX = entity.getX();
        double fromY = entity.getY();
        double fromZ = entity.getZ();
        double vx = 0;
        double vy = 0;
        double vz = 0;
        double size = 0;
        vx = tgt.getX() - fromX;
        vy = tgt.getY() - fromY;
        vz = tgt.getZ() - fromZ;
        size = Math.max(Math.min(Math.round(Math.sqrt(Math.pow(vx, 2) + Math.pow(vy, 2) + Math.pow(vz, 2))), 32), 1);
        for (int index0 = 0; index0 < (int) size; index0++) {
            if (world instanceof ServerLevel _level)
                _level.sendParticles(ParticleTypes.DRIPPING_WATER, (fromX + (vx / size) * index0), (fromY + (vy / size) * index0 + 0.5), (fromZ + (vz / size) * index0), 8, 0.32, 0.5, 0.32, 0.05);
        }
    }
}
