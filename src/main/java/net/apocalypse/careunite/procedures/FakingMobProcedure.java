package net.apocalypse.careunite.procedures;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.entity.tidelinked.AbstractTidelinkedEntity;

public class FakingMobProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		if (entity instanceof AbstractTidelinkedEntity _tidelinked && _tidelinked.isSkillLocked()) {
			return false;
		}
		return !(entity instanceof LivingEntity _livEnt1 && _livEnt1.hasEffect(CaerulaArborModMobEffects.FAKE_DEATH.get()));
	}
}
