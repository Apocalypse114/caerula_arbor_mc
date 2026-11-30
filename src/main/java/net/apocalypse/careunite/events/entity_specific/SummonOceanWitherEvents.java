package net.apocalypse.careunite.events.entity_specific;

import net.apocalypse.careunite.init.CaerulaArborModBlocks;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class SummonOceanWitherEvents {
	@SubscribeEvent
	public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
		execute(event.getLevel(), event.getPos().getX(), event.getPos().getY(), event.getPos().getZ(), event.getState(), event.getPlacedAgainst(), event.getEntity());
	}

    private static void execute(LevelAccessor world, double x, double y, double z, BlockState blockstate, BlockState placedagainst, Entity entity) {
		if (entity == null)
			return;
		double tx = 0;
		double tz = 0;
        if (world.getDifficulty() == Difficulty.PEACEFUL) {
			return;
		}
		if (blockstate.getBlock() == Blocks.WITHER_SKELETON_SKULL && placedagainst.getBlock() == CaerulaArborModBlocks.NETHERSEA_SOUL_SAND.get()) {
			if (checkTShape(world, x, y, z, CaerulaArborModBlocks.NETHERSEA_SOUL_SAND.get().defaultBlockState())) {
				if (world instanceof ServerLevel _level) {
					Entity entityToSpawn = CaerulaArborModEntities.OCEANIZED_WITHER.get().spawn(_level, BlockPos.containing(x + 0.5, y - 2, z + 0.5), MobSpawnType.MOB_SUMMONED);
					if (entityToSpawn != null) {
						entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
					}
				}
			} else {
				for (Direction directioniterator : Direction.Plane.HORIZONTAL) {
					tx = x + directioniterator.getStepX();
					tz = z + directioniterator.getStepZ();
					if ((world.getBlockState(BlockPos.containing(tx, y, tz))).getBlock() == Blocks.WITHER_SKELETON_SKULL) {
						if (checkTShape(world, tx, y, tz, CaerulaArborModBlocks.NETHERSEA_SOUL_SAND.get().defaultBlockState())) {
							if (world instanceof ServerLevel _level) {
								Entity entityToSpawn = CaerulaArborModEntities.OCEANIZED_WITHER.get().spawn(_level, BlockPos.containing(tx + 0.5, y - 2, tz + 0.5), MobSpawnType.MOB_SUMMONED);
								if (entityToSpawn != null) {
									entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
								}
							}
							if (entity instanceof ServerPlayer _player) {
								Advancement _adv = _player.server.getAdvancements().getAdvancement(new ResourceLocation("caerula_arbor_reunite:tranquil_heights"));
								AdvancementProgress _ap = _player.getAdvancements().getOrStartProgress(_adv);
								if (!_ap.isDone()) {
									for (String criteria : _ap.getRemainingCriteria())
										_player.getAdvancements().award(_adv, criteria);
								}
							}
							break;
						}
					}
				}
			}
		}
	}

	private static boolean checkTShape(LevelAccessor world, double x, double y, double z, BlockState tgt) {
		BlockState taregt = Blocks.AIR.defaultBlockState();
		double direc = 0;
		boolean vec = false;
		boolean hor = false;
		taregt = tgt;
		if ((world.getBlockState(BlockPos.containing(x, y - 1, z))).getBlock() == taregt.getBlock() && (world.getBlockState(BlockPos.containing(x, y - 2, z))).getBlock() == taregt.getBlock()) {
			vec = true;
		}
		if ((world.getBlockState(BlockPos.containing(x - 1, y - 1, z))).getBlock() == taregt.getBlock() && (world.getBlockState(BlockPos.containing(x + 1, y - 1, z))).getBlock() == taregt.getBlock()
				&& (world.getBlockState(BlockPos.containing(x - 1, y, z))).getBlock() == Blocks.WITHER_SKELETON_SKULL && (world.getBlockState(BlockPos.containing(x + 1, y, z))).getBlock() == Blocks.WITHER_SKELETON_SKULL) {
			hor = true;
			direc = 0;
		} else if ((world.getBlockState(BlockPos.containing(x, y - 1, z - 1))).getBlock() == taregt.getBlock() && (world.getBlockState(BlockPos.containing(x, y - 1, z + 1))).getBlock() == taregt.getBlock()
				&& (world.getBlockState(BlockPos.containing(x, y, z - 1))).getBlock() == Blocks.WITHER_SKELETON_SKULL && (world.getBlockState(BlockPos.containing(x, y, z + 1))).getBlock() == Blocks.WITHER_SKELETON_SKULL) {
			hor = true;
			direc = 1;
		}
		if (hor && vec) {
			world.destroyBlock(BlockPos.containing(x, y, z), false);
			world.destroyBlock(BlockPos.containing(x, y - 1, z), false);
			world.destroyBlock(BlockPos.containing(x, y - 2, z), false);
			if (direc == 0) {
				world.destroyBlock(BlockPos.containing(x - 1, y, z), false);
				world.destroyBlock(BlockPos.containing(x + 1, y, z), false);
				world.destroyBlock(BlockPos.containing(x - 1, y - 1, z), false);
				world.destroyBlock(BlockPos.containing(x + 1, y - 1, z), false);
			} else {
				world.destroyBlock(BlockPos.containing(x, y, z - 1), false);
				world.destroyBlock(BlockPos.containing(x, y, z + 1), false);
				world.destroyBlock(BlockPos.containing(x, y - 1, z - 1), false);
				world.destroyBlock(BlockPos.containing(x, y - 1, z + 1), false);
			}
			return true;
		}
		return false;
	}
}