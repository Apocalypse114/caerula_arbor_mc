package net.apocalypse.careunite.procedures;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.entity.TideBishopEntity;
import net.apocalypse.careunite.entity.TideDeathrepellerEntity;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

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
				MakeEntityDieProcedure.execute(world, entity);
			}
		} else {
			if (entity instanceof TideDeathrepellerEntity livingEntity13) {
				RepellerSkillProcedure.execute(world, x, y, z, entity);
				nearest = world.getEntitiesOfClass(TideBishopEntity.class, AABB.ofSize(new Vec3(x, y, z), 128, 128, 128), e -> true).stream().sorted(new Object() {
					Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
						return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
					}
				}.compareDistOf(x, y, z)).findFirst().orElse(null);
				if (!(nearest == null)) {
                    LivingEntity _livEnt11 = (LivingEntity) nearest;
                    if (_livEnt11.hasEffect(CaerulaArborModMobEffects.FAKE_DEATH.get())) {
                        LinkBetweenProcedure.execute(world, entity, nearest);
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
				BishopSkillProcedure.execute(world, x, y, z, entity);
				nearest = world.getEntitiesOfClass(TideDeathrepellerEntity.class, AABB.ofSize(new Vec3(x, y, z), 128, 128, 128), e -> true).stream().sorted(new Object() {
					Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
						return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
					}
				}.compareDistOf(x, y, z)).findFirst().orElse(null);
				if (!(nearest == null) && nearest instanceof LivingEntity _livEnt17 && _livEnt17.hasEffect(CaerulaArborModMobEffects.FAKE_DEATH.get())) {
					LinkBetweenProcedure.execute(world, entity, nearest);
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
}
