package net.apocalypse.careunite.procedures;

import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Comparator;
import java.util.List;

public class UlpiansAnchorRangedProcedure {
	public static void execute(LevelAccessor world, Entity obj, double rate) {
		if (obj == null)
			return;
		Entity enemy = null;
		double damage = 0;
		double r = 0;
		double d = 0;
		enemy = obj instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
		r = 6;
		damage = (obj instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity1.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * rate;
		if (world instanceof Level _level) {
			if (!_level.isClientSide()) {
				_level.playSound(null, BlockPos.containing(obj.getX(), obj.getY(), obj.getZ()), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:ulpians_pull_hit")), SoundSource.NEUTRAL, 3, 1);
			} else {
				_level.playLocalSound((obj.getX()), (obj.getY()), (obj.getZ()), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:ulpians_pull_hit")), SoundSource.NEUTRAL, 3, 1, false);
			}
		}
        final Vec3 _center = new Vec3((obj.getX()), (obj.getY()), (obj.getZ()));
        List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(12 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
        for (Entity entityiterator : _entfound) {
            if (!(entityiterator instanceof LivingEntity)) {
                continue;
            }
            if (entityiterator instanceof Player || (entityiterator instanceof TamableAnimal _tamEnt ? _tamEnt.isTame() : false)) {
                if (!(entityiterator == enemy)) {
                    continue;
                }
            }
            if (entityiterator == obj) {
                continue;
            }
            d = obj.distanceTo(entityiterator);
            if (d <= r && (GetEntityCosineProcedure.execute(obj, entityiterator) > 0.5 || d <= 3) && IsValidEnemyForIreneProcedure.execute(entityiterator, obj)) {
                if (entityiterator instanceof LivingEntity _entity && !_entity.level().isClientSide())
                    _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.DIZZY.get(), 40, 0, false, false));
                entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:anchor_smash"))), obj),
                        (float) damage);
            }
        }
    }
}
