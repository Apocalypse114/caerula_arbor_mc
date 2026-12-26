package net.apocalypse.careunite.events.general;

import net.apocalypse.careunite.procedures.IsSeabornBossProcedure;
import com.susen36.babel.init.BabelAttributes;
import com.susen36.babel.init.BabelEntityTypeTags;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.configuration.CaerulaConfigsConfiguration;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;
import net.apocalypse.careunite.init.CaerulaArborModGameRules;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.procedures.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Mob;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

@Mod.EventBusSubscriber
public class FinalizeSpawnFuncEvents {
	@SubscribeEvent
	public static void onSpawn(MobSpawnEvent.FinalizeSpawn event){
		if (event == null || event.isCanceled()) return;
        //CaerulaArborMod.LOGGER.info("SpawnType: {}", event.getSpawnType());
        ServerLevel world = event.getLevel().getLevel();
        Mob entity = event.getEntity();
        double x = event.getX(), y = event.getY(), z = event.getZ();
        boolean clone = event.getSpawnType() == MobSpawnType.NATURAL || event.getSpawnType() == MobSpawnType.CHUNK_GENERATION;
        if (entity == null)
            return;
        double health_index = 0;
        double attack_index = 0;
        double armor_index = 0;
        double n = 0;
        double percentage = 0;
        String extendN18 = "";
        boolean isSeaborn = false;
        if (entity.getPersistentData().getBoolean("caerulaEvolved")) {
            return;
        }
        if (entity.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:tombstone")))) {
            return;
        }
        entity.getPersistentData().putBoolean("caerulaEvolved", true);
        extendN18 = CaerulaConfigsConfiguration.EXTEND_N18.get();
        health_index = 1;
        attack_index = 1;
        armor_index = 1;
        isSeaborn = entity != null && entity.getType().is(BabelEntityTypeTags.SEABORN);
        if (isSeaborn || entity.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:golems")))) {
            if ((Entity) entity instanceof LivingEntity _livingEntity6 && _livingEntity6.getAttributes().hasAttribute(Attributes.ARMOR))
                _livingEntity6.getAttribute(Attributes.ARMOR)
                        .setBaseValue((((Entity) entity instanceof LivingEntity _livingEntity5 && _livingEntity5.getAttributes().hasAttribute(Attributes.ARMOR) ? _livingEntity5.getAttribute(Attributes.ARMOR).getBaseValue() : 0)
                                + 2 * CaerulaArborModVariables.MapVariables.get(world).strategy_subsisting));
            if ((Entity) entity instanceof LivingEntity _livingEntity8 && _livingEntity8.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get()))
                _livingEntity8.getAttribute(BabelAttributes.DEFENSE.get())
                        .setBaseValue((((Entity) entity instanceof LivingEntity _livingEntity7 && _livingEntity7.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())
                                ? _livingEntity7.getAttribute(BabelAttributes.DEFENSE.get()).getBaseValue()
                                : 0) + CaerulaArborModVariables.MapVariables.get(world).strategy_subsisting));
            if ((Entity) entity instanceof LivingEntity _livingEntity10 && _livingEntity10.getAttributes().hasAttribute(Attributes.ARMOR_TOUGHNESS))
                _livingEntity10.getAttribute(Attributes.ARMOR_TOUGHNESS)
                        .setBaseValue((((Entity) entity instanceof LivingEntity _livingEntity9 && _livingEntity9.getAttributes().hasAttribute(Attributes.ARMOR_TOUGHNESS) ? _livingEntity9.getAttribute(Attributes.ARMOR_TOUGHNESS).getBaseValue() : 0)
                                + 2 * CaerulaArborModVariables.MapVariables.get(world).strategy_subsisting));
            health_index = 1 + 0.3 * CaerulaArborModVariables.MapVariables.get(world).strategy_subsisting;
            attack_index = 1 + 0.25 * CaerulaArborModVariables.MapVariables.get(world).strategy_grow;
            armor_index = 1;
            health_index = Math.max(CaerulaConfigsConfiguration.HEALTH_MULT.get(), 0.1) * health_index;
            attack_index = Math.max(CaerulaConfigsConfiguration.ATTACK_MULT.get(), 0.1) * attack_index;
            armor_index = Math.max(CaerulaConfigsConfiguration.ARMOR_MULT.get(), 0.1) * armor_index;
        }
        if (isSeaborn) {
            if (!entity.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:marinemobs")))) {
                if ((Entity) entity instanceof LivingEntity _livingEntity17 && _livingEntity17.getAttributes().hasAttribute(ForgeMod.SWIM_SPEED.get()))
                    _livingEntity17.getAttribute(ForgeMod.SWIM_SPEED.get()).setBaseValue(
                            (10 * ((Entity) entity instanceof LivingEntity _livingEntity16 && _livingEntity16.getAttributes().hasAttribute(ForgeMod.SWIM_SPEED.get()) ? _livingEntity16.getAttribute(ForgeMod.SWIM_SPEED.get()).getBaseValue() : 0)));
            }
            if (clone) {
                CaerulaArborMod.queueServerWork(10, () -> {
if (entity == null)
return;
if (!((Entity) entity instanceof LivingEntity _livEnt0 && _livEnt0.hasEffect(CaerulaArborModMobEffects.POWER_OF_ANCHOR.get()))) {
if (CaerulaArborModVariables.MapVariables.get(world).strategy_breed > 0) {
if (!IsSeabornBossProcedure.execute(entity) && !entity.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanspawn")))
&& !entity.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanpet")))) {
if (getFellowAround(world, x, y, z, entity) < 5) {
if (Math.random() < 0.05 + 0.05 * CaerulaArborModVariables.MapVariables.get(world).strategy_breed) {
SummonAFellowProcedure.execute(entity);
}
if (getFellowAround(world, x, y, z, entity) < 5) {
if (CaerulaArborModVariables.MapVariables.get(world).strategy_breed >= 3) {
if (Math.random() < 0.05 * (CaerulaArborModVariables.MapVariables.get(world).strategy_breed - 2)) {
SummonAFellowProcedure.execute(entity);
}
}
}
}
}
}
}
});
            }
            if (entity != null) {
                double finalGrow = 0;
                finalGrow = Math.min(CaerulaArborModVariables.MapVariables.get(world).strategy_sublimation, CaerulaArborModVariables.MapVariables.get(world).strategy_grow);
                if (finalGrow > 0) {
                    if ((Entity) entity instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(CaerulaArborModAttributes.SANITY_RATE.get()))
                        _livingEntity1.getAttribute(CaerulaArborModAttributes.SANITY_RATE.get())
                                .setBaseValue((((Entity) entity instanceof LivingEntity _livingEntity0 && _livingEntity0.getAttributes().hasAttribute(CaerulaArborModAttributes.SANITY_RATE.get())
                                        ? _livingEntity0.getAttribute(CaerulaArborModAttributes.SANITY_RATE.get()).getBaseValue()
                                        : 0) + finalGrow * 0.5));
                }
            }
        }
