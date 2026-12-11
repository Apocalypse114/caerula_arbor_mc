package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.entity.seaborn.NetherseaSlimeEntity;
import net.minecraft.world.entity.Entity;

public class GetSlimeSizeProcedure {
	public static double execute(Entity entity) {
		if (entity == null)
			return 0;
        return (entity instanceof NetherseaSlimeEntity _datEntI ? _datEntI.getEntityData().get(NetherseaSlimeEntity.DATA_SIZE) : 0) * 0.5;
	}
}