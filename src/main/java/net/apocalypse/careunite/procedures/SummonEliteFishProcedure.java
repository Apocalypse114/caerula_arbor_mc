package net.apocalypse.careunite.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.BlockPos;

import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.apocalypse.careunite.network.CaerulaArborModVariables;

public class SummonEliteFishProcedure {
	public static boolean highEvo(LevelAccessor world){
		return Math.min(
				CaerulaArborModVariables.MapVariables.get(world).strategy_grow, 
				CaerulaArborModVariables.MapVariables.get(world).strategy_migration
			) >= 1;
	}
	public static Entity execute(LevelAccessor world, double xx, double yy, double zz) {
		int rand;
		EntityType<?> TYPE = null;
		if (world instanceof ServerLevel _level) {
			if (world.isWaterAt(BlockPos.containing(xx, yy, zz))) {
				rand = Mth.nextInt(world.getRandom(), 0, 1);
				if (world.getRandom().nextFloat() < 0.1f && highEvo(world)) rand = Mth.nextInt(world.getRandom(), 0, 2);
				if (rand == 0) {
					TYPE = CaerulaArborModEntities.APOSTLE_PROKARYOTE.get();
				} else if (rand == 1) {
					TYPE = CaerulaArborModEntities.NUCLEIC_MALEFICENT.get();
				}
 else if (rand == 2){
					TYPE = CaerulaArborModEntities.PROMOTED_GUARDIAN.get();
				}
			} else {
				int max = 9;
				if (world.getRandom().nextFloat() < 0.5f) max = 10;
				rand = Mth.nextInt(world.getRandom(), 0, max);
				if (rand == 0) {
					TYPE = CaerulaArborModEntities.BASELAYER_ABYSSAL.get();
				} else if (rand == 1) {
					TYPE = CaerulaArborModEntities.CRACKER_ABYSSAL.get();
				} else if (rand == 2) {
					TYPE = CaerulaArborModEntities.CREEPER_FISH.get();
				} else if (rand == 3) {
					TYPE = CaerulaArborModEntities.GUIDE_ABYSSAL.get();
				} else if (rand == 4) {
					TYPE = CaerulaArborModEntities.PUNCTURE_FISH.get();
				} else if (rand == 5) {
					TYPE = CaerulaArborModEntities.REAPER_FISH.get();
				} else if (rand == 6) {
					TYPE = CaerulaArborModEntities.UMBRELLA_ABYSSAL.get();
				} else if (rand == 7) {
					TYPE = CaerulaArborModEntities.PREGNANT_FISH.get();
				} else if (rand == 8) {
					TYPE = CaerulaArborModEntities.FLEE_FISH.get();
				} else if (rand == 9) {
					TYPE = CaerulaArborModEntities.CHEST_FISH.get();
				} else if (rand == 10) {
                    double rand1;
                    rand1 = Mth.nextInt(world.getRandom(), 0, 5);
                    if (Math.min(
                            CaerulaArborModVariables.MapVariables.get(world).strategy_grow,
                            CaerulaArborModVariables.MapVariables.get(world).strategy_migration
                    ) >= 1) rand1 = Mth.nextInt(world.getRandom(), 0, 6);

                    EntityType<?> TYPE1 = null;
                    if (world instanceof ServerLevel _level1){
                        if (rand1 == 0) {
                            TYPE1 = CaerulaArborModEntities.OCEANIZED_VINDICATOR.get();
                        } else if (rand1 == 1) {
                            TYPE1 = CaerulaArborModEntities.OCEANIZED_EVOKER.get();
                        } else if (rand1 == 2) {
                            TYPE1 = CaerulaArborModEntities.OCEANIZED_RAVAGER.get();
                        } else if (rand1 == 3) {
                            TYPE1 = CaerulaArborModEntities.OCEANIZED_ENDERMAN.get();
                        } else if (rand1 == 4) {
                            TYPE1 = CaerulaArborModEntities.COMPASSION_PRAYER.get();
                        }
else if (rand1 == 5) {
                            TYPE1 = CaerulaArborModEntities.OCEANIZED_LLAMA.get();
                        } else if (rand1 == 6) {
                            TYPE1 = CaerulaArborModEntities.PROMOTED_GUARDIAN.get();
                        }

                        if (TYPE1 == null) return null;
                        Entity entityToSpawn = TYPE1.spawn(_level1, BlockPos.containing(xx, yy, zz), MobSpawnType.MOB_SUMMONED);
                        _level1.sendParticles(ParticleTypes.CLOUD, xx, yy, zz, 32, 1, 1, 1, 0.1);
                        if (entityToSpawn instanceof LivingEntity) {
                            entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
                            return entityToSpawn;
                        }
                    }
                    return null;
				}
			}
			if (TYPE == null) return null;
			Entity entityToSpawn = TYPE.spawn(_level, BlockPos.containing(xx, yy, zz), MobSpawnType.MOB_SUMMONED);
			_level.sendParticles(ParticleTypes.CLOUD, xx, yy, zz, 32, 1, 1, 1, 0.1);
			if (entityToSpawn instanceof LivingEntity) {
				entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
				return entityToSpawn;
			}
		}
		return null;
	}
}
