
package net.apocalypse.careunite.block;

import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

public class FaxBlock extends Block {
	public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

	public FaxBlock() {
		super(BlockBehaviour.Properties.of().sound(SoundType.METAL).strength(1f, 12f).requiresCorrectToolForDrops());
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
        if (direction != null && entity != null) {
            ItemStack treaty = ((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).copy();
            if (!((Entity) entity instanceof Player _plrCldCheck1) || !_plrCldCheck1.getCooldowns().isOnCooldown(treaty.getItem())) {
                boolean isCreative = false;
                if ((Entity) entity instanceof Player player1) {
                    isCreative = player1.isCreative();
                }
                EntityType<?> type = null;
                boolean shouldFlame = false;
                int exp = (Entity) entity instanceof Player _plr ? _plr.experienceLevel : 0;
                int expCost = 0;
                if (treaty.getItem() == CaerulaArborModItems.TREATY_COPPER.get()) {
                    expCost = 1;
                    type = CaerulaArborModEntities.JUNIOR_WARRIOR_PRIEST.get();
                } else if (treaty.getItem() == CaerulaArborModItems.TREATY_IRON.get()) {
                    expCost = 2;
                    type = CaerulaArborModEntities.WARRIOR_PRIEST.get();
                } else if (treaty.getItem() == CaerulaArborModItems.TREATY_GOLD.get()) {
                    expCost = 3;
                    int r = Mth.nextInt(entity.level().random, 0, 2);
                    if (r == 0) type = CaerulaArborModEntities.CORRECTIONAL_PHALAX_VANGUARD.get();
                    else if (r == 1) type = CaerulaArborModEntities.CORRECTIONAL_PHALANXY_INFANTRY.get();
                    else if (r == 2) type = CaerulaArborModEntities.PENAL_BATALLION_CROSSBOWMAN.get();
                } else if (treaty.getItem() == CaerulaArborModItems.EMERALD_TREATY.get()) {
                    expCost = 4;
                    type = CaerulaArborModEntities.TRIBUNAL_HEALER.get();
                } else if (treaty.getItem() == CaerulaArborModItems.ENCHANTED_EMERALD_TREATY.get()) {
                    expCost = 5;
                    type = CaerulaArborModEntities.LUMEN.get();
                } else if (treaty.getItem() == CaerulaArborModItems.TREATY_DIAMOND.get()) {
                    expCost = 4;
                    type = world.getRandom().nextFloat() < 0.5 ? CaerulaArborModEntities.IRENE.get() : CaerulaArborModEntities.TYPHOEUS.get();
                    shouldFlame = true;
                } else if (treaty.getItem() == CaerulaArborModItems.TREATY_NETHERITE.get()) {
                    expCost = 5;
                    type = CaerulaArborModEntities.ISHMAEL.get();
                    shouldFlame = true;
                }
                if ((Entity) entity instanceof Player player && type != null && (LevelAccessor) world instanceof ServerLevel _level) {
                    if (exp >= expCost || isCreative) {
                        if (shouldFlame) _level.sendParticles(
                                CaerulaArborModParticleTypes.PURPLE_FLAME.get(),
                                ((double) x + 0.5), ((double) y + 1.5), ((double) z + 0.5), 32, 0.75, 0.75, 0.75, 0.1);
                        Entity entityToSpawn = type.spawn(_level,
                                BlockPos.containing((double) x + direction.getStepX(), (double) y + direction.getStepY(), (double) z + direction.getStepZ()),
                                MobSpawnType.MOB_SUMMONED);
                        if (!isCreative) {
                            player.giveExperienceLevels(-1 * expCost);
                        }
                        player.getMainHandItem().shrink(1);
                        player.getCooldowns().addCooldown(treaty.getItem(), 5);
                        if (entityToSpawn instanceof TamableAnimal t)
                            t.tame(player);
                        result = InteractionResult.SUCCESS;
                    }
                }
            }
        }
        return result;
	}
}
