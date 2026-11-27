package net.apocalypse.careunite.procedures;

import com.susen36.babel.util.LifePointUtils;
import net.minecraft.world.entity.Entity;

public class ChangePlayerLPOrShieldProcedure {
	public static boolean execute(Entity entity, boolean is_lp, double amount) {
		if (is_lp){
			LifePointUtils.addLifePoint(entity, (int) amount);
		} else {
			LifePointUtils.addShieldPoint(entity, (int) amount);
		}
		return true;
	}
}
