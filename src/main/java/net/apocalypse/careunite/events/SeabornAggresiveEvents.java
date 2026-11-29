package net.apocalypse.careunite.events;

import com.susen36.babel.init.BabelEntityTypeTags;
import net.apocalypse.careunite.init.CaerulaArborModEntityTypeTags;
import net.apocalypse.careunite.init.CaerulaArborModGameRules;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class SeabornAggresiveEvents {
	@SubscribeEvent
	public static void onEntityTick(LivingEvent.LivingTickEvent event) {
		execute(event.getEntity().level(), event.getEntity());
	}

    private static void execute(LevelAccessor world, Entity entity) {
		if (entity == null)
			return;
		if (!(entity instanceof Monster entity1)) {
			return;
		}
		if (entity1.hasEffect(CaerulaArborModMobEffects.POWER_OF_ANCHOR.get())) {
			return;
		}
        if (entity != null && entity.getType().is(BabelEntityTypeTags.SEABORN) && !entity.getType().is(CaerulaArborModEntityTypeTags.OCEAN_PET) && world.getLevelData().getGameRules().getBoolean(CaerulaArborModGameRules.AGGRESIVE_MODE)) {
			if (!entity1.hasEffect(CaerulaArborModMobEffects.ANGER_OF_TIDE.get())) {
				if (!entity1.level().isClientSide())
					entity1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ANGER_OF_TIDE.get(), 20, 0, false, false));
			}
		}
	}
}
