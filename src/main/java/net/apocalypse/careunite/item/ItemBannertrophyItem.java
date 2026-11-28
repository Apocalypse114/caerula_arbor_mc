
package net.apocalypse.careunite.item;

import net.apocalypse.careunite.init.CaerulaArborModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.InteractionResult;
import net.minecraft.network.chat.Component;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.List;

public class ItemBannertrophyItem extends Item {
	public ItemBannertrophyItem() {
		super(new Item.Properties().stacksTo(64).fireResistant().rarity(Rarity.UNCOMMON));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Level level, List<Component> list, TooltipFlag flag) {
		super.appendHoverText(itemstack, level, list, flag);
		list.add(Component.translatable("item.caerula_arbor_reunite.item_bannertrophy.description_0"));
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		super.useOn(context);
        LevelAccessor world = context.getLevel();
        double x = context.getClickedPos().getX();
        double y = context.getClickedPos().getY();
        double z = context.getClickedPos().getZ();
        Direction direction = context.getClickedFace();
        Entity entity = context.getPlayer();
        ItemStack itemstack = context.getItemInHand();
        if (direction == null || entity == null)
            return InteractionResult.PASS;
        double tx = 0;
        double ty = 0;
        double tz = 0;
        tx = x + direction.getStepX();
        ty = y + direction.getStepY();
        tz = z + direction.getStepZ();
        if ((world.getBlockState(BlockPos.containing(tx, ty, tz))).canBeReplaced()) {
            if (direction == Direction.UP || direction == Direction.DOWN) {
                world.setBlock(BlockPos.containing(tx, ty, tz), (new Object() {
                    public BlockState with(BlockState _bs, Direction newValue) {
                        Property<?> _prop = _bs.getBlock().getStateDefinition().getProperty("facing");
                        if (_prop instanceof DirectionProperty _dp && _dp.getPossibleValues().contains(newValue))
                            return _bs.setValue(_dp, newValue);
                        _prop = _bs.getBlock().getStateDefinition().getProperty("axis");
                        return _prop instanceof EnumProperty _ep && _ep.getPossibleValues().contains(newValue.getAxis()) ? _bs.setValue(_ep, newValue.getAxis()) : _bs;
                    }
                }.with((new Object() {
                    public BlockState with(BlockState _bs, String _property, int _newValue) {
                        Property<?> _prop = _bs.getBlock().getStateDefinition().getProperty(_property);
                        return _prop instanceof IntegerProperty _ip && _prop.getPossibleValues().contains(_newValue) ? _bs.setValue(_ip, _newValue) : _bs;
                    }
                }.with(CaerulaArborModBlocks.BANNER_TROPHY.get().defaultBlockState(), "blockstate", 0)), (entity.getDirection()))), 3);
            } else {
                world.setBlock(BlockPos.containing(tx, ty, tz), (new Object() {
                    public BlockState with(BlockState _bs, Direction newValue) {
                        Property<?> _prop = _bs.getBlock().getStateDefinition().getProperty("facing");
                        if (_prop instanceof DirectionProperty _dp && _dp.getPossibleValues().contains(newValue))
                            return _bs.setValue(_dp, newValue);
                        _prop = _bs.getBlock().getStateDefinition().getProperty("axis");
                        return _prop instanceof EnumProperty _ep && _ep.getPossibleValues().contains(newValue.getAxis()) ? _bs.setValue(_ep, newValue.getAxis()) : _bs;
                    }
                }.with((new Object() {
                    public BlockState with(BlockState _bs, String _property, int _newValue) {
                        Property<?> _prop = _bs.getBlock().getStateDefinition().getProperty(_property);
                        return _prop instanceof IntegerProperty _ip && _prop.getPossibleValues().contains(_newValue) ? _bs.setValue(_ip, _newValue) : _bs;
                    }
                }.with(CaerulaArborModBlocks.BANNER_TROPHY.get().defaultBlockState(), "blockstate", 1)), direction)), 3);
            }
            itemstack.shrink(1);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
	}
}
