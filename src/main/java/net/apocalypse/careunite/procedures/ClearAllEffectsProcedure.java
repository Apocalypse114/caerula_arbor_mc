package net.apocalypse.careunite.procedures;

import com.susen36.babel.util.EPUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;

public class ClearAllEffectsProcedure {
	public static void execute(Entity entity) {
		if (entity == null)
			return;
		if (entity.tickCount % 10 == 0) {
			entity.clearFire();
			if (entity instanceof LivingEntity _entity) {
				_entity.removeAllEffects();
				EPUtils.healSanity(_entity, 9999);
			}
			if (entity instanceof LivingEntity _livingEntity3 && _livingEntity3.getAttributes().hasAttribute(CaerulaArborModAttributes.NUMB.get()))
				_livingEntity3.getAttribute(CaerulaArborModAttributes.NUMB.get()).setBaseValue(0);
		}
	}
}
