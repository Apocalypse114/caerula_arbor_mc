package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.entity.MoistEnderCrystalEntity;
import net.apocalypse.careunite.entity.OceanizedEnderinaEntity;
import net.minecraft.world.entity.Entity;

import java.util.HashSet;
import java.util.Set;

public class HandleCrystalsProcedure {
	public static void execute(Entity entity) {
		if (entity instanceof OceanizedEnderinaEntity enderina)
{
			Set<String> _entfound = enderina.crystals, toDelete = new HashSet<>();
			_entfound.forEach(s -> {
				MoistEnderCrystalEntity entityiterator = enderina.getCrystal(s);
				if (entityiterator != null && entityiterator.isAlive()){
					CrystalRoundOwnerProcedure.execute(entityiterator, entity);
				} else {
					toDelete.add(s);
				}
			});
			enderina.crystals.removeAll(toDelete);
		}
	}
}
