package net.apocalypse.careunite.events.entity_specific;

import net.apocalypse.careunite.procedures.MutableSanityAttackProcedure;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.Entity;

import net.apocalypse.careunite.entity.TideChimeraEntity;

@Mod.EventBusSubscriber
public class CreeprChimeraHitFuncEvents {
	@SubscribeEvent
	public static void entityTakesDamage(LivingDamageEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getEntity(), event.getAmount());
		}
	}

    private static void execute(LevelAccessor world, double x, double y, double z, Entity entity, double amount) {
		if (entity == null)
			return;
		double deal = 0;
		if (entity instanceof TideChimeraEntity livEnt) {
			if (amount > livEnt.getHealth()) {
				return;
			}
			if (!entity.isAlive()) {
				return;
			}
			deal = (entity instanceof TideChimeraEntity _datEntI ? _datEntI.getEntityData().get(TideChimeraEntity.DATA_deal) : 0) + amount;
			if (entity instanceof TideChimeraEntity _datEntSetI)
				_datEntSetI.getEntityData().set(TideChimeraEntity.DATA_deal, (int) deal);
			if (deal >= livEnt.getMaxHealth() * 0.25) {
				if (entity instanceof TideChimeraEntity _datEntSetI)
					_datEntSetI.getEntityData().set(TideChimeraEntity.DATA_deal, 0);
				MutableSanityAttackProcedure.execute(world, x, y, z, entity, 8, 1);
			}
		}
	}
}