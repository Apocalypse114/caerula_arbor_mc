package net.apocalypse.careunite.events;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;

import net.apocalypse.careunite.entity.seaborn.BaselayerAbyssalEntity;

@Mod.EventBusSubscriber
public class KillMuteSelfEvents {
	@SubscribeEvent
	public static void onEntityAttacked(LivingHurtEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event.getSource(), event.getEntity());
		}
	}

    private static void execute(DamageSource damagesource, Entity entity) {
		if (damagesource == null || entity == null)
			return;
		if (damagesource.is(DamageTypes.GENERIC_KILL)) {
			if (entity instanceof BaselayerAbyssalEntity _datEntSetI)
				_datEntSetI.getEntityData().set(BaselayerAbyssalEntity.DATA_mute_time, 100);
		}
	}
}