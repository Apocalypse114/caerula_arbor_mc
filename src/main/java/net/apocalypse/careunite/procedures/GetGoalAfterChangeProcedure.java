package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.entity.*;
import net.apocalypse.careunite.entity.converted.*;
import net.apocalypse.careunite.entity.seaborn.Endspeaker0Entity;
import net.apocalypse.careunite.entity.seaborn.Endspeaker1Entity;
import net.apocalypse.careunite.entity.seaborn.Endspeaker2Entity;
import net.apocalypse.careunite.entity.seaborn.MartusEntity;
import net.apocalypse.careunite.entity.tidelinked.AbstractTidelinkedEntity;
import net.apocalypse.careunite.entity.tidelinked.TidelinkedBishopEntity;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

public class GetGoalAfterChangeProcedure {
	public static Entity execute(LevelAccessor world, double x, double y, double z, Entity curGoal, Entity entity) {
		if (curGoal == null || entity == null)
			return null;
		Entity other = null;
		Entity enemy = null;
		enemy = curGoal;
		other = curGoal;
		if (enemy instanceof AbstractTidelinkedEntity livEnt1 && livEnt1.hasEffect(CaerulaArborModMobEffects.FAKE_DEATH.get())) {
			other = world.getEntitiesOfClass(TidelinkedBishopEntity.class, AABB.ofSize(new Vec3(x, y, z), 64, 64, 64), e -> true).stream().sorted(new Object() {
				Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
					return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
				}
			}.compareDistOf(x, y, z)).findFirst().orElse(null);
		} else if (enemy instanceof TidelinkedBishopEntity livEnt4 && livEnt4.hasEffect(CaerulaArborModMobEffects.FAKE_DEATH.get())) {
			other = world.getEntitiesOfClass(AbstractTidelinkedEntity.class, AABB.ofSize(new Vec3(x, y, z), 64, 64, 64), e -> true).stream().sorted(new Object() {
				Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
					return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
				}
			}.compareDistOf(x, y, z)).findFirst().orElse(null);
		} else if (enemy instanceof MartusEntity livEnt7 && livEnt7.hasEffect(CaerulaArborModMobEffects.INVULNERABLE.get())) {
            Entity result;
            Entity tgt_ent = null;
            Entity tgt_blessed = null;
            double max_h = 0;
            double blesses_h = 0;
            double d1 = 0;
            max_h = 999;
            blesses_h = 999;
            for (Entity entityiterator : world.getEntities(entity, new AABB((x + 32), (y + 32), (z + 32), (x - 32), (y - 32), (z - 32)))) {
                if (!(entityiterator instanceof Mob)) {
                    continue;
                }
                if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
                    continue;
                }
                if (entityiterator instanceof MartusEntity) {
                    continue;
                }
                d1 = entity.distanceTo(entityiterator);
                if (entityiterator.getPersistentData().getBoolean("blessed") && d1 < blesses_h) {
                    blesses_h = d1;
                    tgt_blessed = entityiterator;
                } else if (d1 < max_h) {
                    max_h = d1;
                    tgt_ent = entityiterator;
                }
            }
            if (!(tgt_blessed == null)) {
                result = tgt_blessed;
            } else {
                result = tgt_ent;
            }
            other = result;
		} else {
            if ((enemy instanceof Endspeaker0Entity || enemy instanceof Endspeaker1Entity || enemy instanceof Endspeaker2Entity)) {
                LivingEntity _livEnt11 = (LivingEntity) enemy;
                if (_livEnt11.hasEffect(CaerulaArborModMobEffects.INVULNERABLE.get())) {
                    Entity result = null;
                    Entity enemy1 = null;
                    double minDist = 0;
                    double d = 0;
                    minDist = 999;
                    for (Entity entityiterator : world.getEntities(enemy, new AABB((x + 32), (y + 32), (z + 32), (x - 32), (y - 32), (z - 32)))) {
                        if (!(entityiterator instanceof LivingEntity)) {
                            continue;
                        }
                        if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
                            d = enemy.distanceTo(entityiterator);
                            if (d < minDist) {
                                minDist = d;
                                enemy1 = entityiterator;
                            }
                        }
                    }
                    result = enemy1;
                    other = result;
                }
            } else if (enemy instanceof OceanizedIllusionerEntity) {
                other = world.getEntitiesOfClass(OceanIllusionEntity.class, AABB.ofSize(new Vec3(x, y, z), 48, 48, 48), e -> true).stream().sorted(new Object() {
                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                        return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
                    }
                }.compareDistOf(x, y, z)).findFirst().orElse(null);
            } else if (enemy instanceof OceanizedEnderinaEntity && !IsEnderinaDurativeProcedure.execute(entity)) {
                other = world.getEntitiesOfClass(MoistEnderCrystalEntity.class, AABB.ofSize(new Vec3(x, y, z), 48, 48, 48), e -> true).stream().sorted(new Object() {
                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                        return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
                    }
                }.compareDistOf(x, y, z)).findFirst().orElse(null);
            } else if (enemy instanceof OceanizedSnifferEntity) {
                other = world.getEntitiesOfClass(OceanizedSnifferEggEntity.class, AABB.ofSize(new Vec3(x, y, z), 40, 40, 40), e -> true).stream().sorted(new Object() {
                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                        return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
                    }
                }.compareDistOf(x, y, z)).findFirst().orElse(null);
            } else if (enemy instanceof ThirsterEntity) {
                other = world.getEntitiesOfClass(AbsorberLimbEntity.class, AABB.ofSize(new Vec3(x, y, z), 46, 46, 46), e -> true).stream().sorted(new Object() {
                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                        return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
                    }
                }.compareDistOf(x, y, z)).findFirst().orElse(null);
            } else if (enemy instanceof RaidSignEntity) {
                Entity result = null;
                if (enemy instanceof RaidSignEntity sign) {
                    result = sign.getARaider();
                }
                other = result;
            }
        }
		return other;
	}
}