package net.apocalypse.careunite.procedures;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;

public class SingleHealProcedure {
	public static void execute(LevelAccessor world, Entity obj, double num, double perc) {
		if (obj == null)
			return;
        double maxH = 0;
		if (obj.isAlive()) {
            if (obj instanceof LivingEntity _livEnt) {
                _livEnt.getHealth();
            }
            maxH = obj instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1;
			if(obj instanceof LivingEntity living){
				living.heal((float) (maxH * perc + num));
			}
			if (world instanceof ServerLevel _level)
				_level.sendParticles(ParticleTypes.CHERRY_LEAVES, (obj.getX()), (obj.getY() + 1), (obj.getZ()), 24, 1, 1, 1, 0.1);
		}
	}
}
