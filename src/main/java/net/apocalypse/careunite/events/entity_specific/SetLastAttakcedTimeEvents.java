package net.apocalypse.careunite.events.entity_specific;

import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class SetLastAttakcedTimeEvents {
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