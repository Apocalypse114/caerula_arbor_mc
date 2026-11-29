package net.apocalypse.careunite.events;

import net.apocalypse.careunite.entity.LargeArrowEntity;
import net.apocalypse.careunite.entity.ShotOceanArrowEntity;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;
import net.apocalypse.careunite.procedures.DeductPlayerSanityProcedure;
import net.apocalypse.careunite.procedures.GiveLessArmorProcedure;
import net.apocalypse.careunite.procedures.MortarFireExplodeProcedure;
import net.apocalypse.careunite.procedures.PullToMEProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Comparator;
import java.util.List;

@Mod.EventBusSubscriber
public class OnArrowHitEvents {
	@SubscribeEvent
	public static void onEntityAttacked(LivingHurtEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getSource(), event.getEntity(), event.getSource().getEntity(), event.getAmount());
		}
	}

    private static void execute(LevelAccessor world, double x, double y, double z, DamageSource damagesource, Entity entity, Entity sourceentity, double amount) {
		if (damagesource == null || entity == null || sourceentity == null)
			return;
		Entity arrow = null;
		double yaw = 0;
		double sine = 0;
		double cosine = 0;
		double vx = 0;
		double vz = 0;
		double lll = 0;
		arrow = damagesource.getDirectEntity();
		if (arrow instanceof Arrow || arrow instanceof ShotOceanArrowEntity || arrow instanceof LargeArrowEntity) {
			if (arrow.getPersistentData().getBoolean("ComplexChitin")) {
				DeductPlayerSanityProcedure.execute(entity, amount * 0.2);
				for (int index0 = 0; index0 < 3; index0++) {
					yaw = Mth.nextInt(RandomSource.create(), -30, 30);
					sine = Math.sin(Math.toRadians(yaw));
					cosine = Math.cos(Math.toRadians(yaw));
					vx = arrow.getDeltaMovement().x();
					vz = arrow.getDeltaMovement().z();
					if (world instanceof ServerLevel projectileLevel) {
						Projectile _entityToSpawn = new Object() {
							public Projectile getArrow(Level level, Entity shooter, float damage, int knockback, byte piercing) {
								AbstractArrow entityToSpawn = new Arrow(EntityType.ARROW, level);
								entityToSpawn.setOwner(shooter);
								entityToSpawn.setBaseDamage(damage);
								entityToSpawn.setKnockback(knockback);
								entityToSpawn.setPierceLevel(piercing);
								entityToSpawn.setCritArrow(true);
								entityToSpawn.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
								return entityToSpawn;
							}
						}.getArrow(projectileLevel, (damagesource.getEntity()), (float) (amount * 0.64), 0, (byte) 1);
						_entityToSpawn.setPos(x, (arrow.getY()), z);
						_entityToSpawn.shoot((vx * cosine + vz * sine), (arrow.getDeltaMovement().y()), (vz * cosine - vx * sine), (float) 1.5, (float) 0.05);
						projectileLevel.addFreshEntity(_entityToSpawn);
					}
				}
			}
			lll = arrow.getPersistentData().getDouble("TrailriteLink");
			if (lll > 0) {
				if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
					_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.COOLDOWN_SINAL.get(), 20, 0, false, false));
                Entity entity1 = damagesource.getEntity();
                if (arrow != null && entity1 != null) {
                    Entity recentAttacker = null;
                    Entity recentVictim = null;
                    double arrowDamage = amount;
                    if (arrow instanceof AbstractArrow) {
                        AbstractArrow absArrow = (AbstractArrow) arrow;
                        arrowDamage = absArrow.getBaseDamage();
                    }
                    if (!(lll <= 0)) {
                        final Vec3 _center = new Vec3(x, entity.getY(), z);
                        List<LivingEntity> _entfound = world.getEntitiesOfClass(LivingEntity.class, new AABB(_center, _center).inflate(12d), e -> e != entity1)
                                .stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                        for (LivingEntity entityiterator : _entfound) {
                            if (entityiterator.hasEffect(CaerulaArborModMobEffects.COOLDOWN_SINAL.get())) {
                                continue;
                            }
                            if (!(entityiterator instanceof Monster)
                                    && (entity1 instanceof LivingEntity living)
                                    && (entityiterator instanceof Mob m3)) {
                                recentVictim = living.getLastHurtMob();
                                recentAttacker = living.getLastHurtByMob();
                                if (!(m3.getTarget() == entity1 || entityiterator == recentVictim || entityiterator == recentAttacker)) {
                                    continue;
                                }
                            }
                            if (world instanceof ServerLevel projectileLevel) {
                                AbstractArrow entityToSpawn = new Arrow(EntityType.ARROW, projectileLevel);
                                entityToSpawn.setOwner(entity1);
                                entityToSpawn.setBaseDamage((float) arrowDamage);
                                entityToSpawn.setKnockback(0);
                                entityToSpawn.setCritArrow(true);
                                Projectile _entityToSpawn = entityToSpawn;
                                _entityToSpawn.setPos(x, arrow.getY(), z);
                                _entityToSpawn.shoot(
                                        entityiterator.getX() - x,
                                        entityiterator.getY() + entityiterator.getBbHeight() * 0.9 - arrow.getY(),
                                        entityiterator.getZ() - z, 2.75f, 0);
                                _entityToSpawn.getPersistentData().putDouble("TrailriteLink", lll - 1);
                                projectileLevel.addFreshEntity(_entityToSpawn);
                                break;
                            }
                        }
                    }
                }
                if (lll > 4) {
					if (world instanceof ServerLevel _level)
						_level.sendParticles(CaerulaArborModParticleTypes.MOIST_BOOM.get(), x, (y + 0.5), z, 2, 0.1, 0.1, 0.1, 0.1);
					DeductPlayerSanityProcedure.execute(entity, amount * 0.25);
					GiveLessArmorProcedure.execute(entity, 16);
				}
			}
			if (damagesource.is(DamageTypes.ARROW)) {
				if (arrow.getPersistentData().getBoolean("ComplexChitinCB")) {
					if (arrow.getPersistentData().getBoolean("ComplexChitinCB_ocean")) {
						complChitinArrowRanged(world, x, y, z, entity, arrow, sourceentity, amount, 4);
					} else {
						complChitinArrowRanged(world, x, y, z, entity, arrow, sourceentity, amount, 2.5);
					}
					entity.invulnerableTime = 0;
				}
				if (arrow.getPersistentData().getBoolean("TrailriteCB")) {
					if (arrow.getPersistentData().getBoolean("TrailriteCB_alloy")) {
						if (arrow.getPersistentData().getBoolean("TrailriteCB_ew")) {
							MortarFireExplodeProcedure.execute(world, x, y, z, sourceentity, 12, 2, 2);
						}
                        if (entity != null && arrow != null && sourceentity != null) {
                            double damage = 0;
                            double r = 0;
                            double h = 0;
                            double d = 0;
                            double angle = 0;
                            double tx = 0;
                            double tz = 0;
                            double ty = 0;
                            double h1 = 0;
                            double d1 = 0;
                            r = 7;
                            damage = amount;
                            if (world instanceof Level _level) {
                                if (!_level.isClientSide()) {
                                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:crossbow_super_hit")), SoundSource.PLAYERS, 2, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
                                } else {
                                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:crossbow_super_hit")), SoundSource.PLAYERS, 2, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
                                }
                            }
                            final Vec3 _center = new Vec3(x, y, z);
                            List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate((4 * r) / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                            for (Entity entityiterator : _entfound) {
                                if (!(entityiterator instanceof LivingEntity)) {
                                    continue;
                                }
                                if (!(entityiterator instanceof Monster)) {
                                    if (!((entityiterator instanceof Mob _mobEnt ? (Entity) _mobEnt.getTarget() : null) == sourceentity)) {
                                        continue;
                                    }
                                }
                                if (entityiterator instanceof TamableAnimal _tamEnt ? _tamEnt.isTame() : false) {
                                    continue;
                                }
                                if (entityiterator == sourceentity) {
                                    continue;
                                }
                                if (entityiterator == entity) {
                                    continue;
                                }
                                if (entity.distanceTo(entityiterator) <= 2 * r) {
                                    if (entity.distanceTo(entityiterator) <= r) {
                                        entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:hand_firework"))),
                                                arrow, sourceentity), (float) damage);
                                        DeductPlayerSanityProcedure.execute(entityiterator, 0.1 * damage);
                                    } else {
                                        PullToMEProcedure.execute(entityiterator, entity);
                                    }
                                }
                            }
                            d = 2 * r;
                            h = Math.toRadians(Mth.nextInt(RandomSource.create(), -10, 0));
                            h1 = Math.toRadians(Mth.nextInt(RandomSource.create(), 0, 5));
                            for (int index0 = 0; index0 < 120; index0++) {
                                angle = Math.toRadians(index0 * 3);
                                d1 = d * Math.sin(angle);
                                tx = x + d1 * Math.cos(h);
                                ty = y + 0.5 + d1 * Math.sin(h);
                                tz = z + d * Math.cos(angle);
                                if (world instanceof ServerLevel _level)
                                    _level.sendParticles(CaerulaArborModParticleTypes.NERVOUS_IMPAIRMENT.get(), tx, ty, tz, 2, 0, 0, 0, 0.1);
                                d1 = r * Math.sin(angle);
                                tx = x + d1 * Math.cos(h1);
                                ty = y + 0.5 + d1 * Math.sin(h1);
                                tz = z + r * Math.cos(angle);
                                if (world instanceof ServerLevel _level)
                                    _level.sendParticles(CaerulaArborModParticleTypes.NERVOUS_IMPAIRMENT.get(), tx, ty, tz, 1, 0, 0, 0, 0.1);
                            }
                        }
                        if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ROCK_BREAK.get(), 80, 0, false, false));
					} else if (arrow.getPersistentData().getBoolean("TrailriteCB_ocean")) {
						complChitinArrowRanged(world, x, y, z, entity, arrow, sourceentity, amount, 5);
					} else {
						complChitinArrowRanged(world, x, y, z, entity, arrow, sourceentity, amount, 2.75);
					}
					entity.invulnerableTime = 0;
				}
			}
		}
	}

	private static void complChitinArrowRanged(LevelAccessor world, double x, double y, double z, Entity entity, Entity immediatesourceentity, Entity sourceentity, double amount, double range) {
		if (entity == null || immediatesourceentity == null || sourceentity == null)
			return;
        double damage = 0;
		double r = 0;
		double h = 0;
		double d = 0;
		double angle = 0;
		double tx = 0;
		double tz = 0;
		double ty = 0;
		double h1 = 0;
		double d1 = 0;
		r = range;
        damage = amount;
		if (world instanceof Level _level) {
			if (!_level.isClientSide()) {
				_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:crossbow_super_hit")), SoundSource.PLAYERS, 2, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
			} else {
				_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:crossbow_super_hit")), SoundSource.PLAYERS, 2, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
			}
		}
        final Vec3 _center = new Vec3(x, y, z);
        List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate((4 * r) / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
        for (Entity entityiterator : _entfound) {
            if (!(entityiterator instanceof LivingEntity)) {
                continue;
            }
            if (!(entityiterator instanceof Monster)) {
                if (!((entityiterator instanceof Mob _mobEnt ? (Entity) _mobEnt.getTarget() : null) == sourceentity)) {
                    continue;
                }
            }
            if (entityiterator instanceof TamableAnimal _tamEnt ? _tamEnt.isTame() : false) {
                continue;
            }
            if (entityiterator == sourceentity) {
                continue;
            }
            if (entityiterator == entity) {
                continue;
            }
            if (entity.distanceTo(entityiterator) <= 2 * r) {
                if (entity.distanceTo(entityiterator) <= r) {
                    entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:hand_firework"))),
                            immediatesourceentity, sourceentity), (float) damage);
                    DeductPlayerSanityProcedure.execute(entityiterator, 0.2 * damage);
                } else {
                    PullToMEProcedure.execute(entityiterator, entity);
                }
            }
        }
        d = 2 * r;
		h = Math.toRadians(Mth.nextInt(RandomSource.create(), 0, 15));
		h1 = Math.toRadians(Mth.nextInt(RandomSource.create(), -8, 0));
		for (int index0 = 0; index0 < 120; index0++) {
			angle = Math.toRadians(index0 * 3);
			d1 = d * Math.sin(angle);
			tx = x + d1 * Math.cos(h);
			ty = y + 0.5 + d1 * Math.sin(h);
			tz = z + d * Math.cos(angle);
			if (world instanceof ServerLevel _level)
				_level.sendParticles(ParticleTypes.FIREWORK, tx, ty, tz, 2, 0, 0, 0, 0.1);
			d1 = r * Math.sin(angle);
			tx = x + d1 * Math.cos(h1);
			ty = y + 0.5 + d1 * Math.sin(h1);
			tz = z + r * Math.cos(angle);
			if (world instanceof ServerLevel _level)
				_level.sendParticles(ParticleTypes.FIREWORK, tx, ty, tz, 1, 0, 0, 0, 0.1);
		}
	}
}
