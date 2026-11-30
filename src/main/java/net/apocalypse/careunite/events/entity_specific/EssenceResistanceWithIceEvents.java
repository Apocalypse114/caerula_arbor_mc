package net.apocalypse.careunite.events.entity_specific;

import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class EssenceResistanceWithIceEvents {
	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			execute(event.player);
		}
	}

    private static void execute(Entity entity) {
		if (entity == null)
			return;
		if (entity.tickCount % 2 == 0 && entity instanceof LivingEntity _livEnt1 && _livEnt1.hasEffect(CaerulaArborModMobEffects.ESSENCE_RESISTANCE.get())) {
			if(entity.getTicksFrozen() < 140) entity.setTicksFrozen(Math.max(entity.getTicksFrozen() - 1, 0));
			entity.setRemainingFireTicks(Math.max(entity.getRemainingFireTicks() - 1, 0));
		}
	}
}