package net.apocalypse.careunite.procedures;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.entity.BaselayerAbyssalEntity;

public class BaselayerMuteHandlerProcedure {
	public static void execute(Entity entity) {
		if (entity == null)
			return;
		if (entity.isAlive()) {
			if (entity instanceof LivingEntity _livEnt1 && _livEnt1.hasEffect(CaerulaArborModMobEffects.MUTE.get())) {
				if (entity instanceof BaselayerAbyssalEntity _datEntSetI) {
                    _datEntSetI.getEntityData().set(BaselayerAbyssalEntity.DATA_mute_time,
                            _datEntSetI.hasEffect(CaerulaArborModMobEffects.MUTE.get()) ? _datEntSetI.getEffect(CaerulaArborModMobEffects.MUTE.get()).getDuration() : 0);
                }
			} else if ((entity instanceof BaselayerAbyssalEntity _datEntI ? _datEntI.getEntityData().get(BaselayerAbyssalEntity.DATA_mute_time) : 0) == 1) {
				if (entity instanceof BaselayerAbyssalEntity _datEntSetI)
					_datEntSetI.getEntityData().set(BaselayerAbyssalEntity.DATA_mute_time, 0);
			}
		}
	}
}
