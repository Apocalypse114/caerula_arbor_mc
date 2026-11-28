
package net.apocalypse.careunite.potion;

import net.minecraft.world.entity.Entity;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.GuiGraphics;

import net.apocalypse.careunite.init.CaerulaArborModAttributes;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.ArrayList;

public class TrailBuffMobEffect extends MobEffect {
	public TrailBuffMobEffect() {
		super(MobEffectCategory.NEUTRAL, -10053121);
		this.addAttributeModifier(CaerulaArborModAttributes.SANITY_RATE.get(), "204fd8a1-28dc-3106-bb46-8c9977e6079d", 1, AttributeModifier.Operation.MULTIPLY_BASE);
	}

	@Override
	public List<ItemStack> getCurativeItems() {
		ArrayList<ItemStack> cures = new ArrayList<ItemStack>();
		return cures;
	}

	@Override
	public void applyEffectTick(LivingEntity entity, int amplifier) {
		if (entity.isAlive()) {
			if (entity.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
				if (CaerulaArborModVariables.MapVariables.get(entity.level()).strategy_silence >= 2) {
                    double amount = entity.getMaxHealth() * 0.0025;
                    if((Entity) entity instanceof LivingEntity living){
                        living.heal((float) amount);
                    }
                } else if (CaerulaArborModVariables.MapVariables.get(entity.level()).strategy_subsisting >= 3) {
                    double amount = entity.getMaxHealth() * 0.001;
                    if((Entity) entity instanceof LivingEntity living){
                        living.heal((float) amount);
                    }
                }
				if (!entity.level().isClientSide())
					entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.RUNNING_ON_TRAIL.get(), 5, 0, false, false));
			} else if (entity instanceof Player entity1) {
				if ((entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).player_oceanization >= 3) {
					if (CaerulaArborModVariables.MapVariables.get(entity.level()).strategy_silence >= 2) {
                        double amount = entity1.getMaxHealth() * 0.0025;
                        if((Entity) entity instanceof LivingEntity living){
                            living.heal((float) amount);
                        }
                    } else if (CaerulaArborModVariables.MapVariables.get(entity.level()).strategy_subsisting >= 3) {
                        double amount = entity1.getMaxHealth() * 0.001;
                        if((Entity) entity instanceof LivingEntity living){
                            living.heal((float) amount);
                        }
                    }
					if (!entity1.level().isClientSide())
						entity1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.RUNNING_ON_TRAIL.get(), 5, 0, false, false));
					if (!entity1.level().isClientSide())
						entity1.addEffect(new MobEffectInstance(MobEffects.JUMP, 5, 0, false, false));
				}
			}
		}
	}

	@Override
	public boolean isDurationEffectTick(int duration, int amplifier) {
		return true;
	}

	@Override
	public void initializeClient(java.util.function.Consumer<IClientMobEffectExtensions> consumer) {
		consumer.accept(new IClientMobEffectExtensions() {
			@Override
			public boolean isVisibleInInventory(MobEffectInstance effect) {
				return false;
			}

			@Override
			public boolean renderInventoryText(MobEffectInstance instance, EffectRenderingInventoryScreen<?> screen, GuiGraphics guiGraphics, int x, int y, int blitOffset) {
				return false;
			}

			@Override
			public boolean isVisibleInGui(MobEffectInstance effect) {
				return false;
			}
		});
	}
}
