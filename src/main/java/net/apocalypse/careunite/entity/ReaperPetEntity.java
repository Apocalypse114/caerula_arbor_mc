
package net.apocalypse.careunite.entity;

import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;
import net.apocalypse.careunite.procedures.*;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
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

import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.nbt.CompoundTag;

import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.init.CaerulaArborModEntities;

import javax.annotation.Nullable;

import java.util.Comparator;
import java.util.List;

public class ReaperPetEntity extends TamableAnimal implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(ReaperPetEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(ReaperPetEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(ReaperPetEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_state = SynchedEntityData.defineId(ReaperPetEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}

	public ReaperPetEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.REAPER_PET.get(), world);
	}

	public ReaperPetEntity(EntityType<ReaperPetEntity> type, Level world) {
		super(type, world);
		xpReward = 8;
		setNoAi(false);
		setMaxUpStep(1f);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "fishpet");
		this.entityData.define(DATA_state, 0);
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
		this.goalSelector.addGoal(1, new OwnerHurtByTargetGoal(this) {
			@Override
			public boolean canUse() {
				double x = ReaperPetEntity.this.getX();
				double y = ReaperPetEntity.this.getY();
				double z = ReaperPetEntity.this.getZ();
				Entity entity = ReaperPetEntity.this;
				Level world = ReaperPetEntity.this.level();
				return super.canUse() && reaperPetFollowable(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = ReaperPetEntity.this.getX();
				double y = ReaperPetEntity.this.getY();
				double z = ReaperPetEntity.this.getZ();
				Entity entity = ReaperPetEntity.this;
				Level world = ReaperPetEntity.this.level();
				return super.canContinueToUse() && reaperPetFollowable(entity);
			}
		});
		this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this) {
			@Override
			public boolean canUse() {
				double x = ReaperPetEntity.this.getX();
				double y = ReaperPetEntity.this.getY();
				double z = ReaperPetEntity.this.getZ();
				Entity entity = ReaperPetEntity.this;
				Level world = ReaperPetEntity.this.level();
				return super.canUse() && reaperPetFollowable(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = ReaperPetEntity.this.getX();
				double y = ReaperPetEntity.this.getY();
				double z = ReaperPetEntity.this.getZ();
				Entity entity = ReaperPetEntity.this;
				Level world = ReaperPetEntity.this.level();
				return super.canContinueToUse() && reaperPetFollowable(entity);
			}
		});
		this.targetSelector.addGoal(3, new HurtByTargetGoal(this).setAlertOthers());
		this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 2, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 4;
			}
		});
		this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.5, (float) 4, (float) 16, false) {
			@Override
			public boolean canUse() {
				double x = ReaperPetEntity.this.getX();
				double y = ReaperPetEntity.this.getY();
				double z = ReaperPetEntity.this.getZ();
				Entity entity = ReaperPetEntity.this;
				Level world = ReaperPetEntity.this.level();
				return super.canUse() && reaperPetFollowable(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = ReaperPetEntity.this.getX();
				double y = ReaperPetEntity.this.getY();
				double z = ReaperPetEntity.this.getZ();
				Entity entity = ReaperPetEntity.this;
				Level world = ReaperPetEntity.this.level();
				return super.canContinueToUse() && reaperPetFollowable(entity);
			}
		});
		this.goalSelector.addGoal(6, new TemptGoal(this, 0.4, Ingredient.of(CaerulaArborModItems.OCEAN_EYE.get()), false) {
			@Override
			public boolean canUse() {
				double x = ReaperPetEntity.this.getX();
				double y = ReaperPetEntity.this.getY();
				double z = ReaperPetEntity.this.getZ();
				Entity entity = ReaperPetEntity.this;
				Level world = ReaperPetEntity.this.level();
				return super.canUse() && preaperPetMovable(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = ReaperPetEntity.this.getX();
				double y = ReaperPetEntity.this.getY();
				double z = ReaperPetEntity.this.getZ();
				Entity entity = ReaperPetEntity.this;
				Level world = ReaperPetEntity.this.level();
				return super.canContinueToUse() && preaperPetMovable(entity);
			}
		});
		this.targetSelector.addGoal(7, new HurtByTargetGoal(this));
		this.goalSelector.addGoal(8, new RandomStrollGoal(this, 1) {
			@Override
			public boolean canUse() {
				double x = ReaperPetEntity.this.getX();
				double y = ReaperPetEntity.this.getY();
				double z = ReaperPetEntity.this.getZ();
				Entity entity = ReaperPetEntity.this;
				Level world = ReaperPetEntity.this.level();
				return super.canUse() && preaperPetMovable(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = ReaperPetEntity.this.getX();
				double y = ReaperPetEntity.this.getY();
				double z = ReaperPetEntity.this.getZ();
				Entity entity = ReaperPetEntity.this;
				Level world = ReaperPetEntity.this.level();
				return super.canContinueToUse() && preaperPetMovable(entity);
			}
		});
		this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
		this.goalSelector.addGoal(10, new FloatGoal(this));
	}

	@Override
	public MobType getMobType() {
		return MobType.WATER;
	}

	protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHitIn) {
		super.dropCustomDeathLoot(source, looting, recentlyHitIn);
		this.spawnAtLocation(new ItemStack(CaerulaArborModItems.BASE_EGG.get()));
	}

	@Override
	public SoundEvent getAmbientSound() {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.puffer_fish.ambient"));
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.puffer_fish.hurt"));
	}

	@Override
	public SoundEvent getDeathSound() {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.puffer_fish.death"));
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
        if (this != null) {
            if ((Entity) this instanceof ReaperPetEntity _datEntSetI)
                _datEntSetI.getEntityData().set(DATA_state, 0);
        }
        if (source.is(DamageTypes.DROWN))
			return false;
		return super.hurt(source, amount);
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
		InitAplusMagicProcedure.execute(this);
		return retval;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("Datastate", this.entityData.get(DATA_state));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("Datastate"))
			this.entityData.set(DATA_state, compound.getInt("Datastate"));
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
        if ((entity instanceof TamableAnimal _tamEnt ? (Entity) _tamEnt.getOwner() : null) == sourceentity) {
            if (((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == Blocks.AIR.asItem()
                    && ((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY).getItem() == Blocks.AIR.asItem()) {
                if ((LevelAccessor) world instanceof ServerLevel _level)
                    _level.sendParticles(ParticleTypes.HEART, x, y, z, 4, 0.8, 0.5, 0.8, 0.3);
                entity.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3((sourceentity.getX()), (sourceentity.getY()), (sourceentity.getZ())));
Mob _entity = (Mob) entity;
_entity.getNavigation().stop();
                if (entity instanceof ReaperPetEntity) {
                    ((ReaperPetEntity) entity).setAnimation("animation.reaperpet.interact");
                }
                return InteractionResult.SUCCESS;
            } else if (((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).is(ItemTags.create(new ResourceLocation("caerula_arbor_reunite:fish_food")))) {
LivingEntity _entity = (LivingEntity) entity;
_entity.setHealth(_entity.getMaxHealth());
((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).shrink(1);
                if ((LevelAccessor) world instanceof Level _level) {
                    if (!_level.isClientSide()) {
                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.dolphin.eat")), SoundSource.NEUTRAL, 1, 1);
                    } else {
                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.dolphin.eat")), SoundSource.NEUTRAL, 1, 1, false);
                    }
                }
                return InteractionResult.SUCCESS;
            } else if (((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY).is(ItemTags.create(new ResourceLocation("caerula_arbor_reunite:fish_food")))) {
LivingEntity _entity = (LivingEntity) entity;
if (!_entity.level().isClientSide())
                    _entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
                ((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY).shrink(1);
                if ((LevelAccessor) world instanceof Level _level) {
                    if (!_level.isClientSide()) {
                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.dolphin.eat")), SoundSource.NEUTRAL, 1, 1);
                    } else {
                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.dolphin.eat")), SoundSource.NEUTRAL, 1, 1, false);
                    }
                }
                return InteractionResult.SUCCESS;
            } else if (((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == Items.STICK) {
                if (sourceentity.isShiftKeyDown()) {
                    if (entity instanceof ReaperPetEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_state, 2);
                    if ((Entity) sourceentity instanceof Player _player && !_player.level().isClientSide())
                        _player.displayClientMessage(Component.literal((entity.getDisplayName().getString() + "" + Component.translatable("item.caerula_arbor_reunite.a_second_key.description_2").getString())), true);
                } else {
                    if ((entity instanceof ReaperPetEntity _datEntI ? _datEntI.getEntityData().get(DATA_state) : 0) == 0) {
                        if (entity instanceof ReaperPetEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_state, 1);
                        if ((Entity) sourceentity instanceof Player _player && !_player.level().isClientSide())
                            _player.displayClientMessage(Component.literal((entity.getDisplayName().getString() + "" + Component.translatable("item.caerula_arbor_reunite.a_second_key.description_1").getString())), true);
                    } else {
                        if (entity instanceof ReaperPetEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_state, 0);
                        if ((Entity) sourceentity instanceof Player _player && !_player.level().isClientSide())
                            _player.displayClientMessage(Component.literal((entity.getDisplayName().getString() + "" + Component.translatable("item.caerula_arbor_reunite.a_second_key.description_0").getString())), true);
                    }
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }
        return InteractionResult.PASS;
	}

	@Override
	public void baseTick() {
		super.baseTick();
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (this != null) {
            Entity owner = null;
            Entity enemy = null;
            double angle = 0;
            double atk = 0;
            if (((Entity) this instanceof ReaperPetEntity _datEntI ? _datEntI.getEntityData().get(DATA_state) : 0) == 2) {
                Mob _entity = (Mob) this;
                _entity.setTarget(null);
            }
            owner = (Entity) this instanceof TamableAnimal _tamEnt ? _tamEnt.getOwner() : null;
            enemy = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
            if (enemy == owner || (enemy instanceof TamableAnimal _tamEnt ? (Entity) _tamEnt.getOwner() : null) == owner) {
                if ((Entity) this instanceof Mob _entity)
                    _entity.setTarget(null);
            }
            if (tickCount % 15 == 0) {
                if (!(enemy == null) && enemy.isAlive() && isAlive()) {
                    if (!(owner == null)) {
                        if (owner instanceof LivingEntity _entity && !_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.BOOST_OF_SILENCE.get(), 20, 0));
                    }
                    LivingEntity _livingEntity12 = (LivingEntity) this;
                    atk = _livingEntity12.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity12.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0;
                    for (int index0 = 0; index0 < 120; index0++) {
                        angle = Mth.nextDouble(RandomSource.create(), 0, 6.283);
                        if (world instanceof ServerLevel _level)
                            _level.sendParticles(CaerulaArborModParticleTypes.NERVOUS_IMPAIRMENT.get(), (x + 4 * Math.sin(angle)), y, (z + 4 * Math.cos(angle)), 8, 0.1, 0.1, 0.1, 0.2);
                    }
                    final Vec3 _center = new Vec3(x, y, z);
                    List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(8 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                    for (Entity entityiterator : _entfound) {
                        if (!(entityiterator instanceof LivingEntity)) {
                            continue;
                        }
                        if (entityiterator == this) {
                            continue;
                        }
                        if (IsSameTeamProcedure.execute(this, entityiterator)) {
                            continue;
                        }
                        if (!(entityiterator instanceof Monster)) {
                            if (!((entityiterator instanceof Mob _mobEnt ? (Entity) _mobEnt.getTarget() : null) == owner || enemy == entityiterator)) {
                                continue;
                            }
                        }
                        if (distanceTo(entityiterator) <= 4) {
                            if (owner == entityiterator) {
                                RevivesPlayerSanityProcedure.execute(owner, atk * 12);
                                if(owner instanceof LivingEntity living){
                                    living.heal((float) atk);
                                }
                            } else {
                                DeductPlayerSanityProcedure.execute(entityiterator, atk * 12);
                            }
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

	@Override
	public AgeableMob getBreedOffspring(ServerLevel serverWorld, AgeableMob ageable) {
		ReaperPetEntity retval = CaerulaArborModEntities.REAPER_PET.get().create(serverWorld);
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
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.24);
		builder = builder.add(Attributes.MAX_HEALTH, 60);
		builder = builder.add(Attributes.ARMOR, 0);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 11);
		builder = builder.add(Attributes.FOLLOW_RANGE, 24);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 0.75);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.animationprocedure.equals("empty")) {
			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.15F && event.getLimbSwingAmount() < 0.15F))

					&& !this.isAggressive()) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.reaperpet.move"));
			}
			if (this.isAggressive() && event.isMoving()) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.reaperpet.sprint"));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.reaperpet.idle"));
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
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.reaperpet.attack"));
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
			this.remove(ReaperPetEntity.RemovalReason.KILLED);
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
		data.add(new AnimationController<>(this, "movement", 3, this::movementPredicate));
		data.add(new AnimationController<>(this, "attacking", 3, this::attackingPredicate));
		data.add(new AnimationController<>(this, "procedure", 3, this::procedurePredicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}

	private static boolean preaperPetMovable(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof ReaperPetEntity _datEntI ? _datEntI.getEntityData().get(ReaperPetEntity.DATA_state) : 0) != 2;
	}
	private static boolean reaperPetFollowable(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof ReaperPetEntity _datEntI ? _datEntI.getEntityData().get(ReaperPetEntity.DATA_state) : 0) == 0;
	}
}
