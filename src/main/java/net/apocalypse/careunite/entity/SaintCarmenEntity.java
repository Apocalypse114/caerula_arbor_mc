
package net.apocalypse.careunite.entity;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.core.IMCRSyncable;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;
import net.apocalypse.careunite.procedures.IreneBurnBrandAroundProcedure;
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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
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

import java.util.List;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.projectile.Projectile;

public class SaintCarmenEntity extends Animal implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(SaintCarmenEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(SaintCarmenEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(SaintCarmenEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_skillP1 = SynchedEntityData.defineId(SaintCarmenEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_skillP2 = SynchedEntityData.defineId(SaintCarmenEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_shootP = SynchedEntityData.defineId(SaintCarmenEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_bullet = SynchedEntityData.defineId(SaintCarmenEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_duration = SynchedEntityData.defineId(SaintCarmenEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_reloadP = SynchedEntityData.defineId(SaintCarmenEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}

	public SaintCarmenEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.SAINT_CARMEN.get(), world);
	}

	public SaintCarmenEntity(EntityType<SaintCarmenEntity> type, Level world) {
		super(type, world);
		xpReward = 0;
		setNoAi(false);
		setMaxUpStep(1f);
		setPersistenceRequired();
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "saint_carmen");
		this.entityData.define(DATA_skillP1, 200);
		this.entityData.define(DATA_skillP2, 100);
		this.entityData.define(DATA_shootP, 80);
		this.entityData.define(DATA_bullet, 3);
		this.entityData.define(DATA_duration, 0);
		this.entityData.define(DATA_reloadP, 500);
	}

	public void setTexture(String texture) {
		this.entityData.set(TEXTURE, texture);
	}

	public String getTexture() {
		return this.entityData.get(TEXTURE);
	}

	@Override
	protected float getStandingEyeHeight(Pose poseIn, EntityDimensions sizeIn) {
		return 1.7F;
	}

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.3, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 6.25;
			}

			@Override
			public boolean canUse() {
				double x = SaintCarmenEntity.this.getX();
				double y = SaintCarmenEntity.this.getY();
				double z = SaintCarmenEntity.this.getZ();
				Entity entity = SaintCarmenEntity.this;
				Level world = SaintCarmenEntity.this.level();
				return super.canUse() && isCarmenDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = SaintCarmenEntity.this.getX();
				double y = SaintCarmenEntity.this.getY();
				double z = SaintCarmenEntity.this.getZ();
				Entity entity = SaintCarmenEntity.this;
				Level world = SaintCarmenEntity.this.level();
				return super.canContinueToUse() && isCarmenDurative(entity);
			}

		});
		this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Monster.class, true, false));
		this.goalSelector.addGoal(4, new RandomStrollGoal(this, 1) {
			@Override
			public boolean canUse() {
				double x = SaintCarmenEntity.this.getX();
				double y = SaintCarmenEntity.this.getY();
				double z = SaintCarmenEntity.this.getZ();
				Entity entity = SaintCarmenEntity.this;
				Level world = SaintCarmenEntity.this.level();
				return super.canUse() && isCarmenDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = SaintCarmenEntity.this.getX();
				double y = SaintCarmenEntity.this.getY();
				double z = SaintCarmenEntity.this.getZ();
				Entity entity = SaintCarmenEntity.this;
				Level world = SaintCarmenEntity.this.level();
				return super.canContinueToUse() && isCarmenDurative(entity);
			}
		});
		this.goalSelector.addGoal(5, new RandomLookAroundGoal(this) {
			@Override
			public boolean canUse() {
				double x = SaintCarmenEntity.this.getX();
				double y = SaintCarmenEntity.this.getY();
				double z = SaintCarmenEntity.this.getZ();
				Entity entity = SaintCarmenEntity.this;
				Level world = SaintCarmenEntity.this.level();
				return super.canUse() && isCarmenDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = SaintCarmenEntity.this.getX();
				double y = SaintCarmenEntity.this.getY();
				double z = SaintCarmenEntity.this.getZ();
				Entity entity = SaintCarmenEntity.this;
				Level world = SaintCarmenEntity.this.level();
				return super.canContinueToUse() && isCarmenDurative(entity);
			}
		});
		this.goalSelector.addGoal(6, new FloatGoal(this));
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
	public SoundEvent getHurtSound(DamageSource ds) {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.hurt"));
	}

	@Override
	public SoundEvent getDeathSound() {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.death"));
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("DataskillP1", this.entityData.get(DATA_skillP1));
		compound.putInt("DataskillP2", this.entityData.get(DATA_skillP2));
		compound.putInt("DatashootP", this.entityData.get(DATA_shootP));
		compound.putInt("Databullet", this.entityData.get(DATA_bullet));
		compound.putInt("Dataduration", this.entityData.get(DATA_duration));
		compound.putInt("DatareloadP", this.entityData.get(DATA_reloadP));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("DataskillP1"))
			this.entityData.set(DATA_skillP1, compound.getInt("DataskillP1"));
		if (compound.contains("DataskillP2"))
			this.entityData.set(DATA_skillP2, compound.getInt("DataskillP2"));
		if (compound.contains("DatashootP"))
			this.entityData.set(DATA_shootP, compound.getInt("DatashootP"));
		if (compound.contains("Databullet"))
			this.entityData.set(DATA_bullet, compound.getInt("Databullet"));
		if (compound.contains("Dataduration"))
			this.entityData.set(DATA_duration, compound.getInt("Dataduration"));
		if (compound.contains("DatareloadP"))
			this.entityData.set(DATA_reloadP, compound.getInt("DatareloadP"));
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
            double sklp1 = 0;
            double dura = 0;
            double sklp2 = 0;
            double shootCooldown = 0;
            double bullet = 0;
            double reloadP = 0;
            boolean canShoot = false;
            if (isAlive()) {
                if (tickCount % 40 == 20) {
                    IreneBurnBrandAroundProcedure.execute(world, x, y, z);
                }
                sklp1 = (Entity) this instanceof SaintCarmenEntity _datEntI ? _datEntI.getEntityData().get(DATA_skillP1) : 0;
                sklp2 = (Entity) this instanceof SaintCarmenEntity _datEntI ? _datEntI.getEntityData().get(DATA_skillP2) : 0;
                shootCooldown = (Entity) this instanceof SaintCarmenEntity _datEntI ? _datEntI.getEntityData().get(DATA_shootP) : 0;
                bullet = (Entity) this instanceof SaintCarmenEntity _datEntI ? _datEntI.getEntityData().get(DATA_bullet) : 0;
                reloadP = (Entity) this instanceof SaintCarmenEntity _datEntI ? _datEntI.getEntityData().get(DATA_reloadP) : 0;
                dura = (Entity) this instanceof SaintCarmenEntity _datEntI ? _datEntI.getEntityData().get(DATA_duration) : 0;
                enemy = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                if (dura > 0) {
                    if ((Entity) this instanceof SaintCarmenEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_duration, (int) (dura - 1));
                }
                if (shootCooldown > 0) {
                    if ((Entity) this instanceof SaintCarmenEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_shootP, (int) (shootCooldown - 1));
                }
                if (sklp1 > 0) {
                    if ((Entity) this instanceof SaintCarmenEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_skillP1, (int) (sklp1 - 1));
                } else if (dura <= 0) {
                    if (!(enemy == null) && enemy.isAlive()) {
                        if (distanceTo(enemy) <= 24) {
                            if (this instanceof SaintCarmenEntity) {
                                ((SaintCarmenEntity) this).setAnimation("animation.saint_carmen.melee_skill");
                            }
                            if ((Entity) this instanceof SaintCarmenEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_skillP1, 240);
                            if ((Entity) this instanceof SaintCarmenEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_duration, 33);
                            dura = 33;
                            CaerulaArborMod.queueServerWork(10, () -> {
                                if (isAlive()) {
                                    if (this == null)
                                        return;
                                    Entity enemy1 = null;
                                    double xx = 0;
                                    double yy = 0;
                                    double zz = 0;
                                    double dama = 0;
                                    enemy1 = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                                    if (enemy1 == null) {
                                        return;
                                    }
                                    if (!enemy1.isAlive()) {
                                        return;
                                    }
                                    if (distanceTo(enemy1) > 24) {
                                        return;
                                    }
                                    xx = enemy1.getX();
                                    yy = enemy1.getY();
                                    zz = enemy1.getZ();
                                    LivingEntity _livingEntity7 = (LivingEntity) this;
                                    dama = _livingEntity7.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity7.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0;
                                    Entity _ent = this;
                                    _ent.teleportTo((xx + Mth.nextDouble(RandomSource.create(), -0.5, 0.5)), yy, (zz + Mth.nextDouble(RandomSource.create(), -0.5, 0.5)));
                                    if (world instanceof Level _level) {
                                        if (!_level.isClientSide()) {
                                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:carmen_melee")), SoundSource.NEUTRAL, 3, 1);
                                        } else {
                                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:carmen_melee")), SoundSource.NEUTRAL, 3, 1, false);
                                        }
                                    }
                                    enemy1.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:generic_warrior_attack"))), this),
                                            (float) (dama * 2));
                                }
                            });
                            CaerulaArborMod.queueServerWork(21, () -> {
                                if (isAlive()) {
                                    carmenShoot(world, x, y, z, this, 2);
                                }
                            });
                        }
                    }
                }
                canShoot = bullet > 0 && shootCooldown <= 0;
                if (sklp2 > 0) {
                    if ((Entity) this instanceof SaintCarmenEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_skillP2, (int) (sklp2 - 1));
                } else if (dura <= 0 && canShoot) {
                    if (!(enemy == null) && enemy.isAlive()) {
                        if (distanceTo(enemy) <= 24) {
                            if (this instanceof SaintCarmenEntity) {
                                ((SaintCarmenEntity) this).setAnimation("animation.saint_carmen.gun_skill");
                            }
                            if ((Entity) this instanceof SaintCarmenEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_skillP2, 480);
                            if ((Entity) this instanceof SaintCarmenEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_duration, 50);
                            if ((Entity) this instanceof SaintCarmenEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_shootP, 50);
                            shootCooldown = 50;
                            dura = 50;
                            push((getLookAngle().x * (-1.5)), 0, (getLookAngle().z * (-1.5)));
                            lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3((enemy.getX()), (getY() + 1.8), (enemy.getZ())));
                            CaerulaArborMod.queueServerWork(12, () -> {
                                if (isAlive()) {
                                    carmenShootAbundant(world, x, y, z, this, 1);
                                }
                            });
                            CaerulaArborMod.queueServerWork(23, () -> {
                                if (isAlive()) {
                                    carmenShootAbundant(world, x, y, z, this, 2);
                                }
                            });
                            CaerulaArborMod.queueServerWork(35, () -> {
                                if (isAlive()) {
                                    carmenShootAbundant(world, x, y, z, this, 3);
                                }
                            });
                        }
                    }
                }
                if (canShoot) {
                    if (dura <= 0) {
                        if (!(enemy == null) && enemy.isAlive()) {
                            if (distanceTo(enemy) <= 6) {
                                if (this instanceof SaintCarmenEntity) {
                                    ((SaintCarmenEntity) this).setAnimation("animation.saint_carmen.gun");
                                }
                                if ((Entity) this instanceof SaintCarmenEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_duration, 20);
                                if ((Entity) this instanceof SaintCarmenEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_shootP, 80);
                                if ((Entity) this instanceof SaintCarmenEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_bullet, (int) (bullet - 1));
                                shootCooldown = 80;
                                dura = 20;
                                lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3((enemy.getX()), (getY() + 1.8), (enemy.getZ())));
                                CaerulaArborMod.queueServerWork(9, () -> {
                                    if (isAlive()) {
                                        carmenShoot(world, x, y, z, this, 2);
                                    }
                                });
                            }
                        }
                    }
                } else {
                    if (reloadP > 0) {
                        if ((Entity) this instanceof SaintCarmenEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_reloadP, (int) (reloadP - 1));
                    } else if (dura <= 0) {
                        if (this instanceof SaintCarmenEntity) {
                            ((SaintCarmenEntity) this).setAnimation("animation.saint_carmen.reload");
                        }
                        if ((Entity) this instanceof SaintCarmenEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_bullet, 3);
                        if ((Entity) this instanceof SaintCarmenEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_duration, 20);
                        if ((Entity) this instanceof SaintCarmenEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_reloadP, 600);
                        if ((Entity) this instanceof SaintCarmenEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_shootP, 20);
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:irene_reload")), SoundSource.NEUTRAL, 2, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:irene_reload")), SoundSource.NEUTRAL, 2, 1, false);
                            }
                        }
                    }
                }
                if (this != null) {
                    if (tickCount % 2 == 0) {
                        for (int index0 = 0; index0 < (int) bullet; index0++) {
                            world.addParticle(CaerulaArborModParticleTypes.BULLETS.get(), (x + 1), (y + 1.5 + index0 * 0.25), (z + 1), 0, 0, 0);
                        }
                    }
                }
            }
        }
        this.refreshDimensions();
	}

	@Override
	public boolean doHurtTarget(Entity pEntity){
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (pEntity != null && this != null) {
            CaerulaArborMod.queueServerWork(9, () -> {
                if (isAlive()) {
                    if (distanceTo(pEntity) <= 3) {
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:carmen_melee")), SoundSource.NEUTRAL, (float) 2.33,
                                        (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:carmen_melee")), SoundSource.NEUTRAL, (float) 2.33, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
                            }
                        }
                        pEntity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:generic_warrior_attack"))), this),
                                (float) ((Entity) this instanceof LivingEntity _livingEntity4 && _livingEntity4.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity4.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
                    }
                }
            });
        }
        return true;
	}

	@Override
	public EntityDimensions getDimensions(Pose p_33597_) {
		return super.getDimensions(p_33597_).scale((float) 1);
	}

	@Override
	public AgeableMob getBreedOffspring(ServerLevel serverWorld, AgeableMob ageable) {
		SaintCarmenEntity retval = CaerulaArborModEntities.SAINT_CARMEN.get().create(serverWorld);
		retval.finalizeSpawn(serverWorld, serverWorld.getCurrentDifficultyAt(retval.blockPosition()), MobSpawnType.BREEDING, null, null);
		return retval;
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return List.of().contains(stack.getItem());
	}

	@Override
	public void aiStep() {
		super.aiStep();
		this.updateSwingTime();
	}

	public static void init() {
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.16);
		builder = builder.add(Attributes.MAX_HEALTH, 280);
		builder = builder.add(Attributes.ARMOR, 8);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 22);
		builder = builder.add(Attributes.FOLLOW_RANGE, 32);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.animationprocedure.equals("empty")) {
			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.15F && event.getLimbSwingAmount() < 0.15F))

					&& !this.isAggressive()) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.saint_carmen.move"));
			}
			if (this.isDeadOrDying()) {
				return event.setAndContinue(RawAnimation.begin().thenPlay("animation.saint_carmen.die"));
			}
			if (this.isAggressive() && event.isMoving()) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.saint_carmen.sprint"));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.saint_carmen.idle"));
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
		if (this.swinging && this.lastSwing + 16L <= level().getGameTime()) {
			this.swinging = false;
		}
		if (this.swinging && event.getController().getAnimationState() == AnimationController.State.STOPPED) {
			event.getController().forceAnimationReset();
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.saint_carmen.melee"));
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
		if (this.deathTime == 20) {
			this.remove(SaintCarmenEntity.RemovalReason.KILLED);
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

	private static boolean isCarmenDurative(Entity entity) {
		if (entity == null)
			return false;
		if (!entity.isAlive()) {
			return false;
		}
		return (entity instanceof SaintCarmenEntity _datEntI ? _datEntI.getEntityData().get(SaintCarmenEntity.DATA_duration) : 0) <= 0;
	}

	private static void carmenShootAbundant(LevelAccessor world, double x, double y, double z, Entity entity, double t) {
		if (entity == null)
			return;
		double dama = 0;
		double xx = 0;
		double yy = 0;
		double zz = 0;
		Entity enemy = null;
		if (world instanceof Level _level) {
			if (!_level.isClientSide()) {
				_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:carmen_big_shoot")), SoundSource.NEUTRAL, 3, 1);
			} else {
				_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:carmen_big_shoot")), SoundSource.NEUTRAL, 3, 1, false);
			}
		}
		dama = entity instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity1.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0;
		enemy = entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
		if (!(enemy == null) && enemy.isAlive()) {
			xx = enemy.getX();
			yy = enemy.getY();
			zz = enemy.getZ();
			entity.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(xx, (yy + 1.8), zz));
		}
		for (int index0 = 0; index0 < (int) t; index0++) {
			for (int index1 = 0; index1 < 3; index1++) {
                Level projectileLevel = entity.level();
                if (!projectileLevel.isClientSide()) {
                    Projectile _entityToSpawn = new Object() {
                        public Projectile getArrow(Level level, Entity shooter, float damage, int knockback, byte piercing) {
                            AbstractArrow entityToSpawn = new CarmenBulletEntity(CaerulaArborModEntities.CARMEN_BULLET.get(), level);
                            entityToSpawn.setOwner(shooter);
                            entityToSpawn.setBaseDamage(damage);
                            entityToSpawn.setKnockback(knockback);
                            entityToSpawn.setSilent(true);
                            entityToSpawn.setPierceLevel(piercing);
                            return entityToSpawn;
                        }
                    }.getArrow(projectileLevel, entity, (float) dama, 0, (byte) 1);
                    _entityToSpawn.setPos(entity.getX(), entity.getEyeY() - 0.1, entity.getZ());
                    _entityToSpawn.shoot(entity.getLookAngle().x, entity.getLookAngle().y, entity.getLookAngle().z, (float) 1.75, 15);
                    projectileLevel.addFreshEntity(_entityToSpawn);
                }
            }
		}
	}
	private static void carmenShoot(LevelAccessor world, double x, double y, double z, Entity entity, double rate) {
		if (entity == null)
			return;
		Entity enemy = null;
		double xx = 0;
		double yy = 0;
		double zz = 0;
		double dama = 0;
		enemy = entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
		if (enemy == null) {
			return;
		}
		if (!enemy.isAlive()) {
			return;
		}
		if (entity.distanceTo(enemy) > 8) {
			return;
		}
		xx = enemy.getX();
		yy = enemy.getY();
		zz = enemy.getZ();
		entity.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(xx, (yy + 1.8), zz));
        LivingEntity _livingEntity8 = (LivingEntity) entity;
        dama = _livingEntity8.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity8.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0;
		enemy.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:generic_warrior_attack"))), entity),
				(float) (dama * rate));
		if (world instanceof Level _level) {
			if (!_level.isClientSide()) {
				_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:carmen_shoot")), SoundSource.NEUTRAL, 3, 1);
			} else {
				_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:carmen_shoot")), SoundSource.NEUTRAL, 3, 1, false);
			}
		}
		if (world instanceof ServerLevel _level)
			_level.sendParticles(ParticleTypes.END_ROD, xx, (yy + 0.75), zz, 32, 0.75, 0.75, 0.75, 0.1);
	}
}
