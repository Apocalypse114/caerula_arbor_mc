package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.entity.TideBishopEntity;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LevelAccessor;

public class BishopSkillProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
		double sklp = 0;
		if (!(entity instanceof LivingEntity _livEnt0 && _livEnt0.hasEffect(CaerulaArborModMobEffects.FAKE_DEATH.get()))) {
			sklp = entity instanceof TideBishopEntity _datEntI ? _datEntI.getEntityData().get(TideBishopEntity.DATA_skillp) : 0;
			if (sklp <= 0) {
				if (!((entity instanceof Mob _mobEnt ? (Entity) _mobEnt.getTarget() : null) == null)) {
					if (entity instanceof TideBishopEntity) {
						((TideBishopEntity) entity).setAnimation("animation.tidebishop.cast");
					}
                    LivingEntity _entity = (LivingEntity) entity;
                    if (!_entity.level().isClientSide())
						_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 50, 0, false, false));
					CaerulaArborMod.queueServerWork(33, () -> {
						BishopHealProcedure.execute(world, x, y, z, entity);
					});
					if (entity instanceof TideBishopEntity _datEntSetI)
						_datEntSetI.getEntityData().set(TideBishopEntity.DATA_skillp, 200);
				}
			} else {
				if (entity instanceof TideBishopEntity _datEntSetI)
					_datEntSetI.getEntityData().set(TideBishopEntity.DATA_skillp, (int) (sklp - 1));
			}
		}
	}
}
