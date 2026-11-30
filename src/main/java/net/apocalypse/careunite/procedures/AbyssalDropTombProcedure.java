package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.tags.TagKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.ParticleTypes;

import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.entity.seaborn.UmbrellaAbyssalEntity;
import net.apocalypse.careunite.entity.TombstoneStultiferaSmallEntity;
import net.apocalypse.careunite.entity.TombstoneStultiferaEntity;
import net.apocalypse.careunite.entity.seaborn.SplasherAbyssalEntity;
import net.apocalypse.careunite.entity.seaborn.PredatorAbyssalEntity;
import net.apocalypse.careunite.entity.seaborn.GuideAbyssalEntity;
import net.apocalypse.careunite.entity.seaborn.CrackerAbyssalEntity;
import net.apocalypse.careunite.entity.seaborn.BaselayerAbyssalEntity;

public class AbyssalDropTombProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
		Entity tomb = null;
		double sublm = 0;
		double rate = 0;
		double subs_mig = 0;
		sublm = CaerulaArborModVariables.MapVariables.get(world).strategy_sublimation;
		subs_mig = Math.min(CaerulaArborModVariables.MapVariables.get(world).strategy_subsisting, CaerulaArborModVariables.MapVariables.get(world).strategy_migration);
		if (sublm > 0 && OnNetherseaBrandProcedure.execute(world, x, y, z) || subs_mig > 0 && subs_mig <= 2 && Math.random() < 0.1 || subs_mig > 2 && Math.random() < 0.25) {
			rate = (subs_mig <= 2) ? 0.3 : 0.5;
			Entity result = null;
			boolean small = !entity.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanelite")));
			double atk = (entity instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity1.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * rate;
			double hlth = (entity instanceof LivingEntity _livingEntity2 && _livingEntity2.getAttributes().hasAttribute(Attributes.MAX_HEALTH) ? _livingEntity2.getAttribute(Attributes.MAX_HEALTH).getValue() : 0) * rate;
			if (world instanceof ServerLevel _level1) {
				EntityType<?> type = null;
				if (small) {
					type = CaerulaArborModEntities.TOMBSTONE_STULTIFERA_SMALL.get();
				} else {
					type = CaerulaArborModEntities.TOMBSTONE_STULTIFERA.get();
				}
				Entity entityToSpawn = type.create(_level1);
				if (entityToSpawn instanceof LivingEntity living) {
					entityToSpawn.setPos(x, y, z);
					entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
					living.getAttribute(Attributes.MAX_HEALTH).setBaseValue(hlth);
					living.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(atk);
					living.setHealth((float)hlth);
					_level1.addFreshEntity(living);
				}
				result = entityToSpawn;
			}
			tomb = result;
			if (!(tomb == null)) {
				if (world instanceof ServerLevel _level)
					_level.sendParticles(ParticleTypes.CLOUD, x, (y + 0.5), z, 16, 0.5, 0.5, 0.5, 0.1);
				if (entity instanceof UmbrellaAbyssalEntity) {
					if (tomb instanceof TombstoneStultiferaEntity _datEntSetS)
						_datEntSetS.getEntityData().set(TombstoneStultiferaEntity.DATA_Varint, "umbrella");
				} else if (entity instanceof GuideAbyssalEntity) {
					if (tomb instanceof TombstoneStultiferaEntity _datEntSetS)
						_datEntSetS.getEntityData().set(TombstoneStultiferaEntity.DATA_Varint, "brandguider");
				} else if (entity instanceof CrackerAbyssalEntity) {
					if (tomb instanceof TombstoneStultiferaEntity _datEntSetS)
						_datEntSetS.getEntityData().set(TombstoneStultiferaEntity.DATA_Varint, "reefbreaker");
				} else if (entity instanceof PredatorAbyssalEntity) {
					if (tomb instanceof TombstoneStultiferaSmallEntity _datEntSetS)
						_datEntSetS.getEntityData().set(TombstoneStultiferaSmallEntity.DATA_Varint, "predator");
				} else if (entity instanceof BaselayerAbyssalEntity) {
					if (tomb instanceof TombstoneStultiferaEntity _datEntSetS)
						_datEntSetS.getEntityData().set(TombstoneStultiferaEntity.DATA_Varint, "founder");
				} else if (entity instanceof SplasherAbyssalEntity) {
					if (tomb instanceof TombstoneStultiferaSmallEntity _datEntSetS)
						_datEntSetS.getEntityData().set(TombstoneStultiferaSmallEntity.DATA_Varint, "spewer");
				}
			}
		}
	}
}