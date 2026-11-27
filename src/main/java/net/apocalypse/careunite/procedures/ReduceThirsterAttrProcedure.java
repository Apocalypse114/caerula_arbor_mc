package net.apocalypse.careunite.procedures;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.entity.ThirsterEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

public class ReduceThirsterAttrProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z) {
		Entity thirster = null;
		thirster = world.getEntitiesOfClass(ThirsterEntity.class, AABB.ofSize(new Vec3(x, y, z), 48, 48, 48), e -> true).stream().sorted(new Object() {
			Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
				return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
			}
		}.compareDistOf(x, y, z)).findFirst().orElse(null);
		if (!(thirster == null)) {
            LivingEntity _livingEntity3 = (LivingEntity) thirster;
            if (_livingEntity3.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())) {
                _livingEntity3.getAttribute(BabelAttributes.DEFENSE.get())
                        .setBaseValue(Math.max((_livingEntity3.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())
                                ? _livingEntity3.getAttribute(BabelAttributes.DEFENSE.get()).getBaseValue()
                                : 0) - 1, 0));
            }
            LivingEntity _livingEntity5 = (LivingEntity) thirster;
            if (_livingEntity5.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get())) {
                _livingEntity5.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get())
                        .setBaseValue(Math.max((_livingEntity5.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get())
                                ? _livingEntity5.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get()).getBaseValue()
                                : 0) - 5, 0));
            }
		}
	}
}
