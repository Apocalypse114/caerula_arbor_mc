package net.apocalypse.careunite.procedures;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.Team;

// TODO: LingeringRebornProcedure 的 execute 引用了多处调用的同类 helper: checkSameTeam(2 处)；未内联，请人工处理。

public class LingeringRebornProcedure {

	public static boolean checkSameTeam(Entity a, Entity b){
		if (a == null || b == null)
			return false;
		Team at = a.getTeam();
		Team bt = b.getTeam();
		if (at == null) return bt == null;
        return at.isAlliedTo(bt);
	}

	public static final ResourceKey<DamageType> key = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:oceankiller_damage"));
}
