
package net.apocalypse.careunite.potion;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.entity.IshmaelEntity;
import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TrappedMobEffect extends MobEffect {
	public TrappedMobEffect() {
		super(MobEffectCategory.HARMFUL, -26113);
		this.addAttributeModifier(Attributes.MOVEMENT_SPEED, "10f96171-1a53-3a1b-b8aa-3fb515934964", -1, AttributeModifier.Operation.MULTIPLY_TOTAL);
		this.addAttributeModifier(BabelAttributes.MAGIC_RESISTANCE.get(), "b17e0e24-6b28-3617-a763-7b5e4a61dc7f", -15, AttributeModifier.Operation.ADDITION);
	}

	@Override
	public List<ItemStack> getCurativeItems() {
		ArrayList<ItemStack> cures = new ArrayList<ItemStack>();
		cures.add(new ItemStack(Items.TOTEM_OF_UNDYING));
		return cures;
	}

	@Override
	public void applyEffectTick(LivingEntity entity, int amplifier) {
        LevelAccessor world = entity.level();
        double x = entity.getX();
        double y = entity.getY();
        double z = entity.getZ();
        if (entity == null)
            return;
        Entity caster = null;
        entity.setDeltaMovement(new Vec3(0, 0, 0));
        if (entity.tickCount % 10 == 0) {
            if (world instanceof ServerLevel _level)
                _level.sendParticles(CaerulaArborModParticleTypes.TRAPPED_PARTICLE.get(), x, (y + entity.getBbHeight() * 0.5), z, 2, (entity.getBbWidth() * 0.5), (entity.getBbHeight() * 0.5), (entity.getBbWidth() * 0.5), 0);
        }
        if (entity.tickCount % 20 == 0) {
            if ((double) amplifier > 0) {
                caster = world.getEntitiesOfClass(IshmaelEntity.class, AABB.ofSize(new Vec3(x, y, z), 48, 48, 48), e -> true).stream().sorted(new Object() {
                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                        return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
                    }
                }.compareDistOf(x, y, z)).findFirst().orElse(null);
                if (!(caster == null)) {
                    entity.invulnerableTime = 0;
LivingEntity _livingEntity11 = (LivingEntity) caster;
entity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ishmael_magic")))),
(float) ((_livingEntity11.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity11.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * 0.4));
                    entity.invulnerableTime = 0;
                }
            }
        }
    }

	@Override
	public boolean isDurationEffectTick(int duration, int amplifier) {
		return true;
	}
}
