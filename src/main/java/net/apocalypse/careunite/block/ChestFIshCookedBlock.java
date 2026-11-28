
package net.apocalypse.careunite.block;

import net.apocalypse.careunite.init.CaerulaArborModBlocks;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.*;

import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

public class ChestFIshCookedBlock extends Block implements SimpleWaterloggedBlock {
	public static final IntegerProperty BLOCKSTATE = IntegerProperty.create("blockstate", 0, 2);
	public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

	public ChestFIshCookedBlock() {
		super(BlockBehaviour.Properties.of().sound(SoundType.WOOD).strength(2f, 10f).lightLevel(s -> (new Object() {
			public int getLightLevel() {
				if (s.getValue(BLOCKSTATE) == 1)
					return 0;
				if (s.getValue(BLOCKSTATE) == 2)
					return 0;
				return 0;
			}
		}.getLightLevel())).noOcclusion().isRedstoneConductor((bs, br, bp) -> false));
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(WATERLOGGED, false));
	}

	@Override
	public boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
		return state.getFluidState().isEmpty();
	}

	@Override
	public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
		return 0;
	}

	@Override
	public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		if (state.getValue(BLOCKSTATE) == 1) {
			return switch (state.getValue(FACING)) {
				default -> box(1, 0, 1, 15, 11, 15);
				case NORTH -> box(1, 0, 1, 15, 11, 15);
				case EAST -> box(1, 0, 1, 15, 11, 15);
				case WEST -> box(1, 0, 1, 15, 11, 15);
			};
		}
		if (state.getValue(BLOCKSTATE) == 2) {
			return switch (state.getValue(FACING)) {
				default -> box(1, 0, 1, 15, 11, 15);
				case NORTH -> box(1, 0, 1, 15, 11, 15);
				case EAST -> box(1, 0, 1, 15, 11, 15);
				case WEST -> box(1, 0, 1, 15, 11, 15);
			};
		}
		return switch (state.getValue(FACING)) {
			default -> box(1, 0, 1, 15, 11, 15);
			case NORTH -> box(1, 0, 1, 15, 11, 15);
			case EAST -> box(1, 0, 1, 15, 11, 15);
			case WEST -> box(1, 0, 1, 15, 11, 15);
		};
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FACING, WATERLOGGED, BLOCKSTATE);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		boolean flag = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
		return super.getStateForPlacement(context).setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(WATERLOGGED, flag);
	}

	public BlockState rotate(BlockState state, Rotation rot) {
		return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
	}

	public BlockState mirror(BlockState state, Mirror mirrorIn) {
		return state.rotate(mirrorIn.getRotation(state.getValue(FACING)));
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}

	@Override
	public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor world, BlockPos currentPos, BlockPos facingPos) {
		if (state.getValue(WATERLOGGED)) {
			world.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
		}
		return super.updateShape(state, facing, facingState, world, currentPos, facingPos);
	}

	@Override
	public boolean onDestroyedByPlayer(BlockState blockstate, Level world, BlockPos pos, Player entity, boolean willHarvest, FluidState fluid) {
		boolean retval = super.onDestroyedByPlayer(blockstate, world, pos, entity, willHarvest, fluid);
        double x = pos.getX();
        double y = pos.getY();
        double z = pos.getZ();
        if (entity != null) {
            double bs = 0;
            bs = blockstate.getBlock().getStateDefinition().getProperty("blockstate") instanceof IntegerProperty _getip1 ? blockstate.getValue(_getip1) : -1;
            if ((Entity) entity instanceof Player _plr ? !_plr.getAbilities().instabuild : true) {
                if (world.getLevelData().getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)) {
                    if (bs == 0) {
                        if ((LevelAccessor) world instanceof ServerLevel _level) {
                            ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack(CaerulaArborModBlocks.CHEST_F_ISH_COOKED.get()));
                            entityToSpawn.setPickUpDelay(10);
                            _level.addFreshEntity(entityToSpawn);
                        }
                    } else {
                        if (bs == 1) {
                            for (int index0 = 0; index0 < Mth.nextInt(RandomSource.create(), 3, 4); index0++) {
                                if ((LevelAccessor) world instanceof ServerLevel _level) {
                                    ItemEntity entityToSpawn = new ItemEntity(_level, (x + 0.5), (y + 0.75), (z + 0.5), new ItemStack(CaerulaArborModItems.COOKED_PEDUNCLE.get()));
                                    entityToSpawn.setPickUpDelay(5);
                                    _level.addFreshEntity(entityToSpawn);
                                }
                            }
                            for (int index1 = 0; index1 < Mth.nextInt(RandomSource.create(), 2, 4); index1++) {
                                if ((LevelAccessor) world instanceof ServerLevel _level) {
                                    ItemEntity entityToSpawn = new ItemEntity(_level, (x + 0.5), (y + 0.75), (z + 0.5), new ItemStack(CaerulaArborModItems.CHITIN_COOKIE_DONE.get()));
                                    entityToSpawn.setPickUpDelay(5);
                                    _level.addFreshEntity(entityToSpawn);
                                }
                            }
                        } else if (bs == 2) {
                            for (int index2 = 0; index2 < Mth.nextInt(RandomSource.create(), 2, 4); index2++) {
                                if ((LevelAccessor) world instanceof ServerLevel _level) {
                                    ItemEntity entityToSpawn = new ItemEntity(_level, (x + 0.5), (y + 0.75), (z + 0.5), new ItemStack(CaerulaArborModItems.CHITIN_COOKIE_DONE.get()));
                                    entityToSpawn.setPickUpDelay(5);
                                    _level.addFreshEntity(entityToSpawn);
                                }
                            }
                        }
                    }
                }
            }
        }
        return retval;
	}

	@Override
	public InteractionResult use(BlockState blockstate, Level world, BlockPos pos, Player entity, InteractionHand hand, BlockHitResult hit) {
		super.use(blockstate, world, pos, entity, hand, hit);
		int x = pos.getX();
		int y = pos.getY();
		int z = pos.getZ();
		double hitX = hit.getLocation().x;
		double hitY = hit.getLocation().y;
		double hitZ = hit.getLocation().z;
		Direction direction = hit.getDirection();
        InteractionResult result = InteractionResult.PASS;
        if (entity != null) {
            double bs = 0;
            bs = blockstate.getBlock().getStateDefinition().getProperty("blockstate") instanceof IntegerProperty _getip1 ? blockstate.getValue(_getip1) : -1;
            if (((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == Blocks.AIR.asItem()
                    && ((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY).getItem() == Blocks.AIR.asItem()) {
                if (bs == 0) {
                    for (int index0 = 0; index0 < Mth.nextInt(RandomSource.create(), 3, 4); index0++) {
                        if ((LevelAccessor) world instanceof ServerLevel _level) {
                            ItemEntity entityToSpawn = new ItemEntity(_level, ((double) x + 0.5), ((double) y + 0.75), ((double) z + 0.5), new ItemStack(CaerulaArborModItems.COOKED_PEDUNCLE.get()));
                            entityToSpawn.setPickUpDelay(5);
                            _level.addFreshEntity(entityToSpawn);
                        }
                    }
                    int _value = 1;
                    BlockPos _pos = BlockPos.containing(x, y, z);
                    BlockState _bs = world.getBlockState(_pos);
                    if (_bs.getBlock().getStateDefinition().getProperty("blockstate") instanceof IntegerProperty _integerProp && _integerProp.getPossibleValues().contains(_value))
                        world.setBlock(_pos, _bs.setValue(_integerProp, _value), 3);
                } else if (bs == 1) {
                    for (int index1 = 0; index1 < Mth.nextInt(RandomSource.create(), 3, 4); index1++) {
                        if ((LevelAccessor) world instanceof ServerLevel _level) {
                            ItemEntity entityToSpawn = new ItemEntity(_level, ((double) x + 0.5), ((double) y + 0.75), ((double) z + 0.5), new ItemStack(CaerulaArborModItems.COOKED_FIBRE.get()));
                            entityToSpawn.setPickUpDelay(5);
                            _level.addFreshEntity(entityToSpawn);
                        }
                    }
                    int _value = 2;
                    BlockPos _pos = BlockPos.containing(x, y, z);
                    BlockState _bs = world.getBlockState(_pos);
                    if (_bs.getBlock().getStateDefinition().getProperty("blockstate") instanceof IntegerProperty _integerProp && _integerProp.getPossibleValues().contains(_value))
                        world.setBlock(_pos, _bs.setValue(_integerProp, _value), 3);
                } else if (bs == 2) {
                    for (int index2 = 0; index2 < Mth.nextInt(RandomSource.create(), 2, 4); index2++) {
                        if ((LevelAccessor) world instanceof ServerLevel _level) {
                            ItemEntity entityToSpawn = new ItemEntity(_level, ((double) x + 0.5), ((double) y + 0.75), ((double) z + 0.5), new ItemStack(CaerulaArborModItems.CHITIN_COOKIE_DONE.get()));
                            entityToSpawn.setPickUpDelay(5);
                            _level.addFreshEntity(entityToSpawn);
                        }
                    }
                    world.setBlock(BlockPos.containing(x, y, z), Blocks.AIR.defaultBlockState(), 3);
                }
                result = InteractionResult.SUCCESS;
            }
        }
        return result;
	}
}
