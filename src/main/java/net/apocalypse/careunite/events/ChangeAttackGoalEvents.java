package net.apocalypse.careunite.events;

import net.apocalypse.careunite.procedures.GetGoalAfterChangeProcedure;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

@Mod.EventBusSubscriber
public class ChangeAttackGoalEvents {
	@SubscribeEvent
	public static void onEntityTick(LivingEvent.LivingTickEvent event) {
		execute(event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getEntity());
	}

	private static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
		Entity enemy = null;
		Entity other = null;
		if (entity.tickCount % 30 == 1 && entity instanceof LivingEntity) {
			enemy = entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
			if (enemy == null) {
				return;
			}
			other = GetGoalAfterChangeProcedure.execute(world, x, y, z, enemy, entity);
			if (!(other == null) && !(other == enemy)) {
				if (entity instanceof Mob _entity && other instanceof LivingEntity _ent)
					_entity.setTarget(_ent);
			}
		}
	}
}
