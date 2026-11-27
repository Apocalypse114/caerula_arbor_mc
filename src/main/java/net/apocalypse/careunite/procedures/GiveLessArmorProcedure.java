package net.apocalypse.careunite.procedures;

import com.susen36.babel.util.EPUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffectInstance;

import net.apocalypse.careunite.init.CaerulaArborModMobEffects;

public class GiveLessArmorProcedure {
	public static void execute(Entity obj, double limit) {
		if (obj instanceof LivingEntity living)
			EPUtils.causeCorrosionInjury(living, limit * 50);
	}
}
