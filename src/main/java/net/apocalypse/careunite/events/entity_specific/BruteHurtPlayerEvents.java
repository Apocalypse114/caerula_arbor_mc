package net.apocalypse.careunite.events.entity_specific;

import net.apocalypse.careunite.entity.converted.OceanizedBruteEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class BruteHurtPlayerEvents {
	@SubscribeEvent
	public static void entityTakesDamage(LivingDamageEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event.getEntity(), event.getSource().getEntity());
		}
	}

    private static void execute(Entity entity, Entity sourceentity) {
		if (entity == null || sourceentity == null)
			return;
		String str = "";
		String name = "";
		if (sourceentity instanceof OceanizedBruteEntity && entity instanceof Player) {
			str = sourceentity.getPersistentData().getString("hurtPlayer");
			name = entity.getDisplayName().getString();
			if (!str.contains(name)) {
				sourceentity.getPersistentData().putString("hurtPlayer", (str + "," + name));
			}
		}
	}
}