//        if (!entity.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:bypasses_surging_waves")))
//                && (isSeaborn || !(extendN18).equals("off") && ((extendN18).equals("on") || (extendN18).equals("animal_only") && entity instanceof Animal || (extendN18).equals("exclude_monster") && !(entity instanceof Monster)
//                        || (extendN18).equals("monster_only") && entity instanceof Monster || (extendN18).equals("exclude_animal") && !(entity instanceof Animal)))) {
//            n = GetN18BonusProcedure.execute(world, Math.min((world.getLevelData().getGameRules().getInt(CaerulaArborModGameRules.SURGING_WAVES)), 18));
//            if (n > 1) {
//                health_index = n * health_index;
//                attack_index = n * attack_index;
//                armor_index = n * armor_index;
//            }
//        }
        percentage = ((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) / ((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1);
        if (health_index > 1) {
            if ((Entity) entity instanceof LivingEntity _livingEntity28 && _livingEntity28.getAttributes().hasAttribute(Attributes.MAX_HEALTH))
                _livingEntity28.getAttribute(Attributes.MAX_HEALTH)
                        .setBaseValue((((Entity) entity instanceof LivingEntity _livingEntity27 && _livingEntity27.getAttributes().hasAttribute(Attributes.MAX_HEALTH) ? _livingEntity27.getAttribute(Attributes.MAX_HEALTH).getBaseValue() : 0) * health_index));
            if ((Entity) entity instanceof LivingEntity _entity)
                _entity.setHealth((float) (((Entity) entity instanceof LivingEntity _livingEntity29 && _livingEntity29.getAttributes().hasAttribute(Attributes.MAX_HEALTH) ? _livingEntity29.getAttribute(Attributes.MAX_HEALTH).getValue() : 0) * percentage));
        }
        if (armor_index > 1) {
            if ((Entity) entity instanceof LivingEntity _livingEntity32 && _livingEntity32.getAttributes().hasAttribute(Attributes.ARMOR))
                _livingEntity32.getAttribute(Attributes.ARMOR)
                        .setBaseValue((((Entity) entity instanceof LivingEntity _livingEntity31 && _livingEntity31.getAttributes().hasAttribute(Attributes.ARMOR) ? _livingEntity31.getAttribute(Attributes.ARMOR).getBaseValue() : 0) * armor_index));
            if ((Entity) entity instanceof LivingEntity _livingEntity34 && _livingEntity34.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get()))
                _livingEntity34.getAttribute(BabelAttributes.DEFENSE.get())
                        .setBaseValue((((Entity) entity instanceof LivingEntity _livingEntity33 && _livingEntity33.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())
                                ? _livingEntity33.getAttribute(BabelAttributes.DEFENSE.get()).getBaseValue()
                                : 0) * armor_index));
            if ((Entity) entity instanceof LivingEntity _livingEntity36 && _livingEntity36.getAttributes().hasAttribute(Attributes.ARMOR_TOUGHNESS))
                _livingEntity36.getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(
                        (((Entity) entity instanceof LivingEntity _livingEntity35 && _livingEntity35.getAttributes().hasAttribute(Attributes.ARMOR_TOUGHNESS) ? _livingEntity35.getAttribute(Attributes.ARMOR_TOUGHNESS).getBaseValue() : 0) * armor_index));
        }
        if (attack_index > 1) {
            if ((Entity) entity instanceof LivingEntity _livingEntity38 && _livingEntity38.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE))
                _livingEntity38.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(
                        (((Entity) entity instanceof LivingEntity _livingEntity37 && _livingEntity37.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity37.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() : 0) * attack_index));
        }
    }

	private static double getFellowAround(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return 0;
		Vec3 vec3 = new Vec3(x,y,z); 
		Vec3 offset = new Vec3(6, 6, 6);
        AABB aabb = new AABB(vec3.add(offset), vec3.add(offset.reverse()));
        List<Mob> fellow = world.getEntitiesOfClass(Mob.class, aabb, m -> !m.is(entity) && m.getType().equals(entity.getType()));
        return fellow.size();
	}
}