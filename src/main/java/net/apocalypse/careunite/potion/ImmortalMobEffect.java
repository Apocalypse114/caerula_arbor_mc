
package net.apocalypse.careunite.potion;

import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffect;

import com.susen36.babel.init.BabelAttributes;
import net.minecraft.world.level.LevelAccessor;

import java.util.List;
import java.util.ArrayList;

public class ImmortalMobEffect extends MobEffect {
	public ImmortalMobEffect() {
		super(MobEffectCategory.NEUTRAL, -4648944);
		this.addAttributeModifier(BabelAttributes.ELEMENTAL_RESISTANCE.get(), "bcdd0e0f-6ece-3c18-9266-a804849cd8fc", 100, AttributeModifier.Operation.ADDITION);
		this.addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, "7626f02f-92bf-3575-935f-e06e87d78bd1", 10, AttributeModifier.Operation.ADDITION);
	}

	@Override
	public List<ItemStack> getCurativeItems() {
		ArrayList<ItemStack> cures = new ArrayList<ItemStack>();
		return cures;
	}

	@Override
	public void addAttributeModifiers(LivingEntity entity, AttributeMap attributeMap, int amplifier) {
		super.addAttributeModifiers(entity, attributeMap, amplifier);
        if (entity == null)
            return;
        entity.getPersistentData().putBoolean("immortalTriggered", false);
    }

	@Override
	public void applyEffectTick(LivingEntity entity, int amplifier) {
        LevelAccessor world = entity.level();
        double ang = 0;
        ang = Mth.nextDouble(RandomSource.create(), 0, 6.283);
        if (world instanceof ServerLevel _level)
            _level.sendParticles(CaerulaArborModParticleTypes.IMMORTAL_PTC.get(), (entity.getX() + 1.5 * Math.sin(ang)), (entity.getY() + 1.25), (entity.getZ() + 1.5 * Math.cos(ang)), 1, 0.1, 2, 0.1, 0.2);
    }

	@Override
	public void removeAttributeModifiers(LivingEntity entity, AttributeMap attributeMap, int amplifier) {
		super.removeAttributeModifiers(entity, attributeMap, amplifier);
        LevelAccessor world = entity.level();
        if (entity == null)
            return;
        if (entity.getPersistentData().getBoolean("immortalTriggered")) {
            entity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:immortal_punishment")))),
((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 2);
        }
        entity.getPersistentData().putBoolean("immortalTriggered", false);
    }

	@Override
	public boolean isDurationEffectTick(int duration, int amplifier) {
		return (duration % 2 == 0);
	}
}
