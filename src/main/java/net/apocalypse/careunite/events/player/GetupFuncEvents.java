package net.apocalypse.careunite.events.player;

import net.apocalypse.careunite.procedures.ChangePlayerLPOrShieldProcedure;
import net.apocalypse.careunite.procedures.RevivesPlayerLightsProcedure;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class GetupFuncEvents {
	
	@SubscribeEvent
	public static void onEntityEndSleep(PlayerWakeUpEvent event) {
		if (!event.updateLevel() && !event.wakeImmediately())
			execute(event.getEntity());
	}

	private static void execute(Entity entity) {
		if (entity == null)
			return;
		Level level = entity.level();
		RevivesPlayerLightsProcedure.execute(entity, Mth.nextInt(level.getRandom(), 1, 3));
		if (Mth.nextDouble(level.getRandom(), 0, 1) < 0.2) {
			ChangePlayerLPOrShieldProcedure.execute(entity, false, 1);
		}
	}
}