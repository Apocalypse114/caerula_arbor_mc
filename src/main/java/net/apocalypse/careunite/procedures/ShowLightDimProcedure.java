package net.apocalypse.careunite.procedures;

import net.minecraft.world.entity.Entity;

import net.apocalypse.careunite.network.CaerulaArborModVariables;

public class ShowLightDimProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return 1 <= (entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).player_light
				&& (entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).player_light < 50
				&& (entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).show_stats;
	}
}
