
package net.apocalypse.careunite.entity;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.init.CaerulaArborModBlocks;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.procedures.*;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LevelAccessor;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import net.apocalypse.careunite.core.IMCRSyncable;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.network.NetworkHooks;

import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Illusioner;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.nbt.CompoundTag;

import net.apocalypse.careunite.init.CaerulaArborModEntities;

import javax.annotation.Nullable;
import java.util.ArrayList;

public class Endspeaker3Entity extends Monster implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(Endspeaker3Entity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(Endspeaker3Entity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(Endspeaker3Entity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_duration = SynchedEntityData.defineId(Endspeaker3Entity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_skillp = SynchedEntityData.defineId(Endspeaker3Entity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}
	private final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(), ServerBossEvent.BossBarColor.WHITE, ServerBossEvent.BossBarOverlay.NOTCHED_10);

	public Endspeaker3Entity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.ENDSPEAKER_3.get(), world);
	}

	public Endspeaker3Entity(EntityType<Endspeaker3Entity> type, Level world) {
		super(type, world);
		xpReward = 64;
		setNoAi(false);
		setMaxUpStep(1.5f);
		setPersistenceRequired();
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "endspeaker_3");
		this.entityData.define(DATA_duration, 0);
		this.entityData.define(DATA_skillp, 200);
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
				double x = Endspeaker3Entity.this.getX();
				double y = Endspeaker3Entity.this.getY();
				double z = Endspeaker3Entity.this.getZ();
				Entity entity = Endspeaker3Entity.this;
				Level world = Endspeaker3Entity.this.level();
				return super.canUse() && isEndspeaker3Durative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = Endspeaker3Entity.this.getX();
				double y = Endspeaker3Entity.this.getY();
				double z = Endspeaker3Entity.this.getZ();
				Entity entity = Endspeaker3Entity.this;
				Level world = Endspeaker3Entity.this.level();
				return super.canContinueToUse() && isEndspeaker3Durative(entity);
			}
		});
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1, true) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 25;
			}

			@Override
			public boolean canUse() {
				double x = Endspeaker3Entity.this.getX();
				double y = Endspeaker3Entity.this.getY();
				double z = Endspeaker3Entity.this.getZ();
				Entity entity = Endspeaker3Entity.this;
				Level world = Endspeaker3Entity.this.level();
				return super.canUse() && isEndspeaker3Durative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = Endspeaker3Entity.this.getX();
				double y = Endspeaker3Entity.this.getY();
				double z = Endspeaker3Entity.this.getZ();
				Entity entity = Endspeaker3Entity.this;
				Level world = Endspeaker3Entity.this.level();
				return super.canContinueToUse() && isEndspeaker3Durative(entity);
			}

		});
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true, false));
		this.targetSelector.addGoal(4, new NearestAttackableTargetGoal(this, SnowGolem.class, true, false));
		this.targetSelector.addGoal(5, new NearestAttackableTargetGoal(this, Villager.class, true, false));
		this.targetSelector.addGoal(6, new NearestAttackableTargetGoal(this, Illusioner.class, true, false));
		this.targetSelector.addGoal(7, new NearestAttackableTargetGoal(this, Pillager.class, true, false));
		this.targetSelector.addGoal(8, new NearestAttackableTargetGoal(this, Vindicator.class, true, false));
		this.targetSelector.addGoal(9, new NearestAttackableTargetGoal(this, Witch.class, true, false));
		this.targetSelector.addGoal(10, new NearestAttackableTargetGoal(this, Piglin.class, true, false));
		this.targetSelector.addGoal(11, new NearestAttackableTargetGoal(this, PiglinBrute.class, true, false));
		this.targetSelector.addGoal(12, new NearestAttackableTargetGoal(this, ZombifiedPiglin.class, true, false));
		this.targetSelector.addGoal(13, new RunFishEntity.AttackPlayerGoal(this));
		this.goalSelector.addGoal(15, new RandomStrollGoal(this, 1) {
			@Override
			public boolean canUse() {
				double x = Endspeaker3Entity.this.getX();
				double y = Endspeaker3Entity.this.getY();
				double z = Endspeaker3Entity.this.getZ();
				Entity entity = Endspeaker3Entity.this;
				Level world = Endspeaker3Entity.this.level();
				return super.canUse() && isEndspeaker3Durative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = Endspeaker3Entity.this.getX();
				double y = Endspeaker3Entity.this.getY();
				double z = Endspeaker3Entity.this.getZ();
				Entity entity = Endspeaker3Entity.this;
				Level world = Endspeaker3Entity.this.level();
				return super.canContinueToUse() && isEndspeaker3Durative(entity);
			}
		});
		this.goalSelector.addGoal(16, new RandomLookAroundGoal(this) {
			@Override
			public boolean canUse() {
				double x = Endspeaker3Entity.this.getX();
				double y = Endspeaker3Entity.this.getY();
				double z = Endspeaker3Entity.this.getZ();
				Entity entity = Endspeaker3Entity.this;
				Level world = Endspeaker3Entity.this.level();
				return super.canUse() && isEndspeaker3Durative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = Endspeaker3Entity.this.getX();
				double y = Endspeaker3Entity.this.getY();
				double z = Endspeaker3Entity.this.getZ();
				Entity entity = Endspeaker3Entity.this;
				Level world = Endspeaker3Entity.this.level();
				return super.canContinueToUse() && isEndspeaker3Durative(entity);
			}
		});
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
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:seaborn_generic_hit"));
	}

	@Override
	public SoundEvent getDeathSound() {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:seaborn_death"));
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (source.is(DamageTypes.FALL))
			return false;
		if (source.is(DamageTypes.DROWN))
			return false;
		return super.hurt(source, amount);
	}

	@Override
	public boolean doHurtTarget(Entity pEntity){
		EndspeakerDoHurtTargetProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), pEntity, this);
		return true;
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (this == null)
            return;
        if (!world.isClientSide()) {
double r = 0;
for (int index0 = 0; index0 < 6; index0++) {
r = r + ((double) (InquirybilityProcedure.execute(world, index0) ? 1 : 0));
}
if (r >= 3) {
                if (world instanceof ServerLevel _level) {
                    ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack(CaerulaArborModItems.RECORD_UNDERDAWN.get()));
                    entityToSpawn.setPickUpDelay(10);
                    entityToSpawn.setUnlimitedLifetime();
                    _level.addFreshEntity(entityToSpawn);
                }
            }
            if (world.getLevelData().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
                if ((world.getBlockState(BlockPos.containing(x, y, z))).canBeReplaced()) {
                    world.setBlock(BlockPos.containing(x, y, z), CaerulaArborModBlocks.ENDSPEAKER_NEST.get().defaultBlockState(), 3);
                } else if ((world.getBlockState(BlockPos.containing(x, y + 1, z))).canBeReplaced() && !((world.getBlockState(BlockPos.containing(x, y, z))).getBlock() == CaerulaArborModBlocks.ENDSPEAKER_NEST.get())) {
                    world.setBlock(BlockPos.containing(x, y + 1, z), CaerulaArborModBlocks.ENDSPEAKER_NEST.get().defaultBlockState(), 3);
                }
            }
        }
        CaerulaArborModVariables.MapVariables.get(world).endspeaker_abolities = 0;
        CaerulaArborModVariables.MapVariables.get(world).syncData(world);
        for (Entity entityiterator : new ArrayList<>(world.players())) {
            if (level().dimension() == entityiterator.level().dimension() && distanceTo(entityiterator) < 64) {
                if (entityiterator instanceof ServerPlayer _player) {
                    Advancement _adv = _player.server.getAdvancements().getAdvancement(new ResourceLocation("caerula_arbor_reunite:silent_interruption"));
                    AdvancementProgress _ap = _player.getAdvancements().getOrStartProgress(_adv);
                    if (!_ap.isDone()) {
                        for (String criteria : _ap.getRemainingCriteria())
                            _player.getAdvancements().award(_adv, criteria);
                    }
                }
            }
        }
    }

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
		this.setAnimation("animation.endspeaker_3.start");
		if (this.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get()))
			this.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get()).setBaseValue(30);
		if (!this.level().isClientSide())
			this.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 50, 9, false, false));
		InitEndspeakerAbilitiesProcedure.execute(world, this);
		GetEndspeakerPrefixesProcedure.execute(world, this);
		return retval;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("Dataduration", this.entityData.get(DATA_duration));
		compound.putInt("Dataskillp", this.entityData.get(DATA_skillp));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("Dataduration"))
			this.entityData.set(DATA_duration, compound.getInt("Dataduration"));
		if (compound.contains("Dataskillp"))
			this.entityData.set(DATA_skillp, compound.getInt("Dataskillp"));
	}

	@Override
	public void baseTick() {
		super.baseTick();
		LevelAccessor world = this.level();
		double x = this.getX();
		double y = this.getY();
		double z = this.getZ();
		if (this != null) {
			Entity enemy = null;
			double gap = 0;
			double sklp1 = 0;
			double dura = 0;
			if (isAlive()) {
				if (tickCount >= 35) {
					gap = 400;
					if (tickCount % gap == 33 && GetSeabornNumProcedure.execute(world, x, y, z) < 32) {
						EndspeakerSpawnMobsProcedure.execute(world, x, y, z, this, 0.15, 5);
					}
					EndspeakerTickFuncProcedure.execute(world, this);
					sklp1 = (Entity) this instanceof Endspeaker3Entity _datEntI ? _datEntI.getEntityData().get(DATA_skillp) : 0;
					dura = (Entity) this instanceof Endspeaker3Entity _datEntI ? _datEntI.getEntityData().get(DATA_duration) : 0;
					enemy = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
					if (dura > 0) {
						if ((Entity) this instanceof Endspeaker3Entity _datEntSetI)
							_datEntSetI.getEntityData().set(DATA_duration, (int) (dura - 1));
					}
					if (sklp1 > 0) {
						if ((Entity) this instanceof Endspeaker3Entity _datEntSetI)
							_datEntSetI.getEntityData().set(DATA_skillp, (int) (sklp1 - 1));
					} else {
						if (!(enemy == null) && enemy.isAlive()) {
							if (distanceTo(enemy) <= 24) {
								if (this instanceof Endspeaker3Entity) {
									((Endspeaker3Entity) this).setAnimation("animation.endspeaker_3.skill");
								}
								LivingEntity _entity = (LivingEntity) this;
								if (!_entity.level().isClientSide())
									_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 50, 9, false, false));
								if ((Entity) this instanceof Endspeaker3Entity _datEntSetI)
									_datEntSetI.getEntityData().set(DATA_skillp, 280);
								if ((Entity) this instanceof Endspeaker3Entity _datEntSetI)
									_datEntSetI.getEntityData().set(DATA_duration, 60);
								CaerulaArborMod.queueServerWork(16, () -> {
									Endspeaker3SkillsProcedure.endspeakerTeleport((Entity) this);
								});
								CaerulaArborMod.queueServerWork(19, () -> {
									Endspeaker3SkillsProcedure.endspeakerChop(world, x, y, z, (Entity) this, false);
								});
								CaerulaArborMod.queueServerWork(21, () -> {
									Endspeaker3SkillsProcedure.endspeakerTeleport((Entity) this);
								});
								CaerulaArborMod.queueServerWork(24, () -> {
									Endspeaker3SkillsProcedure.endspeakerChop(world, x, y, z, (Entity) this, false);
								});
								CaerulaArborMod.queueServerWork(26, () -> {
									Endspeaker3SkillsProcedure.endspeakerTeleport((Entity) this);
								});
								CaerulaArborMod.queueServerWork(30, () -> {
									Endspeaker3SkillsProcedure.endspeakerChop(world, getX(), getY(), getZ(), (Entity) this, true);
								});
								CaerulaArborMod.queueServerWork(34, () -> {
									Endspeaker3SkillsProcedure.endspeakerTeleport((Entity) this);
								});
								CaerulaArborMod.queueServerWork(37, () -> {
									Endspeaker3SkillsProcedure.endspeakerChop(world, getX(), getY(), getZ(), (Entity) this, true);
								});
								CaerulaArborMod.queueServerWork(41, () -> {
									teleportTo(x, y, z);
								});
								CaerulaArborMod.queueServerWork(44, () -> {
									Endspeaker3SkillsProcedure.endspeakerChop(world, x, y, z, (Entity) this, true);
								});
							}
						}
					}
					if (((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) < ((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 0.4) {
						if ((Entity) this instanceof Endspeaker3Entity animatable)
							animatable.setTexture("endspeaker_3_broken");
					} else {
						if ((Entity) this instanceof Endspeaker3Entity animatable)
							animatable.setTexture("endspeaker_3");
					}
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
		builder = builder.add(Attributes.MAX_HEALTH, 224);
		builder = builder.add(Attributes.ARMOR, 8);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 11);
		builder = builder.add(Attributes.FOLLOW_RANGE, 36);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 10);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.animationprocedure.equals("empty")) {
			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.15F && event.getLimbSwingAmount() < 0.15F))

			) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.endspeaker_3.move"));
			}
			if (this.isDeadOrDying()) {
				return event.setAndContinue(RawAnimation.begin().thenPlay("animation.endspeaker_3.die"));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.endspeaker_3.idle"));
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
		if (this.swinging && this.lastSwing + 30L <= level().getGameTime()) {
			this.swinging = false;
		}
		if (this.swinging && event.getController().getAnimationState() == AnimationController.State.STOPPED) {
			event.getController().forceAnimationReset();
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.endspeaker_3.attack"));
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
		if (this.deathTime == 50) {
			this.remove(Endspeaker3Entity.RemovalReason.KILLED);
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

	private static boolean isEndspeaker3Durative(Entity entity) {
		if (entity == null)
			return false;
		if (!entity.isAlive()) {
			return false;
		}
		return (entity instanceof Endspeaker3Entity _datEntI ? _datEntI.getEntityData().get(Endspeaker3Entity.DATA_duration) : 0) <= 0 && entity.tickCount >= 50;
	}
}
