package net.apocalypse.careunite.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.Team;

import java.util.Comparator;

// TODO: EndermnaPickCreeperProcedure 的 execute 引用了多处调用的同类 helper: isUnamed(2 处), checkSameTeam(2 处), compareDistOf(2 处)；未内联，请人工处理。

public class EndermnaPickCreeperProcedure {

	public static boolean checkSameTeam(Entity a, Entity b){
		if (a == null || b == null)
			return false;
		Team at = a.getTeam();
		Team bt = b.getTeam();
		if (at == null) return bt == null;
        return at.isAlliedTo(bt);
	}

	public static boolean isUnamed(Entity entity){
		return entity.getDisplayName().getString().equals(entity.getType().getDescription().getString());
	}

	public static Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
		return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
	}


}
