
package net.apocalypse.careunite.block;

import net.apocalypse.careunite.init.CaerulaArborModBlocks;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

public class IberiaCPUBlock extends Block {
	public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

	public IberiaCPUBlock() {
		super(BlockBehaviour.Properties.of().sound(SoundType.METAL).strength(5f, 32f));
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	@Override
	public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
		return 15;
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
	public void onPlace(BlockState blockstate, Level world, BlockPos pos, BlockState oldState, boolean moving) {
		super.onPlace(blockstate, world, pos, oldState, moving);
        double x = pos.getX();
        double y = pos.getY();
        double z = pos.getZ();
        boolean hor = false;
        boolean vec = false;
        BlockState taregt = Blocks.AIR.defaultBlockState();
        double direc = 0;
        taregt = CaerulaArborModBlocks.IBERIA_MACHINE_BLOCK.get().defaultBlockState();
        if ((world.getBlockState(BlockPos.containing(x, y - 1, z))).getBlock() == taregt.getBlock() && (world.getBlockState(BlockPos.containing(x, y - 2, z))).getBlock() == taregt.getBlock()) {
            vec = true;
        }
        if ((world.getBlockState(BlockPos.containing(x - 1, y - 1, z))).getBlock() == taregt.getBlock() && (world.getBlockState(BlockPos.containing(x - 1, y - 2, z))).getBlock() == taregt.getBlock()
                && (world.getBlockState(BlockPos.containing(x + 1, y - 1, z))).getBlock() == taregt.getBlock() && (world.getBlockState(BlockPos.containing(x + 1, y - 2, z))).getBlock() == taregt.getBlock()) {
            hor = true;
            direc = 0;
        } else if ((world.getBlockState(BlockPos.containing(x, y - 1, z - 1))).getBlock() == taregt.getBlock() && (world.getBlockState(BlockPos.containing(x, y - 2, z - 1))).getBlock() == taregt.getBlock()
                && (world.getBlockState(BlockPos.containing(x, y - 1, z + 1))).getBlock() == taregt.getBlock() && (world.getBlockState(BlockPos.containing(x, y - 2, z + 1))).getBlock() == taregt.getBlock()) {
            hor = true;
            direc = 1;
        }
        if (hor && vec) {
            world.destroyBlock(BlockPos.containing(x, y, z), false);
            world.destroyBlock(BlockPos.containing(x, y - 1, z), false);
            world.destroyBlock(BlockPos.containing(x, y - 2, z), false);
            if (direc == 0) {
                world.destroyBlock(BlockPos.containing(x - 1, y - 1, z), false);
                world.destroyBlock(BlockPos.containing(x - 1, y - 2, z), false);
                world.destroyBlock(BlockPos.containing(x + 1, y - 1, z), false);
                world.destroyBlock(BlockPos.containing(x + 1, y - 2, z), false);
            } else {
                world.destroyBlock(BlockPos.containing(x, y - 1, z - 1), false);
                world.destroyBlock(BlockPos.containing(x, y - 2, z - 1), false);
                world.destroyBlock(BlockPos.containing(x, y - 1, z + 1), false);
                world.destroyBlock(BlockPos.containing(x, y - 2, z + 1), false);
            }
            if ((LevelAccessor) world instanceof ServerLevel _level) {
                Entity entityToSpawn = CaerulaArborModEntities.IBERIA_MONSTROSITY.get().spawn(_level, BlockPos.containing(x, y - 2, z), MobSpawnType.MOB_SUMMONED);
                if (entityToSpawn != null) {
                    entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
                }
            }
        }
    }
}
