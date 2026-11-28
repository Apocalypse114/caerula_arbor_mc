
package net.apocalypse.careunite.entity;

import net.apocalypse.careunite.core.IMCRSyncable;
import net.apocalypse.careunite.init.CaerulaArborModBlocks;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.procedures.RemoveTargetProcedure;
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
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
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

public class CreeperPetEntity extends TamableAnimal implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(CreeperPetEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(CreeperPetEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(CreeperPetEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Boolean> DATA_CHARGED = SynchedEntityData.defineId(CreeperPetEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<Boolean> DATA_SIT = SynchedEntityData.defineId(CreeperPetEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<Integer> DATA_ANIM_TICK = SynchedEntityData.defineId(CreeperPetEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_DEAL = SynchedEntityData.defineId(CreeperPetEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}

	public CreeperPetEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.CREEPER_PET.get(), world);
	}

	public CreeperPetEntity(EntityType<CreeperPetEntity> type, Level world) {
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
		this.entityData.define(TEXTURE, "pockest_sea_pet");
		this.entityData.define(DATA_CHARGED, false);
		this.entityData.define(DATA_SIT, false);
		this.entityData.define(DATA_ANIM_TICK, 0);
		this.entityData.define(DATA_DEAL, 0);
	}

	public void setTexture(String texture) {
		this.entityData.set(TEXTURE, texture);
	}

	public boolean charged(){
		return this.entityData.get(DATA_CHARGED);
	}

	public float explodeProgres(){
		return Math.min((float) ((double)this.entityData.get(DATA_DEAL) / this.getMaxHealth() * 0.15), 1);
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
		this.goalSelector.addGoal(1, new OwnerHurtByTargetGoal(this) {
			@Override
			public boolean canUse() {
				double x = CreeperPetEntity.this.getX();
				double y = CreeperPetEntity.this.getY();
				double z = CreeperPetEntity.this.getZ();
				Entity entity = CreeperPetEntity.this;
				Level world = CreeperPetEntity.this.level();
				return super.canUse() && creeperNotSitting(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = CreeperPetEntity.this.getX();
				double y = CreeperPetEntity.this.getY();
				double z = CreeperPetEntity.this.getZ();
				Entity entity = CreeperPetEntity.this;
				Level world = CreeperPetEntity.this.level();
				return super.canContinueToUse() && creeperNotSitting(entity);
			}
		});
		this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this) {
			@Override
			public boolean canUse() {
				double x = CreeperPetEntity.this.getX();
				double y = CreeperPetEntity.this.getY();
				double z = CreeperPetEntity.this.getZ();
				Entity entity = CreeperPetEntity.this;
				Level world = CreeperPetEntity.this.level();
				return super.canUse() && creeperNotSitting(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = CreeperPetEntity.this.getX();
				double y = CreeperPetEntity.this.getY();
				double z = CreeperPetEntity.this.getZ();
				Entity entity = CreeperPetEntity.this;
				Level world = CreeperPetEntity.this.level();
				return super.canContinueToUse() && creeperNotSitting(entity);
			}
		});
		this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
		this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 4;
			}
		});
		this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.25, (float) 4, (float) 16, false) {
			@Override
			public boolean canUse() {
				double x = CreeperPetEntity.this.getX();
				double y = CreeperPetEntity.this.getY();
				double z = CreeperPetEntity.this.getZ();
				Entity entity = CreeperPetEntity.this;
				Level world = CreeperPetEntity.this.level();
				return super.canUse() && creeperNotSitting(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = CreeperPetEntity.this.getX();
				double y = CreeperPetEntity.this.getY();
				double z = CreeperPetEntity.this.getZ();
				Entity entity = CreeperPetEntity.this;
				Level world = CreeperPetEntity.this.level();
				return super.canContinueToUse() && creeperNotSitting(entity);
			}
		});
		this.goalSelector.addGoal(8, new TemptGoal(this, 0.75, Ingredient.of(CaerulaArborModBlocks.POCKET_SEA_DOLL.get().asItem()), false) {
			@Override
			public boolean canUse() {
				double x = CreeperPetEntity.this.getX();
				double y = CreeperPetEntity.this.getY();
				double z = CreeperPetEntity.this.getZ();
				Entity entity = CreeperPetEntity.this;
				Level world = CreeperPetEntity.this.level();
				return super.canUse() && creeperNotSitting(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = CreeperPetEntity.this.getX();
				double y = CreeperPetEntity.this.getY();
				double z = CreeperPetEntity.this.getZ();
				Entity entity = CreeperPetEntity.this;
				Level world = CreeperPetEntity.this.level();
				return super.canContinueToUse() && creeperNotSitting(entity);
			}
		});
		this.goalSelector.addGoal(9, new RandomStrollGoal(this, 1) {
			@Override
			public boolean canUse() {
				double x = CreeperPetEntity.this.getX();
				double y = CreeperPetEntity.this.getY();
				double z = CreeperPetEntity.this.getZ();
				Entity entity = CreeperPetEntity.this;
				Level world = CreeperPetEntity.this.level();
				return super.canUse() && creeperNotSitting(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = CreeperPetEntity.this.getX();
				double y = CreeperPetEntity.this.getY();
				double z = CreeperPetEntity.this.getZ();
				Entity entity = CreeperPetEntity.this;
				Level world = CreeperPetEntity.this.level();
				return super.canContinueToUse() && creeperNotSitting(entity);
			}
		});
		this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
		this.goalSelector.addGoal(11, new FloatGoal(this));
	}

	@Override
	public MobType getMobType() {
		return MobType.UNDEFINED;
	}

	@Override
	public boolean removeWhenFarAway(double distanceToClosestPlayer) {
		return false;
	}

	protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHitIn) {
		super.dropCustomDeathLoot(source, looting, recentlyHitIn);
		this.spawnAtLocation(new ItemStack(CaerulaArborModItems.BASE_EGG.get()));
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.creeper.hurt"));
	}

	@Override
	public SoundEvent getDeathSound() {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.creeper.death"));
	}

	@Override
	public void thunderHit(ServerLevel serverWorld, LightningBolt lightningBolt) {
		super.thunderHit(serverWorld, lightningBolt);
        if (this != null) {
            if ((Entity) this instanceof CreeperPetEntity _datEntSetL)
                _datEntSetL.getEntityData().set(DATA_CHARGED, true);
            clearFire();
            if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
                _entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20, 0));
        }
        this.clearFire();
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
        if (this != null) {
            if ((Entity) this instanceof CreeperPetEntity _datEntSetL)
                _datEntSetL.getEntityData().set(DATA_SIT, false);
        }
        if (source.is(DamageTypes.DROWN))
			return false;
		if (source.is(DamageTypes.EXPLOSION))
			return false;
		if (this.charged() && (source.is(DamageTypes.ON_FIRE) || source.is(DamageTypes.IN_FIRE)))
			return false;
		return super.hurt(source, amount);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putBoolean("DataCHARGED", this.entityData.get(DATA_CHARGED));
		compound.putBoolean("DataSIT", this.entityData.get(DATA_SIT));
		compound.putInt("DataANIM_TICK", this.entityData.get(DATA_ANIM_TICK));
		compound.putInt("DataDEAL", this.entityData.get(DATA_DEAL));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("DataCHARGED"))
			this.entityData.set(DATA_CHARGED, compound.getBoolean("DataCHARGED"));
		if (compound.contains("DataSIT"))
			this.entityData.set(DATA_SIT, compound.getBoolean("DataSIT"));
		if (compound.contains("DataANIM_TICK"))
			this.entityData.set(DATA_ANIM_TICK, compound.getInt("DataANIM_TICK"));
		if (compound.contains("DataDEAL"))
			this.entityData.set(DATA_DEAL, compound.getInt("DataDEAL"));
	}

	@Override
	public InteractionResult mobInteract(Player sourceentity, InteractionHand hand) {
		ItemStack itemstack = sourceentity.getItemInHand(hand);
		InteractionResult retval = InteractionResult.sidedSuccess(this.level().isClientSide());
		Item item = itemstack.getItem();
		if (itemstack.getItem() instanceof SpawnEggItem) {
			retval = super.mobInteract(sourceentity, hand);
		} else if (this.level().isClientSide()) {
			retval = (this.isTame() && this.isOwnedBy(sourceentity) || this.isFood(itemstack)) ? InteractionResult.sidedSuccess(this.level().isClientSide()) : InteractionResult.PASS;
		} else {
			if (this.isTame()) {
				if (this.isOwnedBy(sourceentity)) {
					if (item.isEdible() && this.isFood(itemstack) && this.getHealth() < this.getMaxHealth()) {
						this.usePlayerItem(sourceentity, hand, itemstack);
						this.heal((float) item.getFoodProperties().getNutrition());
						retval = InteractionResult.sidedSuccess(this.level().isClientSide());
					} else if (this.isFood(itemstack) && this.getHealth() < this.getMaxHealth()) {
						this.usePlayerItem(sourceentity, hand, itemstack);
						this.heal(4);
						retval = InteractionResult.sidedSuccess(this.level().isClientSide());
					} else {
						retval = super.mobInteract(sourceentity, hand);
					}
				}
			} else if (this.isFood(itemstack)) {
				this.usePlayerItem(sourceentity, hand, itemstack);
				if (this.random.nextInt(3) == 0 && !net.minecraftforge.event.ForgeEventFactory.onAnimalTame(this, sourceentity)) {
					this.tame(sourceentity);
					this.level().broadcastEntityEvent(this, (byte) 7);
				} else {
					this.level().broadcastEntityEvent(this, (byte) 6);
				}
				this.setPersistenceRequired();
				retval = InteractionResult.sidedSuccess(this.level().isClientSide());
			} else {
				retval = super.mobInteract(sourceentity, hand);
				if (retval == InteractionResult.SUCCESS || retval == InteractionResult.CONSUME)
					this.setPersistenceRequired();
			}
		}
		double x = this.getX();
		double y = this.getY();
		double z = this.getZ();
		Entity entity = this;
		Level world = this.level();
        if (entity == null || sourceentity == null)
            return InteractionResult.PASS;
        boolean sitting = false;
        if ((entity instanceof TamableAnimal _tamEnt ? (Entity) _tamEnt.getOwner() : null) == sourceentity) {
            if (((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == Blocks.AIR.asItem()
                    && ((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY).getItem() == Blocks.AIR.asItem()) {
                sitting = entity instanceof CreeperPetEntity _datEntL3 && _datEntL3.getEntityData().get(DATA_SIT);
                if (sourceentity.isShiftKeyDown() && !sitting && (entity instanceof CreeperPetEntity _datEntI ? _datEntI.getEntityData().get(DATA_ANIM_TICK) : 0) <= 0) {
                    if (entity instanceof CreeperPetEntity) {
                        ((CreeperPetEntity) entity).setAnimation("animation.explosivefish.jump");
                    }
                    if (entity instanceof CreeperPetEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_ANIM_TICK, 40);
                } else {
                    if (entity instanceof CreeperPetEntity _datEntSetL)
                        _datEntSetL.getEntityData().set(DATA_SIT, (!sitting));
                }
                return InteractionResult.SUCCESS;
            } else if (((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem().isEdible()) {
LivingEntity _livEnt = (LivingEntity) entity;
if (_livEnt.getHealth() < _livEnt.getMaxHealth()) {
LivingEntity _entity = (LivingEntity) entity;
_entity.setHealth(_entity.getMaxHealth());
if ((LevelAccessor) world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.fox.eat")), SoundSource.PLAYERS, 1, 1);
                        } else {
                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.fox.eat")), SoundSource.PLAYERS, 1, 1, false);
                        }
                    }
                    if ((LevelAccessor) world instanceof ServerLevel _level)
                        _level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y, z, 8, 0.6, 0.6, 0.6, 0.1);
                    _livEnt.getMainHandItem().shrink(1);
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return InteractionResult.PASS;
	}

	@Override
	public void baseTick() {
		super.baseTick();
        if (this != null) {
            Entity owner = null;
            Entity enemy = null;
            double at = 0;
            owner = (Entity) this instanceof TamableAnimal _tamEnt ? _tamEnt.getOwner() : null;
            enemy = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
            if ((Entity) this instanceof CreeperPetEntity _datEntL2 && _datEntL2.getEntityData().get(DATA_SIT)) {
                if (!_datEntL2.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
                    if (!_datEntL2.level().isClientSide())
                        _datEntL2.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 9, false, false));
                }
                setShiftKeyDown(true);
                RemoveTargetProcedure.execute(this);
            } else {
                setShiftKeyDown(false);
            }
            if (enemy == owner || (enemy instanceof TamableAnimal _tamEnt ? (Entity) _tamEnt.getOwner() : null) == owner) {
                RemoveTargetProcedure.execute(this);
            }
            at = (Entity) this instanceof CreeperPetEntity _datEntI ? _datEntI.getEntityData().get(DATA_ANIM_TICK) : 0;
            if (at > 0) {
                if ((Entity) this instanceof CreeperPetEntity _datEntSetI)
                    _datEntSetI.getEntityData().set(DATA_ANIM_TICK, (int) (at - 1));
            }
        }
        this.refreshDimensions();
	}

	@Override
	public EntityDimensions getDimensions(Pose p_33597_) {
		return super.getDimensions(p_33597_).scale((float) 1);
	}

	@Override
	public AgeableMob getBreedOffspring(ServerLevel serverWorld, AgeableMob ageable) {
		CreeperPetEntity retval = CaerulaArborModEntities.CREEPER_PET.get().create(serverWorld);
		retval.finalizeSpawn(serverWorld, serverWorld.getCurrentDifficultyAt(retval.blockPosition()), MobSpawnType.BREEDING, null, null);
		return retval;
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return List.of(Items.COD, Items.SALMON, Items.TROPICAL_FISH, Items.PUFFERFISH, Items.COOKED_COD, Items.COOKED_SALMON).contains(stack.getItem());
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
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.2);
		builder = builder.add(Attributes.MAX_HEALTH, 75);
		builder = builder.add(Attributes.ARMOR, 0);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 3);
		builder = builder.add(Attributes.FOLLOW_RANGE, 24);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 0.75);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.animationprocedure.equals("empty")) {
			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.15F && event.getLimbSwingAmount() < 0.15F))

			) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.explosivefish.move"));
			}
			if (this.isDeadOrDying()) {
				return event.setAndContinue(RawAnimation.begin().thenPlay("animation.explosivefish.die"));
			}
			if (this.isShiftKeyDown()) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.explosivefish.sit"));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.explosivefish.idle"));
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
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.explosivefish.attack"));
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
			this.remove(CreeperPetEntity.RemovalReason.KILLED);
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

	private static boolean creeperNotSitting(Entity entity) {
		if (entity == null)
			return false;
		return !(entity instanceof CreeperPetEntity _datEntL0 && _datEntL0.getEntityData().get(CreeperPetEntity.DATA_SIT));
	}
}
