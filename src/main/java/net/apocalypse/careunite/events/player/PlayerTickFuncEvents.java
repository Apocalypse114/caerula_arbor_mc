package net.apocalypse.careunite.events.player;

import net.apocalypse.careunite.core.CaerulaUtil.Rejections;
import net.apocalypse.careunite.core.Echo;
import net.apocalypse.careunite.core.EchoRewards;
import net.apocalypse.careunite.core.PlayerRejections;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;
import net.apocalypse.careunite.init.CaerulaArborModGameRules;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.procedures.LightIsCeasedProcedure;
import net.apocalypse.careunite.procedures.LightIsDimProcedure;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

@Mod.EventBusSubscriber
public class PlayerTickFuncEvents {
	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			execute(event.player.level(), event.player.getX(), event.player.getY(), event.player.getZ(), event.player);
		}
	}

    private static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
        double modifi = 0;
        double light = 0;
        double rate = 0;
        double rejection = 0;
        double ttt = 0;
        double rep = 0;
        if (!world.isClientSide()) {
            if (world.getLevelData().getGameRules().getBoolean(CaerulaArborModGameRules.NATURAL_GAIN_CALL_OF_WE_MANY)) {
                ttt = world.dayTime();
                if (ttt % 24000 == 13500) {
                    light = (entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).player_light;
                    if (light < 85) {
                        rate = 0.15;
                        if (light < 1) {
                            rate = rate * 2;
                        } else if (light >= 50) {
                            rate = rate * 0.5;
                        }
                        if (Math.random() < rate) {
                            rep = 1;
                            if ((CaerulaArborModVariables.MapVariables.get(world).strategy_silence > 0)) {
                                rep = 2;
                            }
                            for (int index1 = 0; index1 < (int) rep; index1++) {
                                rejection = Echo.chooseAvailableId(entity);
                                if (rejection >= 0) {
                                    Echo.setDuration(entity, rejection, 2400);
                                    if (world instanceof Level _level) {
                                        if (!_level.isClientSide()) {
                                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:echo_trigger")), SoundSource.PLAYERS, 1, 1);
                                        } else {
                                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:echo_trigger")), SoundSource.PLAYERS, 1, 1, false);
                                        }
                                    }
                                    if (entity instanceof Player _player1 && !_player1.level().isClientSide())
                                        _player1.displayClientMessage(
                                                Component.literal(("§c" + Component.translatable("gameplay.caerula_arbor_reunite.echo.get").getString() + Component.translatable(Echo.displayName(rejection)).getString())), false);
                                    EchoRewards.resetLimit(entity, rejection, 2400);
                                }
                            }
                        }
                    }
                }
            }
        }
        if (entity.tickCount % 10 != 0) {
			return;
		}
		if (entity.tickCount % 20 == 0) {
			Echo.tickDurations(entity);
		}
        double migEvo = 0;
        if (Echo.EXPLORE.ratio(entity) != 0) {
            migEvo = CaerulaArborModVariables.MapVariables.get(world).strategy_migration;
            if (migEvo >= 3) {
                if (entity instanceof LivingEntity _entity2 && !_entity2.level().isClientSide())
                    _entity2.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_KNOCKACK_RESISTANVCE.get(), 40, 1, false, false));
            } else {
                if (entity instanceof LivingEntity _entity2 && !_entity2.level().isClientSide())
                    _entity2.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_KNOCKACK_RESISTANVCE.get(), 40, 0, false, false));
            }
        }
        if (Echo.FIGHT.ratio(entity) != 0) {
            if (entity instanceof LivingEntity _entity2 && !_entity2.level().isClientSide())
                _entity2.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ECHO_FIGHT.get(), 40, 0, false, false));
            final Vec3 _center = entity.position();
            List<Player> _entfound = world.getEntitiesOfClass(Player.class, new AABB(_center, _center).inflate(12), e -> e != entity);
            for (Player entityiterator : _entfound) {
                entityiterator.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ECHO_FIGHT.get(), 40, 0, false, false));
            }
        }
        if (entity.tickCount % 600 == 0) {
            if (Echo.ADAPT.ratio(entity) != 0) {
                migEvo = CaerulaArborModVariables.MapVariables.get(world).strategy_grow;
                if (entity instanceof LivingEntity _entity2 && !_entity2.level().isClientSide())
                    _entity2.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 200, 0, false, false));
                if (migEvo >= 3) {
                    if (entity instanceof LivingEntity _entity2 && !_entity2.level().isClientSide())
                        _entity2.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.SUB_HAEMO.get(), 160, 0, false, false));
                }
            }
        }
        double coin = 0;
        int lvl = 0;
        int lvlGreat = 0;
        coin = (entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null)
                .orElseGet(CaerulaArborModVariables.PlayerVariables::new)).plauyer_balance;
        if (coin > 0) {
            lvl = (int) (coin / 4);
            if (lvl > 400) lvl = 400;
            lvlGreat = lvl / 100;
            lvl = lvl % 100;
            if (entity instanceof LivingEntity _entity1 && !_entity1.level().isClientSide()) {
                if (lvlGreat > 0)
                    _entity1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.CHALISE_GREAT_BOOST.get(), 20, lvlGreat + 1, false, false));
                if (lvl > 0)
                    _entity1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.CHALISE_BOOST.get(), 20, lvl + 1, false, false));
            }
        }
        if (new Object() {
			public boolean checkGamemode(Entity _ent) {
				if (_ent instanceof ServerPlayer _serverPlayer) {
					return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.SPECTATOR;
				} else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
					return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.SPECTATOR;
				}
				return false;
			}
		}.checkGamemode(entity)) {
			if (entity instanceof LivingEntity _livingEntity3 && _livingEntity3.getAttributes().hasAttribute(CaerulaArborModAttributes.NUMB.get()))
				_livingEntity3.getAttribute(CaerulaArborModAttributes.NUMB.get()).setBaseValue(0);
		}
		if (PlayerRejections.has(entity, Rejections.HAEMOPHILIA)) {
			if (!(entity instanceof LivingEntity _livEnt4 && _livEnt4.hasEffect(CaerulaArborModMobEffects.HAEMOPHILIA.get()))) {
				if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
					_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.HAEMOPHILIA.get(), 200, 1, false, false));
			}
		} else {
			if (entity instanceof LivingEntity _entity)
				_entity.removeEffect(CaerulaArborModMobEffects.HAEMOPHILIA.get());
		}
		if (PlayerRejections.has(entity, Rejections.FLESHDEFORMITY)) {
			if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
				_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.FLESHDEFORMITY.get(), 200, 1, false, false));
		} else {
			if (entity instanceof LivingEntity _entity)
				_entity.removeEffect(CaerulaArborModMobEffects.FLESHDEFORMITY.get());
		}
		if (PlayerRejections.has(entity, Rejections.DISCONCENTRATION) && PlayerRejections.has(entity, Rejections.HAEMOPHILIA) && PlayerRejections.has(entity, Rejections.NEURODEGRESSION) && PlayerRejections.has(entity, Rejections.FLESHDEFORMITY)) {
			if (entity instanceof ServerPlayer _player) {
				Advancement _adv = _player.server.getAdvancements().getAdvancement(new ResourceLocation("caerula_arbor_reunite:to_dance_with_we_many"));
				AdvancementProgress _ap = _player.getAdvancements().getOrStartProgress(_adv);
				if (!_ap.isDone()) {
					for (String criteria : _ap.getRemainingCriteria())
						_player.getAdvancements().award(_adv, criteria);
				}
			}
		}
		modifi = 1;
		if (LightIsDimProcedure.execute(entity)) {
			modifi = 1.2;
		} else if (LightIsCeasedProcedure.execute(entity)) {
			modifi = 1.5;
		}
		if ((entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).player_oceanization >= 3) {
			modifi = modifi * 0.33;
		}
        (entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).copy();
        if ((entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).player_oceanization >= 3) {
			if (entity.isUnderWater()) {
				if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
					_entity.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 20, 0));
				if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
					_entity.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 20, 0));
			}
		}
	}
}