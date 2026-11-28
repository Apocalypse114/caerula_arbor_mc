
package net.apocalypse.careunite.item;

import net.apocalypse.careunite.init.CaerulaArborModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionResult;

import net.apocalypse.careunite.procedures.EatTrialMorProcedure;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

public class FakeEggItem extends Item {
	public FakeEggItem() {
		super(new Item.Properties().stacksTo(64).rarity(Rarity.COMMON).food((new FoodProperties.Builder()).nutrition(2).saturationMod(0.25f).build()));
	}

	@Override
	public int getUseDuration(ItemStack itemstack) {
		return 35;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack itemstack, Level world, LivingEntity entity) {
		ItemStack retval = super.finishUsingItem(itemstack, world, entity);
		double x = entity.getX();
		double y = entity.getY();
		double z = entity.getZ();
		EatTrialMorProcedure.execute(world, x, y, z, entity);
		return retval;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		super.useOn(context);
        LevelAccessor world = context.getLevel();
        double x = context.getClickedPos().getX();
        double y = context.getClickedPos().getY();
        double z = context.getClickedPos().getZ();
        BlockState blockstate = context.getLevel().getBlockState(context.getClickedPos());
        Direction direction = context.getClickedFace();
        ItemStack itemstack = context.getItemInHand();
        if (direction == null)
            return InteractionResult.PASS;
        if (blockstate.getBlock() == CaerulaArborModBlocks.OCEAN_FARMLAND.get() && direction == Direction.UP) {
            if (world.isEmptyBlock(BlockPos.containing(x, y + 1, z))) {
                world.setBlock(BlockPos.containing(x, y + 1, z), CaerulaArborModBlocks.PLANTED_FAKE_EGG.get().defaultBlockState(), 3);
                itemstack.shrink(1);
                if (world instanceof Level _level) {
                    if (!_level.isClientSide()) {
                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.crop.plant")), SoundSource.PLAYERS, 1, (float) Mth.nextDouble(RandomSource.create(), 0.85, 1.15));
                    } else {
                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.crop.plant")), SoundSource.PLAYERS, 1, (float) Mth.nextDouble(RandomSource.create(), 0.85, 1.15), false);
                    }
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
	}
}
