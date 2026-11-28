package net.apocalypse.careunite.procedures;

import net.minecraft.world.entity.Entity;

public class UnKneeledProcedure {
	public static boolean execute(Entity entity) {
		return entity != null && !entity.isShiftKeyDown();
	}
}
