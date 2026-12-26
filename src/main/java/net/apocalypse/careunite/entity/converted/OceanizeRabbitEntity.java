
package net.apocalypse.careunite.entity.converted;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.apocalypse.careunite.core.Seaborn;
import net.minecraft.sounds.SoundEvents;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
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

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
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
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;

import net.apocalypse.careunite.init.CaerulaArborModEntities;

import javax.annotation.Nullable;

public class OceanizeRabbitEntity extends Monster implements IMCRSyncable , Seaborn{
	@Override
	public Seaborn.Type getSeabornType() {
		return Seaborn.Type.CONVERTED;
	}

	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(OceanizeRabbitEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(OceanizeRabbitEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(OceanizeRabbitEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_variant = SynchedEntityData.defineId(OceanizeRabbitEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_swallowP = SynchedEntityData.defineId(OceanizeRabbitEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}

	public OceanizeRabbitEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.OCEANIZE_RABBIT.get(), world);
	}

	public OceanizeRabbitEntity(EntityType<OceanizeRabbitEntity> type, Level world) {
		super(type, world);
		xpReward = 1;
		setNoAi(false);
		setMaxUpStep(1.4f);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "oceanized_rabbit_0");
		this.entityData.define(DATA_variant, 0);
		this.entityData.define(DATA_swallowP, 40);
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
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.5, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 2.25;
			}
		});
		this.targetSelector.addGoal(2, new HurtByTargetGoal(this).setAlertOthers());
		this.goalSelector.addGoal(3, new TemptGoal(this, 1, Ingredient.of(Items.CARROT), false));
		this.goalSelector.addGoal(4, new RandomStrollGoal(this, 1));
		this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
		this.goalSelector.addGoal(6, new FloatGoal(this));
	}

	@Override
	public MobType getMobType() {
		return MobType.WATER;
	}

	@Override
	public SoundEvent getAmbientSound() {
		return SoundEvents.RABBIT_AMBIENT;
	}

	@Override
	public void playStepSound(BlockPos pos, BlockState blockIn) {
		this.playSound(SoundEvents.RABBIT_JUMP, 0.15f, 1);
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.RABBIT_HURT;
	}

	@Override
	public SoundEvent getDeathSound() {
		return SoundEvents.RABBIT_DEATH;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (source.is(DamageTypes.FALL))
			return false;
		return super.hurt(source, amount);
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
        double variant = 0;
        double rrr = 0;
        double curVar = 0;
        curVar = this.getEntityData().get(DATA_variant);
        if (curVar == 0) {
            rrr = Math.random();
            if (rrr < 0.35) {
                variant = 0;
            } else if (rrr < 0.7) {
                variant = 2;
            } else if (rrr < 0.82) {
                variant = 1;
            } else if (rrr < 0.94) {
                variant = 4;
            } else {
                variant = 3;
            }
            if (variant != 0) {
                this.getEntityData().set(DATA_variant, (int) variant);
                if (variant != 2) {
                    AttributeInstance _attr1 = this.getAttribute(Attributes.MAX_HEALTH); if (_attr1 != null) _attr1.setBaseValue((((this.getAttribute(Attributes.MAX_HEALTH) != null ? this.getAttribute(Attributes.MAX_HEALTH).getBaseValue() : 0)) * 1.25));
                    this.setHealth(this.getMaxHealth());
                }
                if (variant == 3) {
                    AttributeInstance _attr2 = this.getAttribute(Attributes.ATTACK_DAMAGE); if (_attr2 != null) _attr2.setBaseValue(
                                (((this.getAttribute(Attributes.ATTACK_DAMAGE) != null ? this.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() : 0)) * 1.25));
                }
            }
        } else {
            variant = curVar;
        }
        this.setTexture(("oceanized_rabbit_" + (int) variant));
        return retval;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("Datavariant", this.entityData.get(DATA_variant));
		compound.putInt("DataswallowP", this.entityData.get(DATA_swallowP));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("Datavariant"))
			this.entityData.set(DATA_variant, compound.getInt("Datavariant"));
		if (compound.contains("DataswallowP"))
			this.entityData.set(DATA_swallowP, compound.getInt("DataswallowP"));
	}

	@Override
	public InteractionResult mobInteract(Player sourceentity, InteractionHand hand) {
		ItemStack itemstack = sourceentity.getItemInHand(hand);
		InteractionResult retval = InteractionResult.sidedSuccess(this.level().isClientSide());
		super.mobInteract(sourceentity, hand);
		double x = this.getX();
		double y = this.getY();
		double z = this.getZ();
		Level world = this.level();
        if (sourceentity == null)
            return InteractionResult.PASS;
        if (this.getEntityData().get(DATA_variant) > 4.5) {
            return InteractionResult.PASS;
        }
        if ((Entity) sourceentity instanceof LivingEntity _srcEnt && _srcEnt.isHolding(CaerulaArborModItems.APOCALYPSE.get())) {
            this.getEntityData().set(DATA_variant, 5);
            this.setTexture("oceanized_rabbit_bloody");
            if (this.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE))
                this.getAttribute(Attributes.ATTACK_DAMAGE)
                        .setBaseValue((this.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() * 10));
            if (this.getAttributes().hasAttribute(Attributes.MAX_HEALTH))
                this.getAttribute(Attributes.MAX_HEALTH)
                        .setBaseValue((this.getAttribute(Attributes.MAX_HEALTH).getBaseValue() * 10));
            if (this.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get()))
                this.getAttribute(BabelAttributes.DEFENSE.get()).setBaseValue(32.5);
            if (this.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get()))
                this.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get()).setBaseValue(79.9);
            if (this.getAttributes().hasAttribute(Attributes.KNOCKBACK_RESISTANCE))
                this.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
            if (!this.level().isClientSide())
                this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 99999, 2));
            if (!this.level().isClientSide())
                this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 99999, 2));
            if (!this.level().isClientSide())
                this.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 99999, 0));
            if (!this.level().isClientSide())
                this.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.SANITY_IMMUE.get(), 99999, 0));
            if (!this.level().isClientSide())
                this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 99999, 1));
            this.setHealth(this.getMaxHealth());
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
	}

	@Override
	public void baseTick() {
		super.baseTick();
		LevelAccessor world = this.level();
		Entity enemy = null;
		double sklp1 = 0;
		double curVar = 0;
		curVar = this.getEntityData().get(DATA_variant);
		if (curVar < 4.5) {
			this.setTexture(("oceanized_rabbit_" + (int) curVar));
		} else {
			this.setTexture("oceanized_rabbit_bloody");
			if (isAlive()) {
				sklp1 = this.getEntityData().get(DATA_swallowP);
				enemy = this.getTarget();
				if (sklp1 > 0) {
					this.getEntityData().set(DATA_swallowP, (int) (sklp1 - 1));
				} else {
					if (!(enemy == null) && enemy.isAlive()) {
						if (distanceTo(enemy) <= 5) {
							this.setAnimation("animation.oceanized_rabbit.swallow");
							this.getEntityData().set(DATA_swallowP, 200);
							if (!this.level().isClientSide()) this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 15, 9, false, false));
							CaerulaArborMod.queueServerWork(8, () -> {
								if (isAlive() && !((this.getTarget()) == null) && (this.getTarget()).isAlive()) {
									(this.getTarget()).hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.OUTSIDE_BORDER), this),
											(float) (((this.getAttribute(Attributes.ATTACK_DAMAGE) != null ? this.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0)) * 7.99));
								}
							});
						}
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

	public static void init() {
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.25);
		builder = builder.add(Attributes.MAX_HEALTH, 8);
		builder = builder.add(Attributes.ARMOR, 0);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 5);
		builder = builder.add(Attributes.FOLLOW_RANGE, 18);
		builder = builder.add(Attributes.ATTACK_KNOCKBACK, 0.1);
		return builder;
	}

	private PlayState movementPredicate(AnimationState<?> event) {
		if (this.animationprocedure.equals("empty")) {
			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.15F && event.getLimbSwingAmount() < 0.15F))

			) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.oceanized_rabbit.move"));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.oceanized_rabbit.idle"));
		}
		return PlayState.STOP;
	}

	private PlayState attackingPredicate(AnimationState<?> event) {
		if (getAttackAnim(event.getPartialTick()) > 0f && !this.swinging) {
			this.swinging = true;
			this.lastSwing = level().getGameTime();
		}
		if (this.swinging && this.lastSwing + 15L <= level().getGameTime()) {
			this.swinging = false;
		}
		if (this.swinging && event.getController().getAnimationState() == AnimationController.State.STOPPED) {
			event.getController().forceAnimationReset();
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.oceanized_rabbit.attack"));
		}
		return PlayState.CONTINUE;
	}

	String prevAnim = "empty";

	private PlayState procedurePredicate(AnimationState<?> event) {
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
			this.remove(OceanizeRabbitEntity.RemovalReason.KILLED);
			this.dropExperience();
            LevelAccessor world = this.level();
            double vvv = 0;
            ItemStack coral = ItemStack.EMPTY;
            if (world.getLevelData().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
                vvv = this.getEntityData().get(DATA_variant);
                if (vvv == 0) {
                    coral = new ItemStack(Blocks.BRAIN_CORAL_FAN).copy();
                } else if (vvv == 1) {
                    coral = new ItemStack(Blocks.BUBBLE_CORAL_FAN).copy();
                } else if (vvv == 2) {
                    coral = new ItemStack(Blocks.HORN_CORAL_FAN).copy();
                } else if (vvv == 3) {
                    coral = new ItemStack(Blocks.FIRE_CORAL_FAN).copy();
                } else if (vvv == 4) {
                    coral = new ItemStack(Blocks.TUBE_CORAL_FAN).copy();
                } else if (vvv == 5) {
                    coral = new ItemStack(CaerulaArborModItems.BLOODY_RECORD.get()).copy();
                }
                if (world instanceof ServerLevel _level) {
                    ItemEntity entityToSpawn = new ItemEntity(_level, this.getX(), this.getY(), this.getZ(), coral);
                    entityToSpawn.setPickUpDelay(10);
                    _level.addFreshEntity(entityToSpawn);
                }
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
	public void registerControllers(AnimatableManager.ControllerRegistrar data) {
		data.add(new AnimationController<>(this, "movement", 0, this::movementPredicate));
		data.add(new AnimationController<>(this, "attacking", 0, this::attackingPredicate));
		data.add(new AnimationController<>(this, "procedure", 0, this::procedurePredicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}
}