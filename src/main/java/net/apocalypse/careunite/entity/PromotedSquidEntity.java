
package net.apocalypse.careunite.entity;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.entity.seaborn.ApostleProkaryoteEntity;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Team;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

public class PromotedSquidEntity extends Animal implements RangedAttackMob, GeoEntity {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(PromotedSquidEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(PromotedSquidEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(PromotedSquidEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_SKILL_P = SynchedEntityData.defineId(PromotedSquidEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_TRANS_T = SynchedEntityData.defineId(PromotedSquidEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_DURATION = SynchedEntityData.defineId(PromotedSquidEntity.class, EntityDataSerializers.INT);
	private static final TagKey<EntityType<?>> OCEAN_OFFSPRING = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring"));
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}

	protected final WaterBoundPathNavigation waterNavigation;
   	protected final GroundPathNavigation groundNavigation;

   	private final MoveControl landControl;
   	private final ApostleProkaryoteEntity.SeabornSwimControl swimControl;

	public PromotedSquidEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.PROMOTED_SQUID.get(), world);
	}

	public PromotedSquidEntity(EntityType<? extends PromotedSquidEntity> type, Level world) {
		super(type, world);
		xpReward = 2;
		setNoAi(false);
		setMaxUpStep(0.6f);
		setPersistenceRequired();
		this.setPathfindingMalus(BlockPathTypes.WATER, 0);
		this.landControl = new MoveControl(this);
		this.swimControl = new ApostleProkaryoteEntity.SeabornSwimControl(this);
		this.moveControl = this.landControl;
		this.waterNavigation = new WaterBoundPathNavigation(this, world);
      	this.groundNavigation = new GroundPathNavigation(this, world);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "squid");
		this.entityData.define(DATA_SKILL_P, 300);
		this.entityData.define(DATA_TRANS_T, 0);
		this.entityData.define(DATA_DURATION, 0);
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
	protected PathNavigation createNavigation(Level world) {
		return new WaterBoundPathNavigation(this, world);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.25));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.25, PromotedGlowSquidEntity.class));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.goalSelector.addGoal(2, new RandomSwimmingGoal(this, 1, 40));
		this.goalSelector.addGoal(3, new RandomStrollGoal(this, 1));
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
		this.goalSelector.addGoal(1, new PromotedSquidEntity.RangedAttackGoal(this, 1, 50, 12f) {
			@Override
			public boolean canUse(){
				return super.canUse() && !PromotedSquidEntity.this.isBaby();
			}
			@Override
			public boolean canContinueToUse() {
				return this.canUse();
			}
		});
		this.goalSelector.addGoal(1, new PromotedSquidEntity.RangedAttackGoal(this, 1, 30, 10f) {
			@Override
			public boolean canUse(){
				return super.canUse() && PromotedSquidEntity.this.isBaby();
			}
			@Override
			public boolean canContinueToUse() {
				return this.canUse();
			}
		});

	}

	public void setBaby(boolean pBaby) {
      this.setAge(pBaby ? -1 * Mth.nextInt(this.getRandom(), 2400, 7200) : 0);
   }

   public boolean canMate(Animal pOtherAnimal) {
      if (pOtherAnimal == this) {
         return false;
      } else if (!(pOtherAnimal instanceof PromotedSquidEntity || pOtherAnimal instanceof PromotedGlowSquidEntity)) {
         return false;
      } else {
         return this.isInLove() && pOtherAnimal.isInLove();
      }
   }

	public class RangedAttackGoal extends Goal {
		private final PromotedSquidEntity mob;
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

		public RangedAttackGoal(PromotedSquidEntity p_25768_, double p_25769_, int p_25770_, float p_25771_) {
			this(p_25768_, p_25769_, p_25770_, p_25770_, p_25771_);
		}

		public RangedAttackGoal(PromotedSquidEntity p_25773_, double p_25774_, int p_25775_, int p_25776_, float p_25777_) {
			if (!(p_25773_ instanceof LivingEntity)) {
				throw new IllegalArgumentException("ArrowAttackGoal requires Mob implements RangedAttackMob");
			} else {
				this.rangedAttackMob = p_25773_;
				this.mob = p_25773_;
				this.speedModifier = p_25774_;
				this.attackIntervalMin = p_25775_;
				this.attackIntervalMax = p_25776_;
				this.attackRadius = p_25777_;
				this.attackRadiusSqr = p_25777_ * p_25777_;
				this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
			}
		}

		public boolean canUse() {
			LivingEntity livingentity = this.mob.getTarget();
			if (livingentity != null && livingentity.isAlive()) {
				this.target = livingentity;
				return this.mob.getEntityData().get(DATA_DURATION) <= 0;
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
			((PromotedSquidEntity) rangedAttackMob).entityData.set(SHOOT, false);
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
					((PromotedSquidEntity) rangedAttackMob).entityData.set(SHOOT, false);
					return;
				}
				((PromotedSquidEntity) rangedAttackMob).entityData.set(SHOOT, true);
				float f = (float) Math.sqrt(d0) / this.attackRadius;
				float f1 = Mth.clamp(f, 0.1F, 1.0F);
				this.rangedAttackMob.performRangedAttack(this.target, f1);
				this.attackTime = Mth.floor(f * (float) (this.attackIntervalMax - this.attackIntervalMin) + (float) this.attackIntervalMin);
			} else if (this.attackTime < 0) {
				this.attackTime = Mth.floor(Mth.lerp(Math.sqrt(d0) / (double) this.attackRadius, this.attackIntervalMin, this.attackIntervalMax));
			} else
				((PromotedSquidEntity) rangedAttackMob).entityData.set(SHOOT, false);
		}
	}

	@Override
	public MobType getMobType() {
		return MobType.WATER;
	}

	@Override
	public boolean removeWhenFarAway(double distanceToClosestPlayer) {
		return false;
	}

	protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHitIn) {
		super.dropCustomDeathLoot(source, looting, recentlyHitIn);
		this.spawnAtLocation(new ItemStack(Items.INK_SAC));
	}

	@Override
	public SoundEvent getAmbientSound() {
		return SoundEvents.SQUID_AMBIENT;
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.SQUID_HURT;
	}

	@Override
	public SoundEvent getDeathSound() {
		return SoundEvents.SQUID_DEATH;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (source.is(DamageTypes.DROWN))
			return false;
		if (this.entityData.get(DATA_TRANS_T) > 0) amount *= 0.01f;
		return super.hurt(source, amount);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("DataSKILL_P", this.entityData.get(DATA_SKILL_P));
		compound.putInt("DataTRANS_T", this.entityData.get(DATA_TRANS_T));
		compound.putInt("DataDURATION", this.entityData.get(DATA_DURATION));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("DataSKILL_P"))
			this.entityData.set(DATA_SKILL_P, compound.getInt("DataSKILL_P"));
		if (compound.contains("DataTRANS_T"))
			this.entityData.set(DATA_TRANS_T, compound.getInt("DataTRANS_T"));
		if (compound.contains("DataDURATION"))
			this.entityData.set(DATA_DURATION, compound.getInt("DataDURATION"));
	}

	protected void emitAmbientParticles() {
	}

	@Override
	public void baseTick() {
		super.baseTick();
        LevelAccessor world = this.level();
        double skillP = 0;
        double transT = 0;
        double dura = 0;
        Entity enemy = null;
        if (isAlive()) {
            this.emitAmbientParticles();
            skillP = (Entity) this instanceof PromotedSquidEntity _datEntI ? _datEntI.getEntityData().get(DATA_SKILL_P) : 0;
            transT = (Entity) this instanceof PromotedSquidEntity _datEntI ? _datEntI.getEntityData().get(DATA_TRANS_T) : 0;
            dura = (Entity) this instanceof PromotedSquidEntity _datEntI ? _datEntI.getEntityData().get(DATA_DURATION) : 0;
            if (dura > 0) {
                if ((Entity) this instanceof PromotedSquidEntity _datEntSetI)
                    _datEntSetI.getEntityData().set(DATA_DURATION, (int) (dura - 1));
            }
            if (transT > 0) {
                if ((Entity) this instanceof PromotedSquidEntity _datEntSetI)
                    _datEntSetI.getEntityData().set(DATA_TRANS_T, (int) (transT - 1));
            }
            if (skillP > 0) {
                if ((Entity) this instanceof PromotedSquidEntity _datEntSetI)
                    _datEntSetI.getEntityData().set(DATA_SKILL_P, (int) (skillP - 1));
            } else if (transT <= 0) {
                enemy = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                if (!(enemy == null) && enemy.isAlive() && distanceTo(enemy) < 6) {
                    if ((Entity) this instanceof PromotedSquidEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_SKILL_P, 240);
                    if ((Entity) this instanceof PromotedSquidEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_DURATION, 25);
                    if (this instanceof PromotedSquidEntity) {
                        ((PromotedSquidEntity) this).setAnimation("blast");
                    }
                    CaerulaArborMod.queueServerWork(13, () -> {
	                    if (isAlive()) {
	                        double x = this.getX();
	                        double y = this.getY();
	                        double z = this.getZ();
	                        if (world instanceof Level _level) {
	                            if (world instanceof ServerLevel serverLevel)
	                                serverLevel.sendParticles(this.getInkParticle(), x, y, z, 32, 2, 2, 2, 0.1);
	                            if (!_level.isClientSide()) {
	                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(this.getSquirtSound()), SoundSource.HOSTILE, (float) 2.5, 1);
	                            } else {
	                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(this.getSquirtSound()), SoundSource.HOSTILE, (float) 2.5, 1, false);
	                            }
	                        }
	                        Entity enemy1 = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
	                        final Vec3 _center = new Vec3(x, y, z);
	                        List<LivingEntity> _entfound = world.getEntitiesOfClass(LivingEntity.class, new AABB(_center, _center).inflate(12 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
	                        for (LivingEntity entityiterator : _entfound) {
	                            if (entityiterator instanceof Squid) {
	                                continue;
	                            }
	                            if (entityiterator instanceof PromotedSquidEntity) {
	                                continue;
	                            }
	                            if (isSameTeam(this, entityiterator)) {
	                                continue;
	                            }
	                            if (entityiterator.getType().is(OCEAN_OFFSPRING)) {
	                                if (!(entityiterator == enemy1)) {
	                                    continue;
	                                }
	                            }
	                            if (entityiterator instanceof Player) {
	                                if (isInGameMode(entityiterator, GameType.CREATIVE) || isInGameMode(entityiterator, GameType.SPECTATOR)) {
	                                    continue;
	                                }
	                            }
	                            if (distanceTo(entityiterator) < 6) {
	                                if (!entityiterator.level().isClientSide()) {
	                                    entityiterator.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0, false, false));
	                                    entityiterator.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1, false, false));
	                                    entityiterator.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.DEDUCT_ONE_SANITY.get(), 100, 1, false, false));
	                                }
	                            }
	                        }
	                        if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
	                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.SANITY_COUNTER_BACK.get(), 400, 0, false, false));
	                    }
                    });
                }
            }
        }
        this.refreshDimensions();
	}

	protected ParticleOptions getInkParticle() {
		return ParticleTypes.SQUID_INK;
	}

	protected ResourceLocation getSquirtSound() {
		return new ResourceLocation("entity.squid.squirt");
	}

	private static boolean isInGameMode(Entity entity, GameType gameMode) {
		boolean result = false;
		if (entity instanceof ServerPlayer serverPlayer) {
			result = serverPlayer.gameMode.getGameModeForPlayer() == gameMode;
		} else if (entity.level().isClientSide() && entity instanceof Player player) {
			PlayerInfo info = Minecraft.getInstance().getConnection().getPlayerInfo(player.getGameProfile().getId());
			result = info != null && info.getGameMode() == gameMode;
		}
		return result;
	}

	private static boolean isSameTeam(Entity a, Entity b) {
		if (a != null && b != null) {
			Team aTeam = a.getTeam();
			Team bTeam = b.getTeam();
			return aTeam != null && bTeam != null && aTeam.isAlliedTo(bTeam);
		}
		return false;
	}

	@Override
	public void updateSwimming() {
      if (!this.level().isClientSide) {
         if (this.isEffectiveAi() && this.isInWater()) {
            this.navigation = this.waterNavigation;
            this.moveControl = this.swimControl;
            this.setSwimming(true);
         } else {
            this.navigation = this.groundNavigation;
            this.moveControl = this.landControl;
            this.setSwimming(false);
         }
      }
	}

	@Override
	public EntityDimensions getDimensions(Pose p_33597_) {
		return super.getDimensions(p_33597_).scale((float) 1);
	}

	@Override
	public void performRangedAttack(LivingEntity target, float flval) {
		if (this.isBaby()){
			CaerulaArborMod.queueServerWork(12, ()->{
				FishSplashEntity.shoot(this, target, true);
				}
			);
		} else {
			CaerulaArborMod.queueServerWork(8, ()->{
				FishSplashEntity.shoot(this, target, false);
				}
			);
		}
	}

	@Override
	public AgeableMob getBreedOffspring(ServerLevel serverWorld, AgeableMob ageable) {
		EntityType<?> type = CaerulaArborModEntities.PROMOTED_SQUID.get();
		if (ageable instanceof PromotedGlowSquidEntity && serverWorld.getRandom().nextFloat() < 0.25f) type = CaerulaArborModEntities.PROMOTED_GLOW_SQUID.get();
		AgeableMob retval = (AgeableMob) type.create(serverWorld);
		retval.finalizeSpawn(serverWorld, serverWorld.getCurrentDifficultyAt(retval.blockPosition()), MobSpawnType.BREEDING, null, null);
		return retval;
	}

	protected boolean shouldDropLoot() {
      return true;
   }

	@Override
	public void setHealth(float pHealth){
		if (pHealth <= 0 && !this.isBaby()){
			super.setHealth(this.getMaxHealth() * 0.75f);
			this.setAge(-1 * Mth.nextInt(this.getRandom(), 300, 1200));
			this.entityData.set(DATA_TRANS_T, 30);
			this.entityData.set(DATA_DURATION, 30);
			this.setAnimation("to_child");
			return;
		}
		super.setHealth(pHealth);
	}
	
	@Override
	protected void ageBoundaryReached() {
		super.ageBoundaryReached();
		if (this.isBaby()){
			this.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(0);
		}
 else {
			this.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(0.5);
			this.entityData.set(DATA_TRANS_T, 30);
			this.entityData.set(DATA_DURATION, 30);
			this.setAnimation("to_adult");
		}
   }

	@Override
	public void die(DamageSource pDamageSource){
		if (!this.isBaby()){
			this.setAge(-1 * Mth.nextInt(this.getRandom(), 300, 1200));
			this.entityData.set(DATA_TRANS_T, 30);
			this.entityData.set(DATA_DURATION, 30);
			this.setAnimation("to_child");
			return;
		}
		super.die(pDamageSource);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(CaerulaArborModItems.OCEAN_CELL.get());
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean checkSpawnObstruction(LevelReader world) {
		return world.isUnobstructed(this);
	}

	@Override
	public boolean isPushedByFluid() {
		return false;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		this.updateSwingTime();
		double y = this.getDeltaMovement().y + 0.15;
		double x = this.getDeltaMovement().x, z = this.getDeltaMovement().z;
		double h = Mth.sqrt((float)(x * x + z * z));
		this.upPitchO = this.upPitch;
		if (h < 0.01) this.upPitch = 0;
		else this.upPitch = -1 * (float) Mth.atan2(y, h);
	}

	public static void init() {
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.13);
		builder = builder.add(Attributes.MAX_HEALTH, 18);
		builder = builder.add(Attributes.ARMOR, 0);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 3);
		builder = builder.add(Attributes.FOLLOW_RANGE, 20);
		builder = builder.add(ForgeMod.SWIM_SPEED.get(), 0.9);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.animationprocedure.equals("empty")) {
			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.01F && event.getLimbSwingAmount() < 0.01F))
) {
				if (this.isInWaterOrBubble()) {
					return event.setAndContinue(RawAnimation.begin().thenLoop("swim"));
				}
				return event.setAndContinue(RawAnimation.begin().thenLoop("land"));
			}
			if (this.isInWaterOrBubble()) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("idle"));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop("idle_land"));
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
		if (this.swinging && this.lastSwing + 15L <= level().getGameTime()) {
			this.swinging = false;
		}
		if ((this.swinging || this.entityData.get(SHOOT)) && event.getController().getAnimationState() == AnimationController.State.STOPPED) {
			event.getController().forceAnimationReset();
			if (this.isBaby()) return event.setAndContinue(RawAnimation.begin().thenPlay("attack_child"));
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

	public String getSyncedAnimation() {
		return this.entityData.get(ANIMATION);
	}

	public void setAnimation(String animation) {
		this.entityData.set(ANIMATION, animation);
	}

	public float getScale() {
      return this.isBaby() ? 0.75F : 1.0F;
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

	public boolean shouldShowBig(){
		return !this.isBaby() || this.entityData.get(DATA_TRANS_T) > 0;
	}
	public boolean shouldShowSmall(){
		return this.isBaby() || this.entityData.get(DATA_TRANS_T) > 0;
	}

	float upPitch = 0;
	float upPitchO = 0;
	
	public float getUpPitch(float partialTick){
		return Mth.lerp(partialTick, upPitchO, upPitch);
	}
}