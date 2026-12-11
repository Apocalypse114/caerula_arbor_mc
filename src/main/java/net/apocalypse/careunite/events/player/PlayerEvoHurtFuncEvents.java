package net.apocalypse.careunite.events.player;

import net.apocalypse.careunite.core.PlayerEvolution;
import net.apocalypse.careunite.core.PlayerEvolution.Nexus;
import net.apocalypse.careunite.core.PlayerEvolution.Node;
import net.apocalypse.careunite.procedures.GetHealthPercProcedure;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class PlayerEvoHurtFuncEvents {
	@SubscribeEvent
	public static void onEntityAttacked(LivingHurtEvent event) {
		if (event != null && event.getEntity() != null) {
			reduceIncomingDamage(event, event.getSource(), event.getEntity(), event.getAmount());
		}
	}

	private static void reduceIncomingDamage(LivingHurtEvent event, DamageSource damagesource, Entity entity, double amount) {
		if (damagesource == null || entity == null)
			return;
		boolean isIndirect = false;
		double rate = 0;
		double e = 0;
		double finalAmount = 0;
		if (entity instanceof Player && PlayerEvolution.canEvolve(entity)) {
			rate = 1;
			e = Node.LESS_DAMAGE.level(entity);
			finalAmount = amount;
			isIndirect = damagesource.isIndirect();
			if (Nexus.EXPO_SHIELD.isSelected(entity)) {
				finalAmount = Math.min(32 * Math.pow(finalAmount / 32, 0.75), finalAmount);
			}
			if (e >= 1 && !isIndirect) {
				rate = 0.85;
			}
			if (e >= 2 && isIndirect) {
				rate = 0.85;
			}
			if (e >= 3 && !isIndirect) {
				rate = 0.5;
			}
			if (e >= 4 && isIndirect) {
				rate = 0.5;
			}
			if (rate < 1) {
				finalAmount = finalAmount * rate;
			}
			if (GetHealthPercProcedure.execute(entity) <= 0.5) {
				e = Node.EUNECTES.level(entity);
				if (e >= 4) {
					rate = 0.5;
				} else if (e >= 3) {
					rate = 0.3;
				} else if (e >= 2) {
					rate = 0.15;
				} else if (e >= 1) {
					rate = 0.05;
				}
				if (rate < 1) {
					finalAmount = finalAmount * rate;
				}
			}
			if (finalAmount < amount) {
				event.setAmount((float) finalAmount);
			}
		}
	}
}