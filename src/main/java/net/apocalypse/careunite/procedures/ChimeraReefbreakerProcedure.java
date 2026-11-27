package net.apocalypse.careunite.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffectInstance;

import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.entity.TideChimeraEntity;

@Mod.EventBusSubscriber
public class ChimeraReefbreakerProcedure {
	@SubscribeEvent
	public static void onEntityAttacked(LivingHurtEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event.getSource().getEntity());
		}
	}

    private static void execute(Entity sourceentity) {
		if (sourceentity == null)
			return;
		double amplifi = 0;
		if (sourceentity instanceof TideChimeraEntity entity) {
			amplifi = entity.hasEffect(CaerulaArborModMobEffects.REEF_CRACKER.get()) ? entity.getEffect(CaerulaArborModMobEffects.REEF_CRACKER.get()).getAmplifier() : 0;
			if (entity.hasEffect(CaerulaArborModMobEffects.REEF_CRACKER.get())) {
				if (amplifi < 31) {
					if (!entity.level().isClientSide())
						entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.REEF_CRACKER.get(), 100, (int) (amplifi + 1), false, false));
				} else {
					if (!entity.level().isClientSide())
						entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.REEF_CRACKER.get(), 100, 31, false, false));
				}
			} else {
				if (!entity.level().isClientSide())
					entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.REEF_CRACKER.get(), 100, 0, false, false));
			}
		}
	}
}
