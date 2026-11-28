
package net.apocalypse.careunite.entity;

import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import net.apocalypse.careunite.core.IMCRSyncable;

import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.network.NetworkHooks;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.nbt.CompoundTag;

import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.apocalypse.careunite.core.AlchemyCreation;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.procedures.IsAlchemyStunnedProcedure;

public class ShieldOfHonourEntity extends AlchemyCreation implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(ShieldOfHonourEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(ShieldOfHonourEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(ShieldOfHonourEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_DURA = SynchedEntityData.defineId(ShieldOfHonourEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}

	public boolean reversed;

	public ShieldOfHonourEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.SHIELD_OF_HONOUR.get(), world);
	}

	public int extractionCooldown(){
    	return 120;
    }

    public int injectionType(){
    	return 1;
    }

	public ShieldOfHonourEntity(EntityType<ShieldOfHonourEntity> type, Level world) {
		super(type, world);
		xpReward = 6;
		setNoAi(false);
		setMaxUpStep(0.7f);
		setPersistenceRequired();
		this.reversed = world.getRandom().nextFloat() < 0.5f;
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "shield_of_honour");
		this.entityData.define(DATA_DURA, 0);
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
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 2, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 2.25;
			}

			@Override
			public boolean canUse() {
				double x = ShieldOfHonourEntity.this.getX();
				double y = ShieldOfHonourEntity.this.getY();
				double z = ShieldOfHonourEntity.this.getZ();
				Entity entity = ShieldOfHonourEntity.this;
				Level world = ShieldOfHonourEntity.this.level();
				return super.canUse() && isShieldHonourDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = ShieldOfHonourEntity.this.getX();
				double y = ShieldOfHonourEntity.this.getY();
				double z = ShieldOfHonourEntity.this.getZ();
				Entity entity = ShieldOfHonourEntity.this;
				Level world = ShieldOfHonourEntity.this.level();
				return super.canContinueToUse() && isShieldHonourDurative(entity);
			}

		});
		this.goalSelector.addGoal(3, new RandomStrollGoal(this, 1));
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this){
			@Override
			public boolean canUse(){
				return super.canUse() && !ShieldOfHonourEntity.this.isStunned();
			}
		});
		this.goalSelector.addGoal(5, new FloatGoal(this));
	}

	@Override
	public MobType getMobType() {
		return MobType.UNDEFINED;
	}

	@Override
	public boolean removeWhenFarAway(double distanceToClosestPlayer) {
		return false;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (source.is(DamageTypes.DROWN))
			return false;
		return super.hurt(source, amount);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("DataDURA", this.entityData.get(DATA_DURA));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("DataDURA"))
			this.entityData.set(DATA_DURA, compound.getInt("DataDURA"));
	}

	@Override
	public void baseTick() {
		super.baseTick();
        if (this != null) {
            double ddd = 0;
            ddd = (Entity) this instanceof ShieldOfHonourEntity _datEntI ? _datEntI.getEntityData().get(DATA_DURA) : 0;
            if (ddd > 0) {
                if ((Entity) this instanceof ShieldOfHonourEntity _datEntSetI)
                    _datEntSetI.getEntityData().set(DATA_DURA, (int) (ddd - 1));
            }
        }
        this.refreshDimensions();
	}

	@Override
	public EntityDimensions getDimensions(Pose p_33597_) {
		return super.getDimensions(p_33597_).scale((float) 1);
	}

	public static void init() {
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.2);
		builder = builder.add(Attributes.MAX_HEALTH, 32);
		builder = builder.add(Attributes.ARMOR, 7);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 8);
		builder = builder.add(Attributes.FOLLOW_RANGE, 16);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 0.9);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.animationprocedure.equals("empty")) {
			if (this.isStunned()) return event.setAndContinue(RawAnimation.begin().thenLoop("as_item"));

			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.1F && event.getLimbSwingAmount() < 0.1F))
					&& !this.isAggressive()) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("move"));
			}
			if (this.isAggressive() && event.isMoving()) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("sprint"));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop("idle"));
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
		if (this.swinging && this.lastSwing + 25L <= level().getGameTime()) {
			this.swinging = false;
		}
		if (this.entityData.get(DATA_DURA) > 0 && event.getController().getAnimationState() == AnimationController.State.STOPPED) {
			event.getController().forceAnimationReset();
			//CaerulaArborMod.LOGGER.info("triggers attack anim!");
			return event.setAndContinue(RawAnimation.begin().thenPlay("attack"));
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
		if (this.deathTime == 2) {
			this.remove(ShieldOfHonourEntity.RemovalReason.KILLED);
			this.dropExperience();
		}
	}

	public void hurtEnemy(Entity entity, float s){
		entity.invulnerableTime = 0;
		entity.hurt(this.level().damageSources().mobAttack(this),(float)(this.getAttribute(Attributes.ATTACK_DAMAGE).getValue() * s));
	}

	@Override
	public boolean doHurtTarget(Entity entity){
		int t = this.entityData.get(DATA_DURA);
		this.entityData.set(DATA_DURA, t + 25);
		CaerulaArborMod.queueServerWork(12, () -> {
			if (this.isAlive() && entity != null) {
				if (this.distanceToSqr(entity) <= 4) {
					hurtEnemy(entity, 0.8f);
				}
			}
		});
		CaerulaArborMod.queueServerWork(14, () -> {
			if (this.isAlive() && entity != null) {
				if (this.distanceToSqr(entity) <= 6) {
					hurtEnemy(entity, 0.6f);
				}
			}
		});
		CaerulaArborMod.queueServerWork(15, () -> {
			if (this.isAlive() && entity != null) {
				if (this.distanceToSqr(entity) <= 8) {
					hurtEnemy(entity, 0.5f);
				}
			}
		});
		return true;
	}

	public void setStunned(boolean st){
		if (st) this.setAnimation("drop");
		else this.setAnimation("revive");
		super.setStunned(st);
	}

	public int furnaceHealth(){return 5;}

	public String getSyncedAnimation() {
		return this.entityData.get(ANIMATION);
	}

	public void setAnimation(String animation) {
		this.entityData.set(ANIMATION, animation);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar data) {
		data.add(new AnimationController<>(this, "movement", 1, this::movementPredicate));
		data.add(new AnimationController<>(this, "attacking", 1, this::attackingPredicate));
		data.add(new AnimationController<>(this, "procedure", 1, this::procedurePredicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}

	private static boolean isShieldHonourDurative(Entity entity) {
		if (entity == null)
			return false;
		if (!entity.isAlive()) {
			return false;
		}
		if (IsAlchemyStunnedProcedure.execute(entity)) {
			return false;
		}
		return (entity instanceof ShieldOfHonourEntity _datEntI ? _datEntI.getEntityData().get(ShieldOfHonourEntity.DATA_DURA) : 0) <= 0;
	}
}
