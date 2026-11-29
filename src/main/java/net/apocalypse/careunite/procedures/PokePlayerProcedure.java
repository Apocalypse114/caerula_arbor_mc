package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;

public class PokePlayerProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
		ItemStack mainhand = ItemStack.EMPTY;
		mainhand = (entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).copy();
		if (mainhand.is(ItemTags.create(new ResourceLocation("caerula_arbor_reunite:nethersea_protective")))) {
			return;
		}
		if ((entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).player_oceanization < 2.85) {
			DeductPlayerSanityProcedure.execute(entity, Mth.nextInt(RandomSource.create(), 32, 96) * 0.05);
		}
		if (world instanceof ServerLevel _level)
			_level.sendParticles(CaerulaArborModParticleTypes.NERVOUS_IMPAIRMENT.get(), (x + 0.5), (y + 0.5), (z + 0.5), 16, 0.75, 0.75, 0.75, 0.1);
	}
}
