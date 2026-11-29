package net.apocalypse.careunite.core;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

public final class EchoRewards {
	private static final TagKey<Item> REWARD_ITEMS = ItemTags.create(new ResourceLocation(CaerulaArborMod.MODID, "echo_reward"));

	private EchoRewards() {
	}

	public static void resetLimit(Entity entity, double id, double duration) {
		if (entity != null && duration > 1000 && (id == 2 || id == 3 || id == 7)) {
			setLimit(entity, Math.min(32, Math.max((int) (32 * duration * 0.0005), 1)));
		}
	}

	public static void grant(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity != null) {
			double remaining = limit(entity);
			if (remaining > 0) {
				for (int i = 0; i < 4; i++) {
					Item item = ForgeRegistries.ITEMS.tags().getTag(REWARD_ITEMS).getRandomElement(RandomSource.create()).orElseGet(() -> Items.AIR);
					spawn(world, x, y, z, new ItemStack(item).copy());
				}
				setLimit(entity, remaining - 1);
			}
		}
	}

	public static void onCraftOrSmelt(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity != null && !(entity instanceof LivingEntity living && living.hasEffect(CaerulaArborModMobEffects.COOLDOWN_SINAL.get()))) {
			if (Echo.REMOULD.ratio(entity) != 0) {
				double chance = CaerulaArborModVariables.MapVariables.get(world).evo_point_subsisting >= 3 ? 0.035 : 0.025;
				if (Math.random() < chance) {
					grant(world, x, y, z, entity);
					applyCooldown(entity);
				}
			}
			// Both echoes roll independently, even when Remould just applied the cooldown.
			if (Echo.ADAPT.ratio(entity) != 0) {
				double chance = CaerulaArborModVariables.MapVariables.get(world).evo_point_grow >= 3 ? 0.015 : 0.01;
				if (Math.random() < chance) {
					double remaining = limit(entity);
					if (remaining > 0) {
						// TODO: replace the existing empty reward with a Babel collectible.
						spawn(world, x, y, z, ItemStack.EMPTY);
						setLimit(entity, remaining - 1);
					}
					applyCooldown(entity);
				}
			}
		}
	}

	private static double limit(Entity entity) {
		return entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new).reward_limit;
	}

	private static void setLimit(Entity entity, double remaining) {
		entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(data -> {
			data.reward_limit = remaining;
			data.syncPlayerVariables(entity);
		});
	}

	private static void spawn(LevelAccessor world, double x, double y, double z, ItemStack stack) {
		if (world instanceof ServerLevel level) {
			ItemEntity drop = new ItemEntity(level, x, y, z, stack);
			drop.setPickUpDelay(10);
			level.addFreshEntity(drop);
		}
	}

	private static void applyCooldown(Entity entity) {
		if (entity instanceof LivingEntity living && !living.level().isClientSide()) {
			living.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.COOLDOWN_SINAL.get(), 40, 0, false, false));
		}
	}
}
