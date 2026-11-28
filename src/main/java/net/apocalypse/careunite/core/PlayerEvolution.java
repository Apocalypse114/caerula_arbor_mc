package net.apocalypse.careunite.core;

import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.network.CaerulaArborModVariables.PlayerVariables;
import net.minecraft.world.entity.Entity;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

public final class PlayerEvolution {
	public static final int MAX_RANK = 4;
	private static final List<Node> COMPLETION_ORDER = List.of(Node.values());

	private PlayerEvolution() {
	}

	private static PlayerVariables variables(Entity entity) {
		return entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(PlayerVariables::new);
	}

	public static boolean canEvolve(Entity entity) {
		return entity != null && variables(entity).can_player_evo
				&& (variables(entity).disoclusion != 0 || variables(entity).player_oceanization > 2.9);
	}

	public static boolean isComplete(Entity entity) {
		boolean complete = entity != null;
		if (complete) {
			for (Node node : COMPLETION_ORDER) {
				if (!(node.level(entity) >= MAX_RANK)) {
					complete = false;
					break;
				}
			}
		}
		return complete;
	}

	public enum Node {
		DEFENSE(vars -> vars.PEVO_NODE_add_def),
		RESISTANCE(vars -> vars.PEVO_NODE_add_resis),
		SPEED(vars -> vars.PEVO_NODE_add_speed),
		SANITY(vars -> vars.PEVO_NODE_add_sanity),
		DAMAGE(vars -> vars.PEVO_NODE_add_damage),
		LESS_DAMAGE(vars -> vars.PEVO_NODE_less_damage),
		BARRIER(vars -> vars.PEVO_NODE_living_barrier),
		DODGE(vars -> vars.PEVO_NODE_add_miss),
		REAL_DAMAGE(vars -> vars.PEVO_NODE_real_damage),
		HEAL_DAMAGE(vars -> vars.PEVO_NODE_heal_damage),
		WORSE_BREAK(vars -> vars.PEVO_NODE_worse_break),
		EUNECTES(vars -> vars.PEVO_NODE_eunectes),
		LESS_ARMOR(vars -> vars.PEVO_NODE_less_armor);

		private final ToDoubleFunction<PlayerVariables> readLevel;

		Node(ToDoubleFunction<PlayerVariables> readLevel) {
			this.readLevel = readLevel;
		}

		public double level(Entity entity) {
			return entity == null ? 0 : readLevel.applyAsDouble(variables(entity));
		}
	}

	public enum Nexus {
		NO_REJECTION(vars -> vars.PEVO_NEXUS_no_rejection),
		REG_SANITY(vars -> vars.PEVO_NEXUS_reg_sanity),
		REG_LIGHTS(vars -> vars.PEVO_NEXUS_reg_lights),
		PERC_DAMAGE(vars -> vars.PEVO_NEXUS_perc_damage),
		EXPO_SHIELD(vars -> vars.PEVO_NEXUS_expo_shield);

		private final Predicate<PlayerVariables> selected;

		Nexus(Predicate<PlayerVariables> selected) {
			this.selected = selected;
		}

		public boolean isSelected(Entity entity) {
			return entity != null && selected.test(variables(entity));
		}
	}
}