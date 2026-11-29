package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.core.Echo;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class ReducePlayerLightsProcedure {
	public static void execute(LevelAccessor world, Entity player, double num) {
		if (player == null)
			return;
		double snt = 0;
		double ffNum = 0;
		if (num > 0) {
			ffNum = num;
			if (Echo.EXPLORE.ratio(player) != 0) {
				if (CaerulaArborModVariables.MapVariables.get(world).strategy_migration >= 3) {
					ffNum = 3 * ffNum;
				} else {
					ffNum = 2 * ffNum;
				}
			}
			snt = (player.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).player_light - ffNum;
			if (snt < 0) {
				snt = 0;
			}
            double _setval = snt;
            player.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                capability.player_light = _setval;
                capability.syncPlayerVariables(player);
            });
        }
	}
}
