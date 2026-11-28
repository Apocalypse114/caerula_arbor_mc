
package net.apocalypse.careunite.block;

import net.apocalypse.careunite.init.CaerulaArborModBlocks;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.procedures.IsAlchemistSuitProcedure;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.network.chat.Component;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import java.util.List;

public class AlchemistCrafterBlock extends Block {
	public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

	public AlchemistCrafterBlock() {
		super(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).sound(SoundType.METAL).strength(1.8f, 6f).lightLevel(s -> 4).requiresCorrectToolForDrops());
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, BlockGetter level, List<Component> list, TooltipFlag flag) {
		super.appendHoverText(itemstack, level, list, flag);
		list.add(Component.translatable("block.caerula_arbor_reunite.alchemist_crafter.description_0"));
		list.add(Component.translatable("block.caerula_arbor_reunite.alchemist_crafter.description_1"));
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
        boolean finished = false;
        if (direction != null && entity != null) {
            Direction blockFacing = Direction.NORTH;
            Direction leftfacing = Direction.NORTH;
            Direction rightfacing = Direction.NORTH;
            double leftx = 0;
            double rightx = 0;
            double leftz = 0;
            double rightz = 0;
            BlockState leftState = Blocks.AIR.defaultBlockState();
            BlockState topState = Blocks.AIR.defaultBlockState();
            BlockState rightState = Blocks.AIR.defaultBlockState();
            BlockState neededLeftState = Blocks.AIR.defaultBlockState();
            BlockState neededRightState = Blocks.AIR.defaultBlockState();
            boolean isCreative = false;
            ItemStack output = ItemStack.EMPTY;
            ItemStack extraOutput = ItemStack.EMPTY;
            ItemStack eextraOutput = ItemStack.EMPTY;
            blockFacing = new Object() {
                public Direction getDirection(BlockState _bs) {
                    Property<?> _prop = _bs.getBlock().getStateDefinition().getProperty("facing");
                    if (_prop instanceof DirectionProperty _dp)
                        return _bs.getValue(_dp);
                    _prop = _bs.getBlock().getStateDefinition().getProperty("axis");
                    return _prop instanceof EnumProperty _ep && _ep.getPossibleValues().toArray()[0] instanceof Direction.Axis ? Direction.fromAxisAndDirection((Direction.Axis) _bs.getValue(_ep), Direction.AxisDirection.POSITIVE) : Direction.NORTH;
                }
            }.getDirection(blockstate);
            if (direction == blockFacing) {
                leftfacing = blockFacing.getClockWise(Direction.Axis.Y);
                rightfacing = blockFacing.getCounterClockWise(Direction.Axis.Y);
                leftx = (double) x + leftfacing.getStepX();
                rightx = (double) x + rightfacing.getStepX();
                leftz = (double) z + leftfacing.getStepZ();
                rightz = (double) z + rightfacing.getStepZ();
                leftState = (world.getBlockState(BlockPos.containing(leftx, y, leftz)));
                rightState = (world.getBlockState(BlockPos.containing(rightx, y, rightz)));
                topState = (world.getBlockState(BlockPos.containing(x, (double) y + 1, z)));
                if (topState.is(BlockTags.create(new ResourceLocation("caerula_arbor_reunite:alchemy/yield_common")))) {
                    neededLeftState = CaerulaArborModBlocks.ALCHEMY_PRISMARINE.get().defaultBlockState();
                    output = new ItemStack(CaerulaArborModItems.ALCHEMY_BASE_ITEM.get()).copy();
                    output.setCount(Mth.nextInt(RandomSource.create(), 3, 5));
                    extraOutput = new ItemStack(Items.PRISMARINE_SHARD).copy();
                    extraOutput.setCount(Mth.nextInt(RandomSource.create(), 3, 5));
                } else if (topState.is(BlockTags.create(new ResourceLocation("caerula_arbor_reunite:alchemy/yield_hyper")))) {
                    neededLeftState = CaerulaArborModBlocks.ALCHEMY_BASE_BLOCK.get().defaultBlockState();
                    neededRightState = Blocks.WATER.defaultBlockState();
                    output = new ItemStack(CaerulaArborModItems.HYPER_ALCHEMY_BASE.get()).copy();
                    output.setCount(Mth.nextInt(RandomSource.create(), 2, 4));
                    extraOutput = new ItemStack(CaerulaArborModItems.ALCHEMY_BASE_SHARD.get()).copy();
                    extraOutput.setCount(Mth.nextInt(RandomSource.create(), 5, 9));
                } else if (topState.is(BlockTags.create(new ResourceLocation("caerula_arbor_reunite:alchemy/yield_spotless")))) {
                    neededLeftState = CaerulaArborModBlocks.HYPER_BASE_BLOCK.get().defaultBlockState();
                    neededRightState = Blocks.LAVA.defaultBlockState();
                    output = new ItemStack(CaerulaArborModItems.SPOTLESS_ALCHEMY_BASE.get()).copy();
                    output.setCount(Mth.nextInt(RandomSource.create(), 1, 3));
                    extraOutput = new ItemStack(CaerulaArborModItems.HYPER_ALCHEMY_BASE.get()).copy();
                    extraOutput.setCount(Mth.nextInt(RandomSource.create(), 1, 2));
                } else {
                    if ((Entity) entity instanceof Player _player && !_player.level().isClientSide())
                        _player.displayClientMessage(Component.literal((Component.translatable("block.caerula_arbor_reunite.alchemist_crafter.no_mater").getString())), true);
                    finished = true;
                }
                if (!finished) {
                    isCreative = new Object() {
                        public boolean checkGamemode(Entity _ent) {
                            if (_ent instanceof ServerPlayer _serverPlayer) {
                                return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.CREATIVE;
                            } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                                return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null
                                        && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.CREATIVE;
                            }
                            return false;
                        }
                    }.checkGamemode((Entity) entity);
                    if (((Entity) entity instanceof Player _plr ? _plr.totalExperience : 0) >= 32 || isCreative) {
                        if (leftState.getBlock() == neededLeftState.getBlock() && (neededRightState.getBlock() == Blocks.AIR || rightState.getBlock() == neededRightState.getBlock())) {
                            world.destroyBlock(BlockPos.containing(leftx, y, leftz), false);
                            if (!(neededRightState.getBlock() == Blocks.AIR)) {
                                world.setBlock(BlockPos.containing(rightx, y, rightz), Blocks.AIR.defaultBlockState(), 3);
                            }
                            world.destroyBlock(BlockPos.containing(x, (double) y + 1, z), false);
                            if ((LevelAccessor) world instanceof ServerLevel _level) {
                                ItemEntity entityToSpawn = new ItemEntity(_level, x, ((double) y + 1.5), z, output);
                                entityToSpawn.setPickUpDelay(5);
                                entityToSpawn.setUnlimitedLifetime();
                                _level.addFreshEntity(entityToSpawn);
                            }
                            if ((LevelAccessor) world instanceof Level _level) {
                                if (!_level.isClientSide()) {
                                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:alchemist_trigger")), SoundSource.BLOCKS, 1,
                                            (float) Mth.nextDouble(RandomSource.create(), 0.8, 1.2));
                                } else {
                                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:alchemist_trigger")), SoundSource.BLOCKS, 1, (float) Mth.nextDouble(RandomSource.create(), 0.8, 1.2), false);
                                }
                            }
                            if (IsAlchemistSuitProcedure.execute(entity)) {
                                eextraOutput = new ItemStack(CaerulaArborModItems.ALCHEMY_BASE_SHARD.get()).copy();
                                extraOutput.setCount((int) (extraOutput.getCount() * Mth.nextDouble(RandomSource.create(), 1.25, 1.75)));
                                eextraOutput.setCount(Mth.nextInt(RandomSource.create(), 3, 9));
                                if (output.getItem() == CaerulaArborModItems.HYPER_ALCHEMY_BASE.get()) {
                                    eextraOutput.setCount(Mth.nextInt(RandomSource.create(), 9, 16));
                                } else if (output.getItem() == CaerulaArborModItems.SPOTLESS_ALCHEMY_BASE.get()) {
                                    extraOutput.setCount(Mth.nextInt(RandomSource.create(), 16, 24));
                                }
                                if ((LevelAccessor) world instanceof ServerLevel _level) {
                                    ItemEntity entityToSpawn = new ItemEntity(_level, x, ((double) y + 1.5), z, eextraOutput);
                                    entityToSpawn.setPickUpDelay(10);
                                    _level.addFreshEntity(entityToSpawn);
                                }
                                if ((LevelAccessor) world instanceof ServerLevel _level)
                                    _level.addFreshEntity(new ExperienceOrb(_level, x, y, z, 8));
                            }
                            if ((LevelAccessor) world instanceof ServerLevel _level) {
                                ItemEntity entityToSpawn = new ItemEntity(_level, x, ((double) y + 1.5), z, extraOutput);
                                entityToSpawn.setPickUpDelay(10);
                                _level.addFreshEntity(entityToSpawn);
                            }
                            if (!isCreative) {
                                if ((Entity) entity instanceof Player _player)
                                    _player.giveExperiencePoints(-(32));
                            }
                            result = InteractionResult.SUCCESS;
                        } else {
                            if ((Entity) entity instanceof Player _player && !_player.level().isClientSide())
                                _player.displayClientMessage(Component.literal((Component.translatable("block.caerula_arbor_reunite.alchemist_crafter.lack_matr").getString())), true);
                        }
                    } else {
                        if ((Entity) entity instanceof Player _player && !_player.level().isClientSide())
                            _player.displayClientMessage(Component.literal((Component.translatable("block.caerula_arbor_reunite.alchemist_crafter.no_xp").getString())), true);
                    }
                }
            }
        }
        return result;
	}
}
