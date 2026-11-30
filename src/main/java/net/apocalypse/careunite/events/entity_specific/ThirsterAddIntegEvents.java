package net.apocalypse.careunite.events.entity_specific;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.entity.ThirsterEntity;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Comparator;
import java.util.List;

@Mod.EventBusSubscriber
public class ThirsterAddIntegEvents {
	@SubscribeEvent
	public static void entityTakesDamage(LivingDamageEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getEntity(), event.getAmount());
		}
	}

    private static void execute(LevelAccessor world, double x, double y, double z, Entity entity, double amount) {
		if (entity == null)
			return;
		double maxH = 0;
		double interg = 0;
		double dura = 0;
		if (entity instanceof ThirsterEntity livingEntity9) {
			if (!entity.isAlive()) {
				return;
			}
			dura = entity instanceof ThirsterEntity _datEntI ? _datEntI.getEntityData().get(ThirsterEntity.DATA_DURATION) : 0;
			interg = entity instanceof ThirsterEntity _datEntI ? _datEntI.getEntityData().get(ThirsterEntity.DATA_INTEGRATION) : 0;
			maxH = livingEntity9.getMaxHealth();
			if (entity instanceof ThirsterEntity _datEntSetI)
				_datEntSetI.getEntityData().set(ThirsterEntity.DATA_INTEGRATION, (int) (interg + Math.max(1, amount)));
			interg = interg + Math.max(1, amount);
			if (interg >= maxH * 0.15 && dura <= 0) {
                if (entity != null) {
                    double num = 0;
                    Entity enemy = null;
                    new Object() {
                        void timedLoop(int timedloopiterator, int timedlooptotal, int ticks) {
                            double d = 0;
                            double angle = 0;
                            d = timedloopiterator * 4;
                            for (int index0 = 0; index0 < 120; index0++) {
                                angle = index0 * 3;
                                if (world instanceof ServerLevel _level)
                                    _level.sendParticles(ParticleTypes.CLOUD, (x + d * Math.sin(angle)), (y + 0.5), (z + d * Math.cos(angle)), 2, 0.1, 0.1, 0.1, 0.1);
                            }
                            final int tick2 = ticks;
                            CaerulaArborMod.queueServerWork(tick2, () -> {
                                if (timedlooptotal > timedloopiterator + 1) {
                                    timedLoop(timedloopiterator + 1, timedlooptotal, tick2);
                                }
                            });
                        }
                    }.timedLoop(0, 5, 1);
                    if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:thirster_shield_gain")), SoundSource.HOSTILE, (float) 2.5, 1);
                        } else {
                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:thirster_shield_gain")), SoundSource.HOSTILE, (float) 2.5, 1, false);
                        }
                    }
                    num = entity instanceof ThirsterEntity _datEntI ? _datEntI.getEntityData().get(ThirsterEntity.DATA_DIZZY_NUM) : 0;
                    enemy = entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                    final Vec3 _center = new Vec3(x, y, z);
                    List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(40 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                    for (Entity entityiterator : _entfound) {
                        if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
                            if (!(entityiterator == enemy)) {
                                continue;
                            }
                        }
                        if (!(entityiterator instanceof LivingEntity)) {
                            continue;
                        }
                        if (entityiterator instanceof Player) {
                            if (new Object() {
                                public boolean checkGamemode(Entity _ent) {
                                    if (_ent instanceof ServerPlayer _serverPlayer) {
                                        return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.CREATIVE;
                                    } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                                        return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null
                                                && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.CREATIVE;
                                    }
                                    return false;
                                }
                            }.checkGamemode(entityiterator) || new Object() {
                                public boolean checkGamemode(Entity _ent) {
                                    if (_ent instanceof ServerPlayer _serverPlayer) {
                                        return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.SPECTATOR;
                                    } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                                        return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null
                                                && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.SPECTATOR;
                                    }
                                    return false;
                                }
                            }.checkGamemode(entityiterator)) {
                                continue;
                            }
                        }
                        if (entity.distanceTo(entityiterator) < 20) {
                            if (entityiterator instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.DIZZY.get(), 160, 0, false, false));
                            num = num - 1;
                            if (num <= 1) {
                                break;
                            }
                        }
                    }
                }
                if (entity instanceof ThirsterEntity _datEntSetI)
					_datEntSetI.getEntityData().set(ThirsterEntity.DATA_INTEGRATION, 0);
				if (entity instanceof ThirsterEntity _datEntSetI)
					_datEntSetI.getEntityData().set(ThirsterEntity.DATA_DURATION, 400);
				if (livingEntity9.getAttributes().hasAttribute(CaerulaArborModAttributes.LIVING_BARRIER.get())) {
                    livingEntity9.getAttribute(CaerulaArborModAttributes.LIVING_BARRIER.get()).setBaseValue(maxH - livingEntity9.getHealth());
                }
			}
		}
	}
}