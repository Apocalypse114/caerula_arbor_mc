package net.apocalypse.careunite.procedures;

import com.susen36.babel.util.LifePointUtils;
import net.minecraft.world.entity.Entity;

import net.apocalypse.careunite.network.CaerulaArborModVariables;

public class HaveShieldProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return LifePointUtils.getShieldPoint(entity) > 0;
	}
}
