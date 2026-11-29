package net.apocalypse.careunite.procedures;

import com.susen36.babel.util.EPUtils;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;

public class DeductPlayerSanityProcedure {
	public static void execute(Entity player, double num) {
		if (player instanceof LivingEntity living){
			double mod = getSanityMod(living);
			num *= mod;
			EPUtils.causeSanityInjury(living, num);
		}
	}

	private static double getSanityMod(LivingEntity entity){
		AttributeInstance instance = entity.getAttribute(CaerulaArborModAttributes.SANITY_MODIFIER.get());
		if (instance == null) return 1;
		return instance.getValue();
	}
}
