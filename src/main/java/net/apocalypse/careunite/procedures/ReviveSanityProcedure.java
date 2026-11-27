package net.apocalypse.careunite.procedures;

import com.susen36.babel.util.EPUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;

public class ReviveSanityProcedure {
	public static void execute(Entity entity) {
		if (entity == null)
			return;
		double dur = 0;
		double cursnt = 0;
		if (entity.isAlive() && entity instanceof LivingEntity living) {
			EPUtils.healSanity(living, 200);
		}
	}
}
