
package net.apocalypse.careunite.block;

import net.apocalypse.careunite.init.CaerulaArborModBlocks;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraftforge.registries.ForgeRegistries;

import net.minecraftforge.common.IPlantable;

import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.apocalypse.careunite.procedures.PokePlayerProcedure;
import net.apocalypse.careunite.procedures.DamagedByNethseabrandProcedure;

public class SeaTrailSolidBlock extends Block {
	public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

	public SeaTrailSolidBlock() {
		super(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLUE).sound(SoundType.SCULK).strength(4f, 6f).lightLevel(s -> 1).friction(0.7f).speedFactor(0.7f).jumpFactor(0.875f).randomTicks());
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	@Override
	public float[] getBeaconColorMultiplier(BlockState state, LevelReader world, BlockPos pos, BlockPos beaconPos) {
		return new float[]{0.2509803922f, 0.3215686275f, 0.3921568627f};
	}

	@Override
	public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
		return 8;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return super.getStateForPlacement(context).setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	public BlockState rotate(BlockState state, Rotation rot) {
		return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
	}

	public BlockState mirror(BlockState state, Mirror mirrorIn) {
		return state.rotate(mirrorIn.getRotation(state.getValue(FACING)));
	}

	@Override
	public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
		return 12;
	}

	@Override
	public boolean canSustainPlant(BlockState state, BlockGetter world, BlockPos pos, Direction direction, IPlantable plantable) {
		return true;
	}

	@Override
	public void tick(BlockState blockstate, ServerLevel world, BlockPos pos, RandomSource random) {
		super.tick(blockstate, world, pos, random);
		int x = pos.getX();
		int y = pos.getY();
		int z = pos.getZ();
        BlockState target = Blocks.AIR.defaultBlockState();
        boolean shouldConvert = false;
        if (Math.random() < 0.5) {
            target = (world.getBlockState(BlockPos.containing(x, (double) y + 1, z)));
            if (target.getBlock() == Blocks.DRAGON_EGG || (ForgeRegistries.BLOCKS.getKey(target.getBlock()).toString()).equals("kaleidoscope_end:suspicious_dragon_egg")) {
                shouldConvert = true;
            } else {
                for (Direction directioniterator : Direction.Plane.HORIZONTAL) {
                    target = (world.getBlockState(BlockPos.containing((double) x + directioniterator.getStepX(), y, (double) z + directioniterator.getStepZ())));
                    if (target.getBlock() == Blocks.DRAGON_EGG || (ForgeRegistries.BLOCKS.getKey(target.getBlock()).toString()).equals("kaleidoscope_end:suspicious_dragon_egg")) {
                        shouldConvert = true;
                        break;
                    }
                    target = (world.getBlockState(BlockPos.containing((double) x + directioniterator.getStepX(), (double) y + 1, (double) z + directioniterator.getStepZ())));
                    if (target.getBlock() == Blocks.DRAGON_EGG || (ForgeRegistries.BLOCKS.getKey(target.getBlock()).toString()).equals("kaleidoscope_end:suspicious_dragon_egg")) {
                        shouldConvert = true;
                        break;
                    }
                }
            }
            if (shouldConvert) {
                if ((LevelAccessor) world instanceof Level _level) {
                    if (!_level.isClientSide()) {
                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.end_portal_frame.fill")), SoundSource.BLOCKS, 1, 1);
                    } else {
                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.end_portal_frame.fill")), SoundSource.BLOCKS, 1, 1, false);
                    }
                }
                world.setBlock(BlockPos.containing(x, y, z), CaerulaArborModBlocks.DRAGON_BRAND.get().defaultBlockState(), 3);
            } else {
                target = (world.getBlockState(BlockPos.containing(x, (double) y + 1, z)));
                if (target.getBlock() == Blocks.SNIFFER_EGG) {
                    world.destroyBlock(BlockPos.containing(x, (double) y + 1, z), false);
                    world.destroyBlock(BlockPos.containing(x, y, z), false);
                    if ((LevelAccessor) world instanceof ServerLevel _level) {
                        Entity entityToSpawn = CaerulaArborModEntities.OCEANIZED_SNIFFER.get().spawn(_level, BlockPos.containing(x, (double) y + 1, z), MobSpawnType.MOB_SUMMONED);
                        if (entityToSpawn != null) {
                            entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
                        }
                    }
                }
            }
        }
    }

	@Override
	public boolean onDestroyedByPlayer(BlockState blockstate, Level world, BlockPos pos, Player entity, boolean willHarvest, FluidState fluid) {
		boolean retval = super.onDestroyedByPlayer(blockstate, world, pos, entity, willHarvest, fluid);
		PokePlayerProcedure.execute(world, pos.getX(), pos.getY(), pos.getZ(), entity);
		return retval;
	}

	@Override
	public void stepOn(Level world, BlockPos pos, BlockState blockstate, Entity entity) {
		super.stepOn(world, pos, blockstate, entity);
		DamagedByNethseabrandProcedure.execute(world, entity);
	}
}
