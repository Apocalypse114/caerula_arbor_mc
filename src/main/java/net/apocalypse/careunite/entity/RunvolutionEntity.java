
package net.apocalypse.careunite.entity;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.init.*;
import net.apocalypse.careunite.procedures.DedonateTrialProcedure;
import net.apocalypse.careunite.procedures.EmrelySyncTeamProcedure;
import net.apocalypse.careunite.procedures.GetHealthPercProcedure;
import net.apocalypse.careunite.procedures.GetSeabornNumProcedure;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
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

public class RunvolutionEntity extends Monster implements RangedAttackMob, GeoEntity {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(RunvolutionEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(RunvolutionEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(RunvolutionEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_SKILL_P = SynchedEntityData.defineId(RunvolutionEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_DURATION = SynchedEntityData.defineId(RunvolutionEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	private int coolDownTime = 0;
	private int PHASE = 0;
	private int reviveTick = 0;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}
	private final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(), ServerBossEvent.BossBarColor.RED, ServerBossEvent.BossBarOverlay.PROGRESS);

	public RunvolutionEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.RUNVOLUTION.get(), world);
	}

	public RunvolutionEntity(EntityType<RunvolutionEntity> type, Level world) {
		super(type, world);
		xpReward = 24;
		setNoAi(false);
		setMaxUpStep(1f);
		setPersistenceRequired();
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "runvolution");
		this.entityData.define(DATA_SKILL_P, 400);
		this.entityData.define(DATA_DURATION, 40);
	}

	public void setTexture(String texture) {
		this.entityData.set(TEXTURE, texture);
	}

	public String getTexture() {
		return this.entityData.get(TEXTURE);
	}

