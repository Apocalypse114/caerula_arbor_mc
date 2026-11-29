package net.apocalypse.careunite.events;

import net.apocalypse.careunite.entity.SkadiCorruptedEntity;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class CorruptedHitFuncEvents {
	@SubscribeEvent
	public static void entityTakesDamage(LivingDamageEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event.getSource(), event.getEntity(), event.getAmount());
		}
	}

    private static void execute(DamageSource damagesource, Entity entity, double amount) {
		if (damagesource == null || entity == null)
			return;
		double deal = 0;
		if (entity instanceof SkadiCorruptedEntity entity1) {
            boolean result = true;
            Entity entity2 = damagesource.getEntity();
            if (entity2 != null) {
                if (!entity2.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:is_humanside")))) {
                    result = entity2 instanceof Player;
                }
            }

            if (result) {
                if ((entity instanceof SkadiCorruptedEntity _datEntI ? _datEntI.getEntityData().get(SkadiCorruptedEntity.DATA_phase) : 0) > 1.5) {
                    return;
                }
                deal = (entity instanceof SkadiCorruptedEntity _datEntI ? _datEntI.getEntityData().get(SkadiCorruptedEntity.DATA_deal) : 0) + amount;
                if (entity instanceof SkadiCorruptedEntity _datEntSetI)
                    _datEntSetI.getEntityData().set(SkadiCorruptedEntity.DATA_deal, (int) deal);
                if (deal >= entity1.getMaxHealth() * 0.7) {
                    if (entity instanceof SkadiCorruptedEntity _datEntSetL)
                        _datEntSetL.getEntityData().set(SkadiCorruptedEntity.DATA_mayCorrupt, false);
                    if ((entity instanceof SkadiCorruptedEntity _datEntI ? _datEntI.getEntityData().get(SkadiCorruptedEntity.DATA_phase) : 0) > 0.5) {
                        return;
                    }
                    if (entity instanceof SkadiCorruptedEntity) {
                        ((SkadiCorruptedEntity) entity).setAnimation("animation.skadi_corrupted.convert_in_1");
                    }
                    if (!entity1.level().isClientSide())
                        entity1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 9999, 9, false, false));
                    if (entity instanceof SkadiCorruptedEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(SkadiCorruptedEntity.DATA_duration, 10000);
                    if (entity instanceof SkadiCorruptedEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(SkadiCorruptedEntity.DATA_convertTick, 30);
                    if (entity instanceof SkadiCorruptedEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(SkadiCorruptedEntity.DATA_convertP, 10000);
                } else {
                    if (entity instanceof SkadiCorruptedEntity _datEntSetL)
                        _datEntSetL.getEntityData().set(SkadiCorruptedEntity.DATA_mayCorrupt, true);
                }
            }
        }
	}
}
