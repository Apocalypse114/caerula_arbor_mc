package net.apocalypse.careunite.events;

import com.susen36.babel.init.BabelEntityTypeTags;
import net.apocalypse.careunite.init.CaerulaArborModEntityTypeTags;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

import net.apocalypse.careunite.init.CaerulaArborModGameRules;

@Mod.EventBusSubscriber
public class DefensiveModeFuncEvents {
	@SubscribeEvent
	public static void onEntityTick(LivingEvent.LivingTickEvent event) {
		execute(event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getEntity());
	}

    private static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
		double minDist = 0;
		Entity enemy = null;
		Entity curEnemy = null;
		if (entity.tickCount % 30 == 15 && world.getLevelData().getGameRules().getBoolean(CaerulaArborModGameRules.DEFENSIVE_MODE)) {
			minDist = 999;
			curEnemy = entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
			if (!(curEnemy == null) && curEnemy.isAlive()) {
				return;
			}
            boolean result = false;
            result = entity.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:sea_friend")));
            if (result) {
				return;
			}
            if (entity != null && entity.getType().is(BabelEntityTypeTags.SEABORN)) {
				return;
			}
			for (Entity entityiterator : world.getEntities(entity, new AABB((x + 32), (y + 12), (z + 32), (x - 32), (y - 9), (z - 32)))) {
				if (entity.isInWater() ^ entityiterator.isInWater()) {
					continue;
				}
				if (!(entityiterator instanceof Monster)) {
					continue;
				}
                if (entityiterator != null && entityiterator.getType().is(BabelEntityTypeTags.SEABORN)) {
					if (entityiterator.getType().is(CaerulaArborModEntityTypeTags.OCEAN_PET)) {
						continue;
					}
					if (entity.distanceTo(entityiterator) < minDist) {
						minDist = entity.distanceTo(entityiterator);
						enemy = entityiterator;
					}
				}
			}
			if (!(enemy == null)) {
				if (entity instanceof Mob _entity) {
                    LivingEntity _ent = (LivingEntity) enemy;
                    _entity.setTarget(_ent);
                }
			}
		}
	}
}
