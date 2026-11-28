
package net.apocalypse.careunite.potion;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class RegenerationPerclyMobEffect extends MobEffect {
	public RegenerationPerclyMobEffect() {
		super(MobEffectCategory.BENEFICIAL, -32383);
	}

	@Override
	public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity == null)
            return;
        double amount = ((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 0.0025 * ((double) amplifier + 1);
        if((Entity) entity instanceof LivingEntity living){
            living.heal((float) amount);
        }
    }

	@Override
	public boolean isDurationEffectTick(int duration, int amplifier) {
		return true;
	}
}
