package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.core.EnemyTargets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import net.minecraft.world.entity.ai.attributes.Attributes;
import java.util.Comparator;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;

public class Endspeaker3SkillsProcedure {

	public static void endspeakerTeleport(Entity entity) {
		if (entity == null)
			return;
		Entity enemy = null;
		boolean canAttack = false;
		enemy = entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
		canAttack = !(enemy == null) && enemy.isAlive();
		if (canAttack) {
            entity.teleportTo((enemy.getX()), (enemy.getY()), (enemy.getZ()));
        }
	}

	public static void endspeakerChop(LevelAccessor world, double x, double y, double z, Entity entity, boolean ranged) {
		if (entity == null)
			return;
		Entity enemy = null;
		double atk = 0;
		boolean canAttack = false;
		atk = entity instanceof LivingEntity _livingEntity0 && _livingEntity0.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity0.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0;
		enemy = entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
		canAttack = !(enemy == null) && enemy.isAlive();
		if (world instanceof Level _level) {
			if (!_level.isClientSide()) {
				_level.playSound(null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:endspeaker_attack_hit")), SoundSource.HOSTILE, (float) 3.5, 1);
			} else {
				_level.playLocalSound((entity.getX()), (entity.getY()), (entity.getZ()), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:endspeaker_attack_hit")), SoundSource.HOSTILE, (float) 3.5, 1, false);
			}
		}
		if (ranged) {
            if (entity == null)
                return;
            double atk1 = 0;
            atk1 = entity instanceof LivingEntity _livingEntity0 && _livingEntity0.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity0.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0;
            final Vec3 _center = new Vec3(x, y, z);
            List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(8 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
            for (Entity entityiterator : _entfound) {
                if (EnemyTargets.forSeaborn(entityiterator, entity) && entity.distanceTo(entityiterator) <= 4) {
                    entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:endspeaker_attack"))), entity),
                            (float) (atk1 * 0.9));
                }
            }
        } else if (canAttack) {
			enemy.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:endspeaker_attack"))), entity),
					(float) (atk * 1.5));
		}
	}
}