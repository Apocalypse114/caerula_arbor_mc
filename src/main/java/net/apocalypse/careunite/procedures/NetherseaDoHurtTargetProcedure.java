package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.entity.seaborn.CrackerAbyssalEntity;
import net.apocalypse.careunite.entity.seaborn.GuideAbyssalEntity;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

public class NetherseaDoHurtTargetProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
		if (entity == null || sourceentity == null)
			return;
		double amplifi = 0;
		if (sourceentity instanceof GuideAbyssalEntity livingEntity3) {
			CaerulaArborMod.queueServerWork(10, () -> {
				if (sourceentity.isAlive()) {
					if (sourceentity.distanceTo(entity) <= 2.8) {
						entity.hurt(
								new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:general_seaborn_attack"))), sourceentity),
                                (float) (livingEntity3.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? livingEntity3.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
					}
				}
			});
			return;
		}
		if (sourceentity instanceof CrackerAbyssalEntity entity1) {
			CaerulaArborMod.queueServerWork(11, () -> {
				if (sourceentity.isAlive()) {
					if (sourceentity.distanceTo(entity) <= 3) {
						entity.hurt(
								new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:general_seaborn_attack"))), sourceentity),
                                (float) (entity1.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? entity1.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
					}
				}
			});
			if (world instanceof Level _level) {
				if (!_level.isClientSide()) {
					_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:reefbreaker_attack")), SoundSource.HOSTILE, 10,
							(float) Mth.nextDouble(RandomSource.create(), 0.85, 1.15));
				} else {
					_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:reefbreaker_attack")), SoundSource.HOSTILE, 10, (float) Mth.nextDouble(RandomSource.create(), 0.85, 1.15), false);
				}
			}
			amplifi = entity1.hasEffect(CaerulaArborModMobEffects.REEF_CRACKER.get()) ? entity1.getEffect(CaerulaArborModMobEffects.REEF_CRACKER.get()).getAmplifier() : 0;
			if (entity1.hasEffect(CaerulaArborModMobEffects.REEF_CRACKER.get())) {
				if (amplifi < 14) {
					if (!entity1.level().isClientSide())
						entity1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.REEF_CRACKER.get(), 120, (int) (amplifi + 1), false, false));
				} else {
					if (!entity1.level().isClientSide())
						entity1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.REEF_CRACKER.get(), 120, 14, false, false));
				}
			} else {
				if (!entity1.level().isClientSide())
					entity1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.REEF_CRACKER.get(), 120, 0, false, false));
			}
		}
	}
}