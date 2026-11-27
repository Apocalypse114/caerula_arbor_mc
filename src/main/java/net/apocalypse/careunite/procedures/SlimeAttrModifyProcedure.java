package net.apocalypse.careunite.procedures;

import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

import net.apocalypse.careunite.entity.NetherseaSlimeEntity;

public class SlimeAttrModifyProcedure {
	public static void execute(Entity entity) {
		if (entity == null)
			return;
		double size = 0;
		size = entity instanceof NetherseaSlimeEntity _datEntI ? _datEntI.getEntityData().get(NetherseaSlimeEntity.DATA_SIZE) : 0;
		if (size > 1) {
            LivingEntity _livingEntity2 = (LivingEntity) entity;
            if (_livingEntity2.getAttributes().hasAttribute(Attributes.MAX_HEALTH)) {
                _livingEntity2.getAttribute(Attributes.MAX_HEALTH).setBaseValue(
                        (_livingEntity2.getAttributes().hasAttribute(Attributes.MAX_HEALTH) ? _livingEntity2.getAttribute(Attributes.MAX_HEALTH).getBaseValue() : 0) * Math.pow(size, 2));
            }
            LivingEntity _livingEntity4 = (LivingEntity) entity;
            if (_livingEntity4.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE)) {
                _livingEntity4.getAttribute(Attributes.ATTACK_DAMAGE)
                        .setBaseValue((_livingEntity4.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity4.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() : 0) * size);
            }
            LivingEntity _livingEntity5 = (LivingEntity) entity;
            if (_livingEntity5.getAttributes().hasAttribute(Attributes.MOVEMENT_SPEED))
				_livingEntity5.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue((0.2 + 0.025 * Math.max(size, 4)));
            LivingEntity _livingEntity6 = (LivingEntity) entity;
            if (_livingEntity6.getAttributes().hasAttribute(Attributes.KNOCKBACK_RESISTANCE))
				_livingEntity6.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue((size * 0.2));
            LivingEntity _entity = (LivingEntity) entity;
            _entity.setHealth(_entity.getMaxHealth());
        }
	}
}
