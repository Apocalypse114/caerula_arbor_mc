package net.apocalypse.careunite.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffectInstance;

import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.init.CaerulaArborModGameRules;

@Mod.EventBusSubscriber
public class SeabornAggresiveProcedure {
	@SubscribeEvent
	public static void onEntityTick(LivingEvent.LivingTickEvent event) {
		execute(event.getEntity().level(), event.getEntity());
	}

    private static void execute(LevelAccessor world, Entity entity) {
		if (entity == null)
			return;
		if (!(entity instanceof Monster entity1)) {
			return;
		}
		if (entity1.hasEffect(CaerulaArborModMobEffects.POWER_OF_ANCHOR.get())) {
			return;
		}
		if (IsSeabornProcedure.execute(entity) && !IsSeabornPetProcedure.execute(entity) && world.getLevelData().getGameRules().getBoolean(CaerulaArborModGameRules.AGGRESIVE_MODE)) {
			if (!entity1.hasEffect(CaerulaArborModMobEffects.ANGER_OF_TIDE.get())) {
				if (!entity1.level().isClientSide())
					entity1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ANGER_OF_TIDE.get(), 20, 0, false, false));
			}
		}
	}
}
