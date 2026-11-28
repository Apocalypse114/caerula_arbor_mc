
package net.apocalypse.careunite.block;

import net.apocalypse.careunite.init.CaerulaArborModBlocks;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;

public class NetherseaBuggedStoneBlock extends Block {
	public static final IntegerProperty DURABILITY = IntegerProperty.create("durability", 0, 4);

	public NetherseaBuggedStoneBlock() {
		super(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_LIGHT_BLUE).sound(SoundType.STONE).strength(1.5f, 3f).requiresCorrectToolForDrops().speedFactor(0.85f).randomTicks());
		this.registerDefaultState(this.stateDefinition.any().setValue(DURABILITY, 4));
	}

	@Override
	public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
		return 15;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(DURABILITY);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return super.getStateForPlacement(context).setValue(DURABILITY, 4);
	}

	@Override
	public void tick(BlockState blockstate, ServerLevel world, BlockPos pos, RandomSource random) {
		super.tick(blockstate, world, pos, random);
		int x = pos.getX();
		int y = pos.getY();
		int z = pos.getZ();
        BlockState target = Blocks.AIR.defaultBlockState();
        Direction ddd = Direction.NORTH;
        double durab = 0;
        durab = blockstate.getBlock().getStateDefinition().getProperty("durability") instanceof IntegerProperty _getip1 ? blockstate.getValue(_getip1) : -1;
        if (durab > 0) {
            ddd = Direction.getRandom(RandomSource.create());
            for (int index0 = 0; index0 < 16; index0++) {
                ddd = Direction.getRandom(RandomSource.create());
                target = (world.getBlockState(BlockPos.containing((double) x + ddd.getStepX(), (double) y + ddd.getStepY(), (double) z + ddd.getStepZ())));
                if (target.getBlock() == CaerulaArborModBlocks.TRAIL_STONE.get()) {
                    break;
                }
            }
            if (target.getBlock() == CaerulaArborModBlocks.TRAIL_STONE.get()) {
int _value = (int) (durab - 1);
BlockPos _pos = BlockPos.containing(x, y, z);
BlockState _bs = world.getBlockState(_pos);
if (_bs.getBlock().getStateDefinition().getProperty("durability") instanceof IntegerProperty _integerProp && _integerProp.getPossibleValues().contains(_value))
world.setBlock(_pos, _bs.setValue(_integerProp, _value), 3);
world.setBlock(BlockPos.containing((double) x + ddd.getStepX(), (double) y + ddd.getStepY(), (double) z + ddd.getStepZ()), (new Object() {
                    public BlockState with(BlockState _bs, String _property, int _newValue) {
                        Property<?> _prop = _bs.getBlock().getStateDefinition().getProperty(_property);
                        return _prop instanceof IntegerProperty _ip && _prop.getPossibleValues().contains(_newValue) ? _bs.setValue(_ip, _newValue) : _bs;
                    }
                }.with(CaerulaArborModBlocks.NETHERSEA_BUGGED_STONE.get().defaultBlockState(), "durability", (int) (durab - 1))), 3);
            }
        }
    }

	@Override
	public boolean onDestroyedByPlayer(BlockState blockstate, Level world, BlockPos pos, Player entity, boolean willHarvest, FluidState fluid) {
		boolean retval = super.onDestroyedByPlayer(blockstate, world, pos, entity, willHarvest, fluid);
        double x = pos.getX();
        double y = pos.getY();
        double z = pos.getZ();
        if (entity != null) {
            if (!(EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, ((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY)) != 0)) {
                if ((LevelAccessor) world instanceof ServerLevel _level) {
                    Entity entityToSpawn = CaerulaArborModEntities.OCEANIZED_SILVERFISH.get().spawn(_level, BlockPos.containing(x, y, z), MobSpawnType.MOB_SUMMONED);
                    if (entityToSpawn != null) {
                        entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
                    }
                }
            }
        }
        return retval;
	}
}
