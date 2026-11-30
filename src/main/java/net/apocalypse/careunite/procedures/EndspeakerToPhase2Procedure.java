package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.core.EnemyTargets;
import net.apocalypse.careunite.entity.seaborn.*;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;

import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;
import net.apocalypse.careunite.init.CaerulaArborModEntities;

import java.util.List;
import java.util.Comparator;

public class EndspeakerToPhase2Procedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, double phase) {
		if (entity == null)
			return;
		Entity sacrifice = null;
		double tx = 0;
		double ty = 0;
		double tz = 0;
		double r = 0;
        Entity result;
        if (entity == null) {
            result = null;
        } else {
            double minDIst = 0;
            double curDist = 0;
            double curPlayerDist = 0;
            double minPlayerDist = 0;
            double bestowed = 0;
            Entity sacrifice1 = null;
            Entity player = null;
            Entity aMaya = null;
            minDIst = 999;
            minPlayerDist = 999;
            final Vec3 _center1 = new Vec3(x, (y + 24), z);
            List<Entity> _entfound1 = world.getEntitiesOfClass(Entity.class, new AABB(_center1, _center1).inflate(64 / 2d), e1 -> true).stream().sorted(Comparator.comparingDouble(_entcnd1 -> _entcnd1.distanceToSqr(_center1))).toList();
            for (Entity entityiterator1 : _entfound1) {
                if (!(entityiterator1 instanceof LivingEntity)) {
                    continue;
                }
                if (entityiterator1.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:endspeaker_edible")))) {
                    if (entityiterator1 instanceof BaselayerAbyssalEntity && InquirybilityProcedure.execute(world, 0)) {
                        continue;
                    } else if (entityiterator1 instanceof PredatorAbyssalEntity && InquirybilityProcedure.execute(world, 1)) {
                        continue;
                    } else if (entityiterator1 instanceof GuideAbyssalEntity && InquirybilityProcedure.execute(world, 2)) {
                        continue;
                    } else if (entityiterator1 instanceof SplasherAbyssalEntity && InquirybilityProcedure.execute(world, 3)) {
                        continue;
                    } else if (entityiterator1 instanceof UmbrellaAbyssalEntity && InquirybilityProcedure.execute(world, 4)) {
                        continue;
                    } else if (entityiterator1 instanceof CrackerAbyssalEntity && InquirybilityProcedure.execute(world, 5)) {
                        continue;
                    }
                    curDist = entity.distanceTo(entityiterator1);
                    if (curDist < minDIst) {
                        minDIst = curDist;
                        sacrifice1 = entityiterator1;
                    }
                } else if (entityiterator1 instanceof Player && !(new Object() {
                    public boolean checkGamemode(Entity _ent) {
                        if (_ent instanceof ServerPlayer _serverPlayer) {
                            return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.CREATIVE;
                        } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                            return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null
                                    && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.CREATIVE;
                        }
                        return false;
                    }
                }.checkGamemode(entityiterator1))) {
                    curPlayerDist = entity.distanceTo(entityiterator1);
                    if (curPlayerDist < minPlayerDist) {
                        minPlayerDist = curPlayerDist;
                        player = entityiterator1;
                    }
                } else if (aMaya == null && ((entityiterator1.getDisplayName().getString()).equals("阿玛雅") || (entityiterator1.getDisplayName().getString()).equals("Amaya"))) {
                    if (!entityiterator1.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring"))) || (entityiterator1 instanceof Mob _mobEnt ? (Entity) _mobEnt.getTarget() : null) == entity) {
                        aMaya = entityiterator1;
                    }
                }
            }
            if (sacrifice1 == null) {
                if (aMaya == null) {
                    if (player == null) {
                        result = entity;
                    } else {
                        result = player;
                    }
                } else {
                    result = aMaya;
                }
            } else {
                if (sacrifice1 instanceof BaselayerAbyssalEntity) {
                    bestowed = 0;
                } else if (sacrifice1 instanceof PredatorAbyssalEntity) {
                    bestowed = 1;
                } else if (sacrifice1 instanceof GuideAbyssalEntity) {
                    bestowed = 2;
                } else if (sacrifice1 instanceof SplasherAbyssalEntity) {
                    bestowed = 3;
                } else if (sacrifice1 instanceof UmbrellaAbyssalEntity) {
                    bestowed = 4;
                } else if (sacrifice1 instanceof CrackerAbyssalEntity) {
                    bestowed = 5;
                }
                BestowAbilityProcedure.execute(world, bestowed);
                result = sacrifice1;
            }
        }
        sacrifice = result;
		if (!(sacrifice == null)) {
			tx = sacrifice.getX();
			ty = sacrifice.getY();
			tz = sacrifice.getZ();
			r = 1 + phase;
			if (world instanceof Level _level) {
				if (!_level.isClientSide()) {
					_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:endspeaker_eat")), SoundSource.HOSTILE, 4, 1);
				} else {
					_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:endspeaker_eat")), SoundSource.HOSTILE, 4, 1, false);
				}
			}
            final Vec3 _center = new Vec3(tx, ty, tz);
            List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate((2 * r) / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
            for (Entity entityiterator : _entfound) {
                if (entityiterator instanceof Player && (entityiterator.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).player_oceanization > 2) {
                    continue;
                }
                if (EnemyTargets.forSeaborn(entityiterator, entity) && sacrifice.distanceTo(entityiterator) < r) {
                    entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:oceankiller_damage")))),
                            72f);
                }
            }
            if (!(sacrifice instanceof Player)) {
				for (int index0 = 0; index0 < 3; index0++) {
					if (sacrifice.isAlive()) {
						sacrifice.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:oceankiller_damage")))),
                                (sacrifice instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 2);
					}
				}
			}
		} else {
			tx = x;
			ty = y;
			tz = z;
		}
		if (world instanceof ServerLevel _level)
{
			_level.sendParticles(CaerulaArborModParticleTypes.ENDSPEAKER_PARTICLE.get(), tx, (ty + 1), tz, 128, 1, 1, 1, 0.075);
			Entity entityToSpawn = null;
			if (phase == 1) {
				entityToSpawn = CaerulaArborModEntities.ENDSPEAKER_1.get()
					.spawn(_level, BlockPos.containing(tx, ty, tz), MobSpawnType.MOB_SUMMONED);
			} else if (phase == 2) {
				entityToSpawn = CaerulaArborModEntities.ENDSPEAKER_2.get()
					.spawn(_level, BlockPos.containing(tx, ty, tz), MobSpawnType.MOB_SUMMONED);
			} else {
				entityToSpawn = CaerulaArborModEntities.ENDSPEAKER_3.get()
					.spawn(_level, BlockPos.containing(tx, ty, tz), MobSpawnType.MOB_SUMMONED);
			}
			if (entityToSpawn != null) {
				entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
				SyncTeamAndTargetProcedure.execute(entity, entityToSpawn);
			}
		}
	}
}