	@Override
	protected float getStandingEyeHeight(Pose poseIn, EntityDimensions sizeIn) {
		return 4F;
	}

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, IronGolem.class, true, false));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, SnowGolem.class, true, false));
		this.targetSelector.addGoal(4, new NearestAttackableTargetGoal(this, Villager.class, true, false));
		this.targetSelector.addGoal(5, new NearestAttackableTargetGoal(this, Illusioner.class, true, false));
		this.targetSelector.addGoal(6, new NearestAttackableTargetGoal(this, Pillager.class, true, false));
		this.targetSelector.addGoal(7, new NearestAttackableTargetGoal(this, Vindicator.class, true, false));
		this.targetSelector.addGoal(8, new NearestAttackableTargetGoal(this, Witch.class, true, false));
		this.targetSelector.addGoal(9, new NearestAttackableTargetGoal(this, Piglin.class, true, false));
		this.targetSelector.addGoal(10, new NearestAttackableTargetGoal(this, PiglinBrute.class, true, false));
		this.targetSelector.addGoal(11, new NearestAttackableTargetGoal(this, ZombifiedPiglin.class, true, false));
		this.targetSelector.addGoal(12, new RunFishEntity.AttackPlayerGoal(this));
		this.goalSelector.addGoal(13, new RandomLookAroundGoal(this) {
			@Override
			public boolean canUse() {
				double x = RunvolutionEntity.this.getX();
				double y = RunvolutionEntity.this.getY();
				double z = RunvolutionEntity.this.getZ();
				Entity entity = RunvolutionEntity.this;
				Level world = RunvolutionEntity.this.level();
				return super.canUse() && isRunvolutionDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = RunvolutionEntity.this.getX();
				double y = RunvolutionEntity.this.getY();
				double z = RunvolutionEntity.this.getZ();
				Entity entity = RunvolutionEntity.this;
				Level world = RunvolutionEntity.this.level();
				return super.canContinueToUse() && isRunvolutionDurative(entity);
			}
		});
		this.goalSelector.addGoal(1, new RunvolutionEntity.RangedAttackGoal(this, 1.25, 60, 10f) {
			@Override
			public boolean canContinueToUse() {
				return this.canUse();
			}
		});
	}

	public class RangedAttackGoal extends Goal {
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
			LivingEntity livingentity = this.mob.getTarget();
			if (livingentity != null && livingentity.isAlive()) {
				this.target = livingentity;
				return isRunvolutionDurative(this.mob);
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
			((RunvolutionEntity) rangedAttackMob).entityData.set(SHOOT, false);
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
					((RunvolutionEntity) rangedAttackMob).entityData.set(SHOOT, false);
					return;
				}
				((RunvolutionEntity) rangedAttackMob).entityData.set(SHOOT, true);
				float f = (float) Math.sqrt(d0) / this.attackRadius;
				float f1 = Mth.clamp(f, 0.1F, 1.0F);
				this.rangedAttackMob.performRangedAttack(this.target, f1);
				this.attackTime = Mth.floor(f * (float) (this.attackIntervalMax - this.attackIntervalMin) + (float) this.attackIntervalMin);
			} else if (this.attackTime < 0) {
				this.attackTime = Mth.floor(Mth.lerp(Math.sqrt(d0) / (double) this.attackRadius, this.attackIntervalMin, this.attackIntervalMax));
			} else
				((RunvolutionEntity) rangedAttackMob).entityData.set(SHOOT, false);
		}
	}

	@Override
	public MobType getMobType() {
		return MobType.WATER;
	}

	public int getPhase(){
		return this.PHASE;
	}

	@Override
	public boolean removeWhenFarAway(double distanceToClosestPlayer) {
		return false;
	}

	@Override
	public double getPassengersRidingOffset() {
		return super.getPassengersRidingOffset() + 1;
	}

	public static final ResourceLocation HURT = new ResourceLocation("caerula_arbor_reunite:runvolution_hurt");
	public static final ResourceLocation DIE = new ResourceLocation("caerula_arbor_reunite:runvolution_die");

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
		if (reviveTick > 0) return false;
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
		if (PHASE <= 0){
			boolean isHigh = this.getHealth() > this.getMaxHealth() * 0.5f;
			if (
				(isHigh && source.isIndirect())
				|| (!isHigh && !source.isIndirect())
				) return super.hurt(source, amount * 0.1f);
			return super.hurt(source, amount);
		}
		if (source.is(DamageTypeTags.BYPASSES_EFFECTS) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
			return super.hurt(source, amount);
		return super.hurt(source, amount * 0.1f);
	}

	@Override
	public void setHealth(float pHealth){
		float h = this.getHealth(), mh = this.getMaxHealth();
		if (h > mh*0.5f && coolDownTime <= 0 && pHealth < h){
			super.setHealth(Math.max(pHealth, mh * 0.5f));
			coolDownTime = 20;
		} else if (pHealth <= 0 && PHASE <= 0 && !this.level().isClientSide()){
			this.PHASE = 1;
			reviveTick = 100;
			this.entityData.set(DATA_DURATION, 100);
			super.setHealth(1);
		} else {
			super.setHealth(pHealth);
		}
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
        if (this != null) {
            if (this instanceof RunvolutionEntity) {
                ((RunvolutionEntity) this).setAnimation("animation.runvolution.merge");
            }
        }
        return retval;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("DataSKILL_P", this.entityData.get(DATA_SKILL_P));
		compound.putInt("DataDURATION", this.entityData.get(DATA_DURATION));
		compound.putInt("Phase", this.PHASE);
		compound.putInt("RevTick", this.reviveTick);

	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("DataSKILL_P"))
			this.entityData.set(DATA_SKILL_P, compound.getInt("DataSKILL_P"));
		if (compound.contains("DataDURATION"))
			this.entityData.set(DATA_DURATION, compound.getInt("DataDURATION"));
		if (compound.contains("Phase"))
			this.PHASE = compound.getInt("Phase");
		if (compound.contains("RevTick"))
			this.reviveTick = compound.getInt("RevTick");
	}

	@Override
	public void baseTick() {
		super.baseTick();
		if (coolDownTime > 0) coolDownTime --;
		if (reviveTick > 0){
			this.setHealth((float)Math.max(this.getMaxHealth() * (100 - reviveTick) * 0.003, 1));
			reviveTick --;
		}
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (this != null) {
            Entity enemy = null;
            double dura = 0;
            double sklp1 = 0;
            double deadTime = 0;
            deadTime = (Entity) this instanceof LivingEntity _livEnt ? _livEnt.deathTime : 0;
            if (deadTime == 20 || deadTime == 25 || deadTime == 30 || deadTime == 35) {
                if (deadTime == 35) {
                    DedonateTrialProcedure.execute(world, x, y, z);
                    world.setBlock(BlockPos.containing(x, y, z), Blocks.AIR.defaultBlockState(), 3);
                    if (world instanceof ServerLevel _level)
                        FallingBlockEntity.fall(_level, BlockPos.containing(x, y + 3, z), CaerulaArborModBlocks.RUNVOLUTION_SPAWN_BLOCK.get().defaultBlockState());
                }
                ItemStack drop = ItemStack.EMPTY;
                if (world.getLevelData().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
                    if (world instanceof ServerLevel _level1)
                        _level1.addFreshEntity(new ExperienceOrb(_level1, x, (y + 2), z, Mth.nextInt(RandomSource.create(), 24, 32)));
                    drop = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("bobsoriginiumdream:translationgrain"))).copy();
                    drop.setCount(Mth.nextInt(RandomSource.create(), 3, 6));
                    if (drop.getItem() == ItemStack.EMPTY.getItem()) {
                        drop = new ItemStack(CaerulaArborModItems.REDSTONE_INGOT.get()).copy();
                        drop.setCount(Mth.nextInt(RandomSource.create(), 2, 4));
                    }
                    if (world instanceof ServerLevel _level1) {
                        ItemEntity entityToSpawn = new ItemEntity(_level1, x, (y + 2), z, drop);
                        entityToSpawn.setPickUpDelay(10);
                        _level1.addFreshEntity(entityToSpawn);
                    }
                    drop = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("bobsoriginiumdream:translationtie"))).copy();
                    if (drop.getItem() == ItemStack.EMPTY.getItem()) {
                        drop = new ItemStack(CaerulaArborModItems.REDSTONE_INGOT.get()).copy();
                    }
                    drop.setCount(Mth.nextInt(RandomSource.create(), 2, 4));
                    if (world instanceof ServerLevel _level1) {
                        ItemEntity entityToSpawn = new ItemEntity(_level1, x, (y + 2), z, drop);
                        entityToSpawn.setPickUpDelay(10);
                        _level1.addFreshEntity(entityToSpawn);
                    }
                    drop = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("bobsoriginiumdream:translationhuge"))).copy();
                    if (drop.getItem() == ItemStack.EMPTY.getItem()) {
                        drop = new ItemStack(CaerulaArborModItems.CHITIN_INGOT.get()).copy();
                    }
                    drop.setCount(Mth.nextInt(RandomSource.create(), 1, 2));
                    if (world instanceof ServerLevel _level1) {
                        ItemEntity entityToSpawn = new ItemEntity(_level1, x, (y + 2), z, drop);
                        entityToSpawn.setPickUpDelay(10);
                        _level1.addFreshEntity(entityToSpawn);
                    }
                    drop = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("bobsoriginiumdream:oriparticle_1"))).copy();
                    if (drop.getItem() == ItemStack.EMPTY.getItem()) {
                        drop = new ItemStack(CaerulaArborModItems.REDSTONE_INGOT.get()).copy();
                    }
                    drop.setCount(Mth.nextInt(RandomSource.create(), 1, 4));
                    if (world instanceof ServerLevel _level1) {
                        ItemEntity entityToSpawn = new ItemEntity(_level1, x, (y + 2), z, drop);
                        entityToSpawn.setPickUpDelay(10);
                        _level1.addFreshEntity(entityToSpawn);
                    }
                    if (Math.random() < 0.33) {
                        drop = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("bobsoriginiumdream:orismithingtemplate"))).copy();
                        if (drop.getItem() == ItemStack.EMPTY.getItem()) {
                            drop = new ItemStack(Items.TIDE_ARMOR_TRIM_SMITHING_TEMPLATE).copy();
                        }
                        if (world instanceof ServerLevel _level1) {
                            ItemEntity entityToSpawn = new ItemEntity(_level1, x, (y + 2), z, drop);
                            entityToSpawn.setPickUpDelay(10);
                            _level1.addFreshEntity(entityToSpawn);
                        }
                    }
                }
                if (world instanceof ServerLevel _level)
                    _level.sendParticles(ParticleTypes.EXPLOSION, x, (y + 2.5), z, 3, 0.5, 1, 0.5, 0.1);
            }
            if (isAlive()) {
                if (tickCount % 3 == 0) {
                    if (this != null) {
                        double ang = 0;
                        invulnerableTime = 10;
                        ang = Mth.nextDouble(RandomSource.create(), 0, 6.283);
                        if (isRunvoltuionInPhase(this)) {
                            if (world instanceof ServerLevel _level)
                                _level.sendParticles(CaerulaArborModParticleTypes.SEORDS_ICON.get(), (x + 2 * Math.sin(ang)), (y + 2), (z + 2 * Math.cos(ang)), 1, 0.1, 2, 0.1, 0.2);
                            if (world instanceof ServerLevel _level)
                                _level.sendParticles(CaerulaArborModParticleTypes.BOW_ICON.get(), (x + 2 * Math.sin(ang)), (y + 2), (z + 2 * Math.cos(ang)), 1, 0.1, 2, 0.1, 0.2);
                        } else {
                            if (GetHealthPercProcedure.execute(this) <= 0.5) {
                                if (world instanceof ServerLevel _level)
                                    _level.sendParticles(CaerulaArborModParticleTypes.SEORDS_ICON.get(), (x + 2 * Math.sin(ang)), (y + 2), (z + 2 * Math.cos(ang)), 1, 0.1, 2, 0.1, 0.2);
                            } else {
                                if (world instanceof ServerLevel _level)
                                    _level.sendParticles(CaerulaArborModParticleTypes.BOW_ICON.get(), (x + 2 * Math.sin(ang)), (y + 2), (z + 2 * Math.cos(ang)), 1, 0.1, 2, 0.1, 0.2);
                            }
                        }
                    }
                }
                stopRiding();
                sklp1 = (Entity) this instanceof RunvolutionEntity _datEntI ? _datEntI.getEntityData().get(DATA_SKILL_P) : 0;
                dura = (Entity) this instanceof RunvolutionEntity _datEntI ? _datEntI.getEntityData().get(DATA_DURATION) : 0;
                enemy = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                if (dura > 0) {
                    if ((Entity) this instanceof RunvolutionEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_DURATION, (int) (dura - 1));
                }
                if (GetSeabornNumProcedure.execute(world, x, y, z) < (world.getLevelData().getGameRules().getInt(CaerulaArborModGameRules.CLONE_NUMBER_LIMIT)) * 3) {
                    if (isRunvoltuionInPhase(this) && tickCount % 40 == 15) {
                        runvolutionSummonR(world, this, x, y, z);
                    } else if (GetHealthPercProcedure.execute(this) <= 0.5 && tickCount % 60 == 45 || GetHealthPercProcedure.execute(this) > 0.5 && tickCount % 100 == 75) {
                        runvolutionSummonR(world, this, x, y, z);
                    }
                }
                if (sklp1 > 0) {
                    if ((Entity) this instanceof RunvolutionEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_SKILL_P, (int) (sklp1 - 1));
                } else if (dura <= 0) {
                    if (!(enemy == null) && enemy.isAlive()) {
                        if (this instanceof RunvolutionEntity) {
                            ((RunvolutionEntity) this).setAnimation("animation.runvolution.skill");
                        }
                        if (isRunvoltuionInPhase(this)) {
                            if ((Entity) this instanceof RunvolutionEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_SKILL_P, 140);
                            if (GetHealthPercProcedure.execute(this) > 0.05) {
                                LivingEntity _entity = (LivingEntity) this;
                                _entity.setHealth((float) (_entity.getMaxHealth() * (GetHealthPercProcedure.execute(this) - 0.05)));
                            }
                        } else if (GetHealthPercProcedure.execute(this) <= 0.5) {
                            if ((Entity) this instanceof RunvolutionEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_SKILL_P, 240);
                        } else {
                            if ((Entity) this instanceof RunvolutionEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_SKILL_P, 440);
                        }
                        if ((Entity) this instanceof RunvolutionEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_DURATION, 22);
                        dura = 22;
                        CaerulaArborMod.queueServerWork(10, () -> {
                            if (isAlive()) {
                                if (world instanceof Level _level) {
                                    if (!_level.isClientSide()) {
                                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:runvolution_release")), SoundSource.HOSTILE, 3, 1);
                                    } else {
                                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:runvolution_release")), SoundSource.HOSTILE, 3, 1, false);
                                    }
                                }
								for (int index0 = 0; index0 < 8; index0++) {
									if (!world.isEmptyBlock(BlockPos.containing(x, y - index0 - 1, z))) {
										if (world instanceof ServerLevel _level) {
											CaerulaArborModEntities.RUNVOLUTION_WAVE.get().spawn(_level, BlockPos.containing(x, y, z), MobSpawnType.MOB_SUMMONED);
										}
										return;
									}
								}
							}
                        });
                    }
                }
                boolean result = false;
                if (!(y < -64)) {
                    result = world.isEmptyBlock(BlockPos.containing(x, y - 1, z));
                }
                if (result) {
                    setDeltaMovement(new Vec3(0, (getDeltaMovement().y()), 0));
                } else {
                    setDeltaMovement(new Vec3(0, 0, 0));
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
	public void performRangedAttack(LivingEntity target, float flval) {
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        boolean shouldAttackTwo = this.getHealth() <= this.getMaxHealth() * 0.5;
        if (this == null || target == null)
            return;
        double dada = 0;
        Entity subTarget1 = null;
        Entity subtarget2 = null;
        Entity anotherTarget0 = null;
        Entity anothertarget1 = null;
        Entity anotherTarget2 = null;
        dada = (Entity) this instanceof LivingEntity _livingEntity0 && _livingEntity0.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity0.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0;
        linkDensePtcToEntity(world, x, y, z, target);
        if (world instanceof Level _level) {
            if (!_level.isClientSide()) {
                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:runvolution_attack")), SoundSource.HOSTILE, (float) 2.5,
                        (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
            } else {
                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:runvolution_attack")), SoundSource.HOSTILE, (float) 2.5, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
            }
        }
        target.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:runvolution_attack"))), this), (float) dada);
        subTarget1 = findRunvolutionEnemy(world, this, target, target, target);
        if (!(subTarget1 == null)) {
            linkDensePtcToEntity(world, target.getX(), (target.getY() + target.getBbHeight() * 0.5) - 4, target.getZ(), subTarget1);
            subTarget1.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:runvolution_attack"))), this),
                    (float) (dada * 0.9));
            subtarget2 = findRunvolutionEnemy(world, this, target, subTarget1, subTarget1);
            if (!(subtarget2 == null)) {
                linkDensePtcToEntity(world, subTarget1.getX(), (subTarget1.getY() + subTarget1.getBbHeight() * 0.5) - 4, subTarget1.getZ(), subtarget2);
                subtarget2.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:runvolution_attack"))), this),
                        (float) (dada * 0.81));
            }
        }
        if (shouldAttackTwo) {
Entity result = null;
if (this != null && target != null && target != null && this != null) {
Entity enemy = null;
double d = 0;
final Vec3 _center = new Vec3((getX()), (getY()), (getZ()));
List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(48 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
for (Entity entityiterator : _entfound) {
if (!(entityiterator instanceof LivingEntity)) {
continue;
}
if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
if (!((entityiterator instanceof Mob _mobEnt ? (Entity) _mobEnt.getTarget() : null) == this)) {
continue;
}
}
d = distanceTo(entityiterator);
if (d <= 24) {
if (entityiterator == this) {
continue;
}
if (entityiterator == target) {
continue;
}
if (entityiterator == target) {
continue;
}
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
}.checkGamemode(entityiterator)) {
continue;
}
enemy = entityiterator;
}
}
result = enemy;
}
anotherTarget0 = result;
            if (!(anotherTarget0 == null)) {
                linkDensePtcToEntity(world, x, y, z, anotherTarget0);
                anotherTarget0.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:runvolution_attack"))), this),
                        (float) (dada * 1));
                anothertarget1 = findRunvolutionEnemy(world, this, anotherTarget0, anotherTarget0, anotherTarget0);
                if (!(anothertarget1 == null)) {
                    linkDensePtcToEntity(world, anotherTarget0.getX(), (anotherTarget0.getY() + anotherTarget0.getBbHeight() * 0.5) - 4, anotherTarget0.getZ(), anothertarget1);
                    anothertarget1.hurt(
                            new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:runvolution_attack"))), this),
                            (float) (dada * 0.9));
                    anotherTarget2 = findRunvolutionEnemy(world, this, anotherTarget0, anothertarget1, anothertarget1);
                    if (!(anotherTarget2 == null)) {
                        linkDensePtcToEntity(world, anothertarget1.getX(), (anothertarget1.getY() + anothertarget1.getBbHeight() * 0.5) - 4, anothertarget1.getZ(), anotherTarget2);
                        anotherTarget2.hurt(
                                new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:runvolution_attack"))), this),
                                (float) (dada * 0.81));
                    }
                }
            }
        }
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

	public static void init() {
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0);
		builder = builder.add(Attributes.MAX_HEALTH, 450);
		builder = builder.add(Attributes.ARMOR, 5);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 7);
		builder = builder.add(Attributes.FOLLOW_RANGE, 24);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 10);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.isDeadOrDying()) {
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.runvolution.die"));
		}
		if (this.animationprocedure.equals("empty")) {
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.runvolution.idle"));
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
		if (this.deathTime == 40) {
			this.remove(RunvolutionEntity.RemovalReason.KILLED);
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
		data.add(new AnimationController<>(this, "procedure", 0, this::procedurePredicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}

	private static boolean isRunvoltuionInPhase(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof RunvolutionEntity r) ? r.getPhase() > 0: false;
	}
	private static boolean isRunvolutionDurative(Entity entity) {
		if (entity == null)
			return false;
		if (!entity.isAlive()) {
			return false;
		}
		return (entity instanceof RunvolutionEntity _datEntI ? _datEntI.getEntityData().get(RunvolutionEntity.DATA_DURATION) : 0) <= 0;
	}
	private static void linkDensePtcToEntity(LevelAccessor world, double x, double y, double z, Entity tgt) {
		if (tgt == null)
			return;
        double vx = 0;
        double vy = 0;
        double vz = 0;
        double size = 0;
        vx = tgt.getX() - x;
        vy = tgt.getY() + tgt.getBbHeight() * 0.5 - (y + 4);
        vz = tgt.getZ() - z;
        size = Math.max(Math.min(Math.round(Math.sqrt(Math.pow(vx, 2) + Math.pow(vy, 2) + Math.pow(vz, 2))), 32), 1);
        for (int index0 = 0; index0 < (int) (3 * size); index0++) {
            if (world instanceof ServerLevel _level)
                _level.sendParticles(CaerulaArborModParticleTypes.EDERMAN_PTC.get(), (x + (vx / size) * index0 * 0.33), (y + 4 + (vy / size) * index0 * 0.33), (z + (vz / size) * index0 * 0.33), 1, 0, 0, 0, 0.01);
        }
    }

	private static Entity findRunvolutionEnemy(LevelAccessor world, Entity entity, Entity exception0, Entity exception1, Entity obj) {
		if (entity == null || exception0 == null || exception1 == null || obj == null)
			return null;
		Entity enemy = null;
		double d = 0;
        final Vec3 _center = new Vec3((obj.getX()), (obj.getY()), (obj.getZ()));
        List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(12 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
        for (Entity entityiterator : _entfound) {
            if (!(entityiterator instanceof LivingEntity)) {
                continue;
            }
            if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
                if (!((entityiterator instanceof Mob _mobEnt ? (Entity) _mobEnt.getTarget() : null) == entity)) {
                    continue;
                }
            }
            d = obj.distanceTo(entityiterator);
            if (d <= 6) {
                if (entityiterator == obj) {
                    continue;
                }
                if (entityiterator == exception0) {
                    continue;
                }
                if (entityiterator == exception1) {
                    continue;
                }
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
                }.checkGamemode(entityiterator)) {
                    continue;
                }
                enemy = entityiterator;
            }
        }
        return enemy;
	}
	private static void runvolutionSummonR(LevelAccessor world, Entity entity, double xx, double yy, double zz) {
		if (entity == null)
			return;
		double rand = 0;
		rand = world.getRandom().nextDouble();
		if (GetHealthPercProcedure.execute(entity) <= 0.5) {
			rand *= 1.5;
		}
		EntityType<?> type = null;
		if (world instanceof ServerLevel _level) {
			if (rand < 0.5) {
				type = CaerulaArborModEntities.TIDUTANT_EXCRESCENCE.get();
			} else if (rand < 0.75) {
				type = CaerulaArborModEntities.RUN_FISH.get();
			} else if (rand < 1) {
				type = CaerulaArborModEntities.SLIDER_FISH.get();
			} else if (rand < 1.25) {
				type = CaerulaArborModEntities.TIDUTANT_ROCK_SPIDER.get();
			} else if (rand < 1.35) {
				type = CaerulaArborModEntities.OCEANIZED_VILLAGER.get();
			} else if (rand <= 1.5) {
				type = CaerulaArborModEntities.OCEANIZED_FOX.get();
			}
			if (type != null){
				Entity entityToSapwn = type.spawn(_level, BlockPos.containing(xx, yy, zz), MobSpawnType.MOB_SUMMONED);
				if (entityToSapwn != null) {
					entityToSapwn.setYRot(world.getRandom().nextFloat() * 360F);
					EmrelySyncTeamProcedure.execute(entity, entityToSapwn);
					entityToSapwn.push((Mth.nextDouble(world.getRandom(), -0.25, 0.25)), 0, (Mth.nextDouble(world.getRandom(), -0.25, 0.25)));
				}
			}
		}
	}
}
