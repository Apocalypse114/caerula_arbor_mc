
package net.apocalypse.careunite.entity;

import net.apocalypse.careunite.core.IMCRSyncable;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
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
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;

public class Endspeaker1Entity extends Monster implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(Endspeaker1Entity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(Endspeaker1Entity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(Endspeaker1Entity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Boolean> DATA_isEvolving = SynchedEntityData.defineId(Endspeaker1Entity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<Integer> DATA_EvolveTime = SynchedEntityData.defineId(Endspeaker1Entity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}
	private final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(), ServerBossEvent.BossBarColor.BLUE, ServerBossEvent.BossBarOverlay.PROGRESS);

	public Endspeaker1Entity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.ENDSPEAKER_1.get(), world);
	}

	public Endspeaker1Entity(EntityType<Endspeaker1Entity> type, Level world) {
		super(type, world);
		xpReward = 0;
		setNoAi(false);
		setMaxUpStep(0.6f);
		setPersistenceRequired();
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "endspeaker_1");
		this.entityData.define(DATA_isEvolving, false);
		this.entityData.define(DATA_EvolveTime, 0);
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
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.goalSelector.addGoal(2, new BreakDoorGoal(this, e -> true) {
			@Override
			public boolean canUse() {
				double x = Endspeaker1Entity.this.getX();
				double y = Endspeaker1Entity.this.getY();
				double z = Endspeaker1Entity.this.getZ();
				Entity entity = Endspeaker1Entity.this;
				Level world = Endspeaker1Entity.this.level();
				return super.canUse() && ModGriefSettingsProcedure.execute(world);
			}

			@Override
			public boolean canContinueToUse() {
				double x = Endspeaker1Entity.this.getX();
				double y = Endspeaker1Entity.this.getY();
				double z = Endspeaker1Entity.this.getZ();
				Entity entity = Endspeaker1Entity.this;
				Level world = Endspeaker1Entity.this.level();
				return super.canContinueToUse() && ModGriefSettingsProcedure.execute(world);
			}
		});
		this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1, true) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 4;
			}

			@Override
			public boolean canUse() {
				double x = Endspeaker1Entity.this.getX();
				double y = Endspeaker1Entity.this.getY();
				double z = Endspeaker1Entity.this.getZ();
				Entity entity = Endspeaker1Entity.this;
				Level world = Endspeaker1Entity.this.level();
				return super.canUse() && isEndspeaker1Starting(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = Endspeaker1Entity.this.getX();
				double y = Endspeaker1Entity.this.getY();
				double z = Endspeaker1Entity.this.getZ();
				Entity entity = Endspeaker1Entity.this;
				Level world = Endspeaker1Entity.this.level();
				return super.canContinueToUse() && isEndspeaker1Starting(entity);
			}

		});
		this.targetSelector.addGoal(4, new NearestAttackableTargetGoal(this, IronGolem.class, true, false));
		this.targetSelector.addGoal(5, new NearestAttackableTargetGoal(this, SnowGolem.class, true, false));
		this.targetSelector.addGoal(6, new NearestAttackableTargetGoal(this, Villager.class, true, false));
		this.targetSelector.addGoal(7, new NearestAttackableTargetGoal(this, Illusioner.class, true, false));
		this.targetSelector.addGoal(8, new NearestAttackableTargetGoal(this, Pillager.class, true, false));
		this.targetSelector.addGoal(9, new NearestAttackableTargetGoal(this, Vindicator.class, true, false));
		this.targetSelector.addGoal(10, new NearestAttackableTargetGoal(this, Witch.class, true, false));
		this.targetSelector.addGoal(11, new NearestAttackableTargetGoal(this, Piglin.class, true, false));
		this.targetSelector.addGoal(12, new NearestAttackableTargetGoal(this, PiglinBrute.class, true, false));
		this.targetSelector.addGoal(13, new NearestAttackableTargetGoal(this, ZombifiedPiglin.class, true, false));
		this.targetSelector.addGoal(14, new RunFishEntity.AttackPlayerGoal(this));
		this.goalSelector.addGoal(16, new RandomStrollGoal(this, 1) {
			@Override
			public boolean canUse() {
				double x = Endspeaker1Entity.this.getX();
				double y = Endspeaker1Entity.this.getY();
				double z = Endspeaker1Entity.this.getZ();
				Entity entity = Endspeaker1Entity.this;
				Level world = Endspeaker1Entity.this.level();
				return super.canUse() && isEndspeaker1Starting(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = Endspeaker1Entity.this.getX();
				double y = Endspeaker1Entity.this.getY();
				double z = Endspeaker1Entity.this.getZ();
				Entity entity = Endspeaker1Entity.this;
				Level world = Endspeaker1Entity.this.level();
				return super.canContinueToUse() && isEndspeaker1Starting(entity);
			}
		});
		this.goalSelector.addGoal(17, new RandomLookAroundGoal(this) {
			@Override
			public boolean canUse() {
				double x = Endspeaker1Entity.this.getX();
				double y = Endspeaker1Entity.this.getY();
				double z = Endspeaker1Entity.this.getZ();
				Entity entity = Endspeaker1Entity.this;
				Level world = Endspeaker1Entity.this.level();
				return super.canUse() && isEndspeaker1Starting(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = Endspeaker1Entity.this.getX();
				double y = Endspeaker1Entity.this.getY();
				double z = Endspeaker1Entity.this.getZ();
				Entity entity = Endspeaker1Entity.this;
				Level world = Endspeaker1Entity.this.level();
				return super.canContinueToUse() && isEndspeaker1Starting(entity);
			}
		});
		this.goalSelector.addGoal(18, new FloatGoal(this));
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
	public void playStepSound(BlockPos pos, BlockState blockIn) {
		this.playSound(ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.silverfish.step")), 0.15f, 1);
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:seaborn_generic_hit"));
	}

	@Override
	public SoundEvent getDeathSound() {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:seaborn_death"));
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (source.is(DamageTypes.DROWN))
			return false;
		return super.hurt(source, amount);
	}

	public ResourceLocation res = new ResourceLocation("caerula_arbor_reunite:endspeaker_attack_hit");
	public SoundEvent sound = null;
	public SoundEvent getSound(){
		if (sound == null) sound = ForgeRegistries.SOUND_EVENTS.getValue(res);
		return sound;
	}
	
	@Override
	public boolean doHurtTarget(Entity pEntity){
	    boolean	flag = super.doHurtTarget(pEntity);
		if (!this.level().isClientSide()) {
			this.level().playSound(null, this.blockPosition(), getSound(), SoundSource.HOSTILE, 3, 1);
		} else {
			this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), getSound(), SoundSource.HOSTILE, 3, 1, false);
		}
		return flag;
	}

	@Override
	public void setHealth(float pHealth){
		if (pHealth <= 0){
			super.setHealth(1);
			if (!isEvolving()) EndspeakerReviveProcedure.execute(this);
		}
		else super.setHealth(pHealth);
	}

	@Override
	public void die(DamageSource source) {
		if(!isEvolving()) EndspeakerReviveProcedure.execute(this);
	}

	private boolean isEvolving(){
		return this.entityData.get(DATA_EvolveTime) > 0;
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
		InitEndspeaker1Procedure.execute(world, this);
		return retval;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putBoolean("DataisEvolving", this.entityData.get(DATA_isEvolving));
		compound.putInt("DataEvolveTime", this.entityData.get(DATA_EvolveTime));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("DataisEvolving"))
			this.entityData.set(DATA_isEvolving, compound.getBoolean("DataisEvolving"));
		if (compound.contains("DataEvolveTime"))
			this.entityData.set(DATA_EvolveTime, compound.getInt("DataEvolveTime"));
	}

	@Override
	public void baseTick() {
		super.baseTick();
		LevelAccessor world = this.level();
		double x = this.getX();
		double y = this.getY();
		double z = this.getZ();
		if (this != null) {
			double gap = 0;
			double evo = 0;
			if (isAlive()) {
				if (tickCount >= 75) {
					evo = (Entity) this instanceof Endspeaker1Entity _datEntI ? _datEntI.getEntityData().get(DATA_EvolveTime) : 0;
					if (evo > 0) {
						if ((Entity) this instanceof Endspeaker1Entity _datEntSetL)
							_datEntSetL.getEntityData().set(DATA_isEvolving, true);
						LivingEntity _entity = (LivingEntity) this;
						_entity.setHealth((float) Math.max(Math.round(_entity.getMaxHealth() * (300 - evo) * 0.0033333), 1));
						LivingEntity _livEnt6 = (LivingEntity) this;
						if (!_livEnt6.hasEffect(CaerulaArborModMobEffects.INVULNERABLE.get())) {
							if (!_entity.level().isClientSide())
								_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 300, 1, false, false));
						}
						if (evo <= 260) {
							LivingEntity _livEnt8 = (LivingEntity) this;
							if (!_livEnt8.hasEffect(MobEffects.INVISIBILITY)) {
								if (!_entity.level().isClientSide())
									_entity.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 300, 0, false, false));
							}
						}
						if (evo == 1) {
							EndspeakerToPhase2Procedure.execute(world, x, y, z, this, 2);
							if (!level().isClientSide())
								discard();
						}
						if ((Entity) this instanceof Endspeaker1Entity _datEntSetI)
							_datEntSetI.getEntityData().set(DATA_EvolveTime, (int) (evo - 1));
					} else {
						if ((Entity) this instanceof Endspeaker0Entity _datEntSetL)
							_datEntSetL.getEntityData().set(Endspeaker0Entity.DATA_isEvolving, false);
					}
					gap = 600;
					if ((Entity) this instanceof Endspeaker1Entity _datEntL13 && _datEntL13.getEntityData().get(DATA_isEvolving)) {
						gap = 100;
					}
					if (tickCount % gap == 50 && GetSeabornNumProcedure.execute(world, x, y, z) < 32) {
						EndspeakerSpawnMobsProcedure.execute(world, x, y, z, this, 0.085, 4);
					}
					EndspeakerTickFuncProcedure.execute(world, this);
				}
			}
		}
		this.refreshDimensions();
	}

	@Override
	public EntityDimensions getDimensions(Pose p_33597_) {
		return super.getDimensions(p_33597_).scale((float) 1);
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

	public static void init() {
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.16);
		builder = builder.add(Attributes.MAX_HEALTH, 120);
		builder = builder.add(Attributes.ARMOR, 5);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 7);
		builder = builder.add(Attributes.FOLLOW_RANGE, 36);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 10);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.animationprocedure.equals("empty")) {
			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.15F && event.getLimbSwingAmount() < 0.15F))

			) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.endspeaker_1.move"));
			}
			if (this.isDeadOrDying()) {
				return event.setAndContinue(RawAnimation.begin().thenPlay("animation.endspeaker_1.die"));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.endspeaker_1.idle"));
		}
		return PlayState.STOP;
	}

	private PlayState attackingPredicate(AnimationState event) {
		double d1 = this.getX() - this.xOld;
		double d0 = this.getZ() - this.zOld;
		float velocity = (float) Math.sqrt(d1 * d1 + d0 * d0);
		if (getAttackAnim(event.getPartialTick()) > 0f && !this.swinging) {
			this.swinging = true;
			this.lastSwing = level().getGameTime();
		}
		if (this.swinging && this.lastSwing + 7L <= level().getGameTime()) {
			this.swinging = false;
		}
		if (this.swinging && event.getController().getAnimationState() == AnimationController.State.STOPPED) {
			event.getController().forceAnimationReset();
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.endspeaker_1.attack"));
		}
		return PlayState.CONTINUE;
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
		if (this.deathTime == 40) {
			this.remove(Endspeaker1Entity.RemovalReason.KILLED);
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

	private static boolean isEndspeaker1Starting(Entity entity) {
		if (entity == null)
			return false;
		return entity.tickCount >= 50 && !(entity instanceof Endspeaker1Entity _datEntL1 && _datEntL1.getEntityData().get(Endspeaker1Entity.DATA_isEvolving));
	}
}
