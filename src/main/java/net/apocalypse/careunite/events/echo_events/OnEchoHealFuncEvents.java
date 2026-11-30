package net.apocalypse.careunite.events.echo_events;

import net.apocalypse.careunite.core.Echo;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;

import net.apocalypse.careunite.network.CaerulaArborModVariables;

import net.apocalypse.careunite.init.CaerulaArborModMobEffects;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;

@Mod.EventBusSubscriber
public class OnEchoHealFuncEvents {
	@SubscribeEvent
	public static void onEntityHealed(LivingHealEvent event) {
		LivingEntity entity = event.getEntity();
		Level world = entity.level();
		float amount = event.getAmount();
		float newAmount = amount;
        double migEvo = 0;
		if (entity instanceof Player && Echo.FIGHT.ratio(entity) != 0) {
			migEvo = CaerulaArborModVariables.MapVariables.get(world).strategy_migration;
			if (migEvo >= 3) {
                newAmount = (float) (newAmount * 0.15);
			} else {
                newAmount = (float) (newAmount * 0.3);
			}
		}
		if (entity.hasEffect(CaerulaArborModMobEffects.SEABORN_DECREASE.get())) {
			newAmount *= 0.5F;
		} 
		if (newAmount < amount){
			event.setAmount(newAmount);
		}
	}

}