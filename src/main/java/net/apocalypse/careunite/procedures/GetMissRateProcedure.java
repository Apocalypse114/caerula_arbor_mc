package net.apocalypse.careunite.procedures;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;

public class GetMissRateProcedure {
	public static String execute(Entity entity) {
		if (entity == null)
			return "";
		double d = 0;
		d = entity instanceof LivingEntity _livingEntity0 && _livingEntity0.getAttributes().hasAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get()) ? _livingEntity0.getAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get()).getValue() : 0;
		if (d > 0) {
			return new java.text.DecimalFormat("##.#").format(d);
		}
		return "";
	}
}
