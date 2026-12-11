package net.apocalypse.careunite.events.player;

import com.susen36.babel.util.EPUtils;
import net.apocalypse.careunite.core.PlayerEvolution;
import net.apocalypse.careunite.core.PlayerEvolution.Nexus;
import net.apocalypse.careunite.core.PlayerEvolution.Node;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.procedures.GiveLessArmorProcedure;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class PlayerEvoHitFuncEvents {
	@SubscribeEvent
	public static void onEntityAttacked(LivingHurtEvent event) {
		if (event != null && event.getEntity() != null) {
			modifyOutgoingDamage(event, event.getSource(), event.getEntity(), event.getSource().getEntity(), event.getAmount());
		}
	}

	private static void modifyOutgoingDamage(LivingHurtEvent event, DamageSource damagesource, Entity entity, Entity sourceentity, double amount) {
		if (damagesource == null || entity == null || sourceentity == null)
			return;
		boolean isIndirect = false;
		double rate = 0;
		double e = 0;
		double finalValue = 0;
		double lll = 0;
		if (sourceentity instanceof Player && PlayerEvolution.canEvolve(sourceentity) && entity instanceof LivingEntity living) {
			rate = 1;
			e = Node.DAMAGE.level(sourceentity);
			isIndirect = damagesource.isIndirect();
			if (e >= 1 && !isIndirect) {
				rate = 1.2;
			}
			if (e >= 2 && isIndirect) {
				rate = 1.2;
			}
			if (e >= 3 && !isIndirect) {
				rate = 1.6;
			}
			if (e >= 4 && isIndirect) {
				rate = 1.6;
			}
			if (rate > 1) {
				finalValue = amount * rate;
			}
			if (entity instanceof LivingEntity _livEnt2 && _livEnt2.hasEffect(CaerulaArborModMobEffects.UNDER_BREAK.get())) {
				e = Node.WORSE_BREAK.level(sourceentity);
				if (e >= 4) {
					rate = 2.4;
				} else if (e >= 3) {
					rate = 1.9;
				} else if (e >= 2) {
					rate = 1.5;
				} else if (e >= 1) {
					rate = 1.2;
				}
				if (rate > 1) {
					finalValue = finalValue * rate;
				}
			}
			e = Node.LESS_ARMOR.level(sourceentity);
			if (e > 0) {
				if (e >= 4) {
					rate = 1.4;
					lll = 23;
				} else if (e >= 3) {
					rate = 1.15;
					lll = 23;
				} else if (e >= 2) {
					rate = 1;
					lll = 17;
				} else if (e >= 1) {
					rate = 1;
					lll = 17;
				}
				for (int index0 = 0; index0 < (int) e; index0++) {
					GiveLessArmorProcedure.execute(entity, lll);
				}
				if (EPUtils.isCorrosionBursting(living)) {
					if (rate > 1) {
						finalValue = finalValue * rate;
					}
				}
			}
			if (Nexus.PERC_DAMAGE.isSelected(sourceentity)) {
                double result = 0;
                double hitTime = 0;
                double perc = 0;
                hitTime = sourceentity.getPersistentData().getDouble("playerEvoHitTime");
                if (entity == ((sourceentity instanceof LivingEntity _entity) ? _entity.getLastHurtMob() : null)) {
                    perc = Math.min((int) ((hitTime - 1) / 2) * 0.005, 0.25);
                    sourceentity.getPersistentData().putDouble("playerEvoHitTime", (hitTime + 1));
                    result = perc * (entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1);
                } else {
                    sourceentity.getPersistentData().putDouble("playerEvoHitTime", 0);
                }
                finalValue = Math.min(Math.max(result, finalValue), finalValue * 32);
			}
			if (finalValue > amount) {
				event.setAmount((float) finalValue);
			}
		}
	}
}