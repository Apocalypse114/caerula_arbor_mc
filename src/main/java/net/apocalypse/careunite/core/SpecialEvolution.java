package net.apocalypse.careunite.core;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.configuration.CaerulaConfigsConfiguration;
import net.apocalypse.careunite.network.CaerulaArborModVariables.MapVariables;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;

public enum SpecialEvolution {
	SILENCE, SUBLIMATION;

	public static double pointsAtHeight(Entity entity, double points) {
		double result = 0;
		if (entity != null) {
			double height = Mth.clamp(entity.getY(), -64.0, 128.0);
			result = points * (0.5 + (height + 64) * 0.0078125);
		}
		return result;
	}

	public void addPoints(LevelAccessor world, double points) {
		MapVariables data = MapVariables.get(world);
		boolean silence = this == SILENCE;
		double rank = silence ? data.strategy_silence : data.strategy_sublimation;
		if (!silence && rank > 0) {
			WorldEvolution.award(world, "fifth_touch");
		}
		boolean enabled = silence ? data.strategy_grow >= 4 && data.strategy_subsisting >= 4
				&& data.strategy_breed >= 4 && data.strategy_migration >= 4 && data.silence_enabled : data.if_sublimation;
		if (enabled) {
			if (silence) {
				data.evo_point_silence += points;
			} else {
				data.evo_point_sublimation += points;
			}
			data.syncData(world);
			if (silence && rank > 0) {
				WorldEvolution.award(world, "she_coming");
			}
			if (rank < 4) {
				double total = silence ? data.evo_point_silence : data.evo_point_sublimation;
				if (total >= Math.pow(rank + 1, 3) * CaerulaConfigsConfiguration.COEFFICIENT.get() * (silence ? 8 : 12)) {
					if (silence) {
						data.strategy_silence = rank + 1;
					} else {
						data.strategy_sublimation = rank + 1;
					}
					data.syncData(world);
					rank = silence ? data.strategy_silence : rank + 1;
					if (silence) {
						data.evo_point_silence = 0;
					} else {
						data.evo_point_sublimation = 0;
					}
					data.syncData(world);
					announce(world, rank);
				}
			} else {
				if (silence) {
					data.evo_point_silence = 0;
				} else {
					data.evo_point_sublimation = 0;
				}
				data.syncData(world);
				WorldEvolution.award(world, silence ? "hymn_of_land" : "absurd_of_evolution");
			}
		} else {
			if (silence) {
				data.strategy_silence = 0;
			} else {
				data.strategy_sublimation = 0;
			}
			data.syncData(world);
		}
	}

	private void announce(LevelAccessor world, double rank) {
		boolean silence = this == SILENCE;
		int stage = (int) rank;
		boolean namedStage = rank == stage && stage >= 1 && stage <= 4;
		if (CaerulaConfigsConfiguration.EVOSOUND.get()) {
			for (Player player : new ArrayList<>(world.players())) {
				if (!silence || namedStage) {
					if (world instanceof Level level) {
						String path = silence ? "silence" + stage : rank <= 2 ? "sublimation_1" : "sublimation_2";
						SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(CaerulaArborMod.MODID, path));
						int volume = silence ? 6 : 5;
						if (level.isClientSide()) {
							level.playLocalSound(player.getX(), player.getY(), player.getZ(), sound, SoundSource.NEUTRAL, volume, 1, false);
						} else {
							level.playSound(null, BlockPos.containing(player.getX(), player.getY(), player.getZ()), sound, SoundSource.NEUTRAL, volume, 1);
						}
					}
					if (silence && !player.level().isClientSide()) {
						String key = "item." + CaerulaArborMod.MODID + ".language_key.description_" + (stage + 5);
						player.displayClientMessage(Component.literal(Component.translatable(key).getString()), true);
					}
				}
			}
		}
		if (!world.isClientSide() && world.getServer() != null) {
			String prefix = "", numeral = "";
			if (namedStage) {
				numeral = switch (stage) { case 1 -> "I"; case 2 -> "II"; case 3 -> "III"; default -> "IV"; };
				prefix = stage <= 2 ? "§p" : stage == 3 ? (silence ? "§c" : "§e") : (silence ? "§4" : "§6");
			}
			String key = silence ? "item." + CaerulaArborMod.MODID + ".language_key.description_4" : "evolution." + CaerulaArborMod.MODID + ".sublimation";
			world.getServer().getPlayerList().broadcastSystemMessage(Component.literal(prefix + Component.translatable(key).getString() + numeral), false);
		}
	}
}
