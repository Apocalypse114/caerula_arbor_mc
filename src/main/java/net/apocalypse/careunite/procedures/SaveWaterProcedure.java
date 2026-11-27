package net.apocalypse.careunite.procedures;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class SaveWaterProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, BlockState oldState) {
		if (oldState.getBlock() == Blocks.WATER) {
            BlockPos _pos = BlockPos.containing(x, y, z);
            BlockState _bs = world.getBlockState(_pos);
            if (_bs.getBlock().getStateDefinition().getProperty("waterlogged") instanceof BooleanProperty _booleanProp)
                world.setBlock(_pos, _bs.setValue(_booleanProp, true), 3);
        }
	}
}
