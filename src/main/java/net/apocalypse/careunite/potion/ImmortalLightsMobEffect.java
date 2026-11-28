
package net.apocalypse.careunite.potion;

import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffect;


import java.util.ArrayList;
import java.util.List;

public class ImmortalLightsMobEffect extends MobEffect {
	public ImmortalLightsMobEffect() {
		super(MobEffectCategory.BENEFICIAL, -13259064);
		this.addAttributeModifier(Attributes.ATTACK_DAMAGE, "10f048a4-c3ce-3483-9508-73e7c10be996", 0.15, AttributeModifier.Operation.MULTIPLY_TOTAL);
	}

	@Override
	public void applyEffectTick(LivingEntity entity, int amplifier) {
        double leftd = 0;
        boolean result = false;
        boolean flag = false;
        if ((Entity) entity instanceof LivingEntity _entity1 && !_entity1.level().isClientSide()) {
            List<MobEffectInstance> effects = new ArrayList<>(_entity1.getActiveEffects());
            for (MobEffectInstance effect : effects) {
                if (effect.getAmplifier() > 7) continue;
                if (!effect.isInfiniteDuration() && effect.getEffect().getCategory() == MobEffectCategory.HARMFUL) {
                    _entity1.removeEffect(effect.getEffect());
                    flag = true;
                }
            }
            result = flag;
        }
        if (result) {
			leftd = (Entity) entity instanceof LivingEntity _livEnt && _livEnt.hasEffect(CaerulaArborModMobEffects.IMMORTAL_LIGHTS.get()) ? _livEnt.getEffect(CaerulaArborModMobEffects.IMMORTAL_LIGHTS.get()).getDuration() : 0;
			if ((Entity) entity instanceof LivingEntity _entity)
				_entity.removeEffect(CaerulaArborModMobEffects.IMMORTAL_LIGHTS.get());
			if ((double) amplifier > 0) {
				if ((Entity) entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
					_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.IMMORTAL_LIGHTS.get(), (int) leftd, (int) ((double) amplifier - 1)));
			}
		}
    }

	@Override
	public boolean isDurationEffectTick(int duration, int amplifier) {
		return (duration % 10 == 0);
	}
}
