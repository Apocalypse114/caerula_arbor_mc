package net.apocalypse.careunite.events;

import net.apocalypse.careunite.core.PlayerEvolution;
import net.apocalypse.careunite.core.PlayerEvolution.Nexus;
import net.apocalypse.careunite.core.PlayerEvolution.Node;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.procedures.GetHealthPercProcedure;
import net.apocalypse.careunite.procedures.HasDisoProcedure;
import net.apocalypse.careunite.procedures.RevivesPlayerLightsProcedure;
import net.apocalypse.careunite.procedures.RevivesPlayerSanityProcedure;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class PlayerEvolutionTickFUncEvents {
	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			applyEvolutionEffects(event.player);
		}
	}

	private static void applyEvolutionEffects(Entity entity) {
		if (entity == null)
			return;
		double addDef = 0;
		double tickCount = 0;
		boolean lowerHealth = false;
		if (PlayerEvolution.canEvolve(entity)) {
			tickCount = entity.tickCount;
			if (Nexus.NO_REJECTION.isSelected(entity)) {
				if (HasDisoProcedure.execute(entity)) {
                    double _setval = -1;
                    entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                        capability.disoclusion = _setval;
                        capability.syncPlayerVariables(entity);
                    });
                }
			}
			if (Nexus.REG_SANITY.isSelected(entity)) {
				RevivesPlayerSanityProcedure.execute(entity, 1);
			}
			if (tickCount % 10 == 0) {
				if (Nexus.REG_LIGHTS.isSelected(entity)) {
					RevivesPlayerLightsProcedure.execute(entity, 0.1);
				}
				addDef = Node.DEFENSE.level(entity);
				if (addDef > 0) {
					if (addDef == 1) {
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_DEF_TINY.get(), 20, 0, false, false));
					} else if (addDef == 2) {
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_DEF_TINY.get(), 20, 2, false, false));
					} else if (addDef == 3) {
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_DEF_TINY.get(), 20, 5, false, false));
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_DEF_PERCLY_TINY.get(), 20, 2, false, false));
					} else if (addDef == 4) {
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_DEF_TINY.get(), 20, 9, false, false));
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_DEF_PERCLY_TINY.get(), 20, 7, false, false));
					}
				}
				addDef = Node.RESISTANCE.level(entity);
				if (addDef > 0) {
					if (addDef == 1) {
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_RESIS_TINY.get(), 20, 0, false, false));
					} else if (addDef == 2) {
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_RESIS_TINY.get(), 20, 2, false, false));
					} else if (addDef == 3) {
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_RESIS_TINY.get(), 20, 5, false, false));
					} else if (addDef == 4) {
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_RESIS_TINY.get(), 20, 9, false, false));
					}
				}
				addDef = Node.SPEED.level(entity);
				if (addDef > 0) {
					if (addDef == 1) {
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_ATTACK_SPEED_TINY.get(), 20, 0, false, false));
					} else if (addDef == 2) {
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_ATTACK_SPEED_TINY.get(), 20, 2, false, false));
					} else if (addDef == 3) {
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_ATTACK_SPEED_TINY.get(), 20, 5, false, false));
					} else if (addDef == 4) {
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_ATTACK_SPEED_TINY.get(), 20, 9, false, false));
					}
				}
				addDef = Node.SANITY.level(entity);
				if (addDef > 0) {
					if (addDef == 1) {
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.REDUCE_SANITY_MODIFIER.get(), 20, 0, false, false));
					} else if (addDef == 2) {
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.REDUCE_SANITY_MODIFIER.get(), 20, 2, false, false));
					} else if (addDef == 3) {
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.REDUCE_SANITY_MODIFIER.get(), 20, 5, false, false));
					} else if (addDef == 4) {
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.REDUCE_SANITY_MODIFIER.get(), 20, 9, false, false));
					}
				}
				addDef = Node.DODGE.level(entity);
				lowerHealth = GetHealthPercProcedure.execute(entity) <= 0.5;
				if (addDef > 0) {
					if (addDef == 1) {
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_MISS_RATE.get(), 20, 2, false, false));
					} else if (addDef == 2) {
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_MISS_RATE.get(), 20, 7, false, false));
					} else if (addDef == 3) {
						if (lowerHealth) {
							if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
								_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_MISS_RATE.get(), 20, 22, false, false));
						} else {
							if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
								_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_MISS_RATE.get(), 20, 14, false, false));
						}
					} else if (addDef == 4) {
						if (lowerHealth) {
							if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
								_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_MISS_RATE.get(), 20, 41, false, false));
						} else {
							if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
								_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_MISS_RATE.get(), 20, 23, false, false));
						}
					}
				}
				addDef = Node.EUNECTES.level(entity);
				if (addDef > 0) {
					if (!lowerHealth) {
						if (addDef == 1) {
							if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
								_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_DAMAGE_TINY.get(), 20, 0, false, false));
						} else if (addDef == 2) {
							if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
								_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_DAMAGE_TINY.get(), 20, 2, false, false));
						} else if (addDef == 3) {
							if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
								_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_DAMAGE_TINY.get(), 20, 5, false, false));
						} else if (addDef == 4) {
							if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
								_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_DAMAGE_TINY.get(), 20, 9, false, false));
						}
					}
				}
			}
		}
	}
}