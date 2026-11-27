package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.entity.OceanizedPigEntity;
import net.apocalypse.careunite.entity.OceanizedSpiderEntity;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class SpiderMuteHandlerProcedure {
	public static void execute(Entity entity) {
		if (entity == null)
			return;
		if (entity.isAlive()) {
			if (entity instanceof LivingEntity _livEnt1 && _livEnt1.hasEffect(CaerulaArborModMobEffects.MUTE.get())) {
				if (entity instanceof OceanizedSpiderEntity _datEntSetI) {
                    _datEntSetI.getEntityData().set(OceanizedSpiderEntity.DATA_mute_time,
                            _datEntSetI.hasEffect(CaerulaArborModMobEffects.MUTE.get()) ? _datEntSetI.getEffect(CaerulaArborModMobEffects.MUTE.get()).getDuration() : 0);
                }
			} else if ((entity instanceof OceanizedPigEntity _datEntI ? _datEntI.getEntityData().get(OceanizedPigEntity.DATA_mute_time) : 0) == 1) {
            }
		}
	}
}
