package net.apocalypse.careunite.entity.tidelinked;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.core.EnemyTargets;
import net.apocalypse.careunite.core.IMCRSyncable;
import net.apocalypse.careunite.entity.seaborn.RunFishEntity;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.init.CaerulaArborModSounds;
import net.apocalypse.careunite.procedures.FakingMobProcedure;
import net.apocalypse.careunite.procedures.GiveLessArmorProcedure;
import net.apocalypse.careunite.procedures.OnTindelinkedDeathProcedure;
import net.apocalypse.careunite.procedures.TideBiDeathProcedure;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Comparator;
import java.util.List;

public abstract class AbstractTidelinkedEntity extends Monster implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(AbstractTidelinkedEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(AbstractTidelinkedEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(AbstractTidelinkedEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_skillp = SynchedEntityData.defineId(AbstractTidelinkedEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_duration = SynchedEntityData.defineId(AbstractTidelinkedEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> REV_T = SynchedEntityData.defineId(AbstractTidelinkedEntity.class, EntityDataSerializers.INT);
	private static final ResourceKey<DamageType> REPELLER_ATTACK = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:repeller_attack"));

	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private long lastSwing;
	public String animationprocedure = "empty";
	protected final ServerBossEvent bossInfo;

	protected AbstractTidelinkedEntity(EntityType<? extends AbstractTidelinkedEntity> type, Level world, ServerBossEvent.BossBarColor color) {
		super(type, world);
		this.bossInfo = new ServerBossEvent(this.getDisplayName(), color, ServerBossEvent.BossBarOverlay.PROGRESS);
		xpReward = 6;
		setNoAi(false);
		setMaxUpStep(1.5f);
		setPersistenceRequired();
	}


	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, getEntityPath());
		this.entityData.define(DATA_skillp, 100);
		this.entityData.define(DATA_duration, 0);
		this.entityData.define(REV_T, 0);
	}

	public void setTexture(String texture) {
		this.entityData.set(TEXTURE, texture);
	}

	public String getTexture() {
		return this.entityData.get(TEXTURE);
	}

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
			@Override
			public boolean canUse() {
				return super.canUse() && FakingMobProcedure.execute(AbstractTidelinkedEntity.this);
			}

			@Override
			public boolean canContinueToUse() {
				return super.canContinueToUse() && FakingMobProcedure.execute(AbstractTidelinkedEntity.this);
			}
		});
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.8, true) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 7.29;
			}

			@Override
			public boolean canUse() {
				return super.canUse() && FakingMobProcedure.execute(AbstractTidelinkedEntity.this);
			}

			@Override
			public boolean canContinueToUse() {
				return super.canContinueToUse() && FakingMobProcedure.execute(AbstractTidelinkedEntity.this);
			}
		});
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true, false) {
			@Override
			public boolean canUse() {
				return super.canUse() && FakingMobProcedure.execute(AbstractTidelinkedEntity.this);
			}

			@Override
			public boolean canContinueToUse() {
				return super.canContinueToUse() && FakingMobProcedure.execute(AbstractTidelinkedEntity.this);
			}
		});
		this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, SnowGolem.class, true, false));
		this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Villager.class, true, false));
		this.targetSelector.addGoal(6, new NearestAttackableTargetGoal<>(this, Illusioner.class, true, false));
		this.targetSelector.addGoal(7, new NearestAttackableTargetGoal<>(this, Pillager.class, true, false));
		this.targetSelector.addGoal(8, new NearestAttackableTargetGoal<>(this, Vindicator.class, true, false));
		this.targetSelector.addGoal(9, new NearestAttackableTargetGoal<>(this, Witch.class, true, false));
		this.targetSelector.addGoal(10, new NearestAttackableTargetGoal<>(this, Piglin.class, true, false));
		this.targetSelector.addGoal(11, new NearestAttackableTargetGoal<>(this, PiglinBrute.class, true, false));
		this.targetSelector.addGoal(12, new NearestAttackableTargetGoal<>(this, ZombifiedPiglin.class, true, false));
		this.targetSelector.addGoal(13, new RunFishEntity.AttackPlayerGoal(this));
		this.goalSelector.addGoal(15, new RandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(16, new RandomLookAroundGoal(this));
		this.goalSelector.addGoal(17, new FloatGoal(this));
	}

	@Override
	public MobType getMobType() {
		return MobType.WATER;
	}

	@Override
	public boolean removeWhenFarAway(double distanceToClosestPlayer) {
		return false;
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return CaerulaArborModSounds.SEABORN_MASSIVE_HURT.get();
	}

	@Override
	public SoundEvent getDeathSound() {
		return CaerulaArborModSounds.SEABORN_MASSIVE_DEATH.get();
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		LevelAccessor world = this.level();
		double x = this.getX();
		double y = this.getY();
		double z = this.getZ();
		Entity sourceentity = source.getEntity();
		if (sourceentity != null && isAlive()
				&& !this.hasEffect(CaerulaArborModMobEffects.COOLDOWN_SINAL.get())
				&& !this.hasEffect(CaerulaArborModMobEffects.FAKE_DEATH.get())
				&& distanceTo(sourceentity) <= 6) {
			int num = 0;
			Vec3 center = new Vec3(x, y, z);
			List<LivingEntity> nearbyLiving = world.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(8 / 2d), e -> true).stream()
					.sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(center))).toList();
			for (LivingEntity nearby : nearbyLiving) {
				if (nearby != this && nearby.getMaxHealth() >= 10) {
					num++;
				}
			}
			if (num >= 2 || this.getHealth() < this.getMaxHealth() * 0.5) {
				this.setAnimation(anim("enchantattack"));
				if (!this.level().isClientSide())
					this.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.COOLDOWN_SINAL.get(), 60, 0, false, false));
				lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(sourceentity.getX(), sourceentity.getY(), sourceentity.getZ()));
				CaerulaArborMod.queueServerWork(12, () -> {
					if (world instanceof Level _level) {
						if (!_level.isClientSide()) {
							_level.playSound(null, BlockPos.containing(x, y, z), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 2, 1);
						} else {
							_level.playLocalSound(x, y, z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 2, 1, false);
						}
					}
					Vec3 sweepCenter = new Vec3(x + 1.8 * getLookAngle().x, y + 1.5, z + 1.8 * getLookAngle().z);
					List<Entity> nearbyEntities = world.getEntitiesOfClass(Entity.class, new AABB(sweepCenter, sweepCenter).inflate(5 / 2d), e -> true).stream()
							.sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(sweepCenter))).toList();
					AttributeInstance attackDamage = this.getAttribute(Attributes.ATTACK_DAMAGE);
					float damage = attackDamage != null ? (float) (attackDamage.getValue() * 2.5) : 0.0f;
					for (Entity nearby : nearbyEntities) {
						if (EnemyTargets.forSeaborn(nearby, this)) {
							nearby.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(REPELLER_ATTACK), this), damage);
							for (int index0 = 0; index0 < 2; index0++) {
								GiveLessArmorProcedure.execute(nearby, 11);
							}
						}
					}
				});
			}
		}
		if (source.is(DamageTypes.DROWN))
			return false;
		return super.hurt(source, amount);
	}

	@Override
	public boolean doHurtTarget(Entity pEntity) {
		LevelAccessor world = this.level();
		CaerulaArborMod.queueServerWork(12, () -> {
			if (isAlive() && distanceTo(pEntity) <= 3) {
				AttributeInstance attackDamage = this.getAttribute(Attributes.ATTACK_DAMAGE);
				float damage = attackDamage != null ? (float) attackDamage.getValue() : 0.0f;
				pEntity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(REPELLER_ATTACK), this), damage);
				GiveLessArmorProcedure.execute(pEntity, 4);
			}
		});
		return true;
	}

	protected String getEntityPath() {
		ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(this.getType());
		return key != null ? key.getPath() : "tidelinked_immortal";
	}

	public String anim(String name) {
		return "animation." + getEntityPath() + "." + name;
	}

	public int getSkillp() {
		return this.entityData.get(DATA_skillp);
	}

	public void setSkillp(int value) {
		this.entityData.set(DATA_skillp, value);
	}

	public int getDuration() {
		return this.entityData.get(DATA_duration);
	}

	public void setDuration(int value) {
		this.entityData.set(DATA_duration, value);
	}

	public boolean isSkillLocked() {
		return this.entityData.get(DATA_duration) > 0;
	}

	public void setAnimationProcedure(String an) {
		this.animationprocedure = an;
	}

	@Override
	public void die(DamageSource source) {
		if (!OnTindelinkedDeathProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this))
			super.die(source);
		else this.entityData.set(REV_T, 200);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("Dataskillp", this.entityData.get(DATA_skillp));
		compound.putInt("Dataduration", this.entityData.get(DATA_duration));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("Dataskillp"))
			this.entityData.set(DATA_skillp, compound.getInt("Dataskillp"));
		if (compound.contains("Dataduration"))
			this.entityData.set(DATA_duration, compound.getInt("Dataduration"));
	}

	@Override
	public void baseTick() {
		super.baseTick();
		TideBiDeathProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this);
		this.refreshDimensions();
		int revT = entityData.get(REV_T);
		if (revT > 0) entityData.set(REV_T, revT - 1);
	}

	@Override
	public EntityDimensions getDimensions(Pose p_33597_) {
		return super.getDimensions(p_33597_).scale((float) 1.2);
	}

	@Override
	public boolean canChangeDimensions() {
		return false;
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		this.bossInfo.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		this.bossInfo.removePlayer(player);
	}

	@Override
	public void customServerAiStep() {
		super.customServerAiStep();
		this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
	}

	public PlayState movementPredicate(AnimationState<?> event) {
		if (this.isDeadOrDying()) {
			return event.setAndContinue(RawAnimation.begin().thenPlay(anim("die")));
		}
		if (this.entityData.get(REV_T) > 0) {
			return event.setAndContinue(RawAnimation.begin().thenLoop(anim("die_loop")));
		}
		if (this.animationprocedure.equals("empty")) {
			
			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.1F && event.getLimbSwingAmount() < 0.1F))
			) {
				return event.setAndContinue(RawAnimation.begin().thenLoop(anim("move")));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop(anim("idle")));
		}
		return PlayState.STOP;
	}

	public PlayState attackingPredicate(AnimationState<?> event) {
		if (getAttackAnim(event.getPartialTick()) > 0f && !this.swinging) {
			this.swinging = true;
			this.lastSwing = level().getGameTime();
		}
		if (this.swinging && this.lastSwing + 19L <= level().getGameTime()) {
			this.swinging = false;
		}
		if (this.swinging && event.getController().getAnimationState() == AnimationController.State.STOPPED) {
			event.getController().forceAnimationReset();
			return event.setAndContinue(RawAnimation.begin().thenPlay(anim("attack")));
		}
		return PlayState.CONTINUE;
	}

	String prevAnim = "empty";

	public PlayState procedurePredicate(AnimationState<?> event) {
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
		if (this.deathTime >= 22) {
			this.remove(RemovalReason.KILLED);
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
		data.add(new AnimationController<>(this, "attacking", 0, this::attackingPredicate));
		data.add(new AnimationController<>(this, "procedure", 0, this::procedurePredicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}
}