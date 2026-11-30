package net.apocalypse.careunite.events.entity_specific;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;

import net.apocalypse.careunite.entity.converted.OceanizedFoxEntity;

import javax.annotation.Nullable;

@Mod.EventBusSubscriber
public class FoxHurtFuncEvents {
	@SubscribeEvent
	public static void onEntityAttacked(LivingAttackEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event, event.getSource(), event.getEntity());
		}
	}

    private static void execute(@Nullable Event event, DamageSource damagesource, Entity entity) {
		if (damagesource == null || entity == null)
			return;
		if (entity instanceof OceanizedFoxEntity && damagesource.is(DamageTypes.SWEET_BERRY_BUSH)) {
			if (event != null && event.isCancelable()) {
				event.setCanceled(true);
			}
		}
	}
}