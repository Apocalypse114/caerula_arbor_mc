
package net.apocalypse.careunite.entity;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;
import net.apocalypse.careunite.procedures.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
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

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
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
import net.minecraft.util.RandomSource;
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
import net.minecraft.core.BlockPos;

import net.apocalypse.careunite.init.CaerulaArborModEntities;

import net.apocalypse.careunite.init.CaerulaArborModMobEffects;

import javax.annotation.Nullable;

import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;

import java.util.Comparator;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.tags.TagKey;

public class OceannizedWitheriaEntity extends Monster implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(OceannizedWitheriaEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(OceannizedWitheriaEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(OceannizedWitheriaEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_skillp = SynchedEntityData.defineId(OceannizedWitheriaEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_duration = SynchedEntityData.defineId(OceannizedWitheriaEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Boolean> DATA_shelled = SynchedEntityData.defineId(OceannizedWitheriaEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<Integer> DATA_idle_time = SynchedEntityData.defineId(OceannizedWitheriaEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}
	private final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(), ServerBossEvent.BossBarColor.WHITE, ServerBossEvent.BossBarOverlay.NOTCHED_10);

	public OceannizedWitheriaEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.OCEANIZED_WITHERIA.get(), world);
	}

	public OceannizedWitheriaEntity(EntityType<OceannizedWitheriaEntity> type, Level world) {
		super(type, world);
		xpReward = 512;
		setNoAi(false);
		setMaxUpStep(2f);
		setPersistenceRequired();
		this.moveControl = new FlyingMoveControl(this, 10, true);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "oceanized_witheria");
		this.entityData.define(DATA_skillp, 100);
		this.entityData.define(DATA_duration, 95);
		this.entityData.define(DATA_shelled, false);
		this.entityData.define(DATA_idle_time, 0);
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
		return new FlyingPathNavigation(this, world);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 12.25;
			}

			@Override
			public boolean canUse() {
				double x = OceannizedWitheriaEntity.this.getX();
				double y = OceannizedWitheriaEntity.this.getY();
				double z = OceannizedWitheriaEntity.this.getZ();
				Entity entity = OceannizedWitheriaEntity.this;
				Level world = OceannizedWitheriaEntity.this.level();
				return super.canUse() && IsWitherDurativeProcedure.execute(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = OceannizedWitheriaEntity.this.getX();
				double y = OceannizedWitheriaEntity.this.getY();
				double z = OceannizedWitheriaEntity.this.getZ();
				Entity entity = OceannizedWitheriaEntity.this;
				Level world = OceannizedWitheriaEntity.this.level();
				return super.canContinueToUse() && IsWitherDurativeProcedure.execute(entity);
			}

		});
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, false, false));
		this.targetSelector.addGoal(4, new NearestAttackableTargetGoal(this, SnowGolem.class, false, false));
		this.goalSelector.addGoal(5, new RandomStrollGoal(this, 1, 20) {
			@Override
			protected Vec3 getPosition() {
				RandomSource random = OceannizedWitheriaEntity.this.getRandom();
				double dir_x = OceannizedWitheriaEntity.this.getX() + ((random.nextFloat() * 2 - 1) * 16);
				double dir_y = OceannizedWitheriaEntity.this.getY() + ((random.nextFloat() * 2 - 1) * 16);
				double dir_z = OceannizedWitheriaEntity.this.getZ() + ((random.nextFloat() * 2 - 1) * 16);
				return new Vec3(dir_x, dir_y, dir_z);
			}

			@Override
			public boolean canUse() {
				double x = OceannizedWitheriaEntity.this.getX();
				double y = OceannizedWitheriaEntity.this.getY();
				double z = OceannizedWitheriaEntity.this.getZ();
				Entity entity = OceannizedWitheriaEntity.this;
				Level world = OceannizedWitheriaEntity.this.level();
				return super.canUse() && IsWitherDurativeProcedure.execute(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = OceannizedWitheriaEntity.this.getX();
				double y = OceannizedWitheriaEntity.this.getY();
				double z = OceannizedWitheriaEntity.this.getZ();
				Entity entity = OceannizedWitheriaEntity.this;
				Level world = OceannizedWitheriaEntity.this.level();
				return super.canContinueToUse() && IsWitherDurativeProcedure.execute(entity);
			}

		});
		this.goalSelector.addGoal(6, new RandomLookAroundGoal(this) {
			@Override
			public boolean canUse() {
				double x = OceannizedWitheriaEntity.this.getX();
				double y = OceannizedWitheriaEntity.this.getY();
				double z = OceannizedWitheriaEntity.this.getZ();
				Entity entity = OceannizedWitheriaEntity.this;
				Level world = OceannizedWitheriaEntity.this.level();
				return super.canUse() && IsWitherDurativeProcedure.execute(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = OceannizedWitheriaEntity.this.getX();
				double y = OceannizedWitheriaEntity.this.getY();
				double z = OceannizedWitheriaEntity.this.getZ();
				Entity entity = OceannizedWitheriaEntity.this;
				Level world = OceannizedWitheriaEntity.this.level();
				return super.canContinueToUse() && IsWitherDurativeProcedure.execute(entity);
			}
		});
	}

	@Override
	public MobType getMobType() {
		return MobType.UNDEAD;
	}

	@Override
	public boolean removeWhenFarAway(double distanceToClosestPlayer) {
		return false;
	}

	@Override
	public SoundEvent getAmbientSound() {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:ocean_wither_idle"));
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:ocean_wither_hurt"));
	}

	@Override
	public SoundEvent getDeathSound() {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:ocean_wither_die"));
	}

	@Override
	public boolean causeFallDamage(float l, float d, DamageSource source) {
		return false;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (source.is(DamageTypes.IN_FIRE))
			return false;
		if (source.is(DamageTypes.FALL))
			return false;
		if (source.is(DamageTypes.CACTUS))
			return false;
		if (source.is(DamageTypes.DROWN))
			return false;
		if (source.is(DamageTypes.LIGHTNING_BOLT))
			return false;
		if (source.is(DamageTypes.EXPLOSION))
			return false;
		if (source.is(DamageTypes.DRAGON_BREATH))
			return false;
		if (source.is(DamageTypes.WITHER))
			return false;
		if (source.is(DamageTypes.WITHER_SKULL))
			return false;
		return super.hurt(source, amount);
	}
	
	public int lastAttackTick = 0;
	@Override
	public boolean doHurtTarget(Entity pEntity){
		if (this.tickCount > lastAttackTick && this.tickCount < lastAttackTick + 16) return false;
		lastAttackTick = this.tickCount;
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (pEntity != null && this != null) {
            if (world instanceof Level _level) {
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:wither_scythe_attack")), SoundSource.NEUTRAL, 8, 1);
                } else {
                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:wither_scythe_attack")), SoundSource.NEUTRAL, 8, 1, false);
                }
            }
            CaerulaArborMod.queueServerWork(7, () -> {
                if (isAlive()) {
                    if ((pEntity != null ? distanceTo(pEntity) : -1) <= 4) {
                        witheriaSweep(world, this, 0.5, 1);
                    }
                }
            });
        }
        return true;
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
        if (this != null) {
            if ((Entity) this instanceof LivingEntity _livingEntity0 && _livingEntity0.getAttributes().hasAttribute(CaerulaArborModAttributes.SANITY_MODIFIER.get()))
                _livingEntity0.getAttribute(CaerulaArborModAttributes.SANITY_MODIFIER.get()).setBaseValue(0.01);
            if ((Entity) this instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get()))
                _livingEntity1.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get()).setBaseValue(65);
            if ((Entity) this instanceof LivingEntity _livingEntity2 && _livingEntity2.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get()))
                _livingEntity2.getAttribute(BabelAttributes.DEFENSE.get()).setBaseValue(5);
            if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 95, 9, false, false));
            if (this instanceof OceannizedWitheriaEntity) {
                ((OceannizedWitheriaEntity) this).setAnimation("animation.oceanzied_witheria.start");
            }
            if ((Entity) this instanceof LivingEntity _livingEntity6 && _livingEntity6.getAttributes().hasAttribute(CaerulaArborModAttributes.SANITY_RATE.get()))
                _livingEntity6.getAttribute(CaerulaArborModAttributes.SANITY_RATE.get())
                        .setBaseValue((((Entity) this instanceof LivingEntity _livingEntity5 && _livingEntity5.getAttributes().hasAttribute(CaerulaArborModAttributes.SANITY_RATE.get())
                                ? _livingEntity5.getAttribute(CaerulaArborModAttributes.SANITY_RATE.get()).getBaseValue()
                                : 0) + 10));
        }
        return retval;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("Dataskillp", this.entityData.get(DATA_skillp));
		compound.putInt("Dataduration", this.entityData.get(DATA_duration));
		compound.putBoolean("Datashelled", this.entityData.get(DATA_shelled));
		compound.putInt("Dataidle_time", this.entityData.get(DATA_idle_time));
		compound.putBoolean("GuardSummoned", summoned);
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
		if (compound.contains("Datashelled"))
			this.entityData.set(DATA_shelled, compound.getBoolean("Datashelled"));
		if (compound.contains("Dataidle_time"))
			this.entityData.set(DATA_idle_time, compound.getInt("Dataidle_time"));
		if (compound.contains("GuardSummoned"))
			this.summoned = compound.getBoolean("GuardSummoned");
	}

	private boolean summoned = false;
	@Override
	public void tick(){
		super.tick();
		if (!summoned && this.getHealth() <= this.getMaxHealth() * 0.5){
			summoned = true;
			OceanizedWitherEntity.spawnGuard(this.level(), this.getX(), this.getY(), this.getZ(), this);
		}
	}

	@Override
	protected float getSoundVolume() {
      return 3F;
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
            boolean shelled = false;
            double skillp = 0;
            double duration = 0;
            double idle = 0;
            if (isAlive()) {
                skillp = (Entity) this instanceof OceannizedWitheriaEntity _datEntI ? _datEntI.getEntityData().get(DATA_skillp) : 0;
                duration = (Entity) this instanceof OceannizedWitheriaEntity _datEntI ? _datEntI.getEntityData().get(DATA_duration) : 0;
                if (duration > 0) {
                    if ((Entity) this instanceof OceannizedWitheriaEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_duration, (int) (duration - 1));
                }
                if ((getDisplayName().getString()).equals(getType().getDescription().getString())) {
                    enemy = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                    idle = (Entity) this instanceof OceannizedWitheriaEntity _datEntI ? _datEntI.getEntityData().get(DATA_idle_time) : 0;
                    if (enemy == null || !enemy.isAlive()) {
                        if ((Entity) this instanceof OceannizedWitheriaEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_idle_time, (int) (idle + 1));
                    } else {
                        if ((Entity) this instanceof OceannizedWitheriaEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_idle_time, 0);
                    }
                }
                if (skillp > 0) {
                    if ((Entity) this instanceof OceannizedWitheriaEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_skillp, (int) (skillp - 1));
                } else {
                    if (!(enemy == null) && enemy.isAlive()) {
                        if ((Entity) this instanceof OceannizedWitheriaEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_duration, 65);
                        if ((Entity) this instanceof OceannizedWitheriaEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_skillp, 400);
                        if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 65, 0, false, false));
                        if (this instanceof OceannizedWitheriaEntity) {
                            ((OceannizedWitheriaEntity) this).setAnimation("animation.oceanzied_witheria.skill");
                        }
                        CaerulaArborMod.queueServerWork(20, () -> {
                            if (isAlive()) {
                                if (this == null)
                                    return;
                                new Object() {
                                    void timedLoop(int timedloopiterator, int timedlooptotal, int ticks) {
                                        angledWitheriaShoot(world, OceannizedWitheriaEntity.this, getYRot() + 12 * timedloopiterator);
                                        angledWitheriaShoot(world, OceannizedWitheriaEntity.this, getYRot() + 24 * timedloopiterator);
                                        angledWitheriaShoot(world, OceannizedWitheriaEntity.this, getYRot() + 36 * timedloopiterator);
                                        angledWitheriaShoot(world, OceannizedWitheriaEntity.this, getYRot() + 48 * timedloopiterator);
                                        final int tick2 = ticks;
                                        CaerulaArborMod.queueServerWork(tick2, () -> {
                                            if (timedlooptotal > timedloopiterator + 1) {
                                                timedLoop(timedloopiterator + 1, timedlooptotal, tick2);
                                            }
                                        });
                                    }
                                }.timedLoop(0, 15, 1);
                            }
                        });
                        CaerulaArborMod.queueServerWork(27, () -> {
                            if (isAlive()) {
                                purchaseEnemy(this);
                                witheriaSweep(world, this, -2, 0.75);
                            }
                        });
                        CaerulaArborMod.queueServerWork(30, () -> {
                            if (isAlive()) {
                                purchaseEnemy(this);
                                if (this != null) {
                                    Entity enemy1 = null;
                                    Entity otherOne = null;
                                    Entity otherTwo = null;
                                    if (((Entity) this instanceof OceannizedWitheriaEntity _datEntI ? _datEntI.getEntityData().get(DATA_duration) : 0) <= 0) {
                                        enemy1 = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                                        if (enemy1 != null && enemy1.isAlive()) {
                                            shootWitheriaTo(world, this, enemy1);
                                            otherOne = GetNearestEnemyProcedure.execute(world, x, y, z, enemy1, enemy1, this);
                                            if (otherOne == null || !otherOne.isAlive()) {
                                                otherOne = enemy1;
                                            }
                                            shootWitheriaTo(world, this, otherOne);
                                            otherTwo = GetNearestEnemyProcedure.execute(world, x, y, z, enemy1, otherOne, this);
                                            if (otherTwo == null || !otherTwo.isAlive()) {
                                                otherTwo = enemy1;
                                            }
                                            shootWitheriaTo(world, this, otherTwo);
                                        }
                                    }
                                }
                                witheriaSweep(world, this, -2, 0.75);
                            }
                        });
                        CaerulaArborMod.queueServerWork(48, () -> {
                            if (isAlive()) {
                                purchaseEnemy(this);
                                witheriaSweep(world, this, 0, 1.5);
                            }
                        });
                    }
                }
                if (tickCount % 10 == 0) {
                    WitheriaDestoryBlockProcedure.execute(world, x, y, z);
                }
                if (tickCount % 20 == 0) {
                    if ((Entity) this instanceof LivingEntity _entity)
                        _entity.removeEffect(MobEffects.WITHER);
                    if ((Entity) this instanceof LivingEntity _entity)
                        _entity.removeEffect(CaerulaArborModMobEffects.DIZZY.get());
                    final Vec3 _center = new Vec3(x, y, z);
                    List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(64 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                    for (Entity entityiterator : _entfound) {
                        if (entityiterator instanceof LivingEntity _livEnt31 && _livEnt31.hasEffect(MobEffects.WITHER) && entityiterator.isAlive()) {
                            entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ocean_wither"))), this),
                                    (float) (((Entity) this instanceof LivingEntity _livingEntity33 && _livingEntity33.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity33.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * 0.75));
                            if (world instanceof ServerLevel _level)
                                _level.sendParticles(ParticleTypes.DRIPPING_OBSIDIAN_TEAR, (entityiterator.getX()), (entityiterator.getY() + 1), (entityiterator.getZ()), 16, 1, 1, 1, 0.1);
                        }
                    }
                }
                if (tickCount % 40 == 0) {
                    final Vec3 _center = new Vec3(x, y, z);
                    List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(72 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                    for (Entity entityiterator : _entfound) {
                        if (entityiterator instanceof WitherSkull && GetSpeedProcedure.execute(entityiterator) < 0.15) {
                            if (!entityiterator.level().isClientSide())
                                entityiterator.discard();
                        }
                    }
                }
                if (GetSpeedProcedure.execute(this) > ((Entity) this instanceof LivingEntity _livingEntity45 && _livingEntity45.getAttributes().hasAttribute(Attributes.MOVEMENT_SPEED) ? _livingEntity45.getAttribute(Attributes.MOVEMENT_SPEED).getValue() : 0)) {
                    setDeltaMovement(new Vec3(0, 0, 0));
                }
                shelled = (Entity) this instanceof OceannizedWitheriaEntity _datEntL47 && _datEntL47.getEntityData().get(DATA_shelled);
                if (((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) < ((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 0.5 && !shelled) {
                    if ((Entity) this instanceof LivingEntity _livingEntity51 && _livingEntity51.getAttributes().hasAttribute(Attributes.ARMOR))
                        _livingEntity51.getAttribute(Attributes.ARMOR)
                                .setBaseValue((((Entity) this instanceof LivingEntity _livingEntity50 && _livingEntity50.getAttributes().hasAttribute(Attributes.ARMOR) ? _livingEntity50.getAttribute(Attributes.ARMOR).getBaseValue() : 0) * 1.5));
                    if ((Entity) this instanceof LivingEntity _livingEntity53 && _livingEntity53.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE))
                        _livingEntity53.getAttribute(Attributes.ATTACK_DAMAGE)
                                .setBaseValue((((Entity) this instanceof LivingEntity _livingEntity52 && _livingEntity52.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity52.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() : 0) * 1.5));
                    if ((Entity) this instanceof LivingEntity _livingEntity55 && _livingEntity55.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get()))
                        _livingEntity55.getAttribute(BabelAttributes.DEFENSE.get())
                                .setBaseValue((((Entity) this instanceof LivingEntity _livingEntity54 && _livingEntity54.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())
                                        ? _livingEntity54.getAttribute(BabelAttributes.DEFENSE.get()).getBaseValue()
                                        : 0) * 1.5));
                    if ((Entity) this instanceof OceannizedWitheriaEntity animatable)
                        animatable.setTexture("oceanized_witheria_anger");
                    if ((Entity) this instanceof OceannizedWitheriaEntity _datEntSetL)
                        _datEntSetL.getEntityData().set(DATA_shelled, true);
                }
                if (idle > 1800) {
                    if ((Entity) this instanceof OceannizedWitheriaEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_skillp, 1800);
                    if ((Entity) this instanceof OceannizedWitheriaEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_duration, 1800);
                    if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
                        _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 999, 9, false, false));
                    if (this instanceof OceannizedWitheriaEntity) {
                        ((OceannizedWitheriaEntity) this).setAnimation("animation.oceanzied_witheria.byebye");
                    }
                    CaerulaArborMod.queueServerWork(100, () -> {
                        if (!level().isClientSide())
                            discard();
                    });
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
	public boolean isPushable() {
		return false;
	}

	@Override
	protected void doPush(Entity entityIn) {
	}

	@Override
	protected void pushEntities() {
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

	@Override
	protected void checkFallDamage(double y, boolean onGroundIn, BlockState state, BlockPos pos) {
	}

	@Override
	public void setNoGravity(boolean ignored) {
		super.setNoGravity(true);
	}

	public void aiStep() {
		super.aiStep();
		this.setNoGravity(true);
	}

	public static void init() {
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.45);
		builder = builder.add(Attributes.MAX_HEALTH, 400);
		builder = builder.add(Attributes.ARMOR, 15);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 24);
		builder = builder.add(Attributes.FOLLOW_RANGE, 48);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 10);
		builder = builder.add(Attributes.FLYING_SPEED, 0.45);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.animationprocedure.equals("empty")) {
			if (this.isDeadOrDying()) {
				return event.setAndContinue(RawAnimation.begin().thenPlay("animation.oceanzied_witheria.die"));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.oceanzied_witheria.idle"));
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
		if (this.swinging && this.lastSwing + 19L <= level().getGameTime()) {
			this.swinging = false;
		}
		if (this.swinging && event.getController().getAnimationState() == AnimationController.State.STOPPED) {
			event.getController().forceAnimationReset();
			if (this.level().getRandom().nextDouble() < 0.5)
				return event.setAndContinue(RawAnimation.begin().thenPlay("animation.oceanzied_witheria.attack_1"));
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.oceanzied_witheria.attack"));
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
		if (this.deathTime == 60) {
			this.remove(OceannizedWitheriaEntity.RemovalReason.KILLED);
			this.dropExperience();
			DropMoistStarProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this);
		}
	}

	@Override
	public void remove(RemovalReason pReason){
		if(this.getEntityData().get(DATA_duration) > 999) super.remove(pReason);
		if(this.level().getDifficulty() != Difficulty.PEACEFUL && pReason == RemovalReason.DISCARDED){
			this.hurt(
				new DamageSource(
					this.level().registryAccess().
					registryOrThrow(Registries.DAMAGE_TYPE).
					getHolderOrThrow(
						ResourceKey.create(
							Registries.DAMAGE_TYPE, 
							new ResourceLocation("caerula_arbor_reunite:oceankiller_damage")
						)
					)
				),
				20
			);
			return;
		}
		super.remove(pReason);
	}

	@Override
    public void setHealth(float pHealth){
    	float hlth = this.getHealth();
    	float mhlth = this.getMaxHealth();
        if(this.hasEffect(CaerulaArborModMobEffects.INVULNERABLE.get()) && pHealth < hlth) return;
        float reduction = hlth - pHealth;
        super.setHealth(reduction >= mhlth * 0.35f ? hlth - mhlth * 0.35f : hlth - reduction);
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

	private static void angledWitheriaShoot(LevelAccessor world, Entity entity, double angle) {
		if (entity == null)
			return;
		double dist = 0;
		dist = Mth.nextDouble(RandomSource.create(), 1.25, 5);
		ShootWitherSkullProcedure.execute(world, entity, 0.1, Math.cos(Math.toRadians(angle + 90)), Mth.nextDouble(RandomSource.create(), -0.5, 0.5), Math.sin(Math.toRadians(angle + 90)), 5, 0.35,
				entity.getX() + dist * Math.cos(Math.toRadians(angle)), entity.getY() + Mth.nextDouble(RandomSource.create(), 1.25, 4.25), entity.getZ() + dist * Math.sin(Math.toRadians(angle)));
	}
	private static void purchaseEnemy(Entity entity) {
		if (entity == null)
			return;
		Entity enemy = null;
		enemy = entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
		if (!(enemy == null) && enemy.isAlive()) {
			if (entity.distanceTo(enemy) > 4) {
                Entity _ent = entity;
                _ent.teleportTo((enemy.getX()), (enemy.getY()), (enemy.getZ()));
            }
		}
	}
	private static void shootWitheriaTo(LevelAccessor world, Entity from, Entity tgt) {
		if (from == null || tgt == null)
			return;
		double vx = 0;
		double vy = 0;
		double vz = 0;
		vx = tgt.getX() - from.getX();
		vy = (tgt.getY() + tgt.getBbHeight() * 0.5) - (from.getY() + 1.5);
		vz = tgt.getZ() - from.getZ();
		ShootWitherSkullProcedure.execute(world, from, 0.1, vx, vy, vz, 1, Mth.nextDouble(RandomSource.create(), 0.42, 0.56), from.getX(), from.getY() + 1.5, from.getZ());
	}

	private static void witheriaSweep(LevelAccessor world, Entity obj, double cosine, double rate) {
		if (obj == null)
			return;
        double damage;
        final Vec3 _center = new Vec3((obj.getX()), (obj.getY()), (obj.getZ()));
        List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(8 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
        for (Entity entityiterator : _entfound) {
            if (!(entityiterator instanceof LivingEntity)) {
                continue;
            }
            if (entityiterator == obj) {
                continue;
            }
            if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
                if (!(entityiterator == (obj instanceof Mob _mobEnt ? (Entity) _mobEnt.getTarget() : null))) {
                    continue;
                }
            }
            if ((entityiterator != null ? obj.distanceTo(entityiterator) : -1) <= 4 && (GetEntityCosineProcedure.execute(obj, entityiterator) >= cosine || entityiterator == (obj instanceof Mob _mobEnt ? (Entity) _mobEnt.getTarget() : null))) {
                damage = (obj instanceof LivingEntity _livingEntity11 && _livingEntity11.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity11.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * rate;
                if (entityiterator instanceof LivingEntity _entity && !_entity.level().isClientSide())
                    _entity.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
                entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ocean_wither"))), obj),
                        (float) damage);
            }
        }
        if (world instanceof Level _level) {
			if (!_level.isClientSide()) {
				_level.playSound(null, BlockPos.containing(obj.getX(), obj.getY(), obj.getZ()), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:wither_scythe_pre")), SoundSource.HOSTILE, 12, 1);
			} else {
				_level.playLocalSound((obj.getX()), (obj.getY()), (obj.getZ()), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:wither_scythe_pre")), SoundSource.HOSTILE, 12, 1, false);
			}
		}
	}
}
