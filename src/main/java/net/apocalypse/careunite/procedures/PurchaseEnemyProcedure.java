package net.apocalypse.careunite.procedures;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;

public class PurchaseEnemyProcedure {
	public static void execute(Entity entity) {
		if (entity == null)
			return;
		Entity enemy = null;
		enemy = entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
		if (!(enemy == null) && enemy.isAlive()) {
			if (entity.distanceTo(enemy) > 4) {
                Entity _ent = entity;
                _ent.teleportTo((enemy.getX()), (enemy.getY()), (enemy.getZ()));
            }
		}
	}
}
