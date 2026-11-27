package net.apocalypse.careunite.procedures;

import com.susen36.babel.util.EPUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

import net.apocalypse.careunite.init.CaerulaArborModMobEffects;

public class ClearPlayerLessArmorProcedure {
	public static void execute(Entity entity) {
		if (entity == null)
			return;
		if (entity instanceof LivingEntity _entity)
			EPUtils.healCorrosion(_entity, 9999);
	}
}
