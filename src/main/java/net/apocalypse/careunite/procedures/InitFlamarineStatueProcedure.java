package net.apocalypse.careunite.procedures;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;

public class InitFlamarineStatueProcedure {
	public static void execute(Entity entity) {
		if (entity == null)
			return;
		if (entity instanceof LivingEntity _livingEntity0 && _livingEntity0.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get()))
			_livingEntity0.getAttribute(BabelAttributes.DEFENSE.get()).setBaseValue(15);
		if (entity instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get()))
			_livingEntity1.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get()).setBaseValue(80);
		if (entity instanceof LivingEntity _livingEntity2 && _livingEntity2.getAttributes().hasAttribute(BabelAttributes.ELEMENTAL_RESISTANCE.get()))
			_livingEntity2.getAttribute(BabelAttributes.ELEMENTAL_RESISTANCE.get()).setBaseValue(50);
	}
}
