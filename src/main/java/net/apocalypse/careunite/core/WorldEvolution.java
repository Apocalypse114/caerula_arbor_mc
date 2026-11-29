package net.apocalypse.careunite.core;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.configuration.CaerulaConfigsConfiguration;
import net.apocalypse.careunite.network.CaerulaArborModVariables.MapVariables;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.function.ObjDoubleConsumer;
import java.util.function.ToDoubleFunction;

public enum WorldEvolution {
	GROW("grow", data -> data.strategy_grow, (data, value) -> data.strategy_grow = value,
			data -> data.evo_point_grow, (data, value) -> data.evo_point_grow = value, 1),
	BREED("breed", data -> data.strategy_breed, (data, value) -> data.strategy_breed = value,
			data -> data.evo_point_breed, (data, value) -> data.evo_point_breed = value, 1),
	MIGRATION("migration", data -> data.strategy_migration, (data, value) -> data.strategy_migration = value,
			data -> data.evo_point_migration, (data, value) -> data.evo_point_migration = value, 0),
	SUBSISTING("subsisting", data -> data.strategy_subsisting, (data, value) -> data.strategy_subsisting = value,
			data -> data.evo_point_subsisting, (data, value) -> data.evo_point_subsisting = value, 1);

	private final String id;
	private final ToDoubleFunction<MapVariables> level;
	private final ObjDoubleConsumer<MapVariables> setLevel;
	private final ToDoubleFunction<MapVariables> points;
	private final ObjDoubleConsumer<MapVariables> setPoints;
	private final int cappedPoints;
	private final ResourceLocation lowSound, highSound;

	WorldEvolution(String id, ToDoubleFunction<MapVariables> level, ObjDoubleConsumer<MapVariables> setLevel,
			ToDoubleFunction<MapVariables> points, ObjDoubleConsumer<MapVariables> setPoints, int cappedPoints) {
		this.id = id;
		this.level = level;
		this.setLevel = setLevel;
		this.points = points;
		this.setPoints = setPoints;
		this.cappedPoints = cappedPoints;
		lowSound = new ResourceLocation(CaerulaArborMod.MODID, id + "1");
		highSound = new ResourceLocation(CaerulaArborMod.MODID, id + "2");
	}

	public String id() {
		return id;
	}

	public enum Change { RAISE, SET }

	public Component changeLevel(LevelAccessor world, Vec3 position, Change change, double requested) {
		MapVariables data = MapVariables.get(world);
		double value = change == Change.RAISE ? Math.min(level.applyAsDouble(data) + 1, 4) : requested;
		// Setting a fractional level rounds storage, not the sound and silence thresholds.
		setLevel.accept(data, change == Change.RAISE ? value : Math.round(value));
		data.syncData(world);
		playSound(world, position, value, change == Change.RAISE ? 4 : 2);
		if (value < 4) {
			data.strategy_silence = 0;
			data.syncData(world);
		}
		String message = Component.translatable("command.evolution." + id).getString();
		return Component.literal(message.replace("<num>", Long.toString(Math.round(value))));
	}

	public void update(LevelAccessor world) {
		MapVariables data = MapVariables.get(world);
		double rank = level.applyAsDouble(data);
		if (rank < 4) {
			if (points.applyAsDouble(data) >= Math.pow(rank + 1, 3) * CaerulaConfigsConfiguration.COEFFICIENT.get()) {
				award(world, "to_experience_evolution");
				setLevel.accept(data, rank + 1);
				data.syncData(world);
				rank = level.applyAsDouble(data);
				setPoints.accept(data, 0);
				data.syncData(world);
				if (CaerulaConfigsConfiguration.EVOSOUND.get()) {
					for (Player player : new ArrayList<>(world.players())) {
						playSound(world, player.position(), rank, 2);
					}
				}
				if (!world.isClientSide() && world.getServer() != null) {
					String prefix = "", numeral = "";
					if (rank == 1) {
						prefix = "§p";
						numeral = "I";
					} else if (rank == 2) {
						prefix = "§b";
						numeral = "II";
					} else if (rank == 3) {
						prefix = "§9";
						numeral = "III";
					} else if (rank == 4) {
						prefix = "§1";
						numeral = "IV";
					}
					String description = Component.translatable("item." + CaerulaArborMod.MODID + ".sample_" + id + ".description_5").getString();
					world.getServer().getPlayerList().broadcastSystemMessage(Component.literal(prefix + description + numeral), false);
				}
			}
		} else {
			award(world, "to_terminate_evolution");
			setPoints.accept(data, cappedPoints);
			data.syncData(world);
		}
	}

	static void award(LevelAccessor world, String path) {
		for (Player player : new ArrayList<>(world.players())) {
			if (player instanceof ServerPlayer serverPlayer) {
				Advancement advancement = serverPlayer.server.getAdvancements().getAdvancement(new ResourceLocation(CaerulaArborMod.MODID, path));
				AdvancementProgress progress = serverPlayer.getAdvancements().getOrStartProgress(advancement);
				if (!progress.isDone()) {
					for (String criterion : progress.getRemainingCriteria()) {
						serverPlayer.getAdvancements().award(advancement, criterion);
					}
				}
			}
		}
	}

	private void playSound(LevelAccessor world, Vec3 pos, double rank, int volume) {
		if (rank > 0 && world instanceof Level target) {
			SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(rank >= 3 ? highSound : lowSound);
			if (!target.isClientSide()) {
				target.playSound(null, BlockPos.containing(pos.x, pos.y, pos.z), sound, SoundSource.NEUTRAL, volume, 1);
			} else {
				target.playLocalSound(pos.x, pos.y, pos.z, sound, SoundSource.NEUTRAL, volume, 1, false);
			}
		}
	}

	public static int rollBroodSize(LevelAccessor world) {
		double points = MapVariables.get(world).evo_point_breed;
		int count = 1;
		if (!(points <= 0)) {
			double chance = 0.05 * (points + 1);
			if (Math.random() < chance) {
				count = 2;
				if (!(points <= 2) && Math.random() < chance) {
					count = 3;
				}
			}
		}
		return count;
	}
}
