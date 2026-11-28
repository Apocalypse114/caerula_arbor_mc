package net.apocalypse.careunite.core;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.entity.NoviceAlchemistEntity;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.procedures.IsAlchemyProcedure;
import net.apocalypse.careunite.procedures.IsSameTeamProcedure;
import net.apocalypse.careunite.procedures.IsSeabornProcedure;
import net.apocalypse.careunite.procedures.NotSameTeamProcedure;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;

public final class EnemyTargets {
	private static final TagKey<EntityType<?>> HUMAN_SIDE = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(CaerulaArborMod.MODID, "is_humanside"));

	private EnemyTargets() {
	}

	public static boolean forAlchemy(Entity candidate, Entity actor) {
		boolean enemy = false;
		if (actor != null && candidate instanceof LivingEntity && actor != candidate) {
			if (NotSameTeamProcedure.execute(actor, candidate)) {
				enemy = true;
			} else if (!IsSameTeamProcedure.execute(actor, candidate) && !(actor instanceof TamableAnimal animal && animal.getOwner() == candidate)) {
				boolean protectedTarget = candidate instanceof NoviceAlchemistEntity || candidate instanceof Player || IsAlchemyProcedure.execute(candidate);
				enemy = !protectedTarget || isEngagedWith(actor, candidate);
			}
		}
		return enemy;
	}

	public static boolean forSeaborn(Entity candidate, Entity actor) {
		boolean enemy = false;
		if (actor != null && candidate instanceof LivingEntity && actor != candidate) {
			if (NotSameTeamProcedure.execute(actor, candidate)) {
				enemy = true;
			} else if (!IsSameTeamProcedure.execute(actor, candidate)) {
				enemy = !IsSeabornProcedure.execute(candidate) || isEngagedWith(actor, candidate);
			}
		}
		return enemy;
	}

	public static boolean forIrene(Entity candidate, Entity actor) {
		boolean enemy = false;
		if (candidate != null && actor != null) {
			LivingEntity currentTarget = targetOf(actor);
			if (candidate instanceof LivingEntity living) {
				if (NotSameTeamProcedure.execute(actor, living)) {
					enemy = true;
				} else if (living.isAlive()) {
					enemy = matchesIreneTarget(living, actor, currentTarget);
				}
			}
		}
		return enemy;
	}

	public static boolean forIshmael(Entity candidate, Entity actor) {
		return forIrene(candidate, actor) && candidate instanceof LivingEntity living
				&& !living.hasEffect(CaerulaArborModMobEffects.TRAPPED.get())
				&& !living.hasEffect(CaerulaArborModMobEffects.INVULNERABLE.get());
	}

	private static boolean matchesIreneTarget(LivingEntity candidate, Entity actor, LivingEntity currentTarget) {
		boolean enemy = false;
		boolean protectedTarget = candidate instanceof Player || candidate instanceof TamableAnimal animal && animal.isTame();
		if (!protectedTarget || candidate == currentTarget) {
			if (!(candidate instanceof Monster)) {
				enemy = candidate == currentTarget || targetOf(candidate) == actor;
			} else if (!candidate.getType().is(HUMAN_SIDE) || candidate == currentTarget) {
				enemy = !IsSameTeamProcedure.execute(actor, candidate) && candidate != actor;
			}
		}
		return enemy;
	}

	private static boolean isEngagedWith(Entity actor, Entity candidate) {
		return targetOf(actor) == candidate || targetOf(candidate) == actor;
	}

	private static LivingEntity targetOf(Entity entity) {
		return entity instanceof Mob mob ? mob.getTarget() : null;
	}
}