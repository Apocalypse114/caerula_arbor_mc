package net.apocalypse.careunite.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

public final class SpawnSpace {
	private static final ResourceLocation ENDERMAN_AMBIENT = new ResourceLocation("entity.enderman.ambient");

	private SpawnSpace() {
	}

	public static boolean hasThreeClearBlocks(LevelAccessor world, double x, double y, double z) {
		if (world instanceof Level level && level.isClientSide()) {
			// Even at zero volume this call advances the client level's sound RNG.
			level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(ENDERMAN_AMBIENT), SoundSource.HOSTILE, 0, 1, false);
		}
		boolean clear = true;
		for (int dy = 0; dy < 3 && clear; dy++) {
			BlockPos pos = BlockPos.containing(x, y + dy, z);
			if (world.getBlockFloorHeight(pos) > 0) {
				clear = false;
			}
		}
		return clear;
	}
}
