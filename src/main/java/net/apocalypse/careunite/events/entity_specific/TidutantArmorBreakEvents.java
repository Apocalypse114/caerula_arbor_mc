package net.apocalypse.careunite.events.entity_specific;

import net.apocalypse.careunite.entity.TideutantRockSpiderEntity;
import net.apocalypse.careunite.entity.TidutantExcrescenceEntity;
import net.apocalypse.careunite.procedures.GiveLessArmorProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class TidutantArmorBreakEvents {
	@SubscribeEvent
	public static void onEntityAttacked(LivingAttackEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event.getEntity(), event.getSource().getEntity());
		}
	}

    private static void execute(Entity entity, Entity sourceentity) {
		if (entity == null || sourceentity == null)
			return;
		if (sourceentity instanceof TideutantRockSpiderEntity) {
			GiveLessArmorProcedure.execute(entity, 8);
		} else if (sourceentity instanceof TidutantExcrescenceEntity) {
			GiveLessArmorProcedure.execute(entity, 4);
		}
	}
}