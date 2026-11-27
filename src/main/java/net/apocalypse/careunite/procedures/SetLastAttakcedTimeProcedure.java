package net.apocalypse.careunite.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import net.minecraft.world.entity.Entity;

@Mod.EventBusSubscriber
public class SetLastAttakcedTimeProcedure {
	@SubscribeEvent
	public static void onEntityAttacked(LivingHurtEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event.getEntity());
		}
	}

    private static void execute(Entity entity) {
		if (entity == null)
			return;
		entity.getPersistentData().putDouble("caerula.lastHurtByTime", (entity.tickCount));
	}
}
