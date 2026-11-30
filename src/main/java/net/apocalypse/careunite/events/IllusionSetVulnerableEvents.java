package net.apocalypse.careunite.events;

import net.apocalypse.careunite.entity.converted.OceanIllusionEntity;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class IllusionSetVulnerableEvents {
	@SubscribeEvent
	public static void onEntityAttacked(LivingHurtEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event.getEntity(), event.getSource().getEntity());
		}
	}

    private static void execute(Entity entity, Entity sourceentity) {
		if (entity == null || sourceentity == null)
			return;
		if (sourceentity instanceof OceanIllusionEntity) {
			entity.invulnerableTime = 0;
		}
	}
}