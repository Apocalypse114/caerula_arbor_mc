package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.configuration.CaerulaConfigsConfiguration;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.minecraft.world.level.LevelAccessor;

public class GetPointSublimationProcedure {
	public static String execute(LevelAccessor world) {
        if (CaerulaArborModVariables.MapVariables.get(world).strategy_sublimation >= 4) {
			return "§dFinished";
		}
		return Math.round(CaerulaArborModVariables.MapVariables.get(world).evo_point_sublimation) + "§d/"
				+ Math.round(12 * Math.pow(CaerulaArborModVariables.MapVariables.get(world).strategy_sublimation + 1, 3) * CaerulaConfigsConfiguration.COEFFICIENT.get());
	}
}
