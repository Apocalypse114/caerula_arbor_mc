
package net.apocalypse.careunite.entity;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.init.CaerulaArborModSounds;
import net.apocalypse.careunite.procedures.EmrelySyncTeamProcedure;
import net.apocalypse.careunite.procedures.ShieldBreakProcedure;
import net.apocalypse.careunite.procedures.ThirsterRimedParticleProcedure;
import net.minecraft.client.Minecraft;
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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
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

public class PromotedElderGuardianEntity extends Monster implements RangedAttackMob, GeoEntity {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(PromotedElderGuardianEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(PromotedElderGuardianEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(PromotedElderGuardianEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_LOCK_TICK = SynchedEntityData.defineId(PromotedElderGuardianEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_DURATION = SynchedEntityData.defineId(PromotedElderGuardianEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_SKILL_P = SynchedEntityData.defineId(PromotedElderGuardianEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_TARGET_ID = SynchedEntityData.defineId(PromotedElderGuardianEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_EXTRA_EYE = SynchedEntityData.defineId(PromotedElderGuardianEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}
	private final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(), ServerBossEvent.BossBarColor.BLUE, ServerBossEvent.BossBarOverlay.PROGRESS);

	public PromotedElderGuardianEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.PROMOTED_ELDER_GUARDIAN.get(), world);
	}

	public PromotedElderGuardianEntity(EntityType<PromotedElderGuardianEntity> type, Level world) {
		super(type, world);
		xpReward = 99;
		setNoAi(false);
		setMaxUpStep(0.6f);
		setPersistenceRequired();
		this.moveControl = new FlyingMoveControl(this, 10, true);
	}

	public Entity getClientTarget(){
		return this.level().getEntity(entityData.get(DATA_TARGET_ID));
	}
	public int getLockTick(){
		return this.entityData.get(DATA_LOCK_TICK);
	}
	public boolean shouldEyeBlink(int index){
		return clientEyeBlinkTick[index] > 0;
	}
	public int getExtraEye(){return entityData.get(DATA_EXTRA_EYE);}


	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "promoted_elder_guardian");
		this.entityData.define(DATA_LOCK_TICK, 0);
		this.entityData.define(DATA_DURATION, 0);
		this.entityData.define(DATA_SKILL_P, 120);
		this.entityData.define(DATA_TARGET_ID, 0);
		this.entityData.define(DATA_EXTRA_EYE, 0);
	}

	public void setTexture(String texture) {
		this.entityData.set(TEXTURE, texture);
	}

	public String getTexture() {
		return this.entityData.get(TEXTURE);
	}

	@Override
	protected float getStandingEyeHeight(Pose poseIn, EntityDimensions sizeIn) {
		return 1F;
	}

	@Override
	public EntityDimensions getDimensions(Pose p_33597_) {
		return super.getDimensions(p_33597_).scale(1.125f);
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
		this.goalSelector.addGoal(1, new RandomStrollGoal(this, 1));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, IronGolem.class, true, false));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Squid.class, true, false));
		this.targetSelector.addGoal(4, new NearestAttackableTargetGoal(this, GlowSquid.class, true, false));
		this.targetSelector.addGoal(5, new HurtByTargetGoal(this));
		this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
		this.goalSelector.addGoal(1, new PromotedElderGuardianEntity.RangedAttackGoal(this, 1.25, 60, 72f) {
			@Override
			public boolean canContinueToUse() {
				return this.canUse();
			}
		});
	}

	public class RangedAttackGoal extends Goal {
		private final PromotedElderGuardianEntity mob;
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

		public RangedAttackGoal(PromotedElderGuardianEntity p_25768_, double p_25769_, int p_25770_, float p_25771_) {
			this(p_25768_, p_25769_, p_25770_, p_25770_, p_25771_);
		}

		public RangedAttackGoal(PromotedElderGuardianEntity p_25773_, double p_25774_, int p_25775_, int p_25776_, float p_25777_) {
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
				return mob.getEntityData().get(DATA_DURATION) <= 0;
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
			((PromotedElderGuardianEntity) rangedAttackMob).entityData.set(SHOOT, false);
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
					((PromotedElderGuardianEntity) rangedAttackMob).entityData.set(SHOOT, false);
					return;
				}
				((PromotedElderGuardianEntity) rangedAttackMob).entityData.set(SHOOT, true);
				float f = (float) Math.sqrt(d0) / this.attackRadius;
				float f1 = Mth.clamp(f, 0.1F, 1.0F);
				this.rangedAttackMob.performRangedAttack(this.target, f1);
				this.attackTime = Mth.floor(f * (float) (this.attackIntervalMax - this.attackIntervalMin) + (float) this.attackIntervalMin);
			} else if (this.attackTime < 0) {
				this.attackTime = Mth.floor(Mth.lerp(Math.sqrt(d0) / (double) this.attackRadius, this.attackIntervalMin, this.attackIntervalMax));
			} else
				((PromotedElderGuardianEntity) rangedAttackMob).entityData.set(SHOOT, false);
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

	@Override
	public SoundEvent getAmbientSound() {
		if (this.isInWater()) return CaerulaArborModSounds.SEABORN_MASSIVE_AMBIENT.get();
		return SoundEvents.ELDER_GUARDIAN_AMBIENT;
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		if (this.isInWater()) return CaerulaArborModSounds.SEABORN_MASSIVE_HURT.get();
		return SoundEvents.ELDER_GUARDIAN_HURT;
	}

	@Override
	public SoundEvent getDeathSound() {
		if (this.isInWater()) return CaerulaArborModSounds.SEABORN_MASSIVE_DEATH.get();
		return SoundEvents.ELDER_GUARDIAN_DEATH;
	}

	@Override
	public boolean causeFallDamage(float l, float d, DamageSource source) {
		return false;
	}

	private int lastCounterTick = -1;
	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (source.is(DamageTypes.DROWN))
			return false;

		boolean flag = super.hurt(source, amount);
		if (!this.isDeadOrDying() && flag && this.tickCount > lastCounterTick){
			lastCounterTick = tickCount;
			Entity sourceEnt = source.getEntity();
			if (sourceEnt == this.getTarget()) amount *= 0.75f;
			if (sourceEnt != null && this.distanceToSqr(sourceEnt) <= 9){
				sourceEnt.hurt(this.level().damageSources().mobAttack(this),(float)this.getAttributeValue(Attributes.ATTACK_DAMAGE));
			}
		}
		return flag;

	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("DataLOCK_TICK", this.entityData.get(DATA_LOCK_TICK));
		compound.putInt("DataDURATION", this.entityData.get(DATA_DURATION));
		compound.putInt("DataSKILL_P", this.entityData.get(DATA_SKILL_P));
		compound.putInt("DataTARGET_ID", this.entityData.get(DATA_TARGET_ID));
		compound.putInt("DataEXTRA_EYE", this.entityData.get(DATA_EXTRA_EYE));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("DataLOCK_TICK"))
			this.entityData.set(DATA_LOCK_TICK, compound.getInt("DataLOCK_TICK"));
		if (compound.contains("DataDURATION"))
			this.entityData.set(DATA_DURATION, compound.getInt("DataDURATION"));
		if (compound.contains("DataSKILL_P"))
			this.entityData.set(DATA_SKILL_P, compound.getInt("DataSKILL_P"));
		if (compound.contains("DataTARGET_ID"))
			this.entityData.set(DATA_TARGET_ID, compound.getInt("DataTARGET_ID"));
		if (compound.contains("DataEXTRA_EYE"))
			this.entityData.set(DATA_EXTRA_EYE, compound.getInt("DataEXTRA_EYE"));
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
            double eye = 0;
            double damage = 0;
            double lockT = 0;
            double sklp = 0;
            double dura = 0;
            if (isAlive()) {
                lockT = (Entity) this instanceof PromotedElderGuardianEntity _datEntI ? _datEntI.getEntityData().get(DATA_LOCK_TICK) : 0;
                dura = (Entity) this instanceof PromotedElderGuardianEntity _datEntI ? _datEntI.getEntityData().get(DATA_DURATION) : 0;
                enemy = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                if (dura > 0) {
                    if ((Entity) this instanceof PromotedElderGuardianEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_DURATION, (int) (dura - 1));
                }
                if (lockT > 0) {
                    if ((Entity) this instanceof PromotedElderGuardianEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_LOCK_TICK, (int) (lockT - 1));
                    if (!(enemy == null) && enemy.isAlive()) {
                        lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3((enemy.getX()), (enemy.getY()), (enemy.getZ())));
                        if (lockT == 39) {
                            if (world instanceof Level _level) {
                                if (!_level.isClientSide()) {
                                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.guardian.attack")), SoundSource.HOSTILE, (float) 2.2,
                                            (float) Mth.nextDouble(RandomSource.create(), 0.85, 1.15));
                                } else {
                                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.guardian.attack")), SoundSource.HOSTILE, (float) 2.2, (float) Mth.nextDouble(RandomSource.create(), 0.85, 1.15), false);
                                }
                            }
                        }
                        eye = (Entity) this instanceof PromotedElderGuardianEntity _datEntI ? _datEntI.getEntityData().get(DATA_EXTRA_EYE) : 0;
                        LivingEntity _livingEntity15 = (LivingEntity) this;
                        damage = _livingEntity15.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity15.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0;
                        if (lockT == 10) {
                            if (enemy instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_KNOCKACK_RESISTANVCE.get(), 6, 9, false, false));
                            enemy.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ocean_magic"))), this),
                                    (float) (damage * 0.3));
                            enemy.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:general_seaborn_attack"))), this),
                                    (float) (damage * 0.7));
                            if (enemy instanceof LivingEntity _livEnt21 && _livEnt21.hasEffect(MobEffects.DIG_SLOWDOWN)) {
                                enemy.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ocean_real"))), this),
                                        (float) (damage * 0.25));
                            }
                            if (eye >= 4 && enemy instanceof Player) {
                                if (enemy instanceof Player _player) {
                                    _player.getCooldowns().addCooldown(_player.getMainHandItem().getItem(), 300);
                                }
                                if (enemy instanceof Player _player) {
                                    _player.getCooldowns().addCooldown(_player.getOffhandItem().getItem(), 300);
                                }
                                ShieldBreakProcedure.execute(world, x, y, z, enemy, 300);
                            }
                        }
                        for (int index0 = 0; index0 < (int) eye; index0++) {
                            if (lockT == 9 - index0) {
                                if (enemy instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                    _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_KNOCKACK_RESISTANVCE.get(), 6, 9, false, false));
                                enemy.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ocean_magic"))), this),
                                        (float) (damage * 0.15));
                                enemy.hurt(
                                        new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:general_seaborn_attack"))), this),
                                        (float) (damage * 0.35));
                                if (enemy instanceof LivingEntity _livEnt34 && _livEnt34.hasEffect(MobEffects.DIG_SLOWDOWN)) {
                                    enemy.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ocean_real"))), this),
                                            (float) (damage * 0.125));
                                }
                            }
                        }
                    }
                }
                sklp = (Entity) this instanceof PromotedElderGuardianEntity _datEntI ? _datEntI.getEntityData().get(DATA_SKILL_P) : 0;
                if (sklp > 0) {
                    if ((Entity) this instanceof PromotedElderGuardianEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_SKILL_P, (int) (sklp - 1));
                } else if (!(enemy == null) && enemy.isAlive()) {
                    if ((lockT > 20 || lockT <= 0) && distanceTo(enemy) <= 20) {
                        if (this instanceof PromotedElderGuardianEntity) {
                            ((PromotedElderGuardianEntity) this).setAnimation("skill");
                        }
                        if ((Entity) this instanceof PromotedElderGuardianEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_LOCK_TICK, 0);
                        if ((Entity) this instanceof PromotedElderGuardianEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_DURATION, 23);
                        if ((Entity) this instanceof PromotedElderGuardianEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_SKILL_P, 723);
                        CaerulaArborMod.queueServerWork(16, () -> {
                            if (this == null)
                                return;
                            Entity enemy1 = null;
                            new Object() {
                                void timedLoop(int timedloopiterator, int timedlooptotal, int ticks) {
                                    ThirsterRimedParticleProcedure.execute(world, x, y, z, timedloopiterator * 4);
                                    final int tick2 = ticks;
                                    CaerulaArborMod.queueServerWork(tick2, () -> {
                                        if (timedlooptotal > timedloopiterator + 1) {
                                            timedLoop(timedloopiterator + 1, timedlooptotal, tick2);
                                        }
                                    });
                                }
                            }.timedLoop(0, 5, 1);
                            if (world instanceof Level _level) {
                                if (!_level.isClientSide()) {
                                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.elder_guardian.curse")), SoundSource.HOSTILE, (float) 2.5, 1);
                                } else {
                                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.elder_guardian.curse")), SoundSource.HOSTILE, (float) 2.5, 1, false);
                                }
                            }
                            enemy1 = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                            double count = 0;
                            final Vec3 _center1 = new Vec3(x, y, z);
                            List<Entity> _entfound1 = world.getEntitiesOfClass(Entity.class, new AABB(_center1, _center1).inflate(32 / 2d), e1 -> true).stream().sorted(Comparator.comparingDouble(_entcnd1 -> _entcnd1.distanceToSqr(_center1))).toList();
                            for (Entity entityiterator1 : _entfound1) {
                                if (entityiterator1 instanceof PromotedGuardianEntity) {
                                    count = count + 1;
                                }
                            }
                            if (count < 15) {
                                if (this != null) {
                                    double r = 0;
                                    double d = 0;
                                    double tx = 0;
                                    double tz = 0;
                                    double ty = 0;
                                    for (int index0 = 0; index0 < 3; index0++) {
                                        r = Mth.nextDouble(RandomSource.create(), 0, 6.283);
                                        d = Mth.nextDouble(RandomSource.create(), 1.5, 3);
                                        tx = x + d * Math.cos(r);
                                        tz = z + d * Math.sin(r);
                                        if (world instanceof ServerLevel _level) {
                                            Entity entityToSpawn = CaerulaArborModEntities.PROMOTED_GUARDIAN.get().spawn(_level, BlockPos.containing(tx, y, tz), MobSpawnType.MOB_SUMMONED);
                                            if (entityToSpawn != null) {
                                                entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
                                                EmrelySyncTeamProcedure.execute(this, entityToSpawn);
                                            }
                                        }
                                    }
                                }
                            }
                            final Vec3 _center = new Vec3(x, y, z);
                            List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(40 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                            for (Entity entityiterator : _entfound) {
                                if (entityiterator instanceof ElderGuardian) {
                                    continue;
                                }
                                if (entityiterator instanceof PromotedElderGuardianEntity) {
                                    continue;
                                }
                                if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
                                    if (!(entityiterator == enemy1)) {
                                        continue;
                                    }
                                }
                                if (!(entityiterator instanceof LivingEntity)) {
                                    continue;
                                }
                                if (entityiterator instanceof Player) {
                                    if (new Object() {
                                        public boolean checkGamemode(Entity _ent) {
                                            if (_ent instanceof ServerPlayer _serverPlayer) {
                                                return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.CREATIVE;
                                            } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                                                return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null
                                                        && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.CREATIVE;
                                            }
                                            return false;
                                        }
                                    }.checkGamemode(entityiterator) || new Object() {
                                        public boolean checkGamemode(Entity _ent) {
                                            if (_ent instanceof ServerPlayer _serverPlayer) {
                                                return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.SPECTATOR;
                                            } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                                                return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null
                                                        && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.SPECTATOR;
                                            }
                                            return false;
                                        }
                                    }.checkGamemode(entityiterator)) {
                                        continue;
                                    }
                                }
                                if (distanceTo(entityiterator) < 20) {
                                    if (entityiterator instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                        _entity.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 600, 2, false, false));
                                    if (entityiterator instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                        _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.DEDUCT_ONE_SANITY.get(), 500, 1, false, false));
                                    if (entityiterator instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                        _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ROCK_BREAK.get(), 400, 0, false, false));
                                }
                            }
                        });
                    }
                }
            }
        }
        this.refreshDimensions();
	}

	public final int[] clientEyeBlinkTick = new int[]{0, 0, 0, 0, 0, 0, 0, 0};
	public final int[] clientEyeNextBlinkTick = new int[]{0, 0, 0, 0, 0, 0, 0, 0};

	@Override
	public void tick(){
		super.tick();
		if (this.level().isClientSide()){
			for (int i = 0; i< 8; i++){
				if (clientEyeBlinkTick[i] > 0) clientEyeBlinkTick[i] --;
				if (clientEyeNextBlinkTick[i] > 0) clientEyeNextBlinkTick[i] --;
				else {
					clientEyeNextBlinkTick[i] = Mth.nextInt(this.getRandom(), 20, 90);
					clientEyeBlinkTick[i] = 10;
				}
			}
		}
		LivingEntity target = this.getTarget();
		if (target != null && target.isAlive()){
			this.entityData.set(DATA_TARGET_ID, target.getId());
		}
	}

	@Override
	public void performRangedAttack(LivingEntity target, float flval) {
		this.entityData.set(DATA_LOCK_TICK, 40);
		this.entityData.set(DATA_EXTRA_EYE, Mth.nextInt(this.getRandom(), 0, 8));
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
		if (this.isDeadOrDying()) super.setNoGravity(ignored);
		else super.setNoGravity(true);
	}

	public void aiStep() {
		super.aiStep();
		if (!this.isDeadOrDying()) this.setNoGravity(true);
	}

	public static void init() {
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3);
		builder = builder.add(Attributes.MAX_HEALTH, 165);
		builder = builder.add(Attributes.ARMOR, 11);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 14);
		builder = builder.add(Attributes.FOLLOW_RANGE, 64);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1);
		builder = builder.add(Attributes.FLYING_SPEED, 0.3);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.isDeadOrDying()) {
			return event.setAndContinue(RawAnimation.begin().thenPlay("die"));
		}
		if (this.animationprocedure.equals("empty")) {
			return event.setAndContinue(RawAnimation.begin().thenLoop("idle"));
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
		this.setNoGravity(false);
		if (this.deathTime == 20) {
			this.remove(PromotedElderGuardianEntity.RemovalReason.KILLED);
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
		data.add(new AnimationController<>(this, "movement", 1, this::movementPredicate));
		data.add(new AnimationController<>(this, "procedure", 1, this::procedurePredicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}
}
