package net.apocalypse.careunite.procedures;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;

public class DirectionInitProcedure {
	public static void execute(Entity entity) {
		if (entity == null)
			return;
        entity.setYRot((float) (90 * Mth.nextInt(RandomSource.create(), 0, 3)));
        entity.setXRot(0);
        entity.setYBodyRot(entity.getYRot());
        entity.setYHeadRot(entity.getYRot());
        entity.yRotO = entity.getYRot();
        entity.xRotO = entity.getXRot();
        if (entity instanceof LivingEntity _entity) {
            _entity.yBodyRotO = _entity.getYRot();
            _entity.yHeadRotO = _entity.getYRot();
        }
        if (entity instanceof LivingEntity _livingEntity2 && _livingEntity2.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get()))
			_livingEntity2.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get()).setBaseValue(18);
	}
}
