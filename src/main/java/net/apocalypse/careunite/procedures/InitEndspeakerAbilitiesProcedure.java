package net.apocalypse.careunite.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;

public class InitEndspeakerAbilitiesProcedure {
	public static void execute(LevelAccessor world, Entity entity) {
		if (entity == null)
			return;
		if (InquirybilityProcedure.execute(world, 0)) {
			if (entity instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get()))
				_livingEntity1.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get())
						.setBaseValue(((entity instanceof LivingEntity _livingEntity0 && _livingEntity0.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get())
								? _livingEntity0.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get()).getBaseValue()
								: 0) + 40));
		}
		if (InquirybilityProcedure.execute(world, 1)) {
			if (entity instanceof LivingEntity _livingEntity3 && _livingEntity3.getAttributes().hasAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get()))
				_livingEntity3.getAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get())
						.setBaseValue(((entity instanceof LivingEntity _livingEntity2 && _livingEntity2.getAttributes().hasAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get())
								? _livingEntity2.getAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get()).getBaseValue()
								: 0) + 50));
		}
	}
}
