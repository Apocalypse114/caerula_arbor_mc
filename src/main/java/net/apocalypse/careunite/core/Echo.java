package net.apocalypse.careunite.core;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.network.CaerulaArborModVariables.PlayerVariables;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

import java.util.List;
import java.util.function.ObjDoubleConsumer;
import java.util.function.ToDoubleFunction;

public enum Echo {
	EXPLORE("explore", data -> data.ECHO_EXPLORE, (data, time) -> data.ECHO_EXPLORE = time),
	FIGHT("fight", data -> data.ECHO_FIGHT, (data, time) -> data.ECHO_FIGHT = time),
	REMOULD("remould", data -> data.ECHO_REMOULD, (data, time) -> data.ECHO_REMOULD = time),
	VISSIS("vissis", data -> data.ECHO_VISSIS, (data, time) -> data.ECHO_VISSIS = time),
	FEED("feed", data -> data.ECHO_FEED, (data, time) -> data.ECHO_FEED = time),
	CROWD("crowd", data -> data.ECHO_CROWD, (data, time) -> data.ECHO_CROWD = time),
	SPINDLING("spindling", data -> data.ECHO_SPINDLING, (data, time) -> data.ECHO_SPINDLING = time),
	ADAPT("adapt", data -> data.ECHO_ADAPT, (data, time) -> data.ECHO_ADAPT = time);

	// IDs used by commands, devices and the HUD. Keep independent of declaration order.
	public static final List<Echo> BY_ID = List.of(EXPLORE, FIGHT, REMOULD, VISSIS, FEED, CROWD, SPINDLING, ADAPT);
	public static final int BASE_DURATION = 2400;
	private static final ResourceLocation GAIN_ECHO = new ResourceLocation(CaerulaArborMod.MODID, "gain_echo");
	private final String key;
	private final ToDoubleFunction<PlayerVariables> read;
	private final ObjDoubleConsumer<PlayerVariables> write;

	Echo(String key, ToDoubleFunction<PlayerVariables> read, ObjDoubleConsumer<PlayerVariables> write) {
		this.key = key;
		this.read = read;
		this.write = write;
	}

	public String key() {
		return key;
	}

	public double duration(Entity entity) {
		return entity == null ? 0 : read.applyAsDouble(entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(PlayerVariables::new));
	}

	public double ratio(Entity entity) {
		return duration(entity) / BASE_DURATION;
	}

	public static String displayName(double id) {
		int index = (int) id;
		String name = index >= 0 && index < BY_ID.size() ? BY_ID.get(index).key : "";
		return Component.translatable("gui." + CaerulaArborMod.MODID + ".echo_show.label_echo_" + name).getString();
	}

	public static void setDuration(Entity entity, double id, double duration) {
		if (entity != null) {
			int time = (int) duration;
			int index = (int) id;
			// The advancement precedes ID validation, including for a permanent echo (-1).
			if (time != 0 && entity instanceof ServerPlayer player) {
				Advancement advancement = player.server.getAdvancements().getAdvancement(GAIN_ECHO);
				AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);
				if (!progress.isDone()) {
					for (String criterion : progress.getRemainingCriteria()) {
						player.getAdvancements().award(advancement, criterion);
					}
				}
			}
			if (index >= 0 && index < BY_ID.size()) {
				entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(data -> {
					BY_ID.get(index).write.accept(data, time);
					data.syncPlayerVariables(entity);
				});
			}
		}
	}

	public static void tickDurations(Entity entity) {
		for (int id = 0; id < BY_ID.size(); id++) {
			double time = BY_ID.get(id).duration(entity);
			if (time > 0) {
				setDuration(entity, id, Math.max(0, time - 1));
			}
		}
	}

	// Enders drain the highest IDs first and leave permanent echoes alone.
	public static boolean drainDuration(Entity entity, double budget) {
		boolean drained = false;
		for (int id = BY_ID.size() - 1; id >= 0 && budget > 0; id--) {
			double time = BY_ID.get(id).duration(entity);
			if (time > 0) {
				drained = true;
				if (time >= budget) {
					setDuration(entity, id, time - budget);
					break;
				}
				setDuration(entity, id, 0);
				budget -= time;
			}
		}
		return drained;
	}

	public static int chooseAvailableId(Entity entity) {
		int selected = -1;
		if (entity != null) {
			int[] candidates = new int[BY_ID.size()];
			int count = 0;
			for (int i = 0; i < BY_ID.size(); i++) {
				double duration = BY_ID.get(i).duration(entity);
				if (duration > -0.5 && duration <= 0) {
					candidates[count] = i;
					count++;
				}
			}
			if (count > 0) {
				selected = candidates[Mth.nextInt(entity.level().getRandom(), 0, count - 1)];
			}
		}
		return selected;
	}
}
