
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
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.InteractionResult;
import net.minecraft.network.chat.Component;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

public class NetherseaTinterItem extends Item {
	public NetherseaTinterItem() {
		super(new Item.Properties().stacksTo(64).rarity(Rarity.COMMON));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Level level, List<Component> list, TooltipFlag flag) {
		super.appendHoverText(itemstack, level, list, flag);
		list.add(Component.translatable("item.caerula_arbor_reunite.nethersea_tinter.description_0"));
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
        if (blockstate.getBlock() == Blocks.FARMLAND && direction == Direction.UP) {
            if (world.isEmptyBlock(BlockPos.containing(x, y + 1, z))) {
                world.setBlock(BlockPos.containing(x, y, z), CaerulaArborModBlocks.OCEAN_FARMLAND.get().defaultBlockState(), 3);
                world.levelEvent(2001, BlockPos.containing(x, y + 1, z), Block.getId(CaerulaArborModBlocks.OCEAN_FARMLAND.get().defaultBlockState()));
                itemstack.shrink(1);
                if (world instanceof Level _level) {
                    if (!_level.isClientSide()) {
                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.sculk_vein.break")), SoundSource.PLAYERS, 1, Mth.nextInt(RandomSource.create(), (int) 0.85, (int) 1.15));
                    } else {
                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.sculk_vein.break")), SoundSource.PLAYERS, 1, Mth.nextInt(RandomSource.create(), (int) 0.85, (int) 1.15), false);
                    }
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
	}
}
