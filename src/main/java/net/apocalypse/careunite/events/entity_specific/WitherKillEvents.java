package net.apocalypse.careunite.events.entity_specific;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;

import net.apocalypse.careunite.init.CaerulaArborModBlocks;
import net.apocalypse.careunite.entity.converted.OceannizedWitheriaEntity;
import net.apocalypse.careunite.entity.converted.OceanizedWitherEntity;

@Mod.EventBusSubscriber
public class WitherKillEvents {
	@SubscribeEvent
	public static void onEntityDeath(LivingDeathEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getSource().getEntity());
		}
	}

	private static void execute(LevelAccessor world, double x, double y, double z, Entity sourceentity) {
		if (sourceentity == null)
			return;
		double rand = 0;
		BlockState toPlace = Blocks.AIR.defaultBlockState();
		if (world.getLevelData().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
			if (sourceentity instanceof OceanizedWitherEntity || sourceentity instanceof OceannizedWitheriaEntity) {
				rand = Mth.nextInt(RandomSource.create(), 0, 2);
				if (rand == 0) {
					toPlace = CaerulaArborModBlocks.VIVIPAROUS_LILY.get().defaultBlockState();
				} else if (rand == 1) {
					toPlace = CaerulaArborModBlocks.TRAIL_MUSHROOM.get().defaultBlockState();
				} else {
					toPlace = Blocks.WITHER_ROSE.defaultBlockState();
				}
				if ((world.getBlockState(BlockPos.containing(x, y, z))).canBeReplaced() && toPlace.canSurvive(world, BlockPos.containing(x, y, z))) {
					world.setBlock(BlockPos.containing(x, y, z), toPlace, 3);
				}
			}
		}
	}
}