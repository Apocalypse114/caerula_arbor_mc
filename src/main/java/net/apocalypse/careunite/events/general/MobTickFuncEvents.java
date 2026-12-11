package net.apocalypse.careunite.events.general;

import net.apocalypse.careunite.procedures.IsSeabornBossProcedure;
import com.susen36.babel.init.BabelEntityTypeTags;
import net.apocalypse.careunite.core.Echo;
import net.apocalypse.careunite.core.SpecialEvolution;
import net.apocalypse.careunite.core.WorldEvolution;
import net.apocalypse.careunite.entity.AbsorberLimbEntity;
import net.apocalypse.careunite.entity.LastKnightAndHorseEntity;
import net.apocalypse.careunite.entity.seaborn.MartusEntity;
import net.apocalypse.careunite.entity.TheLastKnightEntity;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;
import net.apocalypse.careunite.init.CaerulaArborModEntityTypeTags;
import net.apocalypse.careunite.init.CaerulaArborModGameRules;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.procedures.AddLivingBarrierProcedure;
import net.apocalypse.careunite.procedures.IsSameTeamProcedure;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;
import java.util.List;

@Mod.EventBusSubscriber
public class MobTickFuncEvents {
	@SubscribeEvent
	public static void onEntityTick(LivingEvent.LivingTickEvent event) {
		execute(event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getEntity());
	}

