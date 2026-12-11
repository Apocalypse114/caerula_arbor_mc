
package net.apocalypse.careunite.entity;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.core.EnemyTargets;
import net.apocalypse.careunite.core.IMCRSyncable;
import net.apocalypse.careunite.entity.technical.OpforLightningEntity;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.init.CaerulaArborModSounds;
import net.apocalypse.careunite.procedures.ThirsterRimedParticleProcedure;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.GeoEntity;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.network.NetworkHooks;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.RandomSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;

import javax.annotation.Nullable;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.Mth;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import net.minecraft.world.entity.ai.control.LookControl;

public class OpForFinEntity extends Monster implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(OpForFinEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(OpForFinEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(OpForFinEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Boolean> DATA_IsApocata = SynchedEntityData.defineId(OpForFinEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<Boolean> DATA_HasShield = SynchedEntityData.defineId(OpForFinEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<Integer> DATA_AttackDura = SynchedEntityData.defineId(OpForFinEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_ThunderTime = SynchedEntityData.defineId(OpForFinEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_Charge = SynchedEntityData.defineId(OpForFinEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
	private final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(), ServerBossEvent.BossBarColor.BLUE, ServerBossEvent.BossBarOverlay.NOTCHED_6);

	private int chargeCooldown = 200;
	private int chargeT = 0;

	public OpForFinEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.OP_FOR_FIN.get(), world);
	}

	public OpForFinEntity(EntityType<OpForFinEntity> type, Level world) {
		super(type, world);
		xpReward = 72;
		setNoAi(false);
		setMaxUpStep(1f);
		setPersistenceRequired();
		this.moveControl = new FlyingMoveControl(this, 10, true);
	}

	public boolean hasShield(){
		return entityData.get(DATA_HasShield);
	}
	public boolean isApocata(){
		return entityData.get(DATA_IsApocata);
	}
	public boolean attacking(){
		return entityData.get(DATA_AttackDura) > 0;
	}
	public boolean thundering(){
		return entityData.get(DATA_ThunderTime) > 0;
	}
	public boolean shouldAct(){
		return !attacking() && !thundering() && chargeT <= 0;
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "aceel");
		this.entityData.define(DATA_IsApocata, false);
		this.entityData.define(DATA_HasShield, true);
		this.entityData.define(DATA_AttackDura, 0);
		this.entityData.define(DATA_ThunderTime, 0);
		this.entityData.define(DATA_Charge, 0);
	}

	public void setTexture(String texture) {
		this.entityData.set(TEXTURE, texture);
	}

	public String getTexture() {
		return this.entityData.get(TEXTURE);
	}

	public static final ResourceLocation common = new ResourceLocation("caerula_arbor_reunite", "textures/entity/aceel.png");
	public static final ResourceLocation baka = new ResourceLocation("caerula_arbor_reunite", "textures/entity/aceel_baka.png");
	public static final ResourceLocation common_glow = new ResourceLocation("caerula_arbor_reunite", "textures/entity/aceel_glow.png");
	public static final ResourceLocation baka_glow = new ResourceLocation("caerula_arbor_reunite", "textures/entity/aceel_baka_glow.png");

	public ResourceLocation getTextureLoc(){
		return isApocata() ? baka: common;
	}
	public ResourceLocation getGlowLoc(){
		return isApocata() ? baka_glow: common_glow;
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
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 6.25;
			}
			@Override
			public boolean canUse() {
				OpForFinEntity entity = OpForFinEntity.this;
				return super.canUse() && entity.shouldAct();
			}

			@Override
			public boolean canContinueToUse() {
				OpForFinEntity entity = OpForFinEntity.this;
				return super.canContinueToUse() && entity.shouldAct();
			}

		});
		this.goalSelector.addGoal(3, new RandomStrollGoal(this, 1, 20) {
			@Override
			protected Vec3 getPosition() {
				RandomSource random = OpForFinEntity.this.getRandom();
				double dir_x = OpForFinEntity.this.getX() + ((random.nextFloat() * 2 - 1) * 16);
				double dir_y = OpForFinEntity.this.getY() + ((random.nextFloat() * 2 - 1) * 16);
				double dir_z = OpForFinEntity.this.getZ() + ((random.nextFloat() * 2 - 1) * 16);
				return new Vec3(dir_x, dir_y, dir_z);
			}
			@Override
			public boolean canUse() {
				OpForFinEntity entity = OpForFinEntity.this;
				return super.canUse() && entity.shouldAct();
			}

			@Override
			public boolean canContinueToUse() {
				OpForFinEntity entity = OpForFinEntity.this;
				return super.canContinueToUse() && entity.shouldAct();
			}
		});
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this){
			@Override
			public boolean canUse() {
				OpForFinEntity entity = OpForFinEntity.this;
				return super.canUse() && entity.shouldAct();
			}

			@Override
			public boolean canContinueToUse() {
				OpForFinEntity entity = OpForFinEntity.this;
				return super.canContinueToUse() && entity.shouldAct();
			}
		});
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
		return CaerulaArborModSounds.RUNVOLUTION_HURT.get();
	}

	@Override
	public SoundEvent getDeathSound() {
		return CaerulaArborModSounds.RUNVOLUTION_DIE.get();
	}

	@Override
	public void thunderHit(ServerLevel serverWorld, LightningBolt lightningBolt) {
	}

	@Override
	public boolean causeFallDamage(float l, float d, DamageSource source) {
		return false;
	}

	public int lastHurtTick = 0;

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (this.tickCount == lastHurtTick) return true;
		lastHurtTick = this.tickCount;
		if (source.is(DamageTypes.IN_FIRE))
			return false;
		if (source.is(DamageTypes.DROWN))
			return false;
		if (!source.is(DamageTypeTags.BYPASSES_EFFECTS) 
			&& !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
			&& !source.is(DamageTypeTags.BYPASSES_RESISTANCE)){
			if (hasShield()) amount *= 0.25f;
			int gap = this.tickCount - this.lastHurtTick;
			if (gap > 0 && gap <= 5){
				amount *= Mth.clamp(gap * 0.2f, 0.01, 1);
			}
			Entity sourceent = source.getEntity();
			if (sourceent != null && this.distanceToSqr(sourceent) >= 49){
				amount *= 0.25f;
			}
			if (thundering()) amount *= 0.5f;
		}
		return super.hurt(source, amount);
	}

	public Map<Entity, Integer> attackNum = new HashMap<>();

	public void actuallyHurt(DamageSource source, float amount){
		float h1 = this.getHealth();
		if (chargeT > 0) amount *= 0.01f;
		super.actuallyHurt(source, amount);
		float h2 = this.getHealth();
		if (h2 < h1){
			Entity attacker = source.getEntity();
			if (attacker == null) return;
 			int num = 0;
			if (attackNum.containsKey(attacker)){
				num = attackNum.get(attacker);
				attackNum.replace(attacker, num + 1);
			} else {
				attackNum.put(attacker, 1);
			}
			int threshold = h2 < this.getMaxHealth() * 0.5f? 5: 7;
			if (isApocata()) threshold -= 2;
			if (thundering()) threshold = 2;
			if (num + 1 >= threshold || thundering()){
				deployLightning(this.level(), 
					attacker.getX(), attacker.getY(), attacker.getZ(),
					this);
				attackNum.replace(attacker, 0);
			}
		}
	}

	@Override
	public boolean doHurtTarget(Entity pEntity){
		entityData.set(DATA_AttackDura, 25);
		CaerulaArborMod.queueServerWork(16, ()->{
			if (!this.isDeadOrDying())
				doHurtEnemy(this.level(), this.getX(), this.getY(), this.getZ(), pEntity, this);
			}
		);
		return true;
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
		onInit(this);
		return retval;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putBoolean("DataIsApocata", this.entityData.get(DATA_IsApocata));
		compound.putBoolean("DataHasShield", this.entityData.get(DATA_HasShield));
		compound.putInt("DataAttackDura", this.entityData.get(DATA_AttackDura));
		compound.putInt("DataThunderTime", this.entityData.get(DATA_ThunderTime));
		compound.putInt("DataCharge", this.entityData.get(DATA_Charge));
		compound.putInt("prevWeather", prevWeather);
		compound.putInt("chargeCooldown", chargeCooldown);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("DataIsApocata"))
			this.entityData.set(DATA_IsApocata, compound.getBoolean("DataIsApocata"));
		if (compound.contains("DataHasShield"))
			this.entityData.set(DATA_HasShield, compound.getBoolean("DataHasShield"));
		if (compound.contains("DataAttackDura"))
			this.entityData.set(DATA_AttackDura, compound.getInt("DataAttackDura"));
		if (compound.contains("DataThunderTime"))
			this.entityData.set(DATA_ThunderTime, compound.getInt("DataThunderTime"));
		if (compound.contains("DataCharge"))
			this.entityData.set(DATA_Charge, compound.getInt("DataCharge"));
		prevWeather = compound.getInt("prevWeather");
		chargeCooldown = compound.getInt("chargeCooldown");
	}

	@Override
	public InteractionResult mobInteract(Player sourceentity, InteractionHand hand) {
		ItemStack itemstack = sourceentity.getItemInHand(hand);
		InteractionResult retval = InteractionResult.sidedSuccess(this.level().isClientSide());
		super.mobInteract(sourceentity, hand);
		Entity entity = this;
		return setApocata(entity, sourceentity);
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


	public int prevWeather = -999;

	public Vec3 charingDire = Vec3.ZERO;

	@Override
	public void baseTick() {
		super.baseTick();
		if (this.level() instanceof ServerLevel){
			ServerLevel sss = (ServerLevel) this.level();
			if (this.tickCount == 2 && prevWeather < 0){
				if (sss.isThundering()) prevWeather = 2;
				else if (sss.isRaining()) prevWeather = 1;
				else prevWeather = 0;
				sss.setWeatherParameters(0, 99999, true, true);
			}
			if (this.isAlive() && this.tickCount % 100 == 33 && !sss.isThundering()){
				sss.setWeatherParameters(0, 99999, true, true);
			}
		}
		doTick(this.level(), this.getX(), this.getY(), this.getZ(), this);
		if (!this.level().isClientSide()){
			LivingEntity t = this.getTarget();
			boolean canAttack = t != null && t.isAlive();
			if (chargeT > 0){
				chargeT --;
				if (chargeT > 1 && chargeT <= 40) {
					if (canAttack) this.pushTo(t, 0.9);
					else this.pushTo(this, 0.9);
				} else {
					this.pushTo(this, -0.64);
				}
				if (chargeT % 5 == 0) leaveShadow();
				if (chargeT <= 40 && chargeT % (isApocata() ? 1: 3) == 0){
					deployLightning(this.level(), this.getX(), this.getY(), this.getZ(), this);
				}
				if (chargeT == 1){
					this.setDeltaMovement(Vec3.ZERO);
				}
			} else if (canAttack && chargeCooldown <= 0 && this.distanceToSqr(t) <= 256 && !thundering() && !attacking() 
				&& Math.abs(this.getY()-t.getY()) <= 2){
				chargeCooldown = 480;
				chargeT = 60;
				this.charingDire = this.position().vectorTo(t.position()).normalize();
			}
			if (chargeT <= 0 && chargeCooldown > 0) chargeCooldown --;
		}
		this.refreshDimensions();
	}

	private void leaveShadow(){
		if (this.level() instanceof ServerLevel _level) {
				Entity entityToSpawn = CaerulaArborModEntities.OPFO_FIN_SHADOW.get().create(_level);
				if (entityToSpawn != null) {
					entityToSpawn.setPos(this.position().add(charingDire.reverse()));
					entityToSpawn.setYRot(this.getYRot());
					_level.addFreshEntity(entityToSpawn);
				}
			}
	}

	private void pushTo(Entity entity, double power){
		LookControl c = this.getLookControl();
		Vec3 pushVec3 = this.charingDire;
		double y = pushVec3.y * power;
		if (Math.abs(this.getY() - entity.getY()) <= 2) y *= 0.1;
		double x1 = pushVec3.x;
		double z1 = pushVec3.z;
		double len = Math.sqrt(x1 * x1 + z1 * z1);
		x1 /= len;
		z1 /= len;
		this.setDeltaMovement(x1 * power, y, z1 * power);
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
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.6);
		builder = builder.add(Attributes.MAX_HEALTH, 560);
		builder = builder.add(Attributes.ARMOR, 6);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 11);
		builder = builder.add(Attributes.FOLLOW_RANGE, 16);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1);
		builder = builder.add(Attributes.FLYING_SPEED, 0.6);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.isDeadOrDying()) {
			return event.setAndContinue(RawAnimation.begin().thenPlay("die"));
		}
		if (this.animationprocedure.equals("empty")) {
			if (thundering()) return event.setAndContinue(RawAnimation.begin().thenPlay("thunder"));
			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.1F && event.getLimbSwingAmount() < 0.1F))
			) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("move"));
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
		if (this.swinging && event.getController().getAnimationState() == AnimationController.State.STOPPED) {
			event.getController().forceAnimationReset();
			return hasShield() ? event.setAndContinue(RawAnimation.begin().thenPlay("attack_1"))
				: event.setAndContinue(RawAnimation.begin().thenPlay("attack"));
		}
		return PlayState.CONTINUE;
	}

	String prevAnim = "empty";

	private PlayState procedurePredicate(AnimationState event) {
		return event.setAndContinue(RawAnimation.begin().thenLoop("shield"));
	}
	
	private static int getDuration(ServerLevel level, IntProvider pTimeProvider) {
      return pTimeProvider.sample(level.getRandom());
   }

	@Override
	protected void tickDeath() {
		++this.deathTime;
		if (this.deathTime >= 40) {
			this.remove(RemovalReason.KILLED);
			this.dropExperience();
		}
		if (this.level() instanceof ServerLevel){
			ServerLevel sss = (ServerLevel) this.level();
			if (this.deathTime == 9){
				if (prevWeather <= 0) sss.setWeatherParameters(getDuration(sss, ServerLevel.RAIN_DELAY), 0, false, false);
				else if (prevWeather == 1) sss.setWeatherParameters(0, getDuration(sss, ServerLevel.RAIN_DURATION), true, false);
				else sss.setWeatherParameters(0, getDuration(sss, ServerLevel.THUNDER_DURATION), true, true);
			}
		}
	}

	public String getSyncedAnimation() {
		return this.entityData.get(ANIMATION);
	}

	public void setAnimation(String animation) {
		this.entityData.set(ANIMATION, animation);
	}

	@Override
	public void setAnimationProcedure(String s) {
		animationprocedure = s;
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar data) {
		data.add(new AnimationController<>(this, "movement", 1, this::movementPredicate));
		data.add(new AnimationController<>(this, "attacking", 1, this::attackingPredicate));
		data.add(new AnimationController<>(this, "procedure", 1, this::procedurePredicate));
	}

	public static void deployLightning(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
		if (world instanceof ServerLevel _level) {
			Entity entityToSpawn = CaerulaArborModEntities.OPFOR_LIGHTNING.get().create(_level);
			if (entityToSpawn instanceof OpforLightningEntity op) {
				op.setOwner(entity);
				x += world.getRandom().nextDouble() - 0.5;
				z += world.getRandom().nextDouble() - 0.5;
				entityToSpawn.moveTo(x, y, z);
				_level.addFreshEntity(entityToSpawn);
			}
		}
	}

	public static void doTick(LevelAccessor world, double x, double y, double z, OpForFinEntity entity) {
		if (entity == null)
			return;
		Entity enemy = null;
		double atkdura = 0;
		double thundertime = 0;
		double charge = 0;
		boolean has_shield = false;
		boolean may_reelase = false;
		if (entity.isAlive()) {
			has_shield = entity.getEntityData().get(OpForFinEntity.DATA_HasShield);
			atkdura = entity.getEntityData().get(OpForFinEntity.DATA_AttackDura);
			thundertime = entity.getEntityData().get(OpForFinEntity.DATA_ThunderTime);
			charge = entity.getEntityData().get(OpForFinEntity.DATA_Charge);
			enemy = entity.getTarget();
			may_reelase = !(enemy == null) && enemy.isAlive();
			if (may_reelase && !has_shield && atkdura < 2 && (enemy != null ? entity.distanceTo(enemy) : -1) >= 4) {
				entity.getEntityData().set(OpForFinEntity.DATA_HasShield, true);
			}
			if (atkdura > 0) {
				entity.getEntityData().set(OpForFinEntity.DATA_AttackDura, (int) (atkdura - 1));
			}
			if (thundertime > 0) {
				entity.getEntityData().set(OpForFinEntity.DATA_ThunderTime, (int) (thundertime - 1));
				if (thundertime == 22) {
					if (!world.isClientSide()) {
						if (world instanceof Level _level) {
							if (!_level.isClientSide()) {
								_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:runvolution_release")), SoundSource.HOSTILE, (float) 1.5,
										(float) Mth.nextDouble(RandomSource.create(), 1, 1.3));
							} else {
								_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:runvolution_release")), SoundSource.HOSTILE, (float) 1.5, (float) Mth.nextDouble(RandomSource.create(), 1, 1.3),
										false);
							}
						}
					}
					thunderSkill(world, x, y, z, entity);
					if (may_reelase) {
						deployLightning(world, enemy.getX(), enemy.getY(), enemy.getZ(), entity);
					}
				}
				if (thundertime <= 27 && thundertime >= 15 && entity.getEntityData().get(OpForFinEntity.DATA_IsApocata)) {
					if (may_reelase) {
						if (thundertime == 27) {
							diamondThunder(world, x, enemy.getY(), z, entity, true, 2);
						}
						if (thundertime == 25) {
							diamondThunder(world, x, enemy.getY(), z, entity, true, 5);
						}
						if (thundertime == 23) {
							diamondThunder(world, x, enemy.getY(), z, entity, true, 8);
							diamondThunder(world, x, enemy.getY(), z, entity, false, 8.5);
						}
						if (thundertime == 21) {
							diamondThunder(world, x, enemy.getY(), z, entity, true, 11);
							diamondThunder(world, x, enemy.getY(), z, entity, false, 12.5);
						}
						if (thundertime == 19) {
							diamondThunder(world, x, enemy.getY(), z, entity, true, 14);
							diamondThunder(world, x, enemy.getY(), z, entity, false, 15.5);
						}
						if (thundertime == 17) {
							diamondThunder(world, x, enemy.getY(), z, entity, true, 16);
							diamondThunder(world, x, enemy.getY(), z, entity, false, 17.5);
						}
						if (thundertime == 15) {
							diamondThunder(world, x, enemy.getY(), z, entity, true, 18);
							diamondThunder(world, x, enemy.getY(), z, entity, false, 19.5);
						}
					}
				}
			} else if (atkdura <= 0 && charge >= 5) {
				if (may_reelase && entity.distanceTo(enemy) <= 32) {
					entity.getEntityData().set(OpForFinEntity.DATA_ThunderTime, 35);
					entity.getEntityData().set(OpForFinEntity.DATA_Charge, 0);
				}
			}
			if (entity.getSpeed() > (entity.getAttributes().hasAttribute(Attributes.MOVEMENT_SPEED) ? entity.getAttribute(Attributes.MOVEMENT_SPEED).getValue() : 0)
					* 1.1) {
				entity.setDeltaMovement(new Vec3(0, 0, 0));
			}
		} else {
			if (entity.deathTime  == 9) {
				if (world instanceof Level _level) {
					if (!_level.isClientSide()) {
						_level.playSound(null, BlockPos.containing(x, y, z), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.HOSTILE, (float) 1.6,
								Mth.nextInt(RandomSource.create(), (int) 0.8, (int) 1.2));
					} else {
						_level.playLocalSound(x, y, z, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.HOSTILE, (float) 1.6, Mth.nextInt(RandomSource.create(), (int) 0.8, (int) 1.2), false);
					}
				}
			}
			if (entity.deathTime == 20 || entity.deathTime == 25 || entity.deathTime == 30
					|| entity.deathTime == 35) {
				dropLoot(world, x, y, z);
				if (world instanceof ServerLevel _level)
					_level.sendParticles(ParticleTypes.EXPLOSION, x, y, z, 3, 0.75, 0.75, 0.75, 0);
			}
		}
	}

	public static void thunderSkill(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
		Entity mostH = null;
		Entity leastH = null;
		double max_h = 0;
		double least_h = 0;
		least_h = 99999999;
		for (Entity entityiterator : world.getEntities(entity, new AABB((x + 24), (y + 16), (z + 24), (x - 24), (y - 8), (z - 24)))) {
			if (EnemyTargets.forSeaborn(entityiterator, entity)) {
				if ((entityiterator instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) > max_h) {
					max_h = entityiterator instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1;
					mostH = entityiterator;
				}
				if ((entityiterator instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) < least_h) {
					least_h = entityiterator instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1;
					leastH = entityiterator;
				}
			}
		}
		if (!(mostH == null)) {
			deployLightning(world, mostH.getX(), mostH.getY(), mostH.getZ(), entity);
		}
		if (!(leastH == null)) {
			deployLightning(world, leastH.getX(), leastH.getY(), leastH.getZ(), entity);
		}
	}

	public static void dropLoot(LevelAccessor world, double x, double y, double z) {
		ItemStack drop = ItemStack.EMPTY;
		if (world.getLevelData().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
			if (world instanceof ServerLevel _level)
				_level.addFreshEntity(new ExperienceOrb(_level, x, (y + 2), z, Mth.nextInt(RandomSource.create(), 24, 32)));
			drop = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("bobsoriginiumdream:translationgrain"))).copy();
			drop.setCount(Mth.nextInt(RandomSource.create(), 2, 9));
			if (drop.getItem() == ItemStack.EMPTY.getItem()) {
				drop = new ItemStack(CaerulaArborModItems.REDSTONE_INGOT.get()).copy();
				drop.setCount(Mth.nextInt(RandomSource.create(), 2, 4));
			}
			if (world instanceof ServerLevel _level) {
				ItemEntity entityToSpawn = new ItemEntity(_level, x, (y + 1), z, drop);
				entityToSpawn.setPickUpDelay(10);
				_level.addFreshEntity(entityToSpawn);
			}
			drop = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("bobsoriginiumdream:translationtie"))).copy();
			if (drop.getItem() == ItemStack.EMPTY.getItem()) {
				drop = new ItemStack(CaerulaArborModItems.OCEAN_CUTIN.get()).copy();
			}
			drop.setCount(Mth.nextInt(RandomSource.create(), 2, 4));
			if (world instanceof ServerLevel _level) {
				ItemEntity entityToSpawn = new ItemEntity(_level, x, (y + 1), z, drop);
				entityToSpawn.setPickUpDelay(10);
				_level.addFreshEntity(entityToSpawn);
			}
			drop = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("bobsoriginiumdream:translationhuge"))).copy();
			if (drop.getItem() == ItemStack.EMPTY.getItem()) {
				drop = new ItemStack(CaerulaArborModItems.TRAIL_POWDER.get()).copy();
			}
			drop.setCount(Mth.nextInt(RandomSource.create(), 1, 2));
			if (world instanceof ServerLevel _level) {
				ItemEntity entityToSpawn = new ItemEntity(_level, x, (y + 2), z, drop);
				entityToSpawn.setPickUpDelay(10);
				_level.addFreshEntity(entityToSpawn);
			}
			drop = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("bobsoriginiumdream:oriparticle_1"))).copy();
			if (drop.getItem() == ItemStack.EMPTY.getItem()) {
				drop = new ItemStack(CaerulaArborModItems.REDSTONE_INGOT.get()).copy();
			}
			drop.setCount(Mth.nextInt(RandomSource.create(), 1, 4));
			if (world instanceof ServerLevel _level) {
				ItemEntity entityToSpawn = new ItemEntity(_level, x, (y + 2), z, drop);
				entityToSpawn.setPickUpDelay(10);
				_level.addFreshEntity(entityToSpawn);
			}
			if (Math.random() < 0.33) {
				drop = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("bobsoriginiumdream:orismithingtemplate"))).copy();
				if (drop.getItem() == ItemStack.EMPTY.getItem()) {
					drop = new ItemStack(Items.SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE).copy();
				}
				if (world instanceof ServerLevel _level) {
					ItemEntity entityToSpawn = new ItemEntity(_level, x, (y + 2), z, drop);
					entityToSpawn.setPickUpDelay(10);
					_level.addFreshEntity(entityToSpawn);
				}
			}
		}
	}

	public static void diamondThunder(LevelAccessor world, double x, double y, double z, Entity entity, boolean fit_cor, double ofst) {
		if (entity == null)
			return;
		if (!world.isClientSide()) {
			if (world instanceof Level _level) {
				if (!_level.isClientSide()) {
					_level.playSound(null, BlockPos.containing(x, y, z), CaerulaArborModSounds.NOTICE.get(), SoundSource.HOSTILE, 1, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
				} else {
					_level.playLocalSound(x, y, z, CaerulaArborModSounds.NOTICE.get(), SoundSource.HOSTILE, 1, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
				}
			}
		}
		if (fit_cor) {
			OpForFinEntity.deployLightning(world, x + ofst, y, z + ofst, entity);
			OpForFinEntity.deployLightning(world, x - ofst, y, z + ofst, entity);
			OpForFinEntity.deployLightning(world, x + ofst, y, z - ofst, entity);
			OpForFinEntity.deployLightning(world, x - ofst, y, z - ofst, entity);
		} else {
			OpForFinEntity.deployLightning(world, x + ofst, y, z, entity);
			OpForFinEntity.deployLightning(world, x - ofst, y, z, entity);
			OpForFinEntity.deployLightning(world, x, y, z + ofst, entity);
			OpForFinEntity.deployLightning(world, x, y, z - ofst, entity);
		}
	}

	public static void onInit(Entity entity) {
		if (entity == null)
			return;
		if (entity instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get()))
			_livingEntity1.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get())
					.setBaseValue(((entity instanceof LivingEntity _livingEntity0 && _livingEntity0.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get())
							? _livingEntity0.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get()).getBaseValue()
							: 0) + 30));
		if (entity instanceof LivingEntity _livingEntity3 && _livingEntity3.getAttributes().hasAttribute(CaerulaArborModAttributes.SANITY_RATE.get()))
			_livingEntity3.getAttribute(CaerulaArborModAttributes.SANITY_RATE.get())
					.setBaseValue(((entity instanceof LivingEntity _livingEntity2 && _livingEntity2.getAttributes().hasAttribute(CaerulaArborModAttributes.SANITY_RATE.get())
							? _livingEntity2.getAttribute(CaerulaArborModAttributes.SANITY_RATE.get()).getBaseValue()
							: 0) + 40));
		if (entity instanceof LivingEntity _livingEntity5 && _livingEntity5.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get()))
			_livingEntity5.getAttribute(BabelAttributes.DEFENSE.get())
					.setBaseValue(((entity instanceof LivingEntity _livingEntity4 && _livingEntity4.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())
							? _livingEntity4.getAttribute(BabelAttributes.DEFENSE.get()).getBaseValue()
							: 0) + 6));
		if (entity instanceof LivingEntity _livingEntity6 && _livingEntity6.getAttributes().hasAttribute(CaerulaArborModAttributes.SANITY_MODIFIER.get()))
			_livingEntity6.getAttribute(CaerulaArborModAttributes.SANITY_MODIFIER.get()).setBaseValue(0.05);
	}

	public static void doHurtEnemy(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
		if (entity == null || sourceentity == null)
			return;
		Entity previousLinked = null;
		double charge = 0;
		double atk = 0;
		double num = 0;
		charge = sourceentity instanceof OpForFinEntity _datEntI ? _datEntI.getEntityData().get(OpForFinEntity.DATA_Charge) : 0;
		atk = (sourceentity instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity1.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * (1 + 0.2 * charge);
		if (sourceentity instanceof OpForFinEntity _datEntL2 && _datEntL2.getEntityData().get(OpForFinEntity.DATA_IsApocata)) {
			diamondThunder(world, x, entity.getY(), z, sourceentity, true, 5);
			diamondThunder(world, x, entity.getY(), z, sourceentity, true, 2);
		}
		if (sourceentity instanceof OpForFinEntity _datEntL5 && _datEntL5.getEntityData().get(OpForFinEntity.DATA_HasShield)) {
			atk = 1.75 * atk;
			if (sourceentity instanceof OpForFinEntity _datEntSetL)
				_datEntSetL.getEntityData().set(OpForFinEntity.DATA_HasShield, false);
			ThirsterRimedParticleProcedure.execute(world, x, y, z, 2);
			CaerulaArborMod.queueServerWork(2, () -> {
				ThirsterRimedParticleProcedure.execute(world, x, y, z, 4);
			});
			CaerulaArborMod.queueServerWork(6, () -> {
				ThirsterRimedParticleProcedure.execute(world, x, y, z, 6);
			});
		}
		if (entity.distanceTo(sourceentity) <= 3.8) {
			previousLinked = entity;
			if (world instanceof Level _level) {
				if (!_level.isClientSide()) {
					_level.playSound(null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:runvolution_attack")), SoundSource.HOSTILE, (float) 1.2,
							(float) Mth.nextDouble(RandomSource.create(), 0.9, 1.15));
				} else {
					_level.playLocalSound((entity.getX()), (entity.getY()), (entity.getZ()), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:runvolution_attack")), SoundSource.HOSTILE, (float) 1.2,
							(float) Mth.nextDouble(RandomSource.create(), 0.9, 1.15), false);
				}
			}
			entity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ocean_magic"))), sourceentity), (float) atk);
			{
				final Vec3 _center = new Vec3((entity.getX()), (entity.getY()), (entity.getZ()));
				List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate((7 + 3 * charge) / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
				for (Entity entityiterator : _entfound) {
					if (!(entity == entityiterator) && EnemyTargets.forSeaborn(entityiterator, sourceentity)) {
						if ((previousLinked != null ? entityiterator.distanceTo(previousLinked) : -1) <= 3) {
							entityiterator.hurt(
									new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ocean_magic"))), sourceentity),
									(float) atk);
							//LinkDensePtcToEntityProcedure.execute(world, previousLinked.getX(), (previousLinked.getY() + entity.getBbHeight() * 0.5) - 4, previousLinked.getZ(), entityiterator);
							previousLinked = entityiterator;
							num++;
						} else {
							break;
						}
					}
					if (num >= 2 + charge) {
						break;
					}
				}
			}
			if (sourceentity instanceof OpForFinEntity _datEntSetI)
				_datEntSetI.getEntityData().set(OpForFinEntity.DATA_Charge, (int) (charge + 1));
		}
	}

	public static InteractionResult setApocata(Entity entity, Entity sourceentity) {
		if (entity == null || sourceentity == null)
			return InteractionResult.PASS;
		if ((sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == CaerulaArborModItems.APOCALYPSE.get()
				&& !(entity instanceof OpForFinEntity _datEntL2 && _datEntL2.getEntityData().get(OpForFinEntity.DATA_IsApocata))) {
			if (entity instanceof OpForFinEntity _datEntSetL)
				_datEntSetL.getEntityData().set(OpForFinEntity.DATA_IsApocata, true);
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}
}
