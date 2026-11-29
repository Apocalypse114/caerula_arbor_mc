package net.apocalypse.careunite.events;

import net.apocalypse.careunite.procedures.ModGriefSettingsProcedure;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class SeabornsGetOffShipEvents {
	@SubscribeEvent
	public static void onEntityAttacked(LivingHurtEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event.getEntity().level(), event.getEntity());
		}
	}

    private static void execute(LevelAccessor world, Entity entity) {
		if (entity == null)
			return;
		Entity eee = null;
		Entity boat = null;
		if (entity.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanelite"))) && ModGriefSettingsProcedure.execute(world)) {
			eee = entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
			if (!(eee == null) && eee.isAlive()) {
				boat = entity.getVehicle();
				if (boat instanceof Boat) {
					boat.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:general_seaborn_attack")))), 20);
				}
			}
		}
	}
}
