
package net.apocalypse.careunite.entity;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.procedures.*;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import net.apocalypse.careunite.core.IMCRSyncable;

import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.network.NetworkHooks;

import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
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
import net.minecraft.sounds.SoundEvent;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.nbt.CompoundTag;

import net.apocalypse.careunite.init.CaerulaArborModEntities;

import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ShulkerBullet;

public class OceanizedShulkerEntity extends Monster implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(OceanizedShulkerEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(OceanizedShulkerEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(OceanizedShulkerEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_SHOOT_DELAY = SynchedEntityData.defineId(OceanizedShulkerEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<String> DATA_DIRECTION = SynchedEntityData.defineId(OceanizedShulkerEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Boolean> DATA_WALKING = SynchedEntityData.defineId(OceanizedShulkerEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<Integer> DATA_PEEK_TIME = SynchedEntityData.defineId(OceanizedShulkerEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(OceanizedShulkerEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}

	public OceanizedShulkerEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.OCEANIZED_SHULKER.get(), world);
	}

	public OceanizedShulkerEntity(EntityType<OceanizedShulkerEntity> type, Level world) {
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
		this.entityData.define(TEXTURE, "oceanized_shulker");
		this.entityData.define(DATA_SHOOT_DELAY, 0);
		this.entityData.define(DATA_DIRECTION, "up");
		this.entityData.define(DATA_WALKING, false);
		this.entityData.define(DATA_PEEK_TIME, 0);
		this.entityData.define(DATA_VARIANT, 0);
	}

	public void setTexture(String texture) {
		this.entityData.set(TEXTURE, texture);
	}

	public String getTexture() {
		return this.entityData.get(TEXTURE);
	}

	@Override
	public boolean canCollideWith(Entity entity) {
		return true;
	}

	@Override
	public boolean canBeCollidedWith() {
		Entity entity = this;
		Level world = entity.level();
		double x = entity.getX();
		double y = entity.getY();
		double z = entity.getZ();
        return entity !=null && entity.isAlive();
	}

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 4;
			}

			@Override
			public boolean canUse() {
				double x = OceanizedShulkerEntity.this.getX();
				double y = OceanizedShulkerEntity.this.getY();
				double z = OceanizedShulkerEntity.this.getZ();
				Entity entity = OceanizedShulkerEntity.this;
				Level world = OceanizedShulkerEntity.this.level();
				return super.canUse() && shulkerWalking(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = OceanizedShulkerEntity.this.getX();
				double y = OceanizedShulkerEntity.this.getY();
				double z = OceanizedShulkerEntity.this.getZ();
				Entity entity = OceanizedShulkerEntity.this;
				Level world = OceanizedShulkerEntity.this.level();
				return super.canContinueToUse() && shulkerWalking(entity);
			}

		});
		this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
		this.goalSelector.addGoal(3, new RandomStrollGoal(this, 1) {
			@Override
			public boolean canUse() {
				double x = OceanizedShulkerEntity.this.getX();
				double y = OceanizedShulkerEntity.this.getY();
				double z = OceanizedShulkerEntity.this.getZ();
				Entity entity = OceanizedShulkerEntity.this;
				Level world = OceanizedShulkerEntity.this.level();
				return super.canUse() && shulkerWalking(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = OceanizedShulkerEntity.this.getX();
				double y = OceanizedShulkerEntity.this.getY();
				double z = OceanizedShulkerEntity.this.getZ();
				Entity entity = OceanizedShulkerEntity.this;
				Level world = OceanizedShulkerEntity.this.level();
				return super.canContinueToUse() && shulkerWalking(entity);
			}
		});
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this) {
			@Override
			public boolean canUse() {
				double x = OceanizedShulkerEntity.this.getX();
				double y = OceanizedShulkerEntity.this.getY();
				double z = OceanizedShulkerEntity.this.getZ();
				Entity entity = OceanizedShulkerEntity.this;
				Level world = OceanizedShulkerEntity.this.level();
				return super.canUse() && shulkerWalking(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = OceanizedShulkerEntity.this.getX();
				double y = OceanizedShulkerEntity.this.getY();
				double z = OceanizedShulkerEntity.this.getZ();
				Entity entity = OceanizedShulkerEntity.this;
				Level world = OceanizedShulkerEntity.this.level();
				return super.canContinueToUse() && shulkerWalking(entity);
			}
		});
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
	public SoundEvent getAmbientSound() {
		return SoundEvents.SHULKER_AMBIENT;
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return peekTime() > 0 ? SoundEvents.SHULKER_HURT : SoundEvents.SHULKER_HURT_CLOSED;
	}

	@Override
	public SoundEvent getDeathSound() {
		return SoundEvents.SHULKER_DEATH;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (peekTime() <= 0 && source.getDirectEntity() instanceof AbstractArrow)
			return false;
		if (source.is(DamageTypes.FALL))
			return false;
		if (source.is(DamageTypes.DROWN))
			return false;
		return super.hurt(source, amount);
	}

	@Override
	public void setHealth(float pHealth){
		if (pHealth <= 0 && shulkerStartWalk(this)) return;
		if (isBedrock() && peekTime() <= 0 && pHealth < this.getHealth()) return;
        super.setHealth(pHealth);
	}

	@Override
	public void die(DamageSource source) {
		if (!shulkerStartWalk(this)) super.die(source);
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
        if (this != null) {
            if (((Entity) this instanceof OceanizedShulkerEntity _datEntI ? _datEntI.getEntityData().get(DATA_VARIANT) : 0) == 0) {
                if ((Entity) this instanceof OceanizedShulkerEntity _datEntSetI)
                    _datEntSetI.getEntityData().set(DATA_VARIANT, Mth.nextInt(RandomSource.create(), 0, 1));
            }
        }
        return retval;
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand){
		InteractionResult sup = super.mobInteract(player, hand);
        InteractionResult ths = InteractionResult.PASS;
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (this != null && player != null) {
            if (((Entity) this instanceof OceanizedShulkerEntity _datEntI ? _datEntI.getEntityData().get(DATA_VARIANT) : 0) < 2) {
                if (((Entity) player instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == CaerulaArborModItems.COMPLEX_CHITIN.get()) {
                    if ((Entity) this instanceof OceanizedShulkerEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_VARIANT, 2);
                    if ((Entity) this instanceof LivingEntity _livingEntity5 && _livingEntity5.getAttributes().hasAttribute(Attributes.MAX_HEALTH))
                        _livingEntity5.getAttribute(Attributes.MAX_HEALTH)
                                .setBaseValue((((Entity) this instanceof LivingEntity _livingEntity4 && _livingEntity4.getAttributes().hasAttribute(Attributes.MAX_HEALTH) ? _livingEntity4.getAttribute(Attributes.MAX_HEALTH).getBaseValue() : 0) * 2));
                    if ((Entity) this instanceof LivingEntity _livingEntity7 && _livingEntity7.getAttributes().hasAttribute(Attributes.ARMOR))
                        _livingEntity7.getAttribute(Attributes.ARMOR)
                                .setBaseValue((((Entity) this instanceof LivingEntity _livingEntity6 && _livingEntity6.getAttributes().hasAttribute(Attributes.ARMOR) ? _livingEntity6.getAttribute(Attributes.ARMOR).getBaseValue() : 0) * 1.5));
                    if ((Entity) this instanceof LivingEntity _livingEntity9 && _livingEntity9.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get()))
                        _livingEntity9.getAttribute(BabelAttributes.DEFENSE.get())
                                .setBaseValue((((Entity) this instanceof LivingEntity _livingEntity8 && _livingEntity8.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())
                                        ? _livingEntity8.getAttribute(BabelAttributes.DEFENSE.get()).getBaseValue()
                                        : 0) + 5));
                    if ((Entity) this instanceof LivingEntity _livingEntity11 && _livingEntity11.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get()))
                        _livingEntity11.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get())
                                .setBaseValue((((Entity) this instanceof LivingEntity _livingEntity10 && _livingEntity10.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get())
                                        ? _livingEntity10.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get()).getBaseValue()
                                        : 0) + 35));
                    if ((Entity) this instanceof LivingEntity _livingEntity13 && _livingEntity13.getAttributes().hasAttribute(BabelAttributes.ELEMENTAL_RESISTANCE.get()))
                        _livingEntity13.getAttribute(BabelAttributes.ELEMENTAL_RESISTANCE.get())
                                .setBaseValue((((Entity) this instanceof LivingEntity _livingEntity12 && _livingEntity12.getAttributes().hasAttribute(BabelAttributes.ELEMENTAL_RESISTANCE.get())
                                        ? _livingEntity12.getAttribute(BabelAttributes.ELEMENTAL_RESISTANCE.get()).getBaseValue()
                                        : 0) + 35));
                    ((Entity) player instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).shrink(1);
                    if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.smithing_table.use")), SoundSource.HOSTILE, 1, 1);
                        } else {
                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.smithing_table.use")), SoundSource.HOSTILE, 1, 1, false);
                        }
                    }
                    if ((Entity) this instanceof LivingEntity _entity)
                        _entity.setHealth((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1);
                    if ((Entity) player instanceof ServerPlayer _player) {
                        Advancement _adv = _player.server.getAdvancements().getAdvancement(new ResourceLocation("caerula_arbor_reunite:construction"));
                        AdvancementProgress _ap = _player.getAdvancements().getOrStartProgress(_adv);
                        if (!_ap.isDone()) {
                            for (String criteria : _ap.getRemainingCriteria())
                                _player.getAdvancements().award(_adv, criteria);
                        }
                    }
                    ths = InteractionResult.SUCCESS;
                } else if (((Entity) player instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == Blocks.BEDROCK.asItem()) {
                    if ((Entity) this instanceof OceanizedShulkerEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_VARIANT, 3);
                    if ((Entity) this instanceof LivingEntity _livingEntity25 && _livingEntity25.getAttributes().hasAttribute(Attributes.MAX_HEALTH))
                        _livingEntity25.getAttribute(Attributes.MAX_HEALTH)
                                .setBaseValue((((Entity) this instanceof LivingEntity _livingEntity24 && _livingEntity24.getAttributes().hasAttribute(Attributes.MAX_HEALTH) ? _livingEntity24.getAttribute(Attributes.MAX_HEALTH).getBaseValue() : 0) * 18));
                    if ((Entity) this instanceof LivingEntity _livingEntity27 && _livingEntity27.getAttributes().hasAttribute(Attributes.ARMOR))
                        _livingEntity27.getAttribute(Attributes.ARMOR)
                                .setBaseValue((((Entity) this instanceof LivingEntity _livingEntity26 && _livingEntity26.getAttributes().hasAttribute(Attributes.ARMOR) ? _livingEntity26.getAttribute(Attributes.ARMOR).getBaseValue() : 0) * 10));
                    if ((Entity) this instanceof LivingEntity _livingEntity29 && _livingEntity29.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get()))
                        _livingEntity29.getAttribute(BabelAttributes.DEFENSE.get())
                                .setBaseValue((((Entity) this instanceof LivingEntity _livingEntity28 && _livingEntity28.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())
                                        ? _livingEntity28.getAttribute(BabelAttributes.DEFENSE.get()).getBaseValue()
                                        : 0) + 32767));
                    if ((Entity) this instanceof LivingEntity _livingEntity31 && _livingEntity31.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get()))
                        _livingEntity31.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get())
                                .setBaseValue((((Entity) this instanceof LivingEntity _livingEntity30 && _livingEntity30.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get())
                                        ? _livingEntity30.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get()).getBaseValue()
                                        : 0) + 100));
                    if ((Entity) this instanceof LivingEntity _livingEntity33 && _livingEntity33.getAttributes().hasAttribute(BabelAttributes.ELEMENTAL_RESISTANCE.get()))
                        _livingEntity33.getAttribute(BabelAttributes.ELEMENTAL_RESISTANCE.get())
                                .setBaseValue((((Entity) this instanceof LivingEntity _livingEntity32 && _livingEntity32.getAttributes().hasAttribute(BabelAttributes.ELEMENTAL_RESISTANCE.get())
                                        ? _livingEntity32.getAttribute(BabelAttributes.ELEMENTAL_RESISTANCE.get()).getBaseValue()
                                        : 0) + 100));
                    ((Entity) player instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).shrink(1);
                    if ((Entity) this instanceof LivingEntity _entity)
                        _entity.setHealth((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1);
                    if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.smithing_table.use")), SoundSource.HOSTILE, 1, 1);
                        } else {
                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.smithing_table.use")), SoundSource.HOSTILE, 1, 1, false);
                        }
                    }
                    ths = InteractionResult.SUCCESS;
                }
            }
        }
        if (ths == InteractionResult.PASS) return sup;
		return ths;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("DataSHOOT_DELAY", this.entityData.get(DATA_SHOOT_DELAY));
		compound.putString("DataDIRECTION", this.entityData.get(DATA_DIRECTION));
		compound.putBoolean("DataWALKING", this.entityData.get(DATA_WALKING));
		compound.putInt("DataPEEK_TIME", this.entityData.get(DATA_PEEK_TIME));
		compound.putInt("DataVARIANT", this.entityData.get(DATA_VARIANT));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("DataSHOOT_DELAY"))
			this.entityData.set(DATA_SHOOT_DELAY, compound.getInt("DataSHOOT_DELAY"));
		if (compound.contains("DataDIRECTION"))
			this.entityData.set(DATA_DIRECTION, compound.getString("DataDIRECTION"));
		if (compound.contains("DataWALKING"))
			this.entityData.set(DATA_WALKING, compound.getBoolean("DataWALKING"));
		if (compound.contains("DataPEEK_TIME"))
			this.entityData.set(DATA_PEEK_TIME, compound.getInt("DataPEEK_TIME"));
		if (compound.contains("DataVARIANT"))
			this.entityData.set(DATA_VARIANT, compound.getInt("DataVARIANT"));
	}

	@Override
	public void baseTick() {
		super.baseTick();
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (this != null) {
            Direction dire = Direction.NORTH;
            Direction curDire = Direction.NORTH;
            String curDIreName = "";
            boolean isAttached = false;
            Entity enemy = null;
            double peekTime = 0;
            double shootDelay = 0;
            double variant = 0;
            if (isAlive()) {
                if (tickCount <= 3) {
                    setYRot(0);
                    setXRot(0);
                    setYBodyRot(getYRot());
                    setYHeadRot(getYRot());
                    yRotO = getYRot();
                    xRotO = getXRot();
                    if ((Entity) this instanceof LivingEntity _entity) {
                        _entity.yBodyRotO = _entity.getYRot();
                        _entity.yHeadRotO = _entity.getYRot();
                    }
                }
                variant = (Entity) this instanceof OceanizedShulkerEntity _datEntI ? _datEntI.getEntityData().get(DATA_VARIANT) : 0;
                if (variant == 1) {
                    if ((Entity) this instanceof OceanizedShulkerEntity animatable)
                        animatable.setTexture("oceanized_shulker_white");
                } else if (variant == 2) {
                    if ((Entity) this instanceof OceanizedShulkerEntity animatable)
                        animatable.setTexture("oceanized_shulker_complex");
                } else if (variant == 3) {
                    if ((Entity) this instanceof OceanizedShulkerEntity animatable)
                        animatable.setTexture("oceanized_shulker_bedrock");
                } else {
                    if ((Entity) this instanceof OceanizedShulkerEntity animatable)
                        animatable.setTexture("oceanized_shulker");
                }
                curDIreName = (Entity) this instanceof OceanizedShulkerEntity _datEntS ? _datEntS.getEntityData().get(DATA_DIRECTION) : "";
                dire = Direction.byName(curDIreName);
                peekTime = (Entity) this instanceof OceanizedShulkerEntity _datEntI ? _datEntI.getEntityData().get(DATA_PEEK_TIME) : 0;
                shootDelay = (Entity) this instanceof OceanizedShulkerEntity _datEntI ? _datEntI.getEntityData().get(DATA_SHOOT_DELAY) : 0;
                isAttached = !((Entity) this instanceof OceanizedShulkerEntity _datEntL11 && _datEntL11.getEntityData().get(DATA_WALKING));
                if (isAttached) {
                    if (!canShulkerStay(world, x, y, z, curDire)) {
                        dire = getShulkerDirection(world, x, y, z);
                        if (!(dire == null)) {
                            if ((Entity) this instanceof OceanizedShulkerEntity _datEntSetS)
                                _datEntSetS.getEntityData().set(DATA_DIRECTION, dire.toString());
                        } else {
							if (this != null) {
								double dx = 0;
								double dy = 0;
								double dz = 0;
								Direction tDIre = Direction.NORTH;
								for (int index0 = 0; index0 < 5; index0++) {
									dx = Mth.nextInt(RandomSource.create(), -9, 9);
									dy = Mth.nextInt(RandomSource.create(), -9, 9);
									dz = Mth.nextInt(RandomSource.create(), -9, 9);
									if (y + dy < -63) {
										continue;
									}
									tDIre = getShulkerDirection(world, x + dx, y + dy, z + dz);
									if (!(tDIre == null)) {
										if (world instanceof Level _level) {
											if (!_level.isClientSide()) {
												_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.shulker.teleport")), SoundSource.HOSTILE, 1, 1);
											} else {
												_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.shulker.teleport")), SoundSource.HOSTILE, 1, 1, false);
											}
										}
										Entity _ent = this;
										_ent.teleportTo((x + dx), (y + dy), (z + dz));
										if (_ent instanceof ServerPlayer _serverPlayer)
											_serverPlayer.connection.teleport((x + dx), (y + dy), (z + dz), _ent.getYRot(), _ent.getXRot());
										if ((Entity) this instanceof OceanizedShulkerEntity _datEntSetS)
											_datEntSetS.getEntityData().set(DATA_DIRECTION, tDIre.toString());
										break;
									}
								}
							}
						}
                    }
                    setDeltaMovement(new Vec3(0, 0, 0));
                    if (!world.isClientSide()) {
                        if (peekTime <= 0) {
                            if (Math.random() < 0.01) {
                                if ((Entity) this instanceof OceanizedShulkerEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_PEEK_TIME, Mth.nextInt(RandomSource.create(), 60, 160));
                                if (Math.random() < 0.5) {
                                    if (this instanceof OceanizedShulkerEntity) {
                                        ((OceanizedShulkerEntity) this).setAnimation("animation.oceanized_shulker.open1");
                                    }
                                } else {
                                    if (this instanceof OceanizedShulkerEntity) {
                                        ((OceanizedShulkerEntity) this).setAnimation("animation.oceanized_shulker.open2");
                                    }
                                }
                                if (world instanceof Level _level) {
                                    if (!_level.isClientSide()) {
                                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.shulker.open")), SoundSource.HOSTILE, 1, 1);
                                    } else {
                                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.shulker.open")), SoundSource.HOSTILE, 1, 1, false);
                                    }
                                }
                            }
                        } else {
                            if (peekTime <= 1) {
                                if (Math.random() < 0.5) {
                                    if (this instanceof OceanizedShulkerEntity) {
                                        ((OceanizedShulkerEntity) this).setAnimation("animation.oceanized_shulker.close1");
                                    }
                                } else {
                                    if (this instanceof OceanizedShulkerEntity) {
                                        ((OceanizedShulkerEntity) this).setAnimation("animation.oceanized_shulker.close2");
                                    }
                                }
                                if (world instanceof Level _level) {
                                    if (!_level.isClientSide()) {
                                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.shulker.close")), SoundSource.HOSTILE, 1, 1);
                                    } else {
                                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.shulker.close")), SoundSource.HOSTILE, 1, 1, false);
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if ((Entity) this instanceof OceanizedShulkerEntity _datEntSetS)
                        _datEntSetS.getEntityData().set(DATA_DIRECTION, "up");
                }
                if (peekTime <= 0) {
                    if (variant == 2) {
                        LivingEntity _entity = (LivingEntity) this;
                        if (!_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.SHULKER_BUFF.get(), 5, 2, false, false));
                    } else if (variant == 3) {
                        LivingEntity _entity = (LivingEntity) this;
                        if (!_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.SHULKER_BUFF.get(), 5, 9, false, false));
                    } else {
                        if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.SHULKER_BUFF.get(), 5, 0, false, false));
                    }
                } else {
                    if ((Entity) this instanceof OceanizedShulkerEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_PEEK_TIME, (int) (peekTime - 1));
                    LivingEntity _entity = (LivingEntity) this;
                    _entity.removeEffect(CaerulaArborModMobEffects.SHULKER_BUFF.get());
                }
                enemy = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                if (shootDelay <= 0) {
                    if (!(enemy == null) && enemy.isAlive()) {
                        if (distanceTo(enemy) <= 24) {
                            if ((Entity) this instanceof OceanizedShulkerEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_SHOOT_DELAY, Mth.nextInt(RandomSource.create(), 40, 60));
                            if ((Entity) this instanceof OceanizedShulkerEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_PEEK_TIME, 20);
                            if (isAttached) {
                                if (Math.random() < 0.5) {
                                    if (this instanceof OceanizedShulkerEntity) {
                                        ((OceanizedShulkerEntity) this).setAnimation("animation.oceanized_shulker.attack1");
                                    }
                                } else {
                                    if (this instanceof OceanizedShulkerEntity) {
                                        ((OceanizedShulkerEntity) this).setAnimation("animation.oceanized_shulker.attack2");
                                    }
                                }
                            } else {
                                if (this instanceof OceanizedShulkerEntity) {
                                    ((OceanizedShulkerEntity) this).setAnimation("animation.oceanized_shulker.attack_withfeet");
                                }
                                LivingEntity _entity = (LivingEntity) this;
                                if (!_entity.level().isClientSide())
                                    _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 9, false, false));
                            }
                            shootShulkerBullet(world, x, y, z, this, enemy);
                            if (Math.random() < 0.5) {
                                shootShulkerBullet(world, x, y, z, this, enemy);
                            }
                        }
                    }
                } else {
                    if ((Entity) this instanceof OceanizedShulkerEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_SHOOT_DELAY, (int) (shootDelay - 1));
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
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.2);
		builder = builder.add(Attributes.MAX_HEALTH, 55);
		builder = builder.add(Attributes.ARMOR, 5);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 3);
		builder = builder.add(Attributes.FOLLOW_RANGE, 24);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.isDeadOrDying()) {
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.oceanized_shulker.die"));
		}
		if (this.animationprocedure.equals("empty")) {
			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.1F && event.getLimbSwingAmount() < 0.1F))
) {
				if (this.isWalking())
					return event.setAndContinue(RawAnimation.begin().thenLoop("animation.oceanized_shulker.move"));
				if (peekTime() <= 0) event.setAndContinue(RawAnimation.begin().thenLoop("animation.oceanized_shulker.idle"));
				event.setAndContinue(RawAnimation.begin().thenLoop("animation.oceanized_shulker.idle_peeking"));
			}
			if (this.isWalking())
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.oceanized_shulker.idel_withfeet"));
			else{
				if (this.peekTime() > 0) return event.setAndContinue(RawAnimation.begin().thenLoop("animation.oceanized_shulker.idle_peeking"));
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.oceanized_shulker.idle"));
			}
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
		if (this.deathTime >= 20) {
			this.remove(OceanizedShulkerEntity.RemovalReason.KILLED);
            LevelAccessor world = this.level();
            double x = this.getX();
            double y = this.getY();
            double z = this.getZ();
            if (this != null) {
                double v = 0;
                if (world.getLevelData().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
                    v = (Entity) this instanceof OceanizedShulkerEntity _datEntI ? _datEntI.getEntityData().get(DATA_VARIANT) : 0;
                    if (v == 2) {
                        if (world instanceof ServerLevel _level) {
                            ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack(CaerulaArborModItems.COMPLEX_CHITIN.get()));
                            entityToSpawn.setPickUpDelay(10);
                            entityToSpawn.setUnlimitedLifetime();
                            _level.addFreshEntity(entityToSpawn);
                        }
                    } else if (v == 3) {
                        if (world instanceof ServerLevel _level) {
                            ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack(Blocks.BEDROCK));
                            entityToSpawn.setPickUpDelay(5);
                            entityToSpawn.setUnlimitedLifetime();
                            _level.addFreshEntity(entityToSpawn);
                        }
                    }
                }
            }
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
		data.add(new AnimationController<>(this, "procedure", 2, this::procedurePredicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}

	public boolean isWalking(){
		return this.entityData.get(DATA_WALKING);
	}

	private int peekTime(){
		return this.entityData.get(DATA_PEEK_TIME);
	}

	public Direction getAttachDirection(){
		return Direction.byName(this.entityData.get(DATA_DIRECTION));
	}

	private boolean isBedrock(){
		return this.entityData.get(DATA_VARIANT) == 3;
	}

	private static Direction getShulkerDirection(LevelAccessor world, double x, double y, double z) {
        if (world.getBlockFloorHeight(BlockPos.containing(x, y, z)) > 0) {
			return null;
		}
		for (Direction directioniterator : Direction.values()) {
			if (canShulkerStay(world, x, y, z, directioniterator)) {
				return directioniterator;
			}
		}
		return null;
	}
	private static void shootShulkerBullet(LevelAccessor world, double x, double y, double z, Entity entity, Entity target) {
		if (entity == null || target == null)
			return;
		if (entity instanceof OceanizedShulkerEntity living && world instanceof ServerLevel _level) {
			Direction dire = living.getAttachDirection();
			Direction.Axis axis = dire != null ? dire.getAxis() : Direction.Axis.Y;
			ShulkerBullet sBullet = new ShulkerBullet(_level, living, target, axis);
			sBullet.getPersistentData().putBoolean("oceanized", true);
			_level.addFreshEntity(sBullet);
		}
		if (world instanceof Level _level) {
			if (!_level.isClientSide()) {
				_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.shulker.shoot")), SoundSource.HOSTILE, 1, 1);
			} else {
				_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.shulker.shoot")), SoundSource.HOSTILE, 1, 1, false);
			}
		}
	}
	private static boolean shulkerWalking(Entity entity) {
		if (entity == null)
			return false;
		if (entity.isAlive()) {
			return entity instanceof OceanizedShulkerEntity _datEntL1 && _datEntL1.getEntityData().get(OceanizedShulkerEntity.DATA_WALKING);
		}
		return false;
	}

	private static boolean canShulkerStay(LevelAccessor world, double x, double y, double z, Direction dire) {
		if (dire == null)
			return false;
		Direction opposite = Direction.NORTH;
		opposite = dire.getOpposite();
		return world.getBlockState(BlockPos.containing(x + opposite.getStepX(), y + opposite.getStepY(), z + opposite.getStepZ())).isFaceSturdy(world, BlockPos.containing(x + opposite.getStepX(), y + opposite.getStepY(), z + opposite.getStepZ()),
				dire);
	}
	private static boolean shulkerStartWalk(Entity entity) {
		if (entity == null)
			return false;
		if (!(entity instanceof OceanizedShulkerEntity _datEntL0 && _datEntL0.getEntityData().get(OceanizedShulkerEntity.DATA_WALKING))) {
			if (entity instanceof LivingEntity _livingEntity2 && _livingEntity2.getAttributes().hasAttribute(Attributes.MAX_HEALTH))
				_livingEntity2.getAttribute(Attributes.MAX_HEALTH)
						.setBaseValue(((entity instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(Attributes.MAX_HEALTH) ? _livingEntity1.getAttribute(Attributes.MAX_HEALTH).getBaseValue() : 0) * 0.6));
			if (entity instanceof LivingEntity _livingEntity4 && _livingEntity4.getAttributes().hasAttribute(Attributes.ARMOR))
				_livingEntity4.getAttribute(Attributes.ARMOR)
						.setBaseValue(((entity instanceof LivingEntity _livingEntity3 && _livingEntity3.getAttributes().hasAttribute(Attributes.ARMOR) ? _livingEntity3.getAttribute(Attributes.ARMOR).getBaseValue() : 0) * 0.4));
			if (entity instanceof LivingEntity _entity)
				_entity.setHealth(entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1);
			if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
				_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 20, 9, false, false));
			if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
				_entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 9, false, false));
			if (entity instanceof OceanizedShulkerEntity) {
				((OceanizedShulkerEntity) entity).setAnimation("animation.oceanized_shulker.rise");
			}
			if (entity instanceof OceanizedShulkerEntity _datEntSetL)
				_datEntSetL.getEntityData().set(OceanizedShulkerEntity.DATA_WALKING, true);
			if (entity instanceof OceanizedShulkerEntity _datEntSetI)
				_datEntSetI.getEntityData().set(OceanizedShulkerEntity.DATA_PEEK_TIME, 0);
			return true;
		}
		return false;
	}
}
