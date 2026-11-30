package net.apocalypse.careunite.procedures;

import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Mob;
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

import net.apocalypse.careunite.entity.converted.OceanizedSpiderEntity;
import net.apocalypse.careunite.entity.converted.OceanizedRavagerEntity;
import net.apocalypse.careunite.entity.converted.OceanizedPolarBearEntity;
import net.apocalypse.careunite.entity.converted.OceanizedCatEntity;
import net.apocalypse.careunite.CaerulaArborMod;

import java.util.Comparator;
import java.util.List;

public class OceanizedDoHurtTargetProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
		if (entity == null || sourceentity == null)
			return;
		if (sourceentity instanceof OceanizedCatEntity livingEntity11) {
			if (world instanceof Level _level) {
				if (!_level.isClientSide()) {
					_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.cat.hiss")), SoundSource.HOSTILE, (float) 0.75, (float) Mth.nextDouble(RandomSource.create(), 0.85, 1.15));
				} else {
					_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.cat.hiss")), SoundSource.HOSTILE, (float) 0.75, (float) Mth.nextDouble(RandomSource.create(), 0.85, 1.15), false);
				}
			}
			CaerulaArborMod.queueServerWork(9, () -> {
				if (sourceentity.isAlive()) {
					if (sourceentity.distanceTo(entity) <= 2) {
						entity.hurt(
								new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:general_seaborn_attack"))), sourceentity),
                                (float) (livingEntity11.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? livingEntity11.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
					}
				}
			});
			CaerulaArborMod.queueServerWork(14, () -> {
				if (sourceentity.isAlive()) {
					if (sourceentity.distanceTo(entity) <= 3) {
						entity.hurt(
								new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:general_seaborn_attack"))), sourceentity),
                                (float) (livingEntity11.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? livingEntity11.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
					}
				}
			});
			return;
		}
		if (sourceentity instanceof OceanizedRavagerEntity livingEntity18) {
			CaerulaArborMod.queueServerWork(11, () -> {
				if (sourceentity.isAlive()) {
					if (sourceentity.distanceTo(entity) <= 3.8) {
						entity.hurt(
								new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:general_seaborn_attack"))), sourceentity),
                                (float) (livingEntity18.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? livingEntity18.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
					}
				}
			});
			return;
		}
		if (sourceentity instanceof OceanizedPolarBearEntity livingEntity26) {
			if (world instanceof Level _level) {
				if (!_level.isClientSide()) {
					_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.polar_bear.warning")), SoundSource.HOSTILE, 8, 1);
				} else {
					_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.polar_bear.warning")), SoundSource.HOSTILE, 8, 1, false);
				}
			}
			CaerulaArborMod.queueServerWork(7, () -> {
				if (sourceentity.isAlive()) {
					if (sourceentity.distanceTo(entity) <= 3) {
						entity.hurt(
								new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:general_seaborn_attack"))), sourceentity),
                                (float) (livingEntity26.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? livingEntity26.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
					}
				}
			});
			CaerulaArborMod.queueServerWork(12, () -> {
				if (sourceentity.isAlive()) {
					if (world instanceof Level _level) {
						if (!_level.isClientSide()) {
							_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.polar_bear.step")), SoundSource.HOSTILE, 1, 1);
						} else {
							_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.polar_bear.step")), SoundSource.HOSTILE, 1, 1, false);
						}
					}
					if (sourceentity == null)
						return;
					Entity enemy = null;
					double damage = 0;
					double r = 0;
					enemy = sourceentity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
					r = 3;
					damage = (sourceentity instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity1.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * 0.6;
					final Vec3 _center = new Vec3((sourceentity.getX()), (sourceentity.getY()), (sourceentity.getZ()));
					List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate((2 * r) / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
					for (Entity entityiterator : _entfound) {
						if (!(entityiterator instanceof LivingEntity)) {
							continue;
						}
						if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
							if (!(entityiterator == enemy)) {
								continue;
							}
						}
						if (entityiterator == sourceentity) {
							continue;
						}
						if (entityiterator.distanceTo(sourceentity) <= r) {
							entityiterator.hurt(
									new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:general_seaborn_attack"))), sourceentity),
									(float) damage);
							entityiterator.push(0, 0.25, 0);
						}
					}
				}
			});
			return;
		}
		if (sourceentity instanceof OceanizedSpiderEntity livingEntity36) {
			CaerulaArborMod.queueServerWork(10, () -> {
				if (sourceentity.isAlive()) {
					if (sourceentity.distanceTo(entity) <= 2.6) {
						entity.hurt(
								new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:general_seaborn_attack"))), sourceentity),
                                (float) (livingEntity36.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? livingEntity36.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
					}
				}
			});
		}
	}
}