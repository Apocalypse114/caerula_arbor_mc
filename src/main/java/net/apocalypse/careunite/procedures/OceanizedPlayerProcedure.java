package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.minecraft.world.entity.Entity;

public class OceanizedPlayerProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
        return (entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).player_oceanization < 2.5;
	}
}
