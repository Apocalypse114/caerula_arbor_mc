package net.apocalypse.careunite.events.boss;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.entity.*;
import net.apocalypse.careunite.entity.seaborn.HighmoreEntity;
import net.apocalypse.careunite.entity.seaborn.IzumikEntity;
import net.apocalypse.careunite.entity.seaborn.MartusEntity;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.ArrayList;

@Mod.EventBusSubscriber
public class BossKilledEvents {
	@SubscribeEvent
	public static void onEntityDeath(LivingDeathEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event, event.getEntity().level(), event.getEntity());
		}
	}

    private static void execute(@Nullable Event event, LevelAccessor world, Entity entity) {
		if (entity == null)
			return;
        if (event != null && !event.isCanceled()) {
            if (entity instanceof CompassionPrayerEntity entity4) {
                if ((entity instanceof CompassionPrayerEntity _datEntI ? _datEntI.getEntityData().get(CompassionPrayerEntity.DATA_PHASE) : 0) == 0
                        && (entity instanceof CompassionPrayerEntity _datEntI ? _datEntI.getEntityData().get(CompassionPrayerEntity.DATA_REVIVE_TICK) : 0) <= 0) {
                    if (event.isCancelable()) {
                        event.setCanceled(true);
                    }
                    if (entity instanceof CompassionPrayerEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(CompassionPrayerEntity.DATA_REVIVE_TICK, 200);
                    if (!entity4.level().isClientSide())
                        entity4.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 200, 1, false, false));
                    if (!entity4.level().isClientSide())
                        entity4.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.FAKE_DEATH.get(), 200, 1, false, false));
                }
            }
            if (entity instanceof MartusEntity entity3) {
                if ((entity instanceof MartusEntity _datEntI ? _datEntI.getEntityData().get(MartusEntity.DATA_phase) : 0) == 0) {
                    if (event.isCancelable()) {
                        event.setCanceled(true);
                    }
                    entity3.removeEffect(CaerulaArborModMobEffects.INVULNERABLE.get());
                    if (!entity3.level().isClientSide())
                        entity3.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 200, 1, false, false));
                    if (!entity3.level().isClientSide())
                        entity3.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.FAKE_DEATH.get(), 200, 1, false, false));
                    if (entity instanceof MartusEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(MartusEntity.DATA_phase, 1);
                    if (entity instanceof MartusEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(MartusEntity.DATA_skillp1, 600);
                    if (entity instanceof MartusEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(MartusEntity.DATA_skillp2, 200);
                }
            }
            if (entity instanceof IzumikEntity livingEntity28) {
                if ((entity instanceof IzumikEntity _datEntI ? _datEntI.getEntityData().get(IzumikEntity.DATA_phase) : 0) == 0) {
                    if (event.isCancelable()) {
                        event.setCanceled(true);
                    }
                    livingEntity28.setHealth((float) (livingEntity28.getMaxHealth() * 0.6));
                    if (!livingEntity28.level().isClientSide())
                        livingEntity28.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 300, 1, false, false));
                    if (entity instanceof IzumikEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(IzumikEntity.DATA_phase, 1);
                    if (livingEntity28.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())) {
                        livingEntity28.getAttribute(BabelAttributes.DEFENSE.get())
                                .setBaseValue((livingEntity28.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())
                                        ? livingEntity28.getAttribute(BabelAttributes.DEFENSE.get()).getBaseValue()
                                        : 0) + 2);
                    }
                } else if ((entity instanceof IzumikEntity _datEntI ? _datEntI.getEntityData().get(IzumikEntity.DATA_phase) : 0) == 1 && CaerulaArborModVariables.MapVariables.get(world).strategy_silence >= 3) {
                    if (event.isCancelable()) {
                        event.setCanceled(true);
                    }
                    if (!livingEntity28.level().isClientSide())
                        livingEntity28.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 200, 1, false, false));
                    if (!livingEntity28.level().isClientSide())
                        livingEntity28.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.FAKE_DEATH.get(), 200, 1, false, false));
                    if (entity instanceof IzumikEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(IzumikEntity.DATA_phase, 2);
                    if (livingEntity28.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())) {
                        livingEntity28.getAttribute(BabelAttributes.DEFENSE.get())
                                .setBaseValue((livingEntity28.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())
                                        ? livingEntity28.getAttribute(BabelAttributes.DEFENSE.get()).getBaseValue()
                                        : 0) + 2);
                    }
                } else {
                    for (Entity entityiterator : new ArrayList<>(world.players())) {
                        if ((entity.level().dimension()) == (entityiterator.level().dimension())) {
                            if (entityiterator instanceof ServerPlayer _player) {
                                Advancement _adv = _player.server.getAdvancements().getAdvancement(new ResourceLocation("caerula_arbor_reunite:stella_caerula"));
                                AdvancementProgress _ap = _player.getAdvancements().getOrStartProgress(_adv);
                                if (!_ap.isDone()) {
                                    for (String criteria : _ap.getRemainingCriteria())
                                        _player.getAdvancements().award(_adv, criteria);
                                }
                            }
                        }
                    }
                }
            }
            if (entity instanceof RouteShaperEntity entity2) {
                if (CaerulaArborModVariables.MapVariables.get(world).strategy_subsisting >= 4) {
                    if ((entity instanceof RouteShaperEntity _datEntI ? _datEntI.getEntityData().get(RouteShaperEntity.DATA_phase) : 0) == 0) {
                        if (event.isCancelable()) {
                            event.setCanceled(true);
                        }
                        if (entity instanceof RouteShaperEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(RouteShaperEntity.DATA_phase, 1);
                        if (!entity2.level().isClientSide())
                            entity2.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 200, 1, false, false));
                        if (!entity2.level().isClientSide())
                            entity2.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.FAKE_DEATH.get(), 200, 1, false, false));
                    }
                }
            }
            if (entity instanceof HighmoreEntity entity1) {
                if ((entity instanceof HighmoreEntity _datEntI ? _datEntI.getEntityData().get(HighmoreEntity.DATA_phase) : 0) == 0) {
                    if (event.isCancelable()) {
                        event.setCanceled(true);
                    }
                    if (!entity1.level().isClientSide())
                        entity1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 400, 1, false, false));
                    if (!entity1.level().isClientSide())
                        entity1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.FAKE_DEATH.get(), 400, 0, false, false));
                    CaerulaArborMod.queueServerWork(300, () -> {
                        if (entity instanceof HighmoreEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(HighmoreEntity.DATA_phase, 1);
                    });
                } else if ((entity instanceof HighmoreEntity _datEntI ? _datEntI.getEntityData().get(HighmoreEntity.DATA_phase) : 0) == 1 && CaerulaArborModVariables.MapVariables.get(world).strategy_silence >= 3) {
                    if (event.isCancelable()) {
                        event.setCanceled(true);
                    }
                    if (!entity1.level().isClientSide())
                        entity1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 200, 1, false, false));
                    if (!entity1.level().isClientSide())
                        entity1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.FAKE_DEATH.get(), 200, 1, false, false));
                    CaerulaArborMod.queueServerWork(150, () -> {
                        if (entity instanceof HighmoreEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(HighmoreEntity.DATA_phase, 2);
                    });
                } else {
                    for (Entity entityiterator : new ArrayList<>(world.players())) {
                        if ((entity.level().dimension()) == (entityiterator.level().dimension())) {
                            if (entityiterator instanceof ServerPlayer _player) {
                                Advancement _adv = _player.server.getAdvancements().getAdvancement(new ResourceLocation("caerula_arbor_reunite:precious_days"));
                                AdvancementProgress _ap = _player.getAdvancements().getOrStartProgress(_adv);
                                if (!_ap.isDone()) {
                                    for (String criteria : _ap.getRemainingCriteria())
                                        _player.getAdvancements().award(_adv, criteria);
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}