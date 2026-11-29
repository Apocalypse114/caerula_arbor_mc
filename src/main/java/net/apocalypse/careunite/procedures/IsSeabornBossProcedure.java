package net.apocalypse.careunite.procedures;

import net.minecraft.world.entity.Entity;

import static com.susen36.babel.init.BabelEntityTypeTags.FORGE_BOSSES;
import static com.susen36.babel.init.BabelEntityTypeTags.SEABORN;

public class IsSeabornBossProcedure {
	public static boolean execute(Entity entity) {
		return entity !=null && entity.getType().is(SEABORN) && entity.getType().is(FORGE_BOSSES);
	}
}
