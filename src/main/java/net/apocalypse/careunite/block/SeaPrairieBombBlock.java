
package net.apocalypse.careunite.block;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.init.CaerulaArborModBlocks;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.procedures.BurndownTrailProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Comparator;
import java.util.List;

public class SeaPrairieBombBlock extends Block {
	public SeaPrairieBombBlock() {
		super(BlockBehaviour.Properties.of().sound(SoundType.GLASS).strength(4f, 64f).lightLevel(s -> 8).requiresCorrectToolForDrops().noOcclusion().isRedstoneConductor((bs, br, bp) -> false));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, BlockGetter level, List<Component> list, TooltipFlag flag) {
		super.appendHoverText(itemstack, level, list, flag);
		list.add(Component.translatable("block.caerula_arbor_reunite.sea_prairie_bomb.description_0"));
		list.add(Component.translatable("block.caerula_arbor_reunite.sea_prairie_bomb.description_1"));
		list.add(Component.translatable("block.caerula_arbor_reunite.sea_prairie_bomb.description_2"));
	}

	@Override
	public boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
		return true;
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
	public void neighborChanged(BlockState blockstate, Level world, BlockPos pos, Block neighborBlock, BlockPos fromPos, boolean moving) {
		super.neighborChanged(blockstate, world, pos, neighborBlock, fromPos, moving);
		if (world.getBestNeighborSignal(pos) > 0) {
            double x = pos.getX();
            double y = pos.getY();
            double z = pos.getZ();
            boolean consume = false;
            Entity player = null;
            for (Direction directioniterator : Direction.values()) {
                if (dedonateIter(world, x + directioniterator.getStepX(), y + directioniterator.getStepY(), z + directioniterator.getStepZ(), false, 256)) {
                    consume = true;
                }
            }
            if (consume) {
                world.setBlock(BlockPos.containing(x, y, z), Blocks.AIR.defaultBlockState(), 3);
                if ((LevelAccessor) world instanceof Level _level) {
                    if (!_level.isClientSide()) {
                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.dragon_fireball.explode")), SoundSource.BLOCKS, 3, 1);
                    } else {
                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.dragon_fireball.explode")), SoundSource.BLOCKS, 3, 1, false);
                    }
                }
            } else {
                player = world.getEntitiesOfClass(Player.class, AABB.ofSize(new Vec3(x, y, z), 32, 32, 32), e -> true).stream().sorted(new Object() {
                    Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                        return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
                    }
                }.compareDistOf(x, y, z)).findFirst().orElse(null);
                if (player instanceof Player _player && !_player.level().isClientSide())
                    _player.displayClientMessage(Component.literal((Component.translatable("block.caerula_arbor_reunite.sea_prairie_bomb.no_func").getString())), true);
            }
        }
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
            boolean shouldConsume = false;
            if (((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == CaerulaArborModItems.LANTERN_JUDGEMENT.get()) {
                for (Direction directioniterator : Direction.values()) {
                    if (dedonateIter(world, (double) x + directioniterator.getStepX(), (double) y + directioniterator.getStepY(), (double) z + directioniterator.getStepZ(), true, 256)) {
                        shouldConsume = true;
                    }
                }
                if (shouldConsume) {
                    world.setBlock(BlockPos.containing(x, y, z), Blocks.AIR.defaultBlockState(), 3);
                    if ((LevelAccessor) world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:notice")), SoundSource.BLOCKS, 3, 1);
                        } else {
                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:notice")), SoundSource.BLOCKS, 3, 1, false);
                        }
                    }
                    ItemStack _ist = ((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY);
                    if (_ist.hurt(1, RandomSource.create(), null)) {
                        _ist.shrink(1);
                        _ist.setDamageValue(0);
                    }
                    result = InteractionResult.SUCCESS;
                } else {
                    if ((Entity) entity instanceof Player _player && !_player.level().isClientSide())
                        _player.displayClientMessage(Component.literal((Component.translatable("block.caerula_arbor_reunite.sea_prairie_bomb.no_func").getString())), true);
                    result = InteractionResult.FAIL;
                }
            } else if (((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == Blocks.AIR.asItem()
                    && ((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY).getItem() == Blocks.AIR.asItem()) {
                if ((Entity) entity instanceof Player _player && !_player.level().isClientSide())
                    _player.displayClientMessage(Component.literal((Component.translatable("block.caerula_arbor_reunite.sea_prairie_bomb.note").getString())), true);
            }
        }
        return result;
	}

	private static boolean dedonateIter(LevelAccessor world, double x, double y, double z, boolean burn, double iter) {
		BlockState target = Blocks.AIR.defaultBlockState();
		boolean worked = false;
		target = (world.getBlockState(BlockPos.containing(x, y, z)));
		if (target.getBlock() == CaerulaArborModBlocks.OCEAN_OVARY.get() || target.getBlock() == CaerulaArborModBlocks.RED_OVARY.get()) {
            BlockPos _pos = BlockPos.containing(x, y, z);
            Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x + 0.5, y, z + 0.5), null);
            world.destroyBlock(_pos, false);
            worked = true;
		} else if (target.getBlock() == CaerulaArborModBlocks.NETHERSEA_WOOD.get() || target.getBlock() == CaerulaArborModBlocks.STRIPPED_NETHERSEA_WOOD.get() || target.getBlock() == CaerulaArborModBlocks.TRAIL_LOG.get()
				|| target.getBlock() == CaerulaArborModBlocks.STRIPPED_TRAIL_LOG.get()) {
			world.destroyBlock(BlockPos.containing(x, y, z), false);
			worked = true;
		} else {
			if (burn && BurndownTrailProcedure.execute(world, target, x, y, z)) {
				worked = true;
			} else {
				if (target.is(BlockTags.create(new ResourceLocation("caerula_arbor_reunite:blow_up")))) {
					world.destroyBlock(BlockPos.containing(x, y, z), false);
					worked = true;
				}
			}
		}
		if (worked && iter > 0) {
			CaerulaArborMod.queueServerWork(1, () -> {
                for (int index0 = 0; index0 < 3; index0++) {
                    for (int index1 = 0; index1 < 3; index1++) {
                        for (int index2 = 0; index2 < 3; index2++) {
                            if (!(index0 == 1 && index1 == 1 && index2 == 1)) {
                                dedonateIter(world, x + index0 - 1, y + index1 - 1, z + index2 - 1, burn, iter - 1);
                            }
                        }
                    }
                }
            });
		}
		return worked;
	}
}
