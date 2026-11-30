package net.apocalypse.careunite.events.entity_specific;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.entity.FlamarineStatueEntity;
import net.apocalypse.careunite.entity.FlamarineGolemEntity;

import javax.annotation.Nullable;

@Mod.EventBusSubscriber
public class FlamarineHurtEvents {
	@SubscribeEvent
	public static void onEntityAttacked(LivingHurtEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event, event.getSource(), event.getEntity(), event.getAmount());
		}
	}

    private static void execute(@Nullable Event event, DamageSource damagesource, Entity entity, double amount) {
		if (damagesource == null || entity == null)
			return;
		double gap = 0;
		double ratie = 0;
		double add = 0;
		gap = entity.tickCount - (entity instanceof LivingEntity _livEnt ? _livEnt.getLastHurtByMobTimestamp() : 0);
		ratie = 1;
		if (damagesource.is(TagKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("minecraft:bypasses_invulnerability")))) {
			return;
		}
		if (entity instanceof FlamarineStatueEntity || entity instanceof FlamarineGolemEntity) {
			if (gap < 10) {
				ratie = Math.max(gap * 0.1, 0.5);
			}
			if (entity instanceof FlamarineStatueEntity livEnt) {
				if (livEnt.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())) {
                    livEnt.getAttribute(BabelAttributes.DEFENSE.get())
                            .setBaseValue(Math.max((livEnt.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())
                                    ? livEnt.getAttribute(BabelAttributes.DEFENSE.get()).getBaseValue()
                                    : 0) - 0.5, 1));
                }
				if (livEnt.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get())) {
                    livEnt.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get())
                            .setBaseValue(Math.max((livEnt.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get())
                                    ? livEnt.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get()).getBaseValue()
                                    : 0) - 2, 15));
                }
				if (event instanceof LivingHurtEvent _hurt) {
					_hurt.setAmount((float) Math.min(amount * ratie, livEnt.getMaxHealth() * 0.5));
				}
			} else {
				add = entity instanceof FlamarineGolemEntity _datEntI ? _datEntI.getEntityData().get(FlamarineGolemEntity.DATA_addition) : 0;
				if (event instanceof LivingHurtEvent _hurt) {
                    LivingEntity _livEnt = (LivingEntity) entity;
                    _hurt.setAmount((float) Math.min(amount * ratie, _livEnt.getMaxHealth() * 0.34));
				}
				if (add > 0) {
                    LivingEntity _livingEntity15 = (LivingEntity) entity;
                    if (_livingEntity15.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())) {
                        _livingEntity15.getAttribute(BabelAttributes.DEFENSE.get())
                                .setBaseValue((_livingEntity15.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())
                                        ? _livingEntity15.getAttribute(BabelAttributes.DEFENSE.get()).getBaseValue()
                                        : 0) + 1);
                    }
                    LivingEntity _livingEntity17 = (LivingEntity) entity;
                    if (_livingEntity17.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get())) {
                        _livingEntity17.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get())
                                .setBaseValue((_livingEntity17.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get())
                                        ? _livingEntity17.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get()).getBaseValue()
                                        : 0) + 1.5);
                    }
					if (entity instanceof FlamarineGolemEntity _datEntSetI)
						_datEntSetI.getEntityData().set(FlamarineGolemEntity.DATA_addition, (int) (add - 1));
				}
			}
		}
	}
}