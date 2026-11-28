
package net.apocalypse.careunite.entity;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.core.EnemyTargets;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;
import net.apocalypse.careunite.procedures.*;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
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

public class IshmaelEntity extends TamableAnimal implements RangedAttackMob, GeoEntity {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(IshmaelEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(IshmaelEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(IshmaelEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_TARGET_ID = SynchedEntityData.defineId(IshmaelEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_DURATION = SynchedEntityData.defineId(IshmaelEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_SKILL_P = SynchedEntityData.defineId(IshmaelEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_CHARGE_P = SynchedEntityData.defineId(IshmaelEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_CHARGED_SPELL = SynchedEntityData.defineId(IshmaelEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_MAX_CHARGE_P = SynchedEntityData.defineId(IshmaelEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_BLINK_T = SynchedEntityData.defineId(IshmaelEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_BEAM_RENDER_T = SynchedEntityData.defineId(IshmaelEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_DX_1 = SynchedEntityData.defineId(IshmaelEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_DX_2 = SynchedEntityData.defineId(IshmaelEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_DX_3 = SynchedEntityData.defineId(IshmaelEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_DY_1 = SynchedEntityData.defineId(IshmaelEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_DY_2 = SynchedEntityData.defineId(IshmaelEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_DY_3 = SynchedEntityData.defineId(IshmaelEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_DZ_1 = SynchedEntityData.defineId(IshmaelEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_DZ_2 = SynchedEntityData.defineId(IshmaelEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_DZ_3 = SynchedEntityData.defineId(IshmaelEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}

	public IshmaelEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.ISHMAEL.get(), world);
	}

	public IshmaelEntity(EntityType<IshmaelEntity> type, Level world) {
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
		this.entityData.define(TEXTURE, "ishmael");
		this.entityData.define(DATA_TARGET_ID, 0);
		this.entityData.define(DATA_DURATION, 0);
		this.entityData.define(DATA_SKILL_P, 100);
		this.entityData.define(DATA_CHARGE_P, 50);
		this.entityData.define(DATA_CHARGED_SPELL, 3);
		this.entityData.define(DATA_MAX_CHARGE_P, 0);
		this.entityData.define(DATA_BLINK_T, 0);
		this.entityData.define(DATA_BEAM_RENDER_T, 0);
		this.entityData.define(DATA_DX_1, 0);
		this.entityData.define(DATA_DX_2, 0);
		this.entityData.define(DATA_DX_3, 0);
		this.entityData.define(DATA_DY_1, 0);
		this.entityData.define(DATA_DY_2, 0);
		this.entityData.define(DATA_DY_3, 0);
		this.entityData.define(DATA_DZ_1, 0);
		this.entityData.define(DATA_DZ_2, 0);
		this.entityData.define(DATA_DZ_3, 0);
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
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Monster.class, true, false) {
			@Override
			public boolean canUse() {
				double x = IshmaelEntity.this.getX();
				double y = IshmaelEntity.this.getY();
				double z = IshmaelEntity.this.getZ();
				Entity entity = IshmaelEntity.this;
				Level world = IshmaelEntity.this.level();
				return super.canUse() && canIshmaelAction(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = IshmaelEntity.this.getX();
				double y = IshmaelEntity.this.getY();
				double z = IshmaelEntity.this.getZ();
				Entity entity = IshmaelEntity.this;
				Level world = IshmaelEntity.this.level();
				return super.canContinueToUse() && canIshmaelAction(entity);
			}
		});
		this.goalSelector.addGoal(3, new RandomStrollGoal(this, 1) {
			@Override
			public boolean canUse() {
				double x = IshmaelEntity.this.getX();
				double y = IshmaelEntity.this.getY();
				double z = IshmaelEntity.this.getZ();
				Entity entity = IshmaelEntity.this;
				Level world = IshmaelEntity.this.level();
				return super.canUse() && canIshmaelAction(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = IshmaelEntity.this.getX();
				double y = IshmaelEntity.this.getY();
				double z = IshmaelEntity.this.getZ();
				Entity entity = IshmaelEntity.this;
				Level world = IshmaelEntity.this.level();
				return super.canContinueToUse() && canIshmaelAction(entity);
			}
		});
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this) {
			@Override
			public boolean canUse() {
				double x = IshmaelEntity.this.getX();
				double y = IshmaelEntity.this.getY();
				double z = IshmaelEntity.this.getZ();
				Entity entity = IshmaelEntity.this;
				Level world = IshmaelEntity.this.level();
				return super.canUse() && canIshmaelAction(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = IshmaelEntity.this.getX();
				double y = IshmaelEntity.this.getY();
				double z = IshmaelEntity.this.getZ();
				Entity entity = IshmaelEntity.this;
				Level world = IshmaelEntity.this.level();
				return super.canContinueToUse() && canIshmaelAction(entity);
			}
		});
		this.goalSelector.addGoal(5, new FloatGoal(this));
		this.goalSelector.addGoal(1, new IshmaelEntity.RangedAttackGoal(this, 1.25, 20, 16f) {
			@Override
			public boolean canContinueToUse() {
				return this.canUse();
			}
		});
	}

	public class RangedAttackGoal extends Goal {
		private final IshmaelEntity mob;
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
				this.mob = (IshmaelEntity) p_25773_;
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
				return canIshmaelAction(this.mob) 
					&& !livingentity.hasEffect(CaerulaArborModMobEffects.TRAPPED.get()) && !livingentity.hasEffect(CaerulaArborModMobEffects.INVULNERABLE.get());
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
			((IshmaelEntity) rangedAttackMob).entityData.set(SHOOT, false);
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
					((IshmaelEntity) rangedAttackMob).entityData.set(SHOOT, false);
					return;
				}
				((IshmaelEntity) rangedAttackMob).entityData.set(SHOOT, true);
				float f = (float) Math.sqrt(d0) / this.attackRadius;
				float f1 = Mth.clamp(f, 0.1F, 1.0F);
				this.rangedAttackMob.performRangedAttack(this.target, f1);
				this.attackTime = Mth.floor(f * (float) (this.attackIntervalMax - this.attackIntervalMin) + (float) this.attackIntervalMin);
			} else if (this.attackTime < 0) {
				this.attackTime = Mth.floor(Mth.lerp(Math.sqrt(d0) / (double) this.attackRadius, this.attackIntervalMin, this.attackIntervalMax));
			} else
				((IshmaelEntity) rangedAttackMob).entityData.set(SHOOT, false);
		}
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
		return SoundEvents.GENERIC_HURT;
	}

	@Override
	public SoundEvent getDeathSound() {
		return SoundEvents.GENERIC_DEATH;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (source.getDirectEntity() instanceof ThrownPotion || source.getDirectEntity() instanceof AreaEffectCloud)
			return false;
		if (source.is(DamageTypes.LIGHTNING_BOLT))
			return false;
		if (source.getEntity() instanceof LivingEntity living && living.hasEffect(CaerulaArborModMobEffects.TRAPPED.get())) amount *= 0.5f;
		return super.hurt(source, amount);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("DataTARGET_ID", this.entityData.get(DATA_TARGET_ID));
		compound.putInt("DataDURATION", this.entityData.get(DATA_DURATION));
		compound.putInt("DataSKILL_P", this.entityData.get(DATA_SKILL_P));
		compound.putInt("DataCHARGE_P", this.entityData.get(DATA_CHARGE_P));
		compound.putInt("DataCHARGED_SPELL", this.entityData.get(DATA_CHARGED_SPELL));
		compound.putInt("DataMAX_CHARGE_P", this.entityData.get(DATA_MAX_CHARGE_P));
		compound.putInt("DataBLINK_T", this.entityData.get(DATA_BLINK_T));
		compound.putInt("DataBEAM_RENDER_T", this.entityData.get(DATA_BEAM_RENDER_T));
		compound.putInt("DataDX_1", this.entityData.get(DATA_DX_1));
		compound.putInt("DataDX_2", this.entityData.get(DATA_DX_2));
		compound.putInt("DataDX_3", this.entityData.get(DATA_DX_3));
		compound.putInt("DataDY_1", this.entityData.get(DATA_DY_1));
		compound.putInt("DataDY_2", this.entityData.get(DATA_DY_2));
		compound.putInt("DataDY_3", this.entityData.get(DATA_DY_3));
		compound.putInt("DataDZ_1", this.entityData.get(DATA_DZ_1));
		compound.putInt("DataDZ_2", this.entityData.get(DATA_DZ_2));
		compound.putInt("DataDZ_3", this.entityData.get(DATA_DZ_3));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("DataTARGET_ID"))
			this.entityData.set(DATA_TARGET_ID, compound.getInt("DataTARGET_ID"));
		if (compound.contains("DataDURATION"))
			this.entityData.set(DATA_DURATION, compound.getInt("DataDURATION"));
		if (compound.contains("DataSKILL_P"))
			this.entityData.set(DATA_SKILL_P, compound.getInt("DataSKILL_P"));
		if (compound.contains("DataCHARGE_P"))
			this.entityData.set(DATA_CHARGE_P, compound.getInt("DataCHARGE_P"));
		if (compound.contains("DataCHARGED_SPELL"))
			this.entityData.set(DATA_CHARGED_SPELL, compound.getInt("DataCHARGED_SPELL"));
		if (compound.contains("DataMAX_CHARGE_P"))
			this.entityData.set(DATA_MAX_CHARGE_P, compound.getInt("DataMAX_CHARGE_P"));
		if (compound.contains("DataBLINK_T"))
			this.entityData.set(DATA_BLINK_T, compound.getInt("DataBLINK_T"));
		if (compound.contains("DataBEAM_RENDER_T"))
			this.entityData.set(DATA_BEAM_RENDER_T, compound.getInt("DataBEAM_RENDER_T"));
		if (compound.contains("DataDX_1"))
			this.entityData.set(DATA_DX_1, compound.getInt("DataDX_1"));
		if (compound.contains("DataDX_2"))
			this.entityData.set(DATA_DX_2, compound.getInt("DataDX_2"));
		if (compound.contains("DataDX_3"))
			this.entityData.set(DATA_DX_3, compound.getInt("DataDX_3"));
		if (compound.contains("DataDY_1"))
			this.entityData.set(DATA_DY_1, compound.getInt("DataDY_1"));
		if (compound.contains("DataDY_2"))
			this.entityData.set(DATA_DY_2, compound.getInt("DataDY_2"));
		if (compound.contains("DataDY_3"))
			this.entityData.set(DATA_DY_3, compound.getInt("DataDY_3"));
		if (compound.contains("DataDZ_1"))
			this.entityData.set(DATA_DZ_1, compound.getInt("DataDZ_1"));
		if (compound.contains("DataDZ_2"))
			this.entityData.set(DATA_DZ_2, compound.getInt("DataDZ_2"));
		if (compound.contains("DataDZ_3"))
			this.entityData.set(DATA_DZ_3, compound.getInt("DataDZ_3"));
	}

	@Override
	public InteractionResult mobInteract(Player sourceentity, InteractionHand hand) {
		ItemStack itemstack = sourceentity.getItemInHand(hand);
		InteractionResult retval = InteractionResult.sidedSuccess(this.level().isClientSide());
		super.mobInteract(sourceentity, hand);
		double x = this.getX();
		double y = this.getY();
		double z = this.getZ();
		Entity entity = this;
		Level world = this.level();
        if (entity == null || sourceentity == null)
            return InteractionResult.PASS;
        if (EmployWildInquisitionProcedure.execute(world, x, y, z, entity, sourceentity, new ItemStack(CaerulaArborModItems.TREATY_NETHERITE.get()))) {
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
	}

	public int timeTillNextBlink = 40;

	@Override
	public void tick(){
		super.tick();
		timeTillNextBlink--;
		if (timeTillNextBlink <= 0){
			this.entityData.set(DATA_BLINK_T, 6);
			timeTillNextBlink = Mth.nextInt(this.getRandom(), 40, 60);
		}
	}

	@Override
	public void baseTick() {
		super.baseTick();
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (this != null) {
            double chargeP = 0;
            double skillP = 0;
            double duration = 0;
            double spell = 0;
            double bt = 0;
            double blinkt = 0;
            Entity enemy = null;
            if (!world.isClientSide()) {
                if (isAlive()) {
                    VanguardBuffProcedure.execute(world, x, y, z, this);
                    chargeP = (Entity) this instanceof IshmaelEntity _datEntI ? _datEntI.getEntityData().get(DATA_CHARGE_P) : 0;
                    skillP = (Entity) this instanceof IshmaelEntity _datEntI ? _datEntI.getEntityData().get(DATA_SKILL_P) : 0;
                    duration = (Entity) this instanceof IshmaelEntity _datEntI ? _datEntI.getEntityData().get(DATA_DURATION) : 0;
                    spell = (Entity) this instanceof IshmaelEntity _datEntI ? _datEntI.getEntityData().get(DATA_CHARGED_SPELL) : 0;
                    bt = (Entity) this instanceof IshmaelEntity _datEntI ? _datEntI.getEntityData().get(DATA_BEAM_RENDER_T) : 0;
                    blinkt = (Entity) this instanceof IshmaelEntity _datEntI ? _datEntI.getEntityData().get(DATA_BLINK_T) : 0;
                    if (bt > 0) {
                        if ((Entity) this instanceof IshmaelEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_BEAM_RENDER_T, (int) (bt - 1));
                    }
                    if (blinkt > 0) {
                        if ((Entity) this instanceof IshmaelEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_BLINK_T, (int) (blinkt - 1));
                    }
                    if (duration > 0) {
                        if ((Entity) this instanceof IshmaelEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_DURATION, (int) (duration - 1));
                    }
                    enemy = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                    if (skillP > -300) {
                        if (skillP > 0) {
                            if ((Entity) this instanceof IshmaelEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_MAX_CHARGE_P, 60);
                            if ((Entity) this instanceof IshmaelEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_SKILL_P, (int) (skillP - 1));
                        } else {
                            if (!(enemy == null) && enemy.isAlive() && distanceTo(enemy) < 24) {
                                if (skillP == 0) {
                                    if (this != null) {
                                        double dis = 0;
                                        final Vec3 _center = new Vec3(x, y, z);
                                        List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(48 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                                        for (Entity entityiterator : _entfound) {
                                            if (EnemyTargets.forIshmael(entityiterator, this)) {
                                                dis = distanceTo(entityiterator);
                                                if (dis <= 24) {
                                                    if (entityiterator instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                                        _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.TRAPPED.get(), 100, 1, false, false));
                                                }
                                            }
                                        }
                                        if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.MAGIC_RESIS_BUFF.get(), 300, 4, false, false));
                                        if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.REGENERATION_PERCLY.get(), 300, 0, false, false));
                                        if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_ATTACK_PERCLY.get(), 300, 4, false, false));
                                        if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                            _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 300, 9, false, false));
                                        if (world instanceof Level _level) {
                                            if (!_level.isClientSide()) {
                                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:skill_release")), SoundSource.NEUTRAL, 4, 1);
                                            } else {
                                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:skill_release")), SoundSource.NEUTRAL, 4, 1, false);
                                            }
                                        }
                                    }
                                    if ((Entity) this instanceof IshmaelEntity _datEntSetI)
                                        _datEntSetI.getEntityData().set(DATA_SKILL_P, -1);
                                }
                            }
                            if (skillP < 0) {
                                if (this != null) {
                                    double range = 0;
                                    double t = 0;
                                    range = 12;
                                    t = (-0.6) * ((Entity) this instanceof IshmaelEntity _datEntI ? _datEntI.getEntityData().get(DATA_SKILL_P) : 0) * 0.25;
                                    for (int index0 = 0; index0 < (int) t; index0++) {
                                        if (world instanceof ServerLevel _level)
                                            _level.sendParticles(CaerulaArborModParticleTypes.SPECTER_GLITTER.get(), (x + 12 * Math.sin(Math.toRadians(index0 * 4))), (y + 0.25), (z + range * Math.cos(Math.toRadians(index0 * 4))), 1, 0, 0.1, 0, 0.1);
                                        if (world instanceof ServerLevel _level)
                                            _level.sendParticles(CaerulaArborModParticleTypes.SPECTER_GLITTER.get(), (x + 12 * Math.sin(Math.toRadians(index0 * 4 + 180))), (y + 0.25), (z + 12 * Math.cos(Math.toRadians(index0 * 4 + 180))), 1, 0, 0.1, 0,
                                                    0.1);
                                    }
                                }
                                if ((skillP * (-1)) % 20 == 10) {
                                    ishmaelAttack(world, x, y, z, this, GetRandomEnemyForIshmaelProcedure.execute(world, this));
                                }
                                if ((Entity) this instanceof IshmaelEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_MAX_CHARGE_P, 20);
                                if ((Entity) this instanceof IshmaelEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_SKILL_P, (int) (skillP - 1));
                            }
                        }
                    } else {
                        if ((Entity) this instanceof IshmaelEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_SKILL_P, 600);
                    }
                    if (chargeP > 0) {
                        if ((Entity) this instanceof IshmaelEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_CHARGE_P, (int) (chargeP - 1));
                        if (chargeP == 8 && spell < 3 && duration <= 0) {
                            if (world instanceof Level _level) {
                                if (!_level.isClientSide()) {
                                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:indigo_charge")), SoundSource.NEUTRAL, (float) 1.5,
                                            (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
                                } else {
                                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:indigo_charge")), SoundSource.NEUTRAL, (float) 1.5, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
                                }
                            }
                        }
                    } else if (spell < 3 && duration <= 0) {
                        if ((Entity) this instanceof IshmaelEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_CHARGED_SPELL, (int) (spell + 1));
                        if ((Entity) this instanceof IshmaelEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_CHARGE_P, (Entity) this instanceof IshmaelEntity _datEntI ? _datEntI.getEntityData().get(DATA_MAX_CHARGE_P) : 0);
                    }
                }
            }
        }
        this.refreshDimensions();
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
		AttributeInstance ins = this.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get());
		if(ins != null)
			ins.setBaseValue(ins.getBaseValue() + 40);
		return retval;
	}


	@Override
	public EntityDimensions getDimensions(Pose p_33597_) {
		return super.getDimensions(p_33597_).scale((float) 1);
	}

	public static SoundEvent shootSound = null;

	@Override
	public void performRangedAttack(LivingEntity target, float flval) {
		if (shootSound == null) shootSound = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:indigo_shoot"));
		float p = Mth.nextFloat(this.getRandom(), 0.9f, 1.1f);
		if (!this.level().isClientSide()) {
			this.level().playSound(null, this.blockPosition(), shootSound, SoundSource.NEUTRAL, 2, p);
		} else {
			this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), shootSound, SoundSource.NEUTRAL, 2, p, false);
		}
		CaerulaArborMod.queueServerWork(8, () -> {
			ishmaelAttack(this.level(), this.getX(), this.getY(), this.getZ(), this, target);
		});
	}

	public static void init() {
	}

	@Override
	public AgeableMob getBreedOffspring(ServerLevel serverWorld, AgeableMob ageable) {
		return ageable;
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return false;
	}


	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.2);
		builder = builder.add(Attributes.MAX_HEALTH, 140);
		builder = builder.add(Attributes.ARMOR, 6);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 12);
		builder = builder.add(Attributes.FOLLOW_RANGE, 27);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
		//builder = builder.add(BabelAttributes.MAGIC_RESISTANCE.get(), 45);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.isDeadOrDying()) {
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.ishmael.die"));
		}
		if (inSkill()) return event.setAndContinue(RawAnimation.begin().thenLoop("animation.ishmael.skill"));
		if (this.animationprocedure.equals("empty")) {
			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.1F && event.getLimbSwingAmount() < 0.1F))
) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.ishmael.walk"));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.ishmael.idle"));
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
		if (this.swinging && this.lastSwing + 23L <= level().getGameTime()) {
			this.swinging = false;
		}
		if ((this.swinging || this.entityData.get(SHOOT)) && event.getController().getAnimationState() == AnimationController.State.STOPPED) {
			event.getController().forceAnimationReset();
			if(this.level().getRandom().nextFloat() < 0.5f) return event.setAndContinue(RawAnimation.begin().thenPlay("animation.ishmael.attack1"));
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.ishmael.attack"));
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
			this.remove(IshmaelEntity.RemovalReason.KILLED);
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
		data.add(new AnimationController<>(this, "attacking", 1, this::attackingPredicate));
		data.add(new AnimationController<>(this, "procedure", 1, this::procedurePredicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}

	public List<Vec3> getStartPos(){
		return List.of(
			new Vec3(
				this.entityData.get(DATA_DX_1) * 0.1,this.entityData.get(DATA_DY_1) * 0.1,this.entityData.get(DATA_DZ_1) * 0.1),
			new Vec3(
				this.entityData.get(DATA_DX_2) * 0.1,this.entityData.get(DATA_DY_2) * 0.1,this.entityData.get(DATA_DZ_2) * 0.1),
			new Vec3(
				this.entityData.get(DATA_DX_3) * 0.1,this.entityData.get(DATA_DY_3) * 0.1,this.entityData.get(DATA_DZ_3) * 0.1)
			);
	}
	public boolean inSkill(){
		return this.entityData.get(DATA_SKILL_P) < 0;
	}
	public int charge(){
		return this.entityData.get(DATA_CHARGED_SPELL);
	}
	public Entity getAim(){
		int id = this.entityData.get(DATA_TARGET_ID);
		return this.level().getEntity(id);
	}
	public int getBeamTick(){
		return this.entityData.get(DATA_BEAM_RENDER_T);
	}
	public boolean shouldBlink(){
		return this.entityData.get(DATA_BLINK_T) > 0 || this.inSkill();
	}

	private static boolean canIshmaelAction(Entity entity) {
		if (entity == null)
			return false;
		if (!entity.isAlive()) {
			return false;
		}
		return (entity instanceof IshmaelEntity _datEntI ? _datEntI.getEntityData().get(IshmaelEntity.DATA_DURATION) : 0) <= 0 && (entity instanceof IshmaelEntity _datEntI ? _datEntI.getEntityData().get(IshmaelEntity.DATA_SKILL_P) : 0) >= 0;
	}

	private static void ishmaelAttack(LevelAccessor world, double x, double y, double z, Entity entity, Entity target) {
		if (entity == null || target == null)
			return;
		double ddd = 0;
		double t = 0;
		ddd = entity instanceof LivingEntity _livingEntity0 && _livingEntity0.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity0.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0;
		if (entity instanceof IshmaelEntity _datEntSetI)
			_datEntSetI.getEntityData().set(IshmaelEntity.DATA_BEAM_RENDER_T, 10);
		target.invulnerableTime = 0;
		target.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ishmael_magic"))), entity), (float) ddd);
		t = entity instanceof IshmaelEntity _datEntI ? _datEntI.getEntityData().get(IshmaelEntity.DATA_CHARGED_SPELL) : 0;
		if (target instanceof LivingEntity _entity && !_entity.level().isClientSide())
			_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.COOLDOWN_SINAL.get(), 5, 0, false, false));
		LinkFlameToProcedure.execute(world, entity.getX() + Mth.nextDouble(RandomSource.create(), -1, 1), entity.getY() + Mth.nextDouble(RandomSource.create(), 1.33, 2.5), entity.getZ() + Mth.nextDouble(RandomSource.create(), -1, 1), target.getX(),
				target.getY() + target.getBbHeight() * 0.5, target.getZ());
		giveTrappedBuff(world, x, y, z, entity, target);
		IreneBurnBrandAroundProcedure.execute(world, target.getX(), target.getY(), target.getZ());
		for (int index0 = 0; index0 < (int) t; index0++) {
			target.invulnerableTime = 0;
			target.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ishmael_magic"))), entity), (float) (ddd * 1.25));
			target.invulnerableTime = 0;
			LinkFlameToProcedure.execute(world, entity.getX() + Mth.nextDouble(RandomSource.create(), -1, 1), entity.getY() + Mth.nextDouble(RandomSource.create(), 1.33, 2.5), entity.getZ() + Mth.nextDouble(RandomSource.create(), -1, 1),
					target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ());
			giveTrappedBuff(world, x, y, z, entity, target);
		}
		if (!target.isAlive()) {
			NearestEnemyForIshmaelProcedure.execute(world, target, entity, ddd, t + 1);
		}
		if (entity instanceof IshmaelEntity _datEntSetI)
			_datEntSetI.getEntityData().set(IshmaelEntity.DATA_CHARGED_SPELL, 0);
		if ((entity instanceof IshmaelEntity _datEntI ? _datEntI.getEntityData().get(IshmaelEntity.DATA_SKILL_P) : 0) < 0) {
			if (world instanceof Level _level) {
				if (!_level.isClientSide()) {
					_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:indigo_hit_critical")), SoundSource.NEUTRAL, (float) 2.5,
							(float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
				} else {
					_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:indigo_hit_critical")), SoundSource.NEUTRAL, (float) 2.5, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
				}
			}
		} else if (Math.random() < 0.5) {
			if (world instanceof Level _level) {
				if (!_level.isClientSide()) {
					_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:indigo_hit")), SoundSource.NEUTRAL, 2, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
				} else {
					_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:indigo_hit")), SoundSource.NEUTRAL, 2, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
				}
			}
		}
	}

	private static void giveTrappedBuff(LevelAccessor world, double x, double y, double z, Entity entity, Entity obj) {
		if (entity == null || obj == null)
			return;
		if (!(entity instanceof LivingEntity _livEnt0 && _livEnt0.hasEffect(CaerulaArborModMobEffects.TRAPPED.get()))) {
			if ((entity instanceof IshmaelEntity _datEntI ? _datEntI.getEntityData().get(IshmaelEntity.DATA_SKILL_P) : 0) < 0) {
				if (obj instanceof LivingEntity _entity && !_entity.level().isClientSide())
					_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.TRAPPED.get(), 80, 1, false, false));
				if (world instanceof Level _level) {
					if (!_level.isClientSide()) {
						_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:indigo_trap")), SoundSource.NEUTRAL, (float) 1.5,
								(float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
					} else {
						_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:indigo_trap")), SoundSource.NEUTRAL, (float) 1.5, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
					}
				}
			} else if (Math.random() < 0.5) {
				if (obj instanceof LivingEntity _entity && !_entity.level().isClientSide())
					_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.TRAPPED.get(), 80, 0, false, false));
				if (world instanceof Level _level) {
					if (!_level.isClientSide()) {
						_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:indigo_trap")), SoundSource.NEUTRAL, 1, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
					} else {
						_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:indigo_trap")), SoundSource.NEUTRAL, 1, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
					}
				}
			}
		}
		if (obj instanceof LivingEntity _entity && !_entity.level().isClientSide())
			_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.MUTE.get(), 80, 0, false, false));
	}
}