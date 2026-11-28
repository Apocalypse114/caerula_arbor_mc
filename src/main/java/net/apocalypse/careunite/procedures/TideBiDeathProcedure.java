package net.apocalypse.careunite.procedures;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.core.EnemyTargets;
import net.apocalypse.careunite.entity.TellerShotEntity;
import net.apocalypse.careunite.entity.TideBishopEntity;
import net.apocalypse.careunite.entity.TideDeathrepellerEntity;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Comparator;
import java.util.List;

public class TideBiDeathProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
		boolean keepup = false;
		Entity nearest = null;
		if (entity instanceof LivingEntity _livEnt0 && _livEnt0.hasEffect(CaerulaArborModMobEffects.FAKE_DEATH.get())) {
			keepup = true;
			if (entity instanceof TideDeathrepellerEntity) {
				nearest = world.getEntitiesOfClass(TideBishopEntity.class, AABB.ofSize(new Vec3(x, y, z), 128, 128, 128), e -> true).stream().sorted(new Object() {
					Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
						return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
					}
				}.compareDistOf(x, y, z)).findFirst().orElse(null);
			}
			if (entity instanceof TideBishopEntity) {
				keepup = true;
				nearest = world.getEntitiesOfClass(TideDeathrepellerEntity.class, AABB.ofSize(new Vec3(x, y, z), 128, 128, 128), e -> true).stream().sorted(new Object() {
					Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
						return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
					}
				}.compareDistOf(x, y, z)).findFirst().orElse(null);
			}
			if (nearest == null) {
				keepup = false;
			} else {
                LivingEntity _livEnt6 = (LivingEntity) nearest;
                if (_livEnt6.hasEffect(CaerulaArborModMobEffects.FAKE_DEATH.get())) {
                    keepup = false;
                }
            }
			if (!keepup) {
				if (entity instanceof LivingEntity _entity)
					_entity.removeAllEffects();
                if (entity == null)
                    return;
                entity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:immortal_punishment")))), 1000);
            }
		} else {
			if (entity instanceof TideDeathrepellerEntity livingEntity13) {
                if (entity != null) {
                    Entity enemy = null;
                    double num = 0;
                    double sklp = 0;
                    double dura = 0;
                    if (!(entity instanceof LivingEntity _livEnt0 && _livEnt0.hasEffect(CaerulaArborModMobEffects.FAKE_DEATH.get()))) {
                        sklp = entity instanceof TideDeathrepellerEntity _datEntI ? _datEntI.getEntityData().get(TideDeathrepellerEntity.DATA_skillp) : 0;
                        dura = entity instanceof TideDeathrepellerEntity _datEntI ? _datEntI.getEntityData().get(TideDeathrepellerEntity.DATA_duration) : 0;
                        if (dura > 0) {
                            if (entity instanceof TideDeathrepellerEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(TideDeathrepellerEntity.DATA_duration, (int) (dura - 1));
                        }
                        if (sklp <= 0) {
                            num = 0;
                            final Vec3 _center = new Vec3(x, y, z);
                            List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(8 / 2d), e1 -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                            for (Entity entityiterator : _entfound) {
                                if (!(entityiterator == entity) && (entityiterator instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) >= 10) {
                                    num = num + 1;
                                }
                            }
                            if (num >= 2 || (entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) < (entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 0.5) {
                                enemy = entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                                if (!(enemy == null) && entity.distanceTo(enemy) <= 4) {
                                    entity.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3((enemy.getX()), (enemy.getY()), (enemy.getZ())));
                                    if (entity instanceof TideDeathrepellerEntity) {
                                        ((TideDeathrepellerEntity) entity).setAnimation("empty");
                                    }
                                    LivingEntity _entity = (LivingEntity) entity;
                                    if (!_entity.level().isClientSide())
                                        _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 50, 0, false, false));
                                    if (entity instanceof TideDeathrepellerEntity) {
                                        ((TideDeathrepellerEntity) entity).setAnimation("animation.deathrepeller.combo");
                                    }
                                    CaerulaArborMod.queueServerWork(17, () -> {
                                        if (entity.isAlive()) {
                                            repellerChop(world, x, y, z, entity, 2);
                                        }
                                    });
                                    CaerulaArborMod.queueServerWork(23, () -> {
                                        if (entity.isAlive()) {
                                            repellerChop(world, x, y, z, entity, 2);
                                        }
                                    });
                                    CaerulaArborMod.queueServerWork(35, () -> {
                                        if (entity.isAlive()) {
                                            repellerChop(world, x, y, z, entity, 2);
                                        }
                                    });
                                    CaerulaArborMod.queueServerWork(42, () -> {
                                        if (entity.isAlive()) {
                                            repellerChop(world, x, y, z, entity, 3.5);
                                        }
                                    });
                                    if (entity instanceof TideDeathrepellerEntity _datEntSetI)
                                        _datEntSetI.getEntityData().set(TideDeathrepellerEntity.DATA_duration, 53);
                                    if (entity instanceof TideDeathrepellerEntity _datEntSetI)
                                        _datEntSetI.getEntityData().set(TideDeathrepellerEntity.DATA_skillp, 300);
                                }
                            }
                        } else {
                            if (entity instanceof TideDeathrepellerEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(TideDeathrepellerEntity.DATA_skillp, (int) (sklp - 1));
                            if (CaerulaArborModVariables.MapVariables.get(world).strategy_grow >= 3) {
                                if (entity instanceof TideDeathrepellerEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(TideDeathrepellerEntity.DATA_skillp, (int) (sklp - 2));
                            }
                        }
                    }
                }
                nearest = world.getEntitiesOfClass(TideBishopEntity.class, AABB.ofSize(new Vec3(x, y, z), 128, 128, 128), e -> true).stream().sorted(new Object() {
					Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
						return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
					}
				}.compareDistOf(x, y, z)).findFirst().orElse(null);
				if (!(nearest == null)) {
                    LivingEntity _livEnt11 = (LivingEntity) nearest;
                    if (_livEnt11.hasEffect(CaerulaArborModMobEffects.FAKE_DEATH.get())) {
                        linkBetween(world, entity, nearest);
                        if (CaerulaArborModVariables.MapVariables.get(world).strategy_silence >= 3) {
                            if (livingEntity13.getAttributes().hasAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get()))
                                livingEntity13.getAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get()).setBaseValue(40);
                        } else if (CaerulaArborModVariables.MapVariables.get(world).strategy_subsisting >= 4) {
                            if (livingEntity13.getAttributes().hasAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get()))
                                livingEntity13.getAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get()).setBaseValue(20);
                        }
                    }
                }
			}
			if (entity instanceof TideBishopEntity livingEntity20) {
				if (entity != null) {
					double sklp = 0;
					if (!(entity instanceof LivingEntity _livEnt0 && _livEnt0.hasEffect(CaerulaArborModMobEffects.FAKE_DEATH.get()))) {
						sklp = entity instanceof TideBishopEntity _datEntI ? _datEntI.getEntityData().get(TideBishopEntity.DATA_skillp) : 0;
						if (sklp <= 0) {
							if (!((entity instanceof Mob _mobEnt ? (Entity) _mobEnt.getTarget() : null) == null)) {
								if (entity instanceof TideBishopEntity) {
									((TideBishopEntity) entity).setAnimation("animation.tidebishop.cast");
								}
								LivingEntity _entity = (LivingEntity) entity;
								if (!_entity.level().isClientSide())
									_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 50, 0, false, false));
								CaerulaArborMod.queueServerWork(33, () -> {
									if (entity == null)
										return;
									Entity rep = null;
									if (entity.isAlive() && (entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) < (entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1)) {
										Entity _shootFrom = entity;
										Level projectileLevel = _shootFrom.level();
										if (!projectileLevel.isClientSide()) {
											Projectile _entityToSpawn = new Object() {
												public Projectile getArrow(Level level, Entity shooter, float damage, int knockback, byte piercing) {
													AbstractArrow entityToSpawn = new TellerShotEntity(CaerulaArborModEntities.TELLER_SHOT.get(), level);
													entityToSpawn.setOwner(shooter);
													entityToSpawn.setBaseDamage(damage);
													entityToSpawn.setKnockback(knockback);
													entityToSpawn.setSilent(true);
													entityToSpawn.setPierceLevel(piercing);
													entityToSpawn.setCritArrow(true);
													return entityToSpawn;
												}
											}.getArrow(projectileLevel, entity,
													(float) (entity instanceof LivingEntity _livingEntity3 && _livingEntity3.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity3.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0), 0, (byte) 1);
											_entityToSpawn.setPos(_shootFrom.getX(), _shootFrom.getEyeY() - 0.1, _shootFrom.getZ());
											_entityToSpawn.shoot(_shootFrom.getLookAngle().x, _shootFrom.getLookAngle().y, _shootFrom.getLookAngle().z, (float) 1.5, 0);
											projectileLevel.addFreshEntity(_entityToSpawn);
										}
										if (entity instanceof LivingEntity _entity1)
											_entity1.setHealth((float) ((entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) + (entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 0.1));
										if (world instanceof ServerLevel _level)
											_level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, (y + 1.5), z, 64, 1.5, 1.5, 1.5, 0.2);
									}
									rep = world.getEntitiesOfClass(TideDeathrepellerEntity.class, AABB.ofSize(new Vec3(x, y, z), 96, 96, 96), e1 -> true).stream().sorted(new Object() {
										Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
											return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
										}
									}.compareDistOf(x, y, z)).findFirst().orElse(null);
									if (!(rep == null) && rep.isAlive()) {
										LivingEntity _livEnt = (LivingEntity) rep;
										if (_livEnt.getHealth() < _livEnt.getMaxHealth()) {
											LivingEntity _entity1 = (LivingEntity) rep;
											_entity1.setHealth((float) (_livEnt.getHealth() + _entity1.getMaxHealth() * 0.1));
											if (world instanceof ServerLevel _level)
												_level.sendParticles(ParticleTypes.HAPPY_VILLAGER, (rep.getX()), (rep.getY() + 1.5), (rep.getZ()), 64, 1.5, 1.5, 1.5, 0.2);
										}
									}
								});
								if (entity instanceof TideBishopEntity _datEntSetI)
									_datEntSetI.getEntityData().set(TideBishopEntity.DATA_skillp, 200);
							}
						} else {
							if (entity instanceof TideBishopEntity _datEntSetI)
								_datEntSetI.getEntityData().set(TideBishopEntity.DATA_skillp, (int) (sklp - 1));
						}
					}
				}
				nearest = world.getEntitiesOfClass(TideDeathrepellerEntity.class, AABB.ofSize(new Vec3(x, y, z), 128, 128, 128), e -> true).stream().sorted(new Object() {
					Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
						return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
					}
				}.compareDistOf(x, y, z)).findFirst().orElse(null);
				if (!(nearest == null) && nearest instanceof LivingEntity _livEnt17 && _livEnt17.hasEffect(CaerulaArborModMobEffects.FAKE_DEATH.get())) {
					linkBetween(world, entity, nearest);
					if (CaerulaArborModVariables.MapVariables.get(world).strategy_silence >= 3) {
						if (livingEntity20.getAttributes().hasAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get()))
							livingEntity20.getAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get()).setBaseValue(30);
					} else if (CaerulaArborModVariables.MapVariables.get(world).strategy_subsisting >= 4) {
						if (livingEntity20.getAttributes().hasAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get()))
							livingEntity20.getAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get()).setBaseValue(15);
					}
				} else {
					if (livingEntity20.getAttributes().hasAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get()))
						livingEntity20.getAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get()).setBaseValue(0);
				}
			}
			entity.setShiftKeyDown(false);
		}
	}

	private static void linkBetween(LevelAccessor world, Entity A, Entity B) {
		if (A == null || B == null)
			return;
		double vx = 0;
		double vy = 0;
		double vz = 0;
		vx = A.getX() - B.getX();
		vy = A.getY() - B.getY();
		vz = A.getZ() - B.getZ();
		for (int index0 = 0; index0 < 40; index0++) {
			if (Math.random() < 0.1) {
				if (world instanceof ServerLevel _level)
					_level.sendParticles(ParticleTypes.DOLPHIN, (B.getX() + vx * 0.025 * index0), (B.getY() + vy * 0.025 * index0 + 1), (B.getZ() + vz * 0.025 * index0), 3, 0.1, 0.1, 0.1, 0.01);
			}
		}
	}

	private static void repellerChop(LevelAccessor world, double x, double y, double z, Entity entity, double rate) {
		if (entity == null)
			return;
        if (world instanceof Level _level) {
			if (!_level.isClientSide()) {
				_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.guardian.attack")), SoundSource.HOSTILE, 2, 1);
			} else {
				_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.guardian.attack")), SoundSource.HOSTILE, 2, 1, false);
			}
		}
        final Vec3 _center = new Vec3((x + 1.8 * entity.getLookAngle().x), (y + 1.5), (z + 1.8 * entity.getLookAngle().z));
        List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(5 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
        for (Entity entityiterator : _entfound) {
            if (EnemyTargets.forSeaborn(entityiterator, entity)) {
                entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:repeller_attack"))), entity),
                        (float) ((entity instanceof LivingEntity _livingEntity3 && _livingEntity3.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity3.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * rate));
                if (entity instanceof LivingEntity _entity)
                    _entity.setHealth((entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) + 3);
                for (int index0 = 0; index0 < 2; index0++) {
                    GiveLessArmorProcedure.execute(entityiterator, 18);
                }
            }
        }
	}
}