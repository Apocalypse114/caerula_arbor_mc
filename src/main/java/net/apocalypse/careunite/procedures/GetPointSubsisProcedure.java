package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.configuration.CaerulaConfigsConfiguration;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.minecraft.world.level.LevelAccessor;

public class GetPointSubsisProcedure {
	public static String execute(LevelAccessor world) {
        if (CaerulaArborModVariables.MapVariables.get(world).strategy_subsisting >= 4) {
			return "§bFinished";
		}
		return Math.round(CaerulaArborModVariables.MapVariables.get(world).evo_point_subsisting) + "§b/"
				+ Math.round(Math.pow(CaerulaArborModVariables.MapVariables.get(world).strategy_subsisting + 1, 3) * CaerulaConfigsConfiguration.COEFFICIENT.get());
	}
}
