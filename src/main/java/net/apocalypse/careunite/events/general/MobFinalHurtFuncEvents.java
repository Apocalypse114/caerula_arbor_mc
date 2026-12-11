package net.apocalypse.careunite.events.general;

import com.susen36.babel.init.BabelEntityTypeTags;
import com.susen36.babel.util.LifePointUtils;
import net.apocalypse.careunite.core.CaerulaUtil.Rejections;
import net.apocalypse.careunite.core.Echo;
import net.apocalypse.careunite.core.PlayerEvolution;
import net.apocalypse.careunite.core.PlayerEvolution.Node;
import net.apocalypse.careunite.core.PlayerRejections;
import net.apocalypse.careunite.events.CheckRejectionEnchantmentEvents;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;
import net.apocalypse.careunite.init.CaerulaArborModGameRules;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.procedures.ReducePlayerLightsProcedure;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber
public class MobFinalHurtFuncEvents {
	@SubscribeEvent
	public static void entityTakesDamage(LivingDamageEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getSource(), event.getEntity(), event.getAmount());
		}
	}

    private static void execute(LevelAccessor world, double x, double y, double z, DamageSource damagesource, Entity entity, double amount) {
		if (damagesource == null || entity == null)
			return;
		Entity sss = null;
		sss = damagesource.getEntity();
		if (sss instanceof LivingEntity _livEnt1 && _livEnt1.hasEffect(CaerulaArborModMobEffects.ATTACK_COUNTER_BACK.get())) {
			sss.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ocean_real")))),
					(float) (Math.min(amount, entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 0.33));
			if (world instanceof Level _level) {
				if (!_level.isClientSide()) {
					_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("enchant.thorns.hit")), SoundSource.NEUTRAL, 2, Mth.nextInt(RandomSource.create(), (int) 0.75, (int) 1.2));
				} else {
					_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("enchant.thorns.hit")), SoundSource.NEUTRAL, 2, Mth.nextInt(RandomSource.create(), (int) 0.75, (int) 1.2), false);
				}
			}
		}
        if (entity != null && sss != null) {
            double rate1 = 0;
            double per = 0;
            double light = 0;
            if (!((entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).player_oceanization > 2)) {
                if (entity instanceof Player livEnt) {
                    if (sss != null && sss.getType().is(BabelEntityTypeTags.SEABORN)) {
                        light = (entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).player_light;
                        if (light < 85 && PlayerRejections.belowFullMask(entity)) {
                            per = Math.min(amount / livEnt.getMaxHealth(), 1);
                            rate1 = 0.0025 + 0.0125 * per;
                            if (light < 1) {
                                rate1 = rate1 * 2;
                            } else if (light >= 50) {
                                rate1 = rate1 * 0.5;
                            }
                            if (CheckRejectionEnchantmentEvents.execute(world, entity)) {
                                rate1 = rate1 * 2;
                            }
                            if (Math.random() < rate1) {
                                Rejections rejection = Rejections.values()[Mth.nextInt(RandomSource.create(), 0, 3)];
                                if (!PlayerRejections.has(entity, rejection)) {
                                    PlayerRejections.set(entity, rejection, true);
                                    if (world instanceof Level _level1) {
                                        if (!_level1.isClientSide()) {
                                            _level1.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.zombie_villager.cure")), SoundSource.PLAYERS, 1, 1);
                                        } else {
                                            _level1.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.zombie_villager.cure")), SoundSource.PLAYERS, 1, 1, false);
                                        }
                                    }
                                    if (entity instanceof Player _player1 && !_player1.level().isClientSide())
                                        _player1.displayClientMessage(
                                                Component.literal(
                                                        (Component.translatable("item.caerula_arbor_reunite.rejection_key.description_0").getString() + "" + Component.translatable(("item.caerula_arbor_reunite.rejection_key.description_" + (rejection.index() + 1))).getString())),
                                                false);
                                    if (entity instanceof ServerPlayer _player1) {
                                        Advancement _adv = _player1.server.getAdvancements().getAdvancement(new ResourceLocation("caerula_arbor_reunite:to_we_many"));
                                        AdvancementProgress _ap = _player1.getAdvancements().getOrStartProgress(_adv);
                                        if (!_ap.isDone()) {
                                            for (String criteria : _ap.getRemainingCriteria())
                                                _player1.getAdvancements().award(_adv, criteria);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (entity != null && sss != null) {
            double barrier = 0;
            double rate = 0;
            double max = 0;
            double lvl = 0;
            if (sss instanceof Player livingEntity3 && PlayerEvolution.canEvolve(sss)) {
                barrier = livingEntity3.getAttributes().hasAttribute(CaerulaArborModAttributes.LIVING_BARRIER.get())
                        ? livingEntity3.getAttribute(CaerulaArborModAttributes.LIVING_BARRIER.get()).getBaseValue()
                        : 0;
                lvl = Node.BARRIER.level(sss);
                if (lvl >= 4) {
                    rate = 0.3;
                    max = 10;
                } else if (lvl >= 3) {
                    rate = 0.18;
                    max = 10;
                } else if (lvl >= 2) {
                    rate = 0.09;
                    max = 5;
                } else if (lvl >= 1) {
                    rate = 0.03;
                    max = 5;
                }
                max = max * livingEntity3.getMaxHealth();
                if (barrier < max && rate > 0) {
                    if (livingEntity3.getAttributes().hasAttribute(CaerulaArborModAttributes.LIVING_BARRIER.get()))
                        livingEntity3.getAttribute(CaerulaArborModAttributes.LIVING_BARRIER.get()).setBaseValue(Math.min(barrier + amount * rate, max));
                }
                rate = 0;
                lvl = Node.REAL_DAMAGE.level(sss);
                if (lvl >= 4) {
                    rate = 0.3;
                } else if (lvl >= 3) {
                    rate = 0.18;
                } else if (lvl >= 2) {
                    rate = 0.09;
                } else if (lvl >= 1) {
                    rate = 0.03;
                }
                if (rate > 0) {
                    if (entity != null && sss != null) {
                        double d = 0;
                        double h = 0;
                        if (!sss.isShiftKeyDown()) {
                            h = (entity instanceof LivingEntity _livEnt1 ? _livEnt1.getHealth() : -1) - amount;
                            d = Math.min((sss instanceof LivingEntity _livingEntity2 && _livingEntity2.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity2.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * rate, h - 1);
                            if (d > 0) {
                                entity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:oceankiller_damage")))), (float) d);
                                if (world instanceof ServerLevel _level)
                                    _level.sendParticles(ParticleTypes.GLOW_SQUID_INK, x, (y + 0.75), z, 3, 0.75, 0.75, 0.75, 0.1);
                            }
                        }
                    }
                }
            }
        }
        if (entity instanceof Player) {
            if (entity != null && sss != null) {
                if (entity != sss) {
                    if (entity instanceof Player) {
                        ReducePlayerLightsProcedure.execute(world, entity, Math.min(amount * 0.0025, 0.25));
                    }
                }
            }
            if (entity == null)
                return;
            double ddd = 0;
            double migGrow = 0;
            if (Echo.SPINDLING.ratio(entity) != 0 && world.getLevelData().getGameRules().getBoolean(CaerulaArborModGameRules.TARGET_LIFE_FUNCTION)) {
                ddd = (entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).damage_count;
                ddd = ddd + amount;
                {
                    double _setval = ddd;
                    entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                        capability.damage_count = _setval;
                        capability.syncPlayerVariables(entity);
                    });
                }
                if (ddd >= Math.max(0.025 * (entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1)
                        * LifePointUtils.getMaxLifePoint(entity), 20)) {
double _setval = 0;
entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
capability.damage_count = _setval;
capability.syncPlayerVariables(entity);
});
migGrow = CaerulaArborModVariables.MapVariables.get(world).strategy_grow;
                    if (migGrow >= 3 && Math.random() < 0.125 || migGrow < 3 && Math.random() < 0.1) {
                        if (entity instanceof Player _player) {
                            ItemStack _setstack = new ItemStack(CaerulaArborModItems.MAX_LP_FOOD.get()).copy();
                            _setstack.setCount(1);
                            ItemHandlerHelper.giveItemToPlayer(_player, _setstack);
                        }
                    }
                }
            }
        }
	}
}