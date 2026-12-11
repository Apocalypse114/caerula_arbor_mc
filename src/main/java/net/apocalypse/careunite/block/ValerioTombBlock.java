
package net.apocalypse.careunite.block;

import com.susen36.babel.util.EPUtils;
import net.apocalypse.careunite.core.AlchemyCreation;
import net.apocalypse.careunite.init.CaerulaArborModEntities;

import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import java.util.List;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;

public class ValerioTombBlock extends Block implements SimpleWaterloggedBlock, AlchemyCreation.Furnace{
	public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

	public ValerioTombBlock() {
		super(Properties.of().sound(SoundType.STONE).strength(9f, 999f)
				.lightLevel(s -> 9).requiresCorrectToolForDrops()
				.noOcclusion().isRedstoneConductor((bs, br, bp) -> false));
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	public int injectionType(){
		return 2;
	}
	
	public EntityType<?> injectionCreation(){
		return CaerulaArborModEntities.SAINT_VALERIO.get();
	}

	@Override
	public void entityInside(BlockState blockstate, Level world, BlockPos pos, Entity entity) {
		super.entityInside(blockstate, world, pos, entity);
		if (entity.tickCount % 20 == 0 && entity instanceof LivingEntity living && entity.hurt(entity.level().damageSources().magic(), 2)){
			EPUtils.causeBurnInjury(living, 40);
		}
	}

	@Override
	public void appendHoverText(ItemStack itemstack, BlockGetter level, List<Component> list, TooltipFlag flag) {
		super.appendHoverText(itemstack, level, list, flag);
		list.add(Component.translatable("block.caerula_arbor_reunite.valerio_tomb.note"));
		//list.add(Component.translatable("block.caerula_arbor_reunite.atone_hollow_armor.nnn"));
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
		return switch (state.getValue(FACING)) {
			default -> Shapes.or(box(0, 0, 0, 16, 2, 16), box(5, 2, 2, 11, 18, 3), box(5, 18, 2, 11, 24, 3), box(-1, 12, 2, 5, 18, 3), box(11, 12, 2, 17, 18, 3));
			case NORTH -> Shapes.or(box(0, 0, 0, 16, 2, 16), box(5, 2, 13, 11, 18, 14), box(5, 18, 13, 11, 24, 14), box(11, 12, 13, 17, 18, 14), box(-1, 12, 13, 5, 18, 14));
			case EAST -> Shapes.or(box(0, 0, 0, 16, 2, 16), box(2, 2, 5, 3, 18, 11), box(2, 18, 5, 3, 24, 11), box(2, 12, 11, 3, 18, 17), box(2, 12, -1, 3, 18, 5));
			case WEST -> Shapes.or(box(0, 0, 0, 16, 2, 16), box(13, 2, 5, 14, 18, 11), box(13, 18, 5, 14, 24, 11), box(13, 12, -1, 14, 18, 5), box(13, 12, 11, 14, 18, 17));
		};
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FACING, WATERLOGGED);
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
}
