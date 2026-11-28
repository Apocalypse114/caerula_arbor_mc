
package net.apocalypse.careunite.block;

import net.apocalypse.careunite.init.CaerulaArborModBlocks;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

public class TrailPumpkingBlock extends Block {
	public static final IntegerProperty BLOCKSTATE = IntegerProperty.create("blockstate", 0, 1);
	public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

	public TrailPumpkingBlock() {
		super(BlockBehaviour.Properties.of().sound(SoundType.FROGLIGHT).strength(2f).lightLevel(s -> (new Object() {
			public int getLightLevel() {
				if (s.getValue(BLOCKSTATE) == 1)
					return 8;
				return 6;
			}
		}.getLightLevel())).friction(0.7f).speedFactor(0.9f).hasPostProcess((bs, br, bp) -> true).emissiveRendering((bs, br, bp) -> true));
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, BlockGetter level, List<Component> list, TooltipFlag flag) {
		super.appendHoverText(itemstack, level, list, flag);
		list.add(Component.translatable("block.caerula_arbor_reunite.trail_pumpking.description_0"));
	}

	@Override
	public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
		return 15;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		if (state.getValue(BLOCKSTATE) == 1) {
			return switch (state.getValue(FACING)) {
				default -> box(0, 0, 0, 16, 16, 16);
				case NORTH -> box(0, 0, 0, 16, 16, 16);
				case EAST -> box(0, 0, 0, 16, 16, 16);
				case WEST -> box(0, 0, 0, 16, 16, 16);
			};
		}
		return switch (state.getValue(FACING)) {
			default -> box(0, 0, 0, 16, 16, 16);
			case NORTH -> box(0, 0, 0, 16, 16, 16);
			case EAST -> box(0, 0, 0, 16, 16, 16);
			case WEST -> box(0, 0, 0, 16, 16, 16);
		};
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FACING, BLOCKSTATE);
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
        taregt = CaerulaArborModBlocks.CHITIN_BLOCK.get().defaultBlockState();
        if ((world.getBlockState(BlockPos.containing(x, y - 1, z))).getBlock() == taregt.getBlock() && (world.getBlockState(BlockPos.containing(x, y - 2, z))).getBlock() == taregt.getBlock()) {
            vec = true;
        }
        if ((world.getBlockState(BlockPos.containing(x - 1, y - 1, z))).getBlock() == taregt.getBlock() && (world.getBlockState(BlockPos.containing(x + 1, y - 1, z))).getBlock() == taregt.getBlock()) {
            hor = true;
            direc = 0;
        } else if ((world.getBlockState(BlockPos.containing(x, y - 1, z - 1))).getBlock() == taregt.getBlock() && (world.getBlockState(BlockPos.containing(x, y - 1, z + 1))).getBlock() == taregt.getBlock()) {
            hor = true;
            direc = 1;
        }
        if (hor && vec) {
            world.destroyBlock(BlockPos.containing(x, y, z), false);
            world.destroyBlock(BlockPos.containing(x, y - 1, z), false);
            world.destroyBlock(BlockPos.containing(x, y - 2, z), false);
            if (direc == 0) {
                world.destroyBlock(BlockPos.containing(x - 1, y - 1, z), false);
                world.destroyBlock(BlockPos.containing(x + 1, y - 1, z), false);
            } else {
                world.destroyBlock(BlockPos.containing(x, y - 1, z - 1), false);
                world.destroyBlock(BlockPos.containing(x, y - 1, z + 1), false);
            }
            if ((LevelAccessor) world instanceof ServerLevel _level) {
                Entity entityToSpawn = CaerulaArborModEntities.CHITIN_GOLEM.get().spawn(_level, BlockPos.containing(x + 0.5, y - 2, z + 0.5), MobSpawnType.MOB_SUMMONED);
                if (entityToSpawn != null) {
                    entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
                }
            }
            return;
        }
        taregt = CaerulaArborModBlocks.COMPLEX_CHITIN_BLOCK.get().defaultBlockState();
        if ((world.getBlockState(BlockPos.containing(x, y - 1, z))).getBlock() == taregt.getBlock() && (world.getBlockState(BlockPos.containing(x, y - 2, z))).getBlock() == taregt.getBlock()) {
            vec = true;
        }
        if ((world.getBlockState(BlockPos.containing(x - 1, y - 1, z))).getBlock() == taregt.getBlock() && (world.getBlockState(BlockPos.containing(x + 1, y - 1, z))).getBlock() == taregt.getBlock()) {
            hor = true;
            direc = 0;
        } else if ((world.getBlockState(BlockPos.containing(x, y - 1, z - 1))).getBlock() == taregt.getBlock() && (world.getBlockState(BlockPos.containing(x, y - 1, z + 1))).getBlock() == taregt.getBlock()) {
            hor = true;
            direc = 1;
        }
        if (hor && vec) {
            world.destroyBlock(BlockPos.containing(x, y, z), false);
            world.destroyBlock(BlockPos.containing(x, y - 1, z), false);
            world.destroyBlock(BlockPos.containing(x, y - 2, z), false);
            if (direc == 0) {
                world.destroyBlock(BlockPos.containing(x - 1, y - 1, z), false);
                world.destroyBlock(BlockPos.containing(x + 1, y - 1, z), false);
            } else {
                world.destroyBlock(BlockPos.containing(x, y - 1, z - 1), false);
                world.destroyBlock(BlockPos.containing(x, y - 1, z + 1), false);
            }
            if ((LevelAccessor) world instanceof ServerLevel _level) {
                Entity entityToSpawn = CaerulaArborModEntities.COMPLEX_CHITIN_GOLEM.get().spawn(_level, BlockPos.containing(x + 0.5, y - 2, z + 0.5), MobSpawnType.MOB_SUMMONED);
                if (entityToSpawn != null) {
                    entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
                }
            }
        }
    }

	@Override
	public void onProjectileHit(Level world, BlockState blockstate, BlockHitResult hit, Projectile entity) {
        double x = hit.getBlockPos().getX();
        double y = hit.getBlockPos().getY();
        double z = hit.getBlockPos().getZ();
        if (entity == null)
            return;
        if (entity instanceof Snowball) {
int _value = 1;
BlockPos _pos = BlockPos.containing(x, y, z);
BlockState _bs = world.getBlockState(_pos);
if (_bs.getBlock().getStateDefinition().getProperty("blockstate") instanceof IntegerProperty _integerProp && _integerProp.getPossibleValues().contains(_value))
world.setBlock(_pos, _bs.setValue(_integerProp, _value), 3);
}
    }
}
