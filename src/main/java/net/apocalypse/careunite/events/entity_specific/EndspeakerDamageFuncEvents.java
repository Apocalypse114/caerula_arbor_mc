package net.apocalypse.careunite.events.entity_specific;

import net.apocalypse.careunite.entity.seaborn.Endspeaker3Entity;
import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class EndspeakerDamageFuncEvents {
	@SubscribeEvent
	public static void entityTakesDamage(LivingDamageEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getSource().getEntity(), event.getAmount());
		}
	}

	private static void execute(LevelAccessor world, double x, double y, double z, Entity sourceentity, double amount) {
		if (sourceentity == null)
			return;
		if (sourceentity instanceof Endspeaker3Entity entity && amount > 0) {
			if (world instanceof ServerLevel _level)
				_level.sendParticles(CaerulaArborModParticleTypes.ENDSPEAKER_PARTICLE.get(), x, (y + 0.75), z, 8, 0.75, 0.75, 0.75, 0.1);
			if (entity.getHealth() >= entity.getMaxHealth() * 0.4) {
                entity.setHealth((float) (entity.getHealth() + amount * 1.4));
            } else {
                entity.setHealth((float) (entity.getHealth() + amount * 1.8));
            }
		}
	}
}