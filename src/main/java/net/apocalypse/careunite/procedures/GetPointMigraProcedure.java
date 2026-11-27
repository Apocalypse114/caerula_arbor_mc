package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.configuration.CaerulaConfigsConfiguration;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.minecraft.world.level.LevelAccessor;

public class GetPointMigraProcedure {
	public static String execute(LevelAccessor world) {
        if (CaerulaArborModVariables.MapVariables.get(world).strategy_migration >= 4) {
			return "§bFinished";
		}
		return Math.round(CaerulaArborModVariables.MapVariables.get(world).evo_point_migration) + "§b/"
				+ Math.round(Math.pow(CaerulaArborModVariables.MapVariables.get(world).strategy_migration + 1, 3) * CaerulaConfigsConfiguration.COEFFICIENT.get());
	}
}
