package net.apocalypse.careunite.entity;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.network.PlayMessages;

public class PromotedGlowSquidEntity extends PromotedSquidEntity {
	public PromotedGlowSquidEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.PROMOTED_GLOW_SQUID.get(), world);
	}

	public PromotedGlowSquidEntity(EntityType<PromotedGlowSquidEntity> type, Level world) {
		super(type, world);
		this.xpReward = 3;
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.set(TEXTURE, "squid_glow");
		this.entityData.set(DATA_SKILL_P, 200);
	}

	@Override
	protected void emitAmbientParticles() {
		if (this.level() instanceof ServerLevel _level)
			_level.sendParticles(ParticleTypes.GLOW, this.getX(), this.getY(), this.getZ(), 1, 0.5, 0.5, 0.5, 0);
	}

	@Override
	protected ParticleOptions getInkParticle() {
		return ParticleTypes.GLOW_SQUID_INK;
	}

	@Override
	protected ResourceLocation getSquirtSound() {
		return new ResourceLocation("entity.glow_squid.squirt");
	}

	@Override
	protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHitIn) {
		super.dropCustomDeathLoot(source, looting, recentlyHitIn);
		this.spawnAtLocation(new ItemStack(Items.GLOW_INK_SAC));
	}

	@Override
	public SoundEvent getAmbientSound() {
		return SoundEvents.GLOW_SQUID_AMBIENT;
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.GLOW_SQUID_HURT;
	}

	@Override
	public SoundEvent getDeathSound() {
		return SoundEvents.GLOW_SQUID_DEATH;
	}

	@Override
	public void performRangedAttack(LivingEntity target, float flval) {
		if (this.isBaby()) {
			CaerulaArborMod.queueServerWork(12, () -> FishSplashEntity.shoot(this, target, true));
		} else {
			CaerulaArborMod.queueServerWork(6, () -> FishSplashEntity.shoot(this, target, false));
		}
	}

	@Override
	public AgeableMob getBreedOffspring(ServerLevel serverWorld, AgeableMob ageable) {
		EntityType<?> type = CaerulaArborModEntities.PROMOTED_GLOW_SQUID.get();
		if (!(ageable instanceof PromotedGlowSquidEntity) && serverWorld.getRandom().nextFloat() < 0.25f) {
			type = CaerulaArborModEntities.PROMOTED_SQUID.get();
		} else if (ageable instanceof PromotedGlowSquidEntity && serverWorld.getRandom().nextFloat() < 0.0625f) {
			type = CaerulaArborModEntities.PROMOTED_SQUID.get();
		}
		AgeableMob retval = (AgeableMob) type.create(serverWorld);
        if (retval != null) {
            retval.finalizeSpawn(serverWorld, serverWorld.getCurrentDifficultyAt(retval.blockPosition()), MobSpawnType.BREEDING, null, null);
        }
        return retval;
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.14);
		builder = builder.add(Attributes.MAX_HEALTH, 18);
		builder = builder.add(Attributes.ARMOR, 0);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 4);
		builder = builder.add(Attributes.FOLLOW_RANGE, 20);
		builder = builder.add(ForgeMod.SWIM_SPEED.get(), 0.14);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
		return builder;
	}
}
