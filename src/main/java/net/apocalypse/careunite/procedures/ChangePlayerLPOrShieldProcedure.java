package net.apocalypse.careunite.procedures;

import com.susen36.babel.util.LifePointUtils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.Entity;

import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.configuration.CaerulaConfigsConfiguration;
import net.apocalypse.careunite.CaerulaArborMod;

public class ChangePlayerLPOrShieldProcedure {
	public static boolean execute(LevelAccessor world, Entity entity, boolean is_lp, double amount, String reason) {
		if (is_lp){
			LifePointUtils.addLifePoint(entity, (int) amount);
		} else {
			LifePointUtils.addShieldPoint(entity, (int) amount);
		}
		return true;
	}
}
