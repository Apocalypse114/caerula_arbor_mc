package net.apocalypse.careunite.events.entity_specific;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;

import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;

@Mod.EventBusSubscriber
public class ArrowTickFuncEvents {
	@SubscribeEvent
	public static void onEntityTick(LivingEvent.LivingTickEvent event) {
		execute(event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getEntity());
	}

    private static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
		if (entity instanceof Arrow) {
			if (entity.getPersistentData().getDouble("TrailriteLink") > 4) {
				if (world instanceof ServerLevel _level)
					_level.sendParticles(CaerulaArborModParticleTypes.MOIST_BOOM.get(), x, y, z, 2, 0.1, 0.1, 0.1, 0.1);
			}
		}
	}
}