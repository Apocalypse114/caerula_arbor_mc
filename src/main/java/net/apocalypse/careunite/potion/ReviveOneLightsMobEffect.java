
package net.apocalypse.careunite.potion;

import net.apocalypse.careunite.procedures.RevivesPlayerLightsProcedure;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffect;

public class ReviveOneLightsMobEffect extends MobEffect {
	public ReviveOneLightsMobEffect() {
		super(MobEffectCategory.BENEFICIAL, -6684673);
	}

	@Override
	public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity == null)
            return;
        RevivesPlayerLightsProcedure.execute(entity, 0.25);
    }

	@Override
	public boolean isDurationEffectTick(int duration, int amplifier) {
        return (double) duration % Math.max(5 - (double) amplifier, 2) == 1;
	}
}
