package net.apocalypse.careunite.procedures;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.tags.BlockTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;

import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;

public class PredatorGetBuffProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity instanceof LivingEntity living) {
			if (entity.tickCount % 20 == 0 && (world.getBlockState(BlockPos.containing(x, y, z)))
					.is(BlockTags.create(new ResourceLocation("caerula_arbor_reunite:sea_trail")))) {
				if (!entity.level().isClientSide())
					living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 1));
			}
			if (entity.isOnFire() && !entity.fireImmune()) {
				setDuelMissrate(living, 0);
			} else if (living.hasEffect(CaerulaArborModMobEffects.DIZZY.get())
				|| living.hasEffect(CaerulaArborModMobEffects.FROZEN.get())
				|| living.hasEffect(MobEffects.LEVITATION)
				|| living.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
			    || living.hasEffect(MobEffects.SLOW_FALLING)){
				setDuelMissrate(living, 0);
			} else if (CaerulaArborModVariables.MapVariables.get(world).strategy_subsisting >= 4) {
				setDuelMissrate(living, 90);
			} else {
				setDuelMissrate(living, 80);
			}
		}
	}

	private static void setDuelMissrate(LivingEntity living, double num){
		AttributeInstance miss_phy = living.getAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get());
		AttributeInstance miss_mgc = living.getAttribute(BabelAttributes.MAGIC_MISS_RATE.get());
		if (miss_phy != null){
			miss_phy.setBaseValue(num);
		}
		if (miss_mgc != null){
			miss_mgc.setBaseValue(num);
		}
	}
}
