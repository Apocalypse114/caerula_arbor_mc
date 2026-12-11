package net.apocalypse.careunite.events;

import net.apocalypse.careunite.entity.seaborn.MartusEntity;
import net.apocalypse.careunite.procedures.HurtMartusProcedure;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.Comparator;

@Mod.EventBusSubscriber
public class SeabornKillMartusEvents {
	@SubscribeEvent
	public static void onEntityDeath(LivingDeathEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event, event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getEntity(), event.getSource().getEntity());
		}
	}

    private static void execute(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
		if (entity == null)
			return;
		Entity martus = null;
        if (event != null && event.isCanceled()) {
            return;
        }
        if (entity instanceof MartusEntity) {
			return;
		}
		martus = world.getEntitiesOfClass(MartusEntity.class, AABB.ofSize(new Vec3(x, y, z), 96, 96, 96), e -> true).stream().sorted(new Object() {
			Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
				return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
			}
		}.compareDistOf(x, y, z)).findFirst().orElse(null);
		if (martus == null) {
			return;
		}
		if (entity.getPersistentData().getBoolean("blessed")) {
            LivingEntity _livEnt = (LivingEntity) martus;
            HurtMartusProcedure.execute(world, martus, sourceentity, Math.max(Math.min(_livEnt.getMaxHealth() * 0.25, _livEnt.getMaxHealth() * 0.4),
                    _livEnt.getMaxHealth() * 0.05), 0);
		} else if (entity.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring"))) && (martus instanceof MartusEntity _datEntI ? _datEntI.getEntityData().get(MartusEntity.DATA_phase) : 0) >= 1) {
            LivingEntity _livEnt = (LivingEntity) martus;
            HurtMartusProcedure.execute(world, martus, sourceentity, Math.max(Math.min(_livEnt.getMaxHealth() * 0.03, _livEnt.getMaxHealth() * 0.025),
                    _livEnt.getMaxHealth() * 0.018), 0);
		}
	}
}