    private static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
        double amplifi = 0;
        double pnt = 0;
        if (entity != null && entity.getType().is(BabelEntityTypeTags.SEABORN)) {
            if (entity != null) {
                Entity enemy = entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                if (enemy == null || !enemy.isAlive()) {
                    if (!entity.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:is_humanside")))) {
                        if (entity instanceof Monster entity1) {
                            if (entity.tickCount % 40 == 5) {
                                Vec3 _center1 = new Vec3(x, y, z);
                                List<Mob> _entfound1 = world.getEntitiesOfClass(Mob.class, new AABB(_center1, _center1).inflate(48 / 2d), e1 -> true)
                                        .stream().sorted(Comparator.comparingDouble(_entcnd1 -> _entcnd1.distanceToSqr(_center1))).toList();
                                for (Mob entityiterator1 : _entfound1) {
                                    if (IsSameTeamProcedure.execute(entity, entityiterator1)) {
                                        continue;
                                    }
                                    if (entityiterator1.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:hunters")))) {
                                        entity1.setTarget(entityiterator1);
                                    } else if (entityiterator1.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:inquisition")))) {
                                        entity1.setTarget(entityiterator1);
                                    } else if (entityiterator1 instanceof TheLastKnightEntity) {
                                        entity1.setTarget(entityiterator1);
                                    } else if (entityiterator1 instanceof LastKnightAndHorseEntity) {
                                        entity1.setTarget(entityiterator1);
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (CaerulaArborModVariables.MapVariables.get(world).strategy_subsisting >= 3) {
				if (!(entity instanceof LivingEntity _livEnt0 && _livEnt0.hasEffect(MobEffects.DAMAGE_RESISTANCE))) {
					if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
						_entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 9999, (int) (CaerulaArborModVariables.MapVariables.get(world).strategy_subsisting - 3)));
				}
			}
			if (!(entity instanceof LivingEntity _livEnt2 && _livEnt2.hasEffect(CaerulaArborModMobEffects.POWER_OF_ANCHOR.get()))) {
				if (CaerulaArborModVariables.MapVariables.get(world).strategy_silence > 0) {
					if (CaerulaArborModVariables.MapVariables.get(world).strategy_silence >= 3) {
						if (!(entity instanceof LivingEntity _livEnt3 && _livEnt3.hasEffect(CaerulaArborModMobEffects.BOOST_OF_SILENCE.get()))) {
							if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
								_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.BOOST_OF_SILENCE.get(), 9999, (int) (CaerulaArborModVariables.MapVariables.get(world).strategy_silence - 1)));
						}
						if (!(entity instanceof LivingEntity _livEnt5 && _livEnt5.hasEffect(CaerulaArborModMobEffects.STRENGTH_OF_CROWD.get())) && entity.tickCount % 10 == 0) {
							amplifi = -1;
							if (CaerulaArborModVariables.MapVariables.get(world).strategy_silence >= 4) {
                                final Vec3 _center = new Vec3(x, y, z);
                                List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(48 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center)))
                                        .toList();
                                for (Entity entityiterator : _entfound) {
                                    if (!(entityiterator == entity)) {
                                        if (entityiterator != null && entityiterator.getType().is(BabelEntityTypeTags.SEABORN)) {
                                            amplifi = amplifi + 2;
                                        }
                                    }
                                    if (amplifi > 29) {
                                        amplifi = 29;
                                        break;
                                    }
                                }
                            } else {
                                final Vec3 _center = new Vec3(x, y, z);
                                List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(32 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center)))
                                        .toList();
                                for (Entity entityiterator : _entfound) {
                                    if (!(entityiterator == entity)) {
                                        if (entityiterator != null && entityiterator.getType().is(BabelEntityTypeTags.SEABORN)) {
                                            amplifi = amplifi + 1;
                                        }
                                    }
                                    if (amplifi > 9) {
                                        amplifi = 9;
                                        break;
                                    }
                                }
                            }
							if (amplifi >= 0) {
								if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
									_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.STRENGTH_OF_CROWD.get(), 20, (int) amplifi, false, false));
							}
						}
					} else {
						if ((entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) < (entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 0.5) {
							if (!(entity instanceof LivingEntity _livEnt14 && _livEnt14.hasEffect(CaerulaArborModMobEffects.BOOST_OF_SILENCE.get()))) {
								if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
									_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.BOOST_OF_SILENCE.get(), 9999, (int) (CaerulaArborModVariables.MapVariables.get(world).strategy_silence - 1)));
							}
						} else {
							if (entity instanceof LivingEntity _entity)
								_entity.removeEffect(CaerulaArborModMobEffects.BOOST_OF_SILENCE.get());
						}
						if (entity instanceof LivingEntity _entity)
							_entity.removeEffect(CaerulaArborModMobEffects.STRENGTH_OF_CROWD.get());
					}
					if (!(entity instanceof LivingEntity _livEnt18 && _livEnt18.hasEffect(MobEffects.REGENERATION)) && !(entity instanceof MartusEntity)) {
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 9999, (int) (CaerulaArborModVariables.MapVariables.get(world).strategy_silence - 1)));
					}
					if (entity instanceof Mob _mobEnt21 && _mobEnt21.isAggressive()) {
						if (!_mobEnt21.hasEffect(CaerulaArborModMobEffects.MOVE_FASTER.get())) {
							if (!_mobEnt21.level().isClientSide())
								_mobEnt21.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.MOVE_FASTER.get(), 9999, (int) (CaerulaArborModVariables.MapVariables.get(world).strategy_silence - 1)));
						}
					} else {
						if (entity instanceof LivingEntity _entity)
							_entity.removeEffect(CaerulaArborModMobEffects.MOVE_FASTER.get());
					}
				}
			}
			if (world.getLevelData().getGameRules().getBoolean(CaerulaArborModGameRules.NATURAL_EVOLUTION)) {
				if (entity.tickCount % 10 == 0 && !entity.getType().is(CaerulaArborModEntityTypeTags.OCEAN_PET)) {
					if (Math.random() < 0.16 && !world.getEntitiesOfClass(Player.class, AABB.ofSize(new Vec3(x, y, z), 64, 64, 64), e -> true).isEmpty()) {
						if (!world.isClientSide()) {
							pnt = Mth.nextDouble(RandomSource.create(), 0, 0.01);
							CaerulaArborModVariables.MapVariables.get(world).evo_point_migration = CaerulaArborModVariables.MapVariables.get(world).evo_point_migration + pnt * Math
									.max(CaerulaArborModVariables.MapVariables.get(world).strategy_subsisting + CaerulaArborModVariables.MapVariables.get(world).strategy_grow + CaerulaArborModVariables.MapVariables.get(world).strategy_breed, 1);
							CaerulaArborModVariables.MapVariables.get(world).syncData(world);
							WorldEvolution.MIGRATION.update(world);
							SpecialEvolution.SILENCE.addPoints(world, pnt);
							SpecialEvolution.SUBLIMATION.addPoints(world, SpecialEvolution.pointsAtHeight(entity, pnt));
						}
					}
				}
			}
			if (entity.isAlive()) {
                if (entity != null) {
                    double subl = 0;
                    double subs = 0;
                    double finalSubs = 0;
                    double notHurtTick = 0;
                    double migra = 0;
                    double finalMigra = 0;
                    double maxHealth = 0;
                    boolean isElite = false;
                    boolean isTiny = false;
                    if (!IsSeabornBossProcedure.execute(entity)) {
                        if (!world.isClientSide()) {
                            subl = CaerulaArborModVariables.MapVariables.get(world).strategy_sublimation;
                            subs = CaerulaArborModVariables.MapVariables.get(world).strategy_subsisting;
                            migra = CaerulaArborModVariables.MapVariables.get(world).strategy_migration;
                            finalSubs = Math.min(subs, subl);
                            finalMigra = Math.min(migra, subl);
                            notHurtTick = entity.tickCount - entity.getPersistentData().getDouble("caerula.lastHurtByTime");
                            maxHealth = entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1;
                            if (notHurtTick >= 220 - 20 * finalSubs) {
                                if (finalSubs > 0) {
                                    if (!(entity instanceof AbsorberLimbEntity)) {
                                        if(entity instanceof LivingEntity living){
                                            living.heal((float) (maxHealth * finalSubs * 0.01 * 0.05));
                                        }
                                    }
                                    if (notHurtTick == 220 - 20 * finalSubs) {
                                        if (finalSubs == 3) {
                                            if (entity instanceof LivingEntity _livingEntity7 && _livingEntity7.getAttributes().hasAttribute(CaerulaArborModAttributes.LAYERED_BARRIER.get()))
                                                _livingEntity7.getAttribute(CaerulaArborModAttributes.LAYERED_BARRIER.get())
                                                        .setBaseValue(Math.max(entity instanceof LivingEntity _livingEntity6 && _livingEntity6.getAttributes().hasAttribute(CaerulaArborModAttributes.LAYERED_BARRIER.get())
                                                                ? _livingEntity6.getAttribute(CaerulaArborModAttributes.LAYERED_BARRIER.get()).getBaseValue()
                                                                : 0, 1));
                                        } else if (finalSubs == 4) {
                                            if (entity instanceof LivingEntity _livingEntity9 && _livingEntity9.getAttributes().hasAttribute(CaerulaArborModAttributes.LAYERED_BARRIER.get()))
                                                _livingEntity9.getAttribute(CaerulaArborModAttributes.LAYERED_BARRIER.get())
                                                        .setBaseValue(Math.max(entity instanceof LivingEntity _livingEntity8 && _livingEntity8.getAttributes().hasAttribute(CaerulaArborModAttributes.LAYERED_BARRIER.get())
                                                                ? _livingEntity8.getAttribute(CaerulaArborModAttributes.LAYERED_BARRIER.get()).getBaseValue()
                                                                : 0, 2));
                                        }
                                    }
                                }
                                if (finalMigra > 0) {
                                    if ((entity instanceof LivingEntity _livingEntity10 && _livingEntity10.getAttributes().hasAttribute(CaerulaArborModAttributes.LIVING_BARRIER.get())
                                            ? _livingEntity10.getAttribute(CaerulaArborModAttributes.LIVING_BARRIER.get()).getBaseValue()
                                            : 0) < maxHealth * 2) {
                                        AddLivingBarrierProcedure.execute(entity, maxHealth * (0.01 + 0.005 * finalMigra) * 0.05);
                                    }
                                }
                            }
                            if (!entity.getPersistentData().getBoolean("sublimationBlessed") && finalMigra >= 3 && (entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) < maxHealth * 0.3) {
                                isElite = entity.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanelite")));
                                isTiny = entity.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:tiny_seaborn")));
                                entity.getPersistentData().putBoolean("sublimationBlessed", true);
                                if (!isTiny) {
                                    if (finalMigra == 3) {
                                        if (isElite) {
                                            if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.IMMORTAL.get(), 100, 0, false, false));
                                        } else {
                                            if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.IMMORTAL.get(), 60, 0, false, false));
                                        }
                                    } else if (finalMigra == 4) {
                                        if (isElite) {
                                            if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.IMMORTAL.get(), 200, 0, false, false));
                                        } else {
                                            if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.IMMORTAL.get(), 100, 0, false, false));
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
		}
		if (entity.tickCount % 10 == 0) {
            if (entity == null)
                return;
            Entity enemy = null;
            double migEvo = 0;
            enemy = entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
            if (enemy instanceof Player) {
                if (Echo.EXPLORE.ratio(enemy) != 0) {
                    migEvo = CaerulaArborModVariables.MapVariables.get(world).strategy_migration;
                    if (migEvo >= 3) {
LivingEntity _entity = (LivingEntity) entity;
if (!_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_KNOCKACK_RESISTANVCE.get(), 40, 1, false, false));
                    } else {
LivingEntity _entity = (LivingEntity) entity;
if (!_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_KNOCKACK_RESISTANVCE.get(), 40, 0, false, false));
                    }
                }
                if (Echo.CROWD.ratio(enemy) != 0) {
                    migEvo = CaerulaArborModVariables.MapVariables.get(world).evo_point_breed;
                    if (migEvo >= 3) {
LivingEntity _entity = (LivingEntity) entity;
if (!_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ECHO_CROWD.get(), 40, 2, false, false));
                    } else {
LivingEntity _entity = (LivingEntity) entity;
if (!_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ECHO_CROWD.get(), 40, 1, false, false));
                    }
                }
            }
        }
	}
}