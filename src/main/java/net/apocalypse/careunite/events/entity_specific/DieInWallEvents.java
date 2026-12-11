package net.apocalypse.careunite.events.entity_specific;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;

import net.apocalypse.careunite.entity.seaborn.BaselayerAbyssalEntity;

@Mod.EventBusSubscriber
public class DieInWallEvents {
	@SubscribeEvent
	public static void onEntityDeath(LivingDeathEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event.getSource(), event.getEntity());
		}
	}

    private static void execute(DamageSource damagesource, Entity entity) {
		if (damagesource == null || entity == null)
			return;
		if (damagesource.is(DamageTypes.IN_WALL)) {
			if (entity instanceof BaselayerAbyssalEntity _datEntSetI)
				_datEntSetI.getEntityData().set(BaselayerAbyssalEntity.DATA_mute_time, 999);
		}
	}
}