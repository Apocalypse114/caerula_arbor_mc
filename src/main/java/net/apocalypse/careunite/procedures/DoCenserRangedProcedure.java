package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.core.EnemyTargets;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

// TODO: DoCenserRangedProcedure 的 execute 引用了多处调用的同类 helper: timedLoop(2 处)；未内联，请人工处理。

public class DoCenserRangedProcedure {
	public static void timedLoop(int timedloopiterator, int timedlooptotal, int ticks, double x, double y, double z, LevelAccessor world) {
        double d = 0;
        double angle = 0;
        d = (timedloopiterator + 1) * 3.6;
        for (int index0 = 0; index0 < 120; index0++) {
            angle = index0 * 3;
            if (world instanceof ServerLevel _level)
                _level.sendParticles(CaerulaArborModParticleTypes.SPECTER_GLITTER.get(), (x + d * Math.sin(angle)), y, (z + d * Math.cos(angle)), 1, 0.1, 0.1, 0.1, 0.1);
        }
        final int tick2 = ticks;
		CaerulaArborMod.queueServerWork(tick2, () -> {
			if (timedlooptotal > timedloopiterator + 1) {
				timedLoop(timedloopiterator + 1, timedlooptotal, tick2, x, y, z, world);
			}
		});
	}

	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, double amount) {
		if (entity == null)
			return;
		timedLoop(0, 5, 1, x, y + 1, z, world);
        final Vec3 _center = new Vec3(x, y, z);
        List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(36 / 2d),
            e -> EnemyTargets.forAlchemy(e, entity));
        if (_entfound.isEmpty()) return;

        int num = _entfound.size()/2;
        if (num > 1) amount /= num;
        for (Entity entityiterator : _entfound) {
            if (!(entityiterator instanceof LivingEntity)) {
                continue;
            }
            if (entityiterator == entity) {
                continue;
            }
            if (entity.distanceTo(entityiterator) <= 18) {
                entityiterator.invulnerableTime = 0;
                if (entityiterator instanceof LivingEntity _entity && !_entity.level().isClientSide())
                    _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_KNOCKACK_RESISTANVCE.get(), 5, 8, false, false));
                entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MAGIC), entity), (float) amount);
            }
        }
        if (entity instanceof LivingEntity ll) ll.heal((float)(amount * 0.25));
    }
}