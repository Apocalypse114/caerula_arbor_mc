
package net.apocalypse.careunite.block;

import net.apocalypse.careunite.init.CaerulaArborModBlocks;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

public class MortarMainBlockBlock extends Block {
	public MortarMainBlockBlock() {
		super(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).sound(SoundType.METAL).strength(6f, 32f).requiresCorrectToolForDrops());
	}

	@Override
	public void appendHoverText(ItemStack itemstack, BlockGetter level, List<Component> list, TooltipFlag flag) {
		super.appendHoverText(itemstack, level, list, flag);
		list.add(Component.translatable("block.caerula_arbor_reunite.mortar_main_block.description_0"));
		list.add(Component.translatable("block.caerula_arbor_reunite.mortar_main_block.description_1"));
		list.add(Component.translatable("block.caerula_arbor_reunite.mortar_main_block.description_2"));
		list.add(Component.translatable("block.caerula_arbor_reunite.mortar_main_block.description_3"));
	}

	@Override
	public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
		return 15;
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
        boolean vvv = false;
        boolean hhh = false;
        vvv = (world.getBlockState(BlockPos.containing(x, (double) y + 1, z))).getBlock() == CaerulaArborModBlocks.MORTAR_MAIN_BLOCK.get() && (world.getBlockState(BlockPos.containing(x, (double) y + 2, z))).getBlock() == CaerulaArborModBlocks.MORTAR_MAIN_BLOCK.get();
        hhh = true;
        for (int index0 = 0; index0 < 3; index0++) {
            for (int index1 = 0; index1 < 3; index1++) {
                if (!((world.getBlockState(BlockPos.containing((double) x + index0 - 1, (double) y - 1, (double) z + index1 - 1))).getBlock() == CaerulaArborModBlocks.MOTAR_BASE_BLOCK.get())) {
                    hhh = false;
                    break;
                }
            }
        }
        if (vvv && hhh) {
            world.destroyBlock(BlockPos.containing(x, y, z), false);
            world.destroyBlock(BlockPos.containing(x, (double) y + 1, z), false);
            world.destroyBlock(BlockPos.containing(x, (double) y + 2, z), false);
            for (int index2 = 0; index2 < 3; index2++) {
                for (int index3 = 0; index3 < 3; index3++) {
                    world.destroyBlock(BlockPos.containing((double) x + index2 - 1, (double) y - 1, (double) z + index3 - 1), false);
                }
            }
            if ((LevelAccessor) world instanceof ServerLevel _level) {
                Entity entityToSpawn = CaerulaArborModEntities.AEGIR_MORTAR.get().spawn(_level, BlockPos.containing(x, (double) y - 1, z), MobSpawnType.MOB_SUMMONED);
                if (entityToSpawn != null) {
                    entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
                }
            }
            result = InteractionResult.SUCCESS;
        }
        return result;
	}
}
