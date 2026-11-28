
package net.apocalypse.careunite.entity;

import net.apocalypse.careunite.core.IMCRSyncable;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.procedures.EmrelySyncTeamProcedure;
import net.apocalypse.careunite.procedures.GetSeabornAroundProcedure;
import net.apocalypse.careunite.procedures.MarineDropTombProcedure;
import net.apocalypse.careunite.procedures.MarineSeabornSpawnProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraftforge.common.ForgeMod;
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

public class FeederProkaryoteEntity extends Monster implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(FeederProkaryoteEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(FeederProkaryoteEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(FeederProkaryoteEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Boolean> DATA_SHOULD_CLONE = SynchedEntityData.defineId(FeederProkaryoteEntity.class, EntityDataSerializers.BOOLEAN);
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

	public FeederProkaryoteEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.FEEDER_PROKARYOTE.get(), world);
	}

	public FeederProkaryoteEntity(EntityType<FeederProkaryoteEntity> type, Level world) {
		super(type, world);
		xpReward = 6;
		setNoAi(false);
		setMaxUpStep(1f);
		this.setPathfindingMalus(BlockPathTypes.WATER, 0);
		this.landControl = new MoveControl(this);
		this.swimControl = new ApostleProkaryoteEntity.SeabornSwimControl(this);
		this.moveControl = this.swimControl;
		this.waterNavigation = new WaterBoundPathNavigation(this, world);
      	this.groundNavigation = new GroundPathNavigation(this, world);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "feeder");
		this.entityData.define(DATA_SHOULD_CLONE, true);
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
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 2.25;
			}
		});
		this.targetSelector.addGoal(3, new RunFishEntity.AttackPlayerGoal(this));
		this.goalSelector.addGoal(4, new RandomStrollGoal(this, 1));
		this.goalSelector.addGoal(5, new RandomSwimmingGoal(this, 1, 40));
		this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
	}

	@Override
	public MobType getMobType() {
		return MobType.WATER;
	}

	public static final ResourceLocation HURT = new ResourceLocation("caerula_arbor_reunite:seaborn_generic_hit");
	public static final ResourceLocation DIE = new ResourceLocation("caerula_arbor_reunite:seaborn_death");

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return ForgeRegistries.SOUND_EVENTS.getValue(HURT);
	}

	@Override
	public SoundEvent getDeathSound() {
		return ForgeRegistries.SOUND_EVENTS.getValue(DIE);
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
		compound.putBoolean("DataSHOULD_CLONE", this.entityData.get(DATA_SHOULD_CLONE));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("DataSHOULD_CLONE"))
			this.entityData.set(DATA_SHOULD_CLONE, compound.getBoolean("DataSHOULD_CLONE"));
	}

	@Override
	public void baseTick() {
		super.baseTick();
		this.refreshDimensions();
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

	public static void init() {
		SpawnPlacements.register(CaerulaArborModEntities.FEEDER_PROKARYOTE.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (entityType, world, reason, pos, random) -> {
			int x = pos.getX();
			int y = pos.getY();
			int z = pos.getZ();
			return MarineSeabornSpawnProcedure.execute(world, x, y, z);
		});
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.17);
		builder = builder.add(Attributes.MAX_HEALTH, 58);
		builder = builder.add(Attributes.ARMOR, 0);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 8);
		builder = builder.add(Attributes.FOLLOW_RANGE, 24);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 0.65);
		builder = builder.add(ForgeMod.SWIM_SPEED.get(), 0.75);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.isDeadOrDying()) {
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.model.die"));
		}
		if (this.animationprocedure.equals("empty")) {
			if (event.isMoving())
 {
				if (this.isInWaterOrBubble()) {
					return event.setAndContinue(RawAnimation.begin().thenLoop("animation.model.move"));
				}
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.model.move_land"));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.model.idle"));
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
		if (this.swinging && this.lastSwing + 20L <= level().getGameTime()) {
			this.swinging = false;
		}
		if (this.swinging && event.getController().getAnimationState() == AnimationController.State.STOPPED) {
			event.getController().forceAnimationReset();
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.model.attack"));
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
		if (this.deathTime >= 20) {
            LevelAccessor world = this.level();
            double x = this.getX();
            double y = this.getY();
            double z = this.getZ();
            if (this != null) {
                if (world instanceof ServerLevel _level) {
                    MarineDropTombProcedure.execute(world, x, y, z, this);
                    _level.sendParticles(ParticleTypes.CLOUD, x, y, z, 32, 0.5, 0.5, 0.5, 0.1);
                    if (CaerulaArborModVariables.MapVariables.get(world).strategy_sublimation >= 1 && (Entity) this instanceof FeederProkaryoteEntity _datEntL0
                            && _datEntL0.getEntityData().get(DATA_SHOULD_CLONE)) {
                        Entity entityToSpawn = CaerulaArborModEntities.FEEDER_PROKARYOTE.get().spawn(_level, BlockPos.containing(x, y, z), MobSpawnType.MOB_SUMMONED);
                        if (entityToSpawn instanceof FeederProkaryoteEntity _datEntSetL) {
                            EmrelySyncTeamProcedure.execute(this, entityToSpawn);
                            entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
                            _datEntSetL.getEntityData().set(DATA_SHOULD_CLONE, false);
                        }
                    } else {
                        double rand = world.getRandom().nextDouble();
                        EntityType<?> type = null;
                        if (rand < 0.2) {
                            type = CaerulaArborModEntities.DEPOSITER_PROKARYOTE.get();
                        } else if (rand < 0.7) {
                            type = CaerulaArborModEntities.ACCUMULATOR_PROKARYOTE.get();
                        } else {
                            type = CaerulaArborModEntities.COLLECTOR_PROKARYOTE.get();
                        }
                        {
                            Entity toSpawn = type.spawn(_level, BlockPos.containing(x, y, z), MobSpawnType.MOB_SUMMONED);
                            if (toSpawn != null) {
                                EmrelySyncTeamProcedure.execute(this, toSpawn);
                                toSpawn.setYRot(world.getRandom().nextFloat() * 360F);
                            }
                        }
                        if (CaerulaArborModVariables.MapVariables.get(world).strategy_breed >= 4) {
                            if (world.getRandom().nextDouble() <= 0.33) {
                                rand = world.getRandom().nextDouble();
                                if (rand < 0.35) {
                                    type = CaerulaArborModEntities.APOSTLE_PROKARYOTE.get();
                                } else if (rand < 0.65) {
                                    type = CaerulaArborModEntities.CREEPER_FISH.get();
                                } else if (rand < 0.85) {
                                    type = CaerulaArborModEntities.PUNCTURE_FISH.get();
                                } else if (rand < 0.95) {
                                    type = CaerulaArborModEntities.NUCLEIC_MALEFICENT.get();
                                } else {
                                    type = CaerulaArborModEntities.CRACKER_ABYSSAL.get();
                                }
                                Entity toSpawn = type.spawn(_level, BlockPos.containing(x, y, z), MobSpawnType.MOB_SUMMONED);
                                if (toSpawn != null) {
                                    EmrelySyncTeamProcedure.execute(this, toSpawn);
                                    toSpawn.setYRot(world.getRandom().nextFloat() * 360F);
                                }
                            }
                        }
                        if (CaerulaArborModVariables.MapVariables.get(world).strategy_silence >= 4) {
                            if (world.getRandom().nextDouble() <= 0.001 && GetSeabornAroundProcedure.execute(world, x, y, z, this) >= 8) {
                                rand = world.getRandom().nextDouble();
                                if (rand < 0.45) {
                                    type = CaerulaArborModEntities.ROUTE_SHAPER.get();
                                } else if (rand < 0.9) {
                                    type = CaerulaArborModEntities.OCEANIZED_RAVAGER.get();
                                } else if (rand < 0.97) {
                                    type = CaerulaArborModEntities.OCEANIZED_BRUTE.get();
                                } else if (rand < 0.99) {
                                    type = CaerulaArborModEntities.OCEANIZED_ENDERMAN.get();
                                } else {
                                    type = CaerulaArborModEntities.SUPER_BIG_CAT.get();
                                }
                                Entity toSpawn = type.spawn(_level, BlockPos.containing(x, y, z), MobSpawnType.MOB_SUMMONED);
                                if (toSpawn != null) {
                                    EmrelySyncTeamProcedure.execute(this, toSpawn);
                                    toSpawn.setYRot(world.getRandom().nextFloat() * 360F);
                                }
                            }
                        }
                    }
                }
            }
            this.remove(FeederProkaryoteEntity.RemovalReason.KILLED);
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
		data.add(new AnimationController<>(this, "movement", 2, this::movementPredicate));
		data.add(new AnimationController<>(this, "attacking", 2, this::attackingPredicate));
		data.add(new AnimationController<>(this, "procedure", 2, this::procedurePredicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}
}
