package net.apocalypse.careunite.events.entity_specific;

import net.apocalypse.careunite.entity.seaborn.IzumikEntity;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class IzumikHitFuncEvents {
	@SubscribeEvent
	public static void entityTakesDamage(LivingDamageEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event.getEntity(), event.getAmount());
		}
	}

    private static void execute(Entity entity, double amount) {
		if (entity == null)
			return;
		double deal = 0;
		deal = entity instanceof IzumikEntity _datEntI ? _datEntI.getEntityData().get(IzumikEntity.DATA_deal) : 0;
		if (entity instanceof IzumikEntity livEnt) {
			if (deal >= livEnt.getMaxHealth() * 0.3) {
				if (entity instanceof IzumikEntity _datEntSetI)
					_datEntSetI.getEntityData().set(IzumikEntity.DATA_skillp, 0);
				if (entity instanceof IzumikEntity _datEntSetI)
					_datEntSetI.getEntityData().set(IzumikEntity.DATA_deal, 0);
			} else {
				if (entity instanceof IzumikEntity _datEntSetI)
					_datEntSetI.getEntityData().set(IzumikEntity.DATA_deal, (int) (deal + amount));
			}
		}
	}
}