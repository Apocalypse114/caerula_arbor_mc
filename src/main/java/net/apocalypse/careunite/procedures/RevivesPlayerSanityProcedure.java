package net.apocalypse.careunite.procedures;

import com.susen36.babel.util.EPUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;

public class RevivesPlayerSanityProcedure {
	public static void execute(Entity player, double num) {
		if (player instanceof LivingEntity living)
			EPUtils.healSanity(living, num);
	}
}
