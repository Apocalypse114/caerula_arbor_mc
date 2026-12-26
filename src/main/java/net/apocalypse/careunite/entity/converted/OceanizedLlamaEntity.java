
package net.apocalypse.careunite.entity.converted;

import net.apocalypse.careunite.entity.projectile.ElectShootEntity;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.LlamaSpit;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.EnumSet;

public class OceanizedLlamaEntity extends Monster implements RangedAttackMob, GeoEntity {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(OceanizedLlamaEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(OceanizedLlamaEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(OceanizedLlamaEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Boolean> DATA_CHARGED = SynchedEntityData.defineId(OceanizedLlamaEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<Integer> DATA_POUR_P = SynchedEntityData.defineId(OceanizedLlamaEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}
	public int bonus = 0;
	public boolean fromTrader = false;

	public OceanizedLlamaEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.OCEANIZED_LLAMA.get(), world);
	}

	public OceanizedLlamaEntity(EntityType<OceanizedLlamaEntity> type, Level world) {
		super(type, world);
		xpReward = 7;
		setNoAi(false);
		setMaxUpStep(1f);
		setPersistenceRequired();
	}

	protected boolean shouldDespawnInPeaceful() {
      return !fromTrader;
   	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "oceanized_llama");
		this.entityData.define(DATA_CHARGED, false);
		this.entityData.define(DATA_POUR_P, 0);
	}

	public void setTexture(String texture) {
		this.entityData.set(TEXTURE, texture);
	}

	public String getTexture() {
		return this.entityData.get(TEXTURE);
	}

	@Override
	public @NotNull Packet<ClientGamePacketListener> getAddEntityPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, WanderingTrader.class, true, false));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, IronGolem.class, true, false));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Villager.class, true, false));
		this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, SnowGolem.class, true, false));
		this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Illusioner.class, true, false));
		this.targetSelector.addGoal(6, new NearestAttackableTargetGoal<>(this, Pillager.class, true, false));
		this.targetSelector.addGoal(7, new NearestAttackableTargetGoal<>(this, Vindicator.class, true, false));
		this.targetSelector.addGoal(7, new HurtByTargetGoal(this));
		this.goalSelector.addGoal(8, new FollowMobGoal(this, 1, 16f, 12f));
		this.goalSelector.addGoal(9, new RandomStrollGoal(this, 1) {
			@Override
			public boolean canUse() {
                OceanizedLlamaEntity entity = OceanizedLlamaEntity.this;
                return super.canUse() && llamaSKilling(entity);
			}

			@Override
			public boolean canContinueToUse() {
                OceanizedLlamaEntity entity = OceanizedLlamaEntity.this;
                return super.canContinueToUse() && llamaSKilling(entity);
			}
		});
		this.goalSelector.addGoal(10, new RandomLookAroundGoal(this) {
			@Override
			public boolean canUse() {
               OceanizedLlamaEntity entity = OceanizedLlamaEntity.this;
                return super.canUse() && llamaSKilling(entity);
			}

			@Override
			public boolean canContinueToUse() {
                OceanizedLlamaEntity entity = OceanizedLlamaEntity.this;
                return super.canContinueToUse() && llamaSKilling(entity);
			}
		});
		this.goalSelector.addGoal(11, new FloatGoal(this));
		this.goalSelector.addGoal(1, new OceanizedLlamaEntity.RangedAttackGoal(this, 1.25, 30, 16f) {
			@Override
			public boolean canContinueToUse() {
				return this.canUse();
			}
		});
	}

	public static class RangedAttackGoal extends Goal {
		private final Mob mob;
		private final RangedAttackMob rangedAttackMob;
		@Nullable
		private LivingEntity target;
		private int attackTime = -1;
		private final double speedModifier;
		private int seeTime;
		private final int attackIntervalMin;
		private final int attackIntervalMax;
		private final float attackRadius;
		private final float attackRadiusSqr;

		public RangedAttackGoal(RangedAttackMob p_25768_, double p_25769_, int p_25770_, float p_25771_) {
			this(p_25768_, p_25769_, p_25770_, p_25770_, p_25771_);
		}

		public RangedAttackGoal(RangedAttackMob p_25773_, double p_25774_, int p_25775_, int p_25776_, float p_25777_) {
			if (!(p_25773_ instanceof LivingEntity)) {
				throw new IllegalArgumentException("ArrowAttackGoal requires Mob implements RangedAttackMob");
			} else {
				this.rangedAttackMob = p_25773_;
				this.mob = (Mob) p_25773_;
				this.speedModifier = p_25774_;
				this.attackIntervalMin = p_25775_;
				this.attackIntervalMax = p_25776_;
				this.attackRadius = p_25777_;
				this.attackRadiusSqr = p_25777_ * p_25777_;
				this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
			}
		}

		public boolean canUse() {
			if (this.mob.level().getDifficulty() == Difficulty.PEACEFUL) return false;
			LivingEntity livingentity = this.mob.getTarget();
			if (livingentity != null && livingentity.isAlive()) {
				this.target = livingentity;
				return true;
			} else {
				return false;
			}
		}

		public boolean canContinueToUse() {
			return this.canUse() || this.target.isAlive() && !this.mob.getNavigation().isDone();
		}

		public void stop() {
			this.target = null;
			this.seeTime = 0;
			this.attackTime = -1;
			((OceanizedLlamaEntity) rangedAttackMob).entityData.set(SHOOT, false);
		}

		public boolean requiresUpdateEveryTick() {
			return true;
		}

		public void tick() {
			double d0 = this.mob.distanceToSqr(this.target.getX(), this.target.getY(), this.target.getZ());
			boolean flag = this.mob.getSensing().hasLineOfSight(this.target);
			if (flag) {
				++this.seeTime;
			} else {
				this.seeTime = 0;
			}
			if (!(d0 > (double) this.attackRadiusSqr) && this.seeTime >= 5) {
				this.mob.getNavigation().stop();
			} else {
				this.mob.getNavigation().moveTo(this.target, this.speedModifier);
			}
			this.mob.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
			if (--this.attackTime == 0) {
				if (!flag) {
					((OceanizedLlamaEntity) rangedAttackMob).entityData.set(SHOOT, false);
					return;
				}
				((OceanizedLlamaEntity) rangedAttackMob).entityData.set(SHOOT, true);
				float f = (float) Math.sqrt(d0) / this.attackRadius;
				float f1 = Mth.clamp(f, 0.1F, 1.0F);
				this.rangedAttackMob.performRangedAttack(this.target, f1);
				this.attackTime = Mth.floor(f * (float) (this.attackIntervalMax - this.attackIntervalMin) + (float) this.attackIntervalMin);
			} else if (this.attackTime < 0) {
				this.attackTime = Mth.floor(Mth.lerp(Math.sqrt(d0) / (double) this.attackRadius, this.attackIntervalMin, this.attackIntervalMax));
			} else
				((OceanizedLlamaEntity) rangedAttackMob).entityData.set(SHOOT, false);
		}
	}

	@Override
	public @NotNull MobType getMobType() {
		return MobType.UNDEFINED;
	}

	@Override
	public boolean removeWhenFarAway(double distanceToClosestPlayer) {
		return false;
	}

	@Override
	public SoundEvent getAmbientSound() {
		return SoundEvents.LLAMA_AMBIENT;
	}

	@Override
	public void playStepSound(@NotNull BlockPos pos, @NotNull BlockState blockIn) {
		this.playSound(SoundEvents.LLAMA_STEP, 0.15f, 1);
	}

	@Override
	public @NotNull SoundEvent getHurtSound(@NotNull DamageSource ds) {
		return SoundEvents.LLAMA_HURT;
	}

	@Override
	public @NotNull SoundEvent getDeathSound() {
		return SoundEvents.LLAMA_DEATH;
	}

	@Override
	public void thunderHit(@NotNull ServerLevel serverWorld, @NotNull LightningBolt lightningBolt) {
		super.thunderHit(serverWorld, lightningBolt);
        if (this.getEntityData().get(DATA_CHARGED)) {
            this.getEntityData().set(DATA_CHARGED, true);
            if (!level().isClientSide())
                this.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.REGENERATION_PERCLY.get(), 200, 4, false, false));
			AttributeInstance instance = this.getAttribute(Attributes.MAX_HEALTH);
			if (instance != null) {
               instance.setBaseValue(instance.getBaseValue() * 1.6);
            }
            this.setHealth(this.getMaxHealth());
        }
    }

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (source.is(DamageTypes.DROWN))
			return false;
		return super.hurt(source, amount);
	}

	@Override
	public SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor world, @NotNull DifficultyInstance difficulty, @NotNull MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
        LivingEntity _livingEntity4 = this;
        if (_livingEntity4.getAttributes().hasAttribute(Attributes.MAX_HEALTH)) {
            _livingEntity4.getAttribute(Attributes.MAX_HEALTH)
                    .setBaseValue((int) ((_livingEntity4.getAttributes().hasAttribute(Attributes.MAX_HEALTH) ? _livingEntity4.getAttribute(Attributes.MAX_HEALTH).getBaseValue() : 0)
                            * Math.min(2, Math.max(Mth.nextDouble(RandomSource.create(), 0.85, 2.25), 1))));
        }
        LivingEntity _entity = this;
        _entity.setHealth(_entity.getMaxHealth());
        LivingEntity _livingEntity8 = this;
        if (_livingEntity8.getAttributes().hasAttribute(CaerulaArborModAttributes.SANITY_RATE.get())) {
            _livingEntity8.getAttribute(CaerulaArborModAttributes.SANITY_RATE.get())
                    .setBaseValue((_livingEntity8.getAttributes().hasAttribute(CaerulaArborModAttributes.SANITY_RATE.get())
                            ? _livingEntity8.getAttribute(CaerulaArborModAttributes.SANITY_RATE.get()).getBaseValue()
                            : 0) + 20);
        }
        return retval;
	}

	@Override
	public void addAdditionalSaveData(@NotNull CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putBoolean("DataCHARGED", this.entityData.get(DATA_CHARGED));
		compound.putInt("DataPOUR_P", this.entityData.get(DATA_POUR_P));
		compound.putInt("DataBonus", bonus);
		compound.putBoolean("fromTrader", fromTrader);
	}

	@Override
	public void readAdditionalSaveData(@NotNull CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("DataCHARGED"))
			this.entityData.set(DATA_CHARGED, compound.getBoolean("DataCHARGED"));
		if (compound.contains("DataPOUR_P"))
			this.entityData.set(DATA_POUR_P, compound.getInt("DataPOUR_P"));
		if (compound.contains("DataBonus"))
			this.bonus = compound.getInt("DataBonus");
		if (compound.contains("fromTrader"))
			this.fromTrader = compound.getBoolean("fromTrader");
	}

	@Override
	public void baseTick() {
		super.baseTick();
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        boolean charged = false;
        double sklP = 0;
        Entity eee = null;
        if (isAlive()) {
            charged = (Entity) this instanceof OceanizedLlamaEntity _datEntL1 && _datEntL1.getEntityData().get(DATA_CHARGED);
            sklP = (Entity) this instanceof OceanizedLlamaEntity _datEntI ? _datEntI.getEntityData().get(DATA_POUR_P) : 0;
            if (charged) {
                if (world instanceof ServerLevel _level)
                    _level.sendParticles(CaerulaArborModParticleTypes.ELECT_SPARK.get(), x, (y + 0.8), z, 1, 0.75, 0.8, 0.75, 0.1);
                if ((Entity) this instanceof OceanizedLlamaEntity animatable)
                    animatable.setTexture("oceanized_llama_charged");
            } else {
                if ((Entity) this instanceof OceanizedLlamaEntity animatable)
                    animatable.setTexture("oceanized_llama");
            }
            if (sklP > 0) {
                if (sklP == 60) {
                    if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                            _level.playSound(null, BlockPos.containing(x, y, z), SoundEvents.LLAMA_ANGRY, SoundSource.HOSTILE, 2, 1);
                        } else {
                            _level.playLocalSound(x, y, z, SoundEvents.LLAMA_ANGRY, SoundSource.HOSTILE, 2, 1, false);
                        }
                    }
                }
                Mob _mobEnt = this;
                eee = _mobEnt.getTarget();
                if (!(eee == null)) {
                    lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3((eee.getX()), (eee.getY()), (eee.getZ())));
                }
                if ((Entity) this instanceof OceanizedLlamaEntity _datEntSetI)
                    _datEntSetI.getEntityData().set(DATA_POUR_P, (int) (sklP - 1));
                if (sklP > 10 && sklP <= 50 && sklP % 2 == 0) {
                    llamaSpit(this);
                }
            }
        }
        this.refreshDimensions();
	}

	@Override
	public @NotNull EntityDimensions getDimensions(@NotNull Pose p_33597_) {
		return super.getDimensions(p_33597_).scale((float) 1);
	}

	@Override
	public void performRangedAttack(@NotNull LivingEntity target, float flval) {
		this.lookAt(target, 15, 15);
		int rep = Mth.nextInt(this.random, 1, 3) + bonus;
		for (int i = 0; i< rep; i++) llamaSpit(this);
		if (this.entityData.get(DATA_POUR_P) <= 0){
			if ((this.isCharged() && this.random.nextDouble() < 0.25 + bonus * 0.05)
				||(!this.isCharged() && this.random.nextDouble() < 0.15 + bonus * 0.05)){
				this.setAnimation("animation.oceanized_llama.pour");
				this.entityData.set(DATA_POUR_P, 65);
				if (bonus < 3) bonus++;
			}
		}
	}

	public static void init() {
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.2);
		builder = builder.add(Attributes.MAX_HEALTH, 24);
		builder = builder.add(Attributes.ARMOR, 0);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 3);
		builder = builder.add(Attributes.FOLLOW_RANGE, 24);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 0.25);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.animationprocedure.equals("empty")) {
			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.15F && event.getLimbSwingAmount() < 0.15F))

			) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.oceanized_llama.move"));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.oceanized_llama.idle"));
		}
		return PlayState.STOP;
	}

	String prevAnim = "empty";

	private PlayState procedurePredicate(AnimationState event) {
		if (!animationprocedure.equals("empty") && event.getController().getAnimationState() == AnimationController.State.STOPPED || (!this.animationprocedure.equals(prevAnim) && !this.animationprocedure.equals("empty"))) {
			if (!this.animationprocedure.equals(prevAnim))
				event.getController().forceAnimationReset();
			event.getController().setAnimation(RawAnimation.begin().thenPlay(this.animationprocedure));
			if (event.getController().getAnimationState() == AnimationController.State.STOPPED) {
				this.animationprocedure = "empty";
				event.getController().forceAnimationReset();
			}
		} else if (animationprocedure.equals("empty")) {
			prevAnim = "empty";
			return PlayState.STOP;
		}
		prevAnim = this.animationprocedure;
		return PlayState.CONTINUE;
	}

	@Override
	protected void tickDeath() {
		++this.deathTime;
		if (this.deathTime == 20) {
			this.remove(OceanizedLlamaEntity.RemovalReason.KILLED);
			this.dropExperience();
		}
	}

	public String getSyncedAnimation() {
		return this.entityData.get(ANIMATION);
	}

	public void setAnimation(String animation) {
		this.entityData.set(ANIMATION, animation);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar data) {
		data.add(new AnimationController<>(this, "movement", 0, this::movementPredicate));
		data.add(new AnimationController<>(this, "procedure", 0, this::procedurePredicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}

	public boolean isCharged(){
		return this.entityData.get(DATA_CHARGED);
	}

	private static boolean llamaSKilling(OceanizedLlamaEntity entity) {
		if (entity == null)
			return false;
		return (entity.getEntityData().get(OceanizedLlamaEntity.DATA_POUR_P) <= 0);
	}

	private static void llamaSpit(OceanizedLlamaEntity entity) {
		if (entity == null)
			return;
		entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(),
				SoundEvents.LLAMA_SPIT, SoundSource.HOSTILE, 1.0F, 
				0.9F + entity.level().getRandom().nextFloat() * 0.2F);
		if (entity.getEntityData().get(OceanizedLlamaEntity.DATA_CHARGED)) {
			llamaSpitElect(entity);
		} else {
			llamaSpitNormal(entity);
		}
	}

	public static void llamaSpitNormal(OceanizedLlamaEntity pSpitter){
		LlamaSpit llamaspit = new LlamaSpit(EntityType.LLAMA_SPIT, pSpitter.level());
		llamaspit.setPos(
				pSpitter.getX() -
						(double)(pSpitter.getBbWidth() + 1.0F) * 0.5D * (double)Mth.sin(pSpitter.yBodyRot * ((float)Math.PI / 180F)),
				pSpitter.getEyeY() - (double)0.1F,
				pSpitter.getZ() +
						(double)(pSpitter.getBbWidth() + 1.0F) * 0.5D * (double)Mth.cos(pSpitter.yBodyRot * ((float)Math.PI / 180F)));
		llamaspit.setOwner(pSpitter);
		Vec3 look = pSpitter.getLookAngle();
		double d0 = look.x;
		double d1 = look.y;
		double d2 = look.z;
		double d3 = Math.sqrt(d0 * d0 + d2 * d2) * (double)0.2F;
		llamaspit.shoot(d0, d1 + d3, d2, 1.5F, 10.0F);
		pSpitter.level().addFreshEntity(llamaspit);
	}

	public static void llamaSpitElect(OceanizedLlamaEntity entity) {
		Level projectileLevel = entity.level();
		if (!projectileLevel.isClientSide()) {
			AbstractArrow entityToSpawn = new ElectShootEntity(CaerulaArborModEntities.ELECT_SHOOT.get(), projectileLevel);
			entityToSpawn.setPos(
					entity.getX() -
							(double) (entity.getBbWidth() + 1.0F) * 0.5D * (double) Mth.sin(entity.yBodyRot * ((float) Math.PI / 180F)),
					entity.getEyeY() - (double) 0.1F,
					entity.getZ() +
							(double) (entity.getBbWidth() + 1.0F) * 0.5D * (double) Mth.cos(entity.yBodyRot * ((float) Math.PI / 180F)));
			entityToSpawn.setOwner(entity);
			entityToSpawn.setBaseDamage(4);
			entityToSpawn.setKnockback(0);
			entityToSpawn.setSilent(true);
			entityToSpawn.setPierceLevel((byte) 4);
			entityToSpawn.shoot(entity.getLookAngle().x, entity.getLookAngle().y + 0.15, entity.getLookAngle().z, 2, 15f);
			projectileLevel.addFreshEntity(entityToSpawn);
		}
	}
}