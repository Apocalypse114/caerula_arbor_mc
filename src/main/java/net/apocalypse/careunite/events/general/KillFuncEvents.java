package net.apocalypse.careunite.events.general;

import net.apocalypse.careunite.procedures.IsSeabornBossProcedure;
import com.susen36.babel.init.BabelEntityTypeTags;
import net.apocalypse.careunite.core.Echo;
import net.apocalypse.careunite.core.EchoRewards;
import net.apocalypse.careunite.core.PlayerEvolution;
import net.apocalypse.careunite.core.SpecialEvolution;
import net.apocalypse.careunite.core.WorldEvolution;
import com.susen36.babel.util.LifePointUtils;
import net.apocalypse.careunite.entity.seaborn.CaerulaOffspringEntity;
import net.apocalypse.careunite.entity.IzumikOffspringEntity;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.apocalypse.careunite.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;

import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.init.CaerulaArborModGameRules;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.Locale;

@Mod.EventBusSubscriber
public class KillFuncEvents {
	@SubscribeEvent
	public static void onEntityDeath(LivingDeathEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event, event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getSource(), event.getEntity());
		}
	}

	private static void execute(@Nullable Event event, LevelAccessor world, double x, double y, double z, DamageSource damagesource, Entity entity) {
		if (damagesource == null || entity == null)
			return;
		Entity sourceent;
		if (event != null && !event.isCanceled()) {
			sourceent = damagesource.getEntity();
            if (entity != null && entity.getType().is(BabelEntityTypeTags.SEABORN)) {
                boolean result = false;
                if (entity != null) {
                    double finalBreed = 0;
                    double rate1 = 0;
                    double healthRate = 0;
                    double rate2 = 0;
                    if (!IsSeabornBossProcedure.execute(entity)) {
                        if (!entity.getPersistentData().getBoolean("sublimationReborn")) {
                            if (!(entity instanceof IzumikOffspringEntity) && !(entity instanceof CaerulaOffspringEntity)) {
                                finalBreed = Math.min(CaerulaArborModVariables.MapVariables.get(world).strategy_sublimation, CaerulaArborModVariables.MapVariables.get(world).strategy_breed);
                                if (finalBreed > 0) {
                                    rate1 = 0.05 + 0.05 * finalBreed;
                                    healthRate = 0.1 + 0.05 * finalBreed;
                                    if (Math.random() < rate1) {
                                        if (!world.isClientSide()) {
                                            if (world instanceof Level _level) {
                                                if (!_level.isClientSide()) {
                                                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.totem.use")), SoundSource.HOSTILE, (float) 1.5, 1);
                                                } else {
                                                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.totem.use")), SoundSource.HOSTILE, (float) 1.5, 1, false);
                                                }
                                            }
                                            if (world instanceof ServerLevel _level)
                                                _level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, x, (y + 1), z, 32, 1, 1, 1, 0.15);
                                        }
                                        entity.getPersistentData().putBoolean("sublimationReborn", true);
                                        if (finalBreed == 3) {
                                            rate2 = 0.1;
                                        } else if (finalBreed == 4) {
                                            rate2 = 0.2;
                                        }
                                        if (Math.random() < rate2) {
                                            if (world instanceof ServerLevel _level) {
                                                Entity entityToSpawn = CaerulaArborModEntities.CAERULA_OFFSPRING.get().spawn(_level, BlockPos.containing(x, y, z), MobSpawnType.MOB_SUMMONED);
                                                if (entityToSpawn != null) {
                                                    entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
                                                }
                                            }
                                        }
                                        if (entity instanceof LivingEntity _entity)
                                            _entity.setHealth((float) ((entity instanceof LivingEntity _livEnt1 ? _livEnt1.getMaxHealth() : -1) * healthRate));
                                        result = true;
                                    }
                                }
                            }
                        }
                    }
                }
                if (result) {
					if (event.isCancelable()) {
						event.setCanceled(true);
					}
					return;
				}
				if (world.getLevelData().getGameRules().getBoolean(CaerulaArborModGameRules.NATURAL_EVOLUTION)) {
					if (!world.getEntitiesOfClass(Player.class, AABB.ofSize(new Vec3(x, y, z), 128, 128, 128), e -> true).isEmpty()) {
						if (!world.isClientSide()) {
							CaerulaArborModVariables.MapVariables.get(world).evo_point_breed = CaerulaArborModVariables.MapVariables.get(world).evo_point_breed + (entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 0.1;
							CaerulaArborModVariables.MapVariables.get(world).syncData(world);
							WorldEvolution.BREED.update(world);
							SpecialEvolution.SILENCE.addPoints(world, (entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 0.1);
							SpecialEvolution.SUBLIMATION.addPoints(world, SpecialEvolution.pointsAtHeight(entity, (entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 0.1));
						}
					}
				}
			}
			if (sourceent instanceof Player) {
                if (entity != null && sourceent != null) {
                    double perc = 0;
                    double evo = 0;
                    if (entity instanceof Monster || (entity instanceof Mob _mobEnt ? (Entity) _mobEnt.getTarget() : null) == sourceent) {
                        if (Echo.VISSIS.ratio(sourceent) != 0) {
                            evo = CaerulaArborModVariables.MapVariables.get(world).evo_point_subsisting;
                            if (evo >= 3) {
                                perc = 0.15;
                            } else {
                                perc = 0.1;
                            }
                            if (Math.random() < perc) {
                                EchoRewards.grant(world, x, y, z, entity);
                                EchoRewards.grant(world, x, y, z, entity);
                                ChangePlayerLPOrShieldProcedure.execute(sourceent, true, -1);
                                if (evo >= 3) {
                                    boolean result = false;
                                    if (sourceent != null) {
                                        result = LifePointUtils.getShieldPoint(sourceent) > 0;
                                    }
                                    if (result) {
                                        ChangePlayerLPOrShieldProcedure.execute(sourceent, false, -1);
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (entity == null || sourceent == null)
                return;
            String name = "";
            if (!world.getLevelData().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
                return;
            }
            if (sourceent instanceof Player && PlayerEvolution.canEvolve(sourceent)) {
                if (IsSeabornBossProcedure.execute(entity)) {
                    name = "caerula_arbor_reunite:gameplay/gene_sample_drop_boss";
                } else if (entity.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanelite")))) {
                    name = "caerula_arbor_reunite:gameplay/gene_sample_drop_elite";
                } else if (entity.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
                    name = "caerula_arbor_reunite:gameplay/gene_sample_drop_normal";
                }
                if (!(name).isEmpty()) {
                    if (!world.isClientSide() && world.getServer() != null) {
                        for (ItemStack itemstackiterator : world.getServer().getLootData().getLootTable(new ResourceLocation((name).toLowerCase(Locale.ENGLISH)))
                                .getRandomItems(new LootParams.Builder((ServerLevel) world).create(LootContextParamSets.EMPTY))) {
                            if (world instanceof ServerLevel _level) {
                                ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, itemstackiterator);
                                entityToSpawn.setPickUpDelay(10);
                                entityToSpawn.setUnlimitedLifetime();
                                _level.addFreshEntity(entityToSpawn);
                            }
                        }
                    }
                }
            }
        }
	}
}