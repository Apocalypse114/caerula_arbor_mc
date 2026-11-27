package net.apocalypse.careunite.procedures;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;

import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.entity.WarriorPriestEntity;
import net.apocalypse.careunite.entity.JuniorWarriorPriestEntity;
import net.apocalypse.careunite.entity.IreneEntity;
import net.apocalypse.careunite.entity.CorrectionalPhalanxyInfantryEntity;
import net.apocalypse.careunite.entity.CorrectinalPhalaxVanguardEntity;
import net.apocalypse.careunite.CaerulaArborMod;

public class InquisitionDoHurtTargetProcedure {
	public static void execute(LevelAccessor world, Entity entity, Entity sourceentity) {
		if (entity == null || sourceentity == null)
			return;
        if (sourceentity instanceof CorrectinalPhalaxVanguardEntity livingEntity9) {
			CaerulaArborMod.queueServerWork(9, () -> {
				if (sourceentity.isAlive()) {
					if (sourceentity.distanceTo(entity) <= 3.5) {
						entity.hurt(
								new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:generic_warrior_attack"))), sourceentity),
                                (float) (livingEntity9.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? livingEntity9.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
					}
				}
			});
			CaerulaArborMod.queueServerWork(14, () -> {
				if (sourceentity.isAlive()) {
					if (sourceentity.distanceTo(entity) <= 4.5) {
						entity.hurt(
								new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:generic_warrior_attack"))), sourceentity),
                                (float) ((livingEntity9.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? livingEntity9.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * 1.25));
					}
				}
			});
			return;
		}
		if (sourceentity instanceof CorrectionalPhalanxyInfantryEntity livingEntity14) {
			CaerulaArborMod.queueServerWork(10, () -> {
				entity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:generic_warrior_attack"))), sourceentity),
                        (float) (livingEntity14.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? livingEntity14.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
			});
			return;
		}
		if (sourceentity instanceof WarriorPriestEntity livingEntity19) {
			CaerulaArborMod.queueServerWork(8, () -> {
				entity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:generic_warrior_attack"))), sourceentity),
                        (float) (livingEntity19.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? livingEntity19.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
				if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
					_entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 1, false, true));
			});
			return;
		}
		if (sourceentity instanceof JuniorWarriorPriestEntity livingEntity25) {
			CaerulaArborMod.queueServerWork(11, () -> {
				entity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:generic_warrior_attack"))), sourceentity),
                        (float) (livingEntity25.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? livingEntity25.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
			});
			return;
		}
		if (sourceentity instanceof IreneEntity livingEntity53) {
			if (sourceentity instanceof IreneEntity _datEntSetI)
				_datEntSetI.getEntityData().set(IreneEntity.DATA_skillp1, (sourceentity instanceof IreneEntity _datEntI ? _datEntI.getEntityData().get(IreneEntity.DATA_skillp1) : 0) + 1);
			if (sourceentity instanceof IreneEntity _datEntSetI)
				_datEntSetI.getEntityData().set(IreneEntity.DATA_skillp2, (sourceentity instanceof IreneEntity _datEntI ? _datEntI.getEntityData().get(IreneEntity.DATA_skillp2) : 0) + 1);
			CaerulaArborMod.queueServerWork(6, () -> {
				if (sourceentity.isAlive()) {
					if (sourceentity.distanceTo(entity) <= 3) {
						if (world instanceof Level _level) {
							if (!_level.isClientSide()) {
								_level.playSound(null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:irene_attack")), SoundSource.NEUTRAL, (float) 2.5,
										(float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
							} else {
								_level.playLocalSound((entity.getX()), (entity.getY()), (entity.getZ()), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:irene_attack")), SoundSource.NEUTRAL, (float) 2.5,
										(float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
							}
						}
						if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.MUTE.get(), 60, 0, false, false));
						entity.hurt(
								new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:generic_warrior_attack"))), sourceentity),
                                (float) (livingEntity53.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? livingEntity53.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
					}
				}
			});
			CaerulaArborMod.queueServerWork(11, () -> {
				if (sourceentity.isAlive()) {
					if (sourceentity.distanceTo(entity) <= 3) {
						if (world instanceof Level _level) {
							if (!_level.isClientSide()) {
								_level.playSound(null, BlockPos.containing(sourceentity.getX(), sourceentity.getY(), sourceentity.getZ()), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:irene_attack")), SoundSource.NEUTRAL,
										(float) 2.5, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
							} else {
								_level.playLocalSound((sourceentity.getX()), (sourceentity.getY()), (sourceentity.getZ()), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:irene_attack")), SoundSource.NEUTRAL, (float) 2.5,
										(float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
							}
						}
						entity.hurt(
								new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:generic_warrior_attack"))), sourceentity),
                                (float) (livingEntity53.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? livingEntity53.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
					}
				}
			});
			return;
		}
	}
}
