package net.apocalypse.careunite.events;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.entity.converted.OceanizedEvokerEntity;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.procedures.ChangePlayerLPOrShieldProcedure;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.entity.living.LivingUseTotemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class TotemFuncEvents {
	@SubscribeEvent
	public static void whenEntityUsesTotem(LivingUseTotemEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event.getEntity().level(), event.getEntity());
		}
	}

	private static void execute(LevelAccessor world, Entity entity) {
		if (entity == null)
			return;
		if (entity instanceof OceanizedEvokerEntity entity1) {
			CaerulaArborMod.queueServerWork(1, () -> {
				if (!entity1.level().isClientSide())
					entity1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 20, 0, false, false));
				if (entity.isAlive()) {
                    entity1.setHealth((float) (entity1.getMaxHealth() * 0.65));
                }
			});
		} else if (entity instanceof Player) {
			ChangePlayerLPOrShieldProcedure.execute(entity, false, 1);
		}
	}
}