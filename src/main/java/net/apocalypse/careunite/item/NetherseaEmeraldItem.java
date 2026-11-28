
package net.apocalypse.careunite.item;

import net.apocalypse.careunite.core.Echo;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.procedures.DoSpawnTraderProcedure;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item;
import net.minecraft.world.InteractionResult;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class NetherseaEmeraldItem extends Item {
	public NetherseaEmeraldItem() {
		super(new Item.Properties().stacksTo(64).rarity(Rarity.COMMON));
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		super.useOn(context);
        LevelAccessor world = context.getLevel();
        double x = context.getClickedPos().getX();
        double z = context.getClickedPos().getZ();
        BlockState blockstate = context.getLevel().getBlockState(context.getClickedPos());
        Entity entity = context.getPlayer();
        ItemStack itemstack = context.getItemInHand();
        if (entity == null)
            return InteractionResult.PASS;
        boolean hasEcho = false;
        if (blockstate.getBlock() == Blocks.BELL) {
            if (CaerulaArborModVariables.MapVariables.get(world).traderSpawnGapCheck) {
                for (Echo echo : Echo.BY_ID) {
                    if (echo.duration(entity) > 0) {
                        hasEcho = true;
                        break;
                    }
                }
                if (hasEcho) {
                    DoSpawnTraderProcedure.execute(world, x, z);
                    CaerulaArborModVariables.MapVariables.get(world).traderSpawnGapCheck = false;
                    CaerulaArborModVariables.MapVariables.get(world).syncData(world);
                    itemstack.shrink(1);
                    if (entity instanceof Player _player && !_player.level().isClientSide())
                        _player.displayClientMessage(Component.literal((Component.translatable("item.caerula_arbor_reunite.nethersea_emerald.success").getString())), true);
                    return InteractionResult.SUCCESS;
                } else {
                    if (entity instanceof Player _player && !_player.level().isClientSide())
                        _player.displayClientMessage(Component.literal((Component.translatable("item.caerula_arbor_reunite.nethersea_emerald.note").getString())), true);
                    return InteractionResult.FAIL;
                }
            } else {
                if (entity instanceof Player _player && !_player.level().isClientSide())
                    _player.displayClientMessage(Component.literal((Component.translatable("item.caerula_arbor_reunite.nethersea_emerald.gap").getString())), true);
                return InteractionResult.FAIL;
            }
        }
        return InteractionResult.PASS;
	}
}