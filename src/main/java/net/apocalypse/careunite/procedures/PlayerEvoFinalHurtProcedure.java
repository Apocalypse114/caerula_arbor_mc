package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.init.CaerulaArborModAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;

public class PlayerEvoFinalHurtProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity, double amount) {
		if (entity == null || sourceentity == null)
			return;
		double barrier = 0;
		double rate = 0;
		double max = 0;
		double lvl = 0;
		if (sourceentity instanceof Player livingEntity3 && CanPlayerEvoProcedure.execute(sourceentity)) {
			barrier = livingEntity3.getAttributes().hasAttribute(CaerulaArborModAttributes.LIVING_BARRIER.get())
					? livingEntity3.getAttribute(CaerulaArborModAttributes.LIVING_BARRIER.get()).getBaseValue()
					: 0;
			lvl = GetNodeLivingBarrierProcedure.execute(sourceentity);
			if (lvl >= 4) {
				rate = 0.3;
				max = 10;
			} else if (lvl >= 3) {
				rate = 0.18;
				max = 10;
			} else if (lvl >= 2) {
				rate = 0.09;
				max = 5;
			} else if (lvl >= 1) {
				rate = 0.03;
				max = 5;
			}
			max = max * livingEntity3.getMaxHealth();
			if (barrier < max && rate > 0) {
				if (livingEntity3.getAttributes().hasAttribute(CaerulaArborModAttributes.LIVING_BARRIER.get()))
					livingEntity3.getAttribute(CaerulaArborModAttributes.LIVING_BARRIER.get()).setBaseValue(Math.min(barrier + amount * rate, max));
			}
			rate = 0;
			lvl = GetNodeRealDamageProcedure.execute(sourceentity);
			if (lvl >= 4) {
				rate = 0.3;
			} else if (lvl >= 3) {
				rate = 0.18;
			} else if (lvl >= 2) {
				rate = 0.09;
			} else if (lvl >= 1) {
				rate = 0.03;
			}
			if (rate > 0) {
				PEVODealRealDamageProcedure.execute(world, x, y, z, entity, sourceentity, amount, rate);
			}
		}
	}
}
