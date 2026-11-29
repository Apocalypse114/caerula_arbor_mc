package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.core.EnemyTargets;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;

import net.apocalypse.careunite.entity.UlpiansEntity;
import net.apocalypse.careunite.entity.SpecterEntity;
import net.apocalypse.careunite.entity.SkadiEntity;
import net.apocalypse.careunite.entity.GladiiaEntity;
import net.apocalypse.careunite.CaerulaArborMod;

import java.util.Comparator;
import java.util.List;

public class AbyssalHunterDoHurtTargetProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
		if (entity == null || sourceentity == null)
			return;
        if (sourceentity instanceof SkadiEntity livingEntity4) {
			CaerulaArborMod.queueServerWork(14, () -> {
				if (sourceentity.isAlive()) {
					if (sourceentity.distanceTo(entity) <= 3.5) {
						if (world instanceof Level _level) {
							if (!_level.isClientSide()) {
								_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:skadi_attack")), SoundSource.HOSTILE, 5, 1);
							} else {
								_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:skadi_attack")), SoundSource.HOSTILE, 5, 1, false);
							}
						}
						entity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:hunter_attack"))), sourceentity),
                                (float) (livingEntity4.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? livingEntity4.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
					}
				}
			});
		} else if (sourceentity instanceof SpecterEntity) {
			if (sourceentity instanceof SpecterEntity _datEntSetI)
				_datEntSetI.getEntityData().set(SpecterEntity.DATA_duration, (sourceentity instanceof SpecterEntity _datEntI ? _datEntI.getEntityData().get(SpecterEntity.DATA_duration) : 0) + 30);
			if (sourceentity instanceof SpecterEntity _datEntSetI)
				_datEntSetI.getEntityData().set(SpecterEntity.DATA_skillp1, (sourceentity instanceof SpecterEntity _datEntI ? _datEntI.getEntityData().get(SpecterEntity.DATA_skillp1) : 0) + 1);
			if (world instanceof Level _level) {
				if (!_level.isClientSide()) {
					_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:specter_attack")), SoundSource.HOSTILE, (float) 2.5,
							(float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
				} else {
					_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:specter_attack")), SoundSource.HOSTILE, (float) 2.5, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
				}
			}
			CaerulaArborMod.queueServerWork(12, () -> {
				if (sourceentity.isAlive()) {
                    if (entity == null || sourceentity == null)
                        return;
                    if (entity.distanceTo(sourceentity) <= 3.5) {
                        entity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:saw_cut"))), sourceentity),
                                (float) ((sourceentity instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity1.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * 0.45));
                    }
                    CaerulaArborMod.queueServerWork(3, () -> {
                        if (sourceentity.isAlive()) {
                            if (entity.distanceTo(sourceentity) <= 3.5) {
                                entity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:saw_cut"))), sourceentity),
                                        (float) ((sourceentity instanceof LivingEntity _livingEntity6 && _livingEntity6.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity6.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * 0.5));
                            }
                        }
                    });
                    CaerulaArborMod.queueServerWork(6, () -> {
                        if (sourceentity.isAlive()) {
                            if (entity.distanceTo(sourceentity) <= 3.5) {
                                entity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:saw_cut"))), sourceentity),
                                        (float) ((sourceentity instanceof LivingEntity _livingEntity12 && _livingEntity12.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity12.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * 0.45));
                            }
                        }
                    });
                }
			});
		} else if (sourceentity instanceof GladiiaEntity livingEntity23) {
			if (world instanceof Level _level) {
				if (!_level.isClientSide()) {
					_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:gladiia_attack_pre")), SoundSource.NEUTRAL, (float) 2.2,
							(float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
				} else {
					_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:gladiia_attack_pre")), SoundSource.NEUTRAL, (float) 2.2, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
				}
			}
			CaerulaArborMod.queueServerWork(9, () -> {
				if (sourceentity.isAlive()) {
					if (sourceentity.distanceTo(entity) <= 5) {
						if (world instanceof Level _level) {
							if (!_level.isClientSide()) {
								_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:gladiia_attack_hit")), SoundSource.NEUTRAL, (float) 2.75, 1);
							} else {
								_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:gladiia_attack_hit")), SoundSource.NEUTRAL, (float) 2.75, 1, false);
							}
						}
						entity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:hunter_attack"))), sourceentity),
                                (float) (livingEntity23.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? livingEntity23.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
					}
				}
			});
		} else if (sourceentity instanceof UlpiansEntity) {
			if (sourceentity instanceof UlpiansEntity _datEntSetI)
				_datEntSetI.getEntityData().set(UlpiansEntity.DATA_duration, (sourceentity instanceof UlpiansEntity _datEntI ? _datEntI.getEntityData().get(UlpiansEntity.DATA_duration) : 0) + 30);
			if (world instanceof Level _level) {
				if (!_level.isClientSide()) {
					_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:anchor_pre")), SoundSource.HOSTILE, (float) 2.2, 1);
				} else {
					_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:anchor_pre")), SoundSource.HOSTILE, (float) 2.2, 1, false);
				}
			}
			CaerulaArborMod.queueServerWork(14, () -> {
				if (sourceentity.isAlive()) {
                    if (sourceentity == null)
                        return;
                    Entity enemy = null;
                    double damage = 0;
                    double r = 0;
                    enemy = sourceentity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                    r = 3;
                    if (sourceentity instanceof LivingEntity _livEnt1 && _livEnt1.hasEffect(CaerulaArborModMobEffects.PATH_TO_UNCOVER.get())) {
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:anchor_skillattack")), SoundSource.NEUTRAL, 3, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:anchor_skillattack")), SoundSource.NEUTRAL, 3, 1, false);
                            }
                        }
                    } else {
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:anchor_attack")), SoundSource.NEUTRAL, 3, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:anchor_attack")), SoundSource.NEUTRAL, 3, 1, false);
                            }
                        }
                    }
                    final Vec3 _center = new Vec3(x, y, z);
                    List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate((2 * r) / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                    for (Entity entityiterator : _entfound) {
                        if (!(entityiterator instanceof LivingEntity)) {
                            continue;
                        }
                        if (entityiterator instanceof Player || (entityiterator instanceof TamableAnimal _tamEnt ? _tamEnt.isTame() : false)) {
                            if (!(entityiterator == enemy)) {
                                continue;
                            }
                        }
                        if (entityiterator == sourceentity) {
                            continue;
                        }
                        if (sourceentity.distanceTo(entityiterator) <= r && EnemyTargets.forIrene(entityiterator, sourceentity)) {
                            damage = (sourceentity instanceof LivingEntity _livingEntity10 && _livingEntity10.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity10.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * (double) 1;
                            entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:hunter_attack"))), sourceentity),
                                    (float) damage);
                        }
                    }
                }
			});
		}
	}
}
