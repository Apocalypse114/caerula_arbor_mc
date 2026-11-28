
package net.apocalypse.careunite.entity;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.core.IMCRSyncable;
import net.apocalypse.careunite.init.*;
import net.apocalypse.careunite.procedures.CorruptedSpawnMobsProcedure;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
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

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SkadiCorruptedEntity extends Monster implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(SkadiCorruptedEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(SkadiCorruptedEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(SkadiCorruptedEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_convertP = SynchedEntityData.defineId(SkadiCorruptedEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Boolean> DATA_mayCorrupt = SynchedEntityData.defineId(SkadiCorruptedEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<Integer> DATA_duration = SynchedEntityData.defineId(SkadiCorruptedEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_convertTick = SynchedEntityData.defineId(SkadiCorruptedEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_deal = SynchedEntityData.defineId(SkadiCorruptedEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_phase = SynchedEntityData.defineId(SkadiCorruptedEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}
	private final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(), ServerBossEvent.BossBarColor.RED, ServerBossEvent.BossBarOverlay.NOTCHED_6);

	public SkadiCorruptedEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.SKADI_CORRUPTED.get(), world);
	}

	public SkadiCorruptedEntity(EntityType<SkadiCorruptedEntity> type, Level world) {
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
		this.entityData.define(TEXTURE, "skadi_corrupted_0");
		this.entityData.define(DATA_convertP, 900);
		this.entityData.define(DATA_mayCorrupt, true);
		this.entityData.define(DATA_duration, 0);
		this.entityData.define(DATA_convertTick, 1000);
		this.entityData.define(DATA_deal, 0);
		this.entityData.define(DATA_phase, 0);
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
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 4;
			}

			@Override
			public boolean canUse() {
				double x = SkadiCorruptedEntity.this.getX();
				double y = SkadiCorruptedEntity.this.getY();
				double z = SkadiCorruptedEntity.this.getZ();
				Entity entity = SkadiCorruptedEntity.this;
				Level world = SkadiCorruptedEntity.this.level();
				return super.canUse() && isCorruptedDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = SkadiCorruptedEntity.this.getX();
				double y = SkadiCorruptedEntity.this.getY();
				double z = SkadiCorruptedEntity.this.getZ();
				Entity entity = SkadiCorruptedEntity.this;
				Level world = SkadiCorruptedEntity.this.level();
				return super.canContinueToUse() && isCorruptedDurative(entity);
			}

		});
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true, false));
		this.targetSelector.addGoal(4, new NearestAttackableTargetGoal(this, SnowGolem.class, true, false));
		this.goalSelector.addGoal(5, new RandomStrollGoal(this, 1) {
			@Override
			public boolean canUse() {
				double x = SkadiCorruptedEntity.this.getX();
				double y = SkadiCorruptedEntity.this.getY();
				double z = SkadiCorruptedEntity.this.getZ();
				Entity entity = SkadiCorruptedEntity.this;
				Level world = SkadiCorruptedEntity.this.level();
				return super.canUse() && isCorruptedDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = SkadiCorruptedEntity.this.getX();
				double y = SkadiCorruptedEntity.this.getY();
				double z = SkadiCorruptedEntity.this.getZ();
				Entity entity = SkadiCorruptedEntity.this;
				Level world = SkadiCorruptedEntity.this.level();
				return super.canContinueToUse() && isCorruptedDurative(entity);
			}
		});
		this.goalSelector.addGoal(6, new OpenDoorGoal(this, true));
		this.goalSelector.addGoal(7, new OpenDoorGoal(this, false));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this) {
			@Override
			public boolean canUse() {
				double x = SkadiCorruptedEntity.this.getX();
				double y = SkadiCorruptedEntity.this.getY();
				double z = SkadiCorruptedEntity.this.getZ();
				Entity entity = SkadiCorruptedEntity.this;
				Level world = SkadiCorruptedEntity.this.level();
				return super.canUse() && isCorruptedDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = SkadiCorruptedEntity.this.getX();
				double y = SkadiCorruptedEntity.this.getY();
				double z = SkadiCorruptedEntity.this.getZ();
				Entity entity = SkadiCorruptedEntity.this;
				Level world = SkadiCorruptedEntity.this.level();
				return super.canContinueToUse() && isCorruptedDurative(entity);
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
	public SoundEvent getHurtSound(DamageSource ds) {
		return CaerulaArborModSounds.SEABORN_MASSIVE_HURT.get();
	}

	@Override
	public SoundEvent getDeathSound() {
		return CaerulaArborModSounds.SEABORN_MASSIVE_DEATH.get();
	}
	
	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (source.is(DamageTypes.IN_FIRE))
			return false;
		if (source.is(DamageTypes.DROWN))
			return false;
		float newAmount = amount;
		if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)){
			int p = getPhase();
			if(p<0.5) newAmount = amount * 0.15f;
			else if(p<1.5) newAmount = amount * 0.5f;
		}
		return super.hurt(source, newAmount);
	}

	@Override
	public boolean doHurtTarget(Entity pEntity){
        LevelAccessor world = this.level();
        if (pEntity != null && this != null) {
            CaerulaArborMod.queueServerWork(24, () -> {
                if (isAlive() && isCorruptedDurative(this)) {
                    if (distanceTo(pEntity) <= 2.25) {
                        if (this != null) {
                            double d = 0;
                            d = (Entity) this instanceof LivingEntity _livingEntity0 && _livingEntity0.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity0.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0;
                            final Vec3 _center = new Vec3((getX()), (getY()), (getZ()));
                            List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(6 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                            for (Entity entityiterator : _entfound) {
                                if (!(entityiterator instanceof LivingEntity)) {
                                    continue;
                                }
                                if (this == entityiterator) {
                                    continue;
                                }
                                if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
                                    continue;
                                }
                                if (distanceTo(entityiterator) <= 3) {
                                    entityiterator.hurt(
                                            new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:general_seaborn_attack"))), this),
                                            (float) d);
                                    if (this == null || entityiterator == null)
                                        continue;
                                    Vec3 pushVec = position().vectorTo(entityiterator.position());
                                    if(pushVec.lengthSqr() < 0.0001) pushVec = new Vec3(0,0,1);
                                    else pushVec = pushVec.normalize();
                                    pushVec = pushVec.scale(1.25);
                                    entityiterator.push(pushVec.x, pushVec.y, pushVec.z);
                                }
                            }
                        }
                        if ((Entity) this instanceof SkadiCorruptedEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_duration, 40);
                    }
                }
            });
        }
        return true;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("DataconvertP", this.entityData.get(DATA_convertP));
		compound.putBoolean("DatamayCorrupt", this.entityData.get(DATA_mayCorrupt));
		compound.putInt("Dataduration", this.entityData.get(DATA_duration));
		compound.putInt("DataconvertTick", this.entityData.get(DATA_convertTick));
		compound.putInt("Datadeal", this.entityData.get(DATA_deal));
		compound.putInt("Dataphase", this.entityData.get(DATA_phase));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("DataconvertP"))
			this.entityData.set(DATA_convertP, compound.getInt("DataconvertP"));
		if (compound.contains("DatamayCorrupt"))
			this.entityData.set(DATA_mayCorrupt, compound.getBoolean("DatamayCorrupt"));
		if (compound.contains("Dataduration"))
			this.entityData.set(DATA_duration, compound.getInt("Dataduration"));
		if (compound.contains("DataconvertTick"))
			this.entityData.set(DATA_convertTick, compound.getInt("DataconvertTick"));
		if (compound.contains("Datadeal"))
			this.entityData.set(DATA_deal, compound.getInt("Datadeal"));
		if (compound.contains("Dataphase"))
			this.entityData.set(DATA_phase, compound.getInt("Dataphase"));
	}

	@Override
	public void baseTick() {
		super.baseTick();
		LevelAccessor world = this.level();
		double x = this.getX();
		double y = this.getY();
		double z = this.getZ();
		if (this != null) {
			double dura = 0;
			double conv = 0;
			double deal = 0;
			double phase = 0;
			double converT = 0;
			double gap = 0;
			double nn = 0;
			converT = (Entity) this instanceof SkadiCorruptedEntity _datEntI ? _datEntI.getEntityData().get(DATA_convertTick) : 0;
			if (converT < 999) {
				if (converT > 0) {
					if ((Entity) this instanceof SkadiCorruptedEntity _datEntSetL)
						_datEntSetL.getEntityData().set(DATA_mayCorrupt, false);
					if ((Entity) this instanceof SkadiCorruptedEntity _datEntSetI)
						_datEntSetI.getEntityData().set(DATA_convertTick, (int) (converT - 1));
				} else {
					for (Entity entityiterator : new ArrayList<>(world.players())) {
						if ((entityiterator != null ? distanceTo(entityiterator) : -1) < 32) {
							if (entityiterator instanceof Player _player && !_player.level().isClientSide())
								_player.displayClientMessage(Component.literal((Component.translatable("entity.caerula_arbor_reunite.skadi_corrupted.convert").getString())), false);
						}
					}
					if (world instanceof ServerLevel _level) {
						ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack(CaerulaArborModItems.TEAR_ISHARMLA.get()));
						entityToSpawn.setPickUpDelay(10);
						entityToSpawn.setUnlimitedLifetime();
						_level.addFreshEntity(entityToSpawn);
					}
					if (world instanceof ServerLevel _level) {
						ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack(CaerulaArborModItems.INCANDESCENT_ANIMA.get()));
						entityToSpawn.setPickUpDelay(10);
						entityToSpawn.setUnlimitedLifetime();
						_level.addFreshEntity(entityToSpawn);
					}
					if (world instanceof ServerLevel _level) {
						ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack(CaerulaArborModItems.RECORD_UNDERTIDES.get()));
						entityToSpawn.setPickUpDelay(10);
						entityToSpawn.setUnlimitedLifetime();
						_level.addFreshEntity(entityToSpawn);
					}
					if (world instanceof Level _level) {
						if (!_level.isClientSide()) {
							_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:corrupted_convert")), SoundSource.HOSTILE, 2, 1);
						} else {
							_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:corrupted_convert")), SoundSource.HOSTILE, 2, 1, false);
						}
					}
					if ((Entity) this instanceof SkadiCorruptedEntity _datEntSetL)
						_datEntSetL.getEntityData().set(DATA_mayCorrupt, false);
					if (!level().isClientSide())
						discard();
					summonHurtSkadi(world, x, y, z);
				}
			}
			if (isAlive()) {
				if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
					_entity.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20, 0, false, false));
				conv = (Entity) this instanceof SkadiCorruptedEntity _datEntI ? _datEntI.getEntityData().get(DATA_convertP) : 0;
				dura = (Entity) this instanceof SkadiCorruptedEntity _datEntI ? _datEntI.getEntityData().get(DATA_duration) : 0;
				deal = (Entity) this instanceof SkadiCorruptedEntity _datEntI ? _datEntI.getEntityData().get(DATA_deal) : 0;
				phase = (Entity) this instanceof SkadiCorruptedEntity _datEntI ? _datEntI.getEntityData().get(DATA_phase) : 0;
				if (dura > 0) {
					if ((Entity) this instanceof SkadiCorruptedEntity _datEntSetI)
						_datEntSetI.getEntityData().set(DATA_duration, (int) (dura - 1));
				}
				if (conv > 0) {
					if (phase < 1.9) {
						if ((Entity) this instanceof SkadiCorruptedEntity _datEntSetI)
							_datEntSetI.getEntityData().set(DATA_convertP, (int) (conv - 1));
					}
				} else if (dura <= 0) {
					if (phase < 0.5) {
						if (this instanceof SkadiCorruptedEntity) {
							((SkadiCorruptedEntity) this).setAnimation("animation.skadi_corrupted.to_phase_2");
						}
						if ((Entity) this instanceof SkadiCorruptedEntity animatable)
							animatable.setTexture("skadi_corrupted_1");
						if ((Entity) this instanceof SkadiCorruptedEntity _datEntSetI)
							_datEntSetI.getEntityData().set(DATA_convertP, 1120);
						if ((Entity) this instanceof LivingEntity _entity)
							_entity.setHealth((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1);
						if ((Entity) this instanceof SkadiCorruptedEntity _datEntSetI)
							_datEntSetI.getEntityData().set(DATA_phase, 1);
						if ((Entity) this instanceof SkadiCorruptedEntity _datEntSetI)
							_datEntSetI.getEntityData().set(DATA_deal, 0);
						if ((Entity) this instanceof SkadiCorruptedEntity _datEntSetI)
							_datEntSetI.getEntityData().set(DATA_duration, 60);
						if ((Entity) this instanceof LivingEntity _livingEntity31 && _livingEntity31.getAttributes().hasAttribute(Attributes.ARMOR))
							_livingEntity31.getAttribute(Attributes.ARMOR)
									.setBaseValue((((Entity) this instanceof LivingEntity _livingEntity30 && _livingEntity30.getAttributes().hasAttribute(Attributes.ARMOR) ? _livingEntity30.getAttribute(Attributes.ARMOR).getBaseValue() : 0) * 1.5));
						if ((Entity) this instanceof SkadiCorruptedEntity _datEntSetL)
							_datEntSetL.getEntityData().set(DATA_mayCorrupt, true);
						if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 60, 9, false, false));
						if (!world.isClientSide()) {
							if (world instanceof Level _level) {
								if (!_level.isClientSide()) {
									_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence3")), SoundSource.HOSTILE, 2, 1);
								} else {
									_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence3")), SoundSource.HOSTILE, 2, 1, false);
								}
							}
						}
					} else if (phase < 1.5) {
						if (this instanceof SkadiCorruptedEntity) {
							((SkadiCorruptedEntity) this).setAnimation("animation.skadi_corrupted.to_phase_3");
						}
						if ((Entity) this instanceof SkadiCorruptedEntity animatable)
							animatable.setTexture("skadi_corrupted");
						if ((Entity) this instanceof SkadiCorruptedEntity _datEntSetI)
							_datEntSetI.getEntityData().set(DATA_convertP, 99999);
						LivingEntity _entity = (LivingEntity) this;
						_entity.setHealth(_entity.getMaxHealth());
						if ((Entity) this instanceof SkadiCorruptedEntity _datEntSetI)
							_datEntSetI.getEntityData().set(DATA_phase, 2);
						if ((Entity) this instanceof SkadiCorruptedEntity _datEntSetI)
							_datEntSetI.getEntityData().set(DATA_deal, 0);
						if ((Entity) this instanceof SkadiCorruptedEntity _datEntSetI)
							_datEntSetI.getEntityData().set(DATA_duration, 80);
						LivingEntity _livingEntity45 = (LivingEntity) this;
						if (_livingEntity45.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get())) {
							_livingEntity45.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get())
									.setBaseValue((_livingEntity45.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get())
											? _livingEntity45.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get()).getBaseValue()
											: 0) + 50);
						}
						LivingEntity _livingEntity47 = (LivingEntity) this;
						if (_livingEntity47.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE)) {
							_livingEntity47.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(
									(_livingEntity47.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity47.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() : 0) * 1.25);
						}
						if ((Entity) this instanceof SkadiCorruptedEntity _datEntSetL)
							_datEntSetL.getEntityData().set(DATA_mayCorrupt, true);
						if (!_entity.level().isClientSide())
							_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 80, 9, false, false));
						if (!world.isClientSide()) {
							if (world instanceof Level _level) {
								if (!_level.isClientSide()) {
									_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence4")), SoundSource.HOSTILE, 2, 1);
								} else {
									_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence4")), SoundSource.HOSTILE, 2, 1, false);
								}
							}
						}
					}
				}
				if (phase < 0.5) {
					gap = 300;
					nn = 3;
				} else if (phase < 1.5) {
					gap = 360;
					nn = 4;
				} else {
					gap = 300;
					nn = 5;
					if (tickCount % 20 == 5) {
						Entity corruptedEnemy = ((Mob) this).getTarget();
							double corruptedAtk = getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0;
							final Vec3 corruptedCenter = new Vec3(x, y, z);
							List<Entity> corruptedFound = world.getEntitiesOfClass(Entity.class, new AABB(corruptedCenter, corruptedCenter).inflate(24 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(corruptedCenter))).toList();
							for (Entity entityiterator : corruptedFound) {
								if (!(entityiterator instanceof LivingEntity)) {
									continue;
								}
								if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
									if (!(entityiterator == corruptedEnemy)) {
										continue;
									}
								}
								if (entityiterator == this) {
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
								if (new Object() {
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
								if (distanceTo(entityiterator) <= 12) {
									entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:sanity_break")))),
											(float) (corruptedAtk * 1.1));
								}
							}
							double corruptedDama = getMaxHealth() * 0.01;
							if (getHealth() > corruptedDama) {
								setHealth((float) (getHealth() - corruptedDama));
							} else {
								hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:oceankiller_damage")))), 99999);
							}
					}
					if (this != null) {
						double ang = 0;
						double r = 0;
						double t = 0;
						t = tickCount % 90;
						for (int index0 = 0; index0 < 20; index0++) {
							ang = Math.toRadians(index0 * 6 + t * 4);
							r = 11.5 + Math.sin(index0 * 12);
							if (world instanceof ServerLevel _level)
								_level.sendParticles(CaerulaArborModParticleTypes.CORRUPTED_FISH.get(), (x + r * Math.sin(ang)), (y + 0.15), (z + r * Math.cos(ang)), 1, 0, 0.25, 0, 0.2);
						}
					}
				}
				if (tickCount % 20 == 10) {
					double corruptedDdd = getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0;
					double corruptedHealPerc = phase > 0.5 ? 0.2 : 0.1;
					Entity corruptedTargetEnemy = ((Mob) this).getTarget();
					if (phase <= 1) {
                        if((Entity) this instanceof LivingEntity living){
                            living.heal((float) (corruptedDdd * corruptedHealPerc * 3));
                        }
                        if (phase > 0.5) {
							getEntityData().set(DATA_deal, (int) (getEntityData().get(DATA_deal) - corruptedDdd * corruptedHealPerc * 3));
						}
					}
					final Vec3 corruptedBonusCenter = new Vec3(x, y, z);
					List<Entity> corruptedBonusFound = world.getEntitiesOfClass(Entity.class, new AABB(corruptedBonusCenter, corruptedBonusCenter).inflate(32 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(corruptedBonusCenter))).toList();
					for (Entity bonusTarget : corruptedBonusFound) {
						boolean corruptedMayBonus = false;
						boolean corruptedIsSeaborn = false;
						if ((bonusTarget != null ? distanceTo(bonusTarget) : -1) <= 16) {
							if (bonusTarget.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
								corruptedMayBonus = true;
								corruptedIsSeaborn = true;
							}
							if (phase <= 1 && bonusTarget.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:is_humanside")))) {
								corruptedMayBonus = true;
								corruptedIsSeaborn = false;
							}
							if (bonusTarget == this) {
								continue;
							}
							if (corruptedMayBonus) {
                                if(bonusTarget instanceof LivingEntity living){
                                    living.heal((float) (corruptedDdd * corruptedHealPerc));
                                }
                                if (phase == 1 && !bonusTarget.getPersistentData().getBoolean("corruptedBonus1")) {
									if (bonusTarget instanceof LivingEntity _livingEntity10 && _livingEntity10.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE))
										_livingEntity10.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(_livingEntity10.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() + corruptedDdd * 0.4);
									if (bonusTarget instanceof LivingEntity _livingEntity12 && _livingEntity12.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get()))
										_livingEntity12.getAttribute(BabelAttributes.DEFENSE.get()).setBaseValue(_livingEntity12.getAttribute(BabelAttributes.DEFENSE.get()).getBaseValue() + corruptedDdd * 0.4);
									bonusTarget.getPersistentData().putBoolean("corruptedBonus1", true);
								}
								if (phase == 2 && !bonusTarget.getPersistentData().getBoolean("corruptedBonus2")) {
									if (bonusTarget instanceof LivingEntity _livingEntity16 && _livingEntity16.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE))
										_livingEntity16.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(_livingEntity16.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() + corruptedDdd);
									if (bonusTarget instanceof LivingEntity _livingEntity18 && _livingEntity18.getAttributes().hasAttribute(Attributes.MAX_HEALTH))
										_livingEntity18.getAttribute(Attributes.MAX_HEALTH).setBaseValue(_livingEntity18.getAttribute(Attributes.MAX_HEALTH).getBaseValue() + corruptedDdd);
									bonusTarget.getPersistentData().putBoolean("corruptedBonus2", true);
								}
								if (phase > 0.5 && corruptedIsSeaborn) {
									if (!bonusTarget.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:bossoffspring")))
											&& !bonusTarget.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanpet")))) {
										if (bonusTarget instanceof Mob _entity && corruptedTargetEnemy instanceof LivingEntity _ent)
											_entity.setTarget(_ent);
									}
								}
							}
						}
					}
				}
				if (tickCount % gap == 99) {
					assert Boolean.TRUE; //#dbg:SkadiCorruptedSkills:corruptedSpawnCheck
					CorruptedSpawnMobsProcedure.execute(world, x, y, z, this, nn);
				}
				if (this != null) {
					double phase1 = 0;
					double ang = 0;
					double r = 0;
					ang = Mth.nextDouble(RandomSource.create(), 0, 6.283);
					phase1 = (Entity) this instanceof SkadiCorruptedEntity _datEntI ? _datEntI.getEntityData().get(DATA_phase) : 0;
					for (int index0 = 0; index0 < (int) (phase1 + 1); index0++) {
						r = Mth.nextDouble(RandomSource.create(), 2, 3.5);
						if (world instanceof ServerLevel _level)
							_level.sendParticles(CaerulaArborModParticleTypes.CORRUPTED_FISH.get(), (x + r * Math.sin(ang)), (y + 0.25), (z + r * Math.cos(ang)), 1, 0, 0, 0, 0.2);
					}
				}
				if (!(phase > 1.5)) {
					if (deal >= ((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 0.75) {
						if ((Entity) this instanceof SkadiCorruptedEntity _datEntSetL)
							_datEntSetL.getEntityData().set(DATA_mayCorrupt, false);
					} else {
						if ((Entity) this instanceof SkadiCorruptedEntity _datEntSetL)
							_datEntSetL.getEntityData().set(DATA_mayCorrupt, true);
					}
				}
			}
		}
		if (entityData.get(DATA_mayCorrupt) || getPhase() >= 2) bossInfo.setColor(ServerBossEvent.BossBarColor.RED);
		else bossInfo.setColor(ServerBossEvent.BossBarColor.BLUE);
		this.refreshDimensions();
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand){
        if (player.getMainHandItem().getItem() == CaerulaArborModItems.CORRUPTED_HEART_SPAWNER.get()){
            entityData.set(DATA_convertP, 1);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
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

	public static void init() {
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
		double x = this.getX(), y = this.getY(), z = this.getZ();
		if(world instanceof Level level && !level.isClientSide()){
			level.playSound(
				null, BlockPos.containing(x, y, z), 
				ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:silence2")),
				SoundSource.NEUTRAL, 1, 1);
		}
		return retval;
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.12);
		builder = builder.add(Attributes.MAX_HEALTH, 405);
		builder = builder.add(Attributes.ARMOR, 9);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 15);
		builder = builder.add(Attributes.FOLLOW_RANGE, 36);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 10);
		builder = builder.add(CaerulaArborModAttributes.SANITY_MODIFIER.get(), 0.02);
		builder = builder.add(BabelAttributes.MAGIC_RESISTANCE.get(), 30);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.animationprocedure.equals("empty")) {
			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.1F && event.getLimbSwingAmount() < 0.1F))

			) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.skadi_corrupted.move"));
			}
			if (this.isDeadOrDying()) {
				return event.setAndContinue(RawAnimation.begin().thenPlay("animation.skadi_corrupted.convert_in_23"));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.skadi_corrupted.idle"));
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
		if (this.swinging && this.lastSwing + 40L <= level().getGameTime()) {
			this.swinging = false;
		}
		if (this.swinging && event.getController().getAnimationState() == AnimationController.State.STOPPED) {
			event.getController().forceAnimationReset();
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.skadi_corrupted.attack"));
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
		if (this.deathTime == 30) {
            LevelAccessor world = this.level();
            double x = this.getX();
            double y = this.getY();
            double z = this.getZ();
            if (this != null) {
                if ((Entity) this instanceof SkadiCorruptedEntity _datEntL0 && _datEntL0.getEntityData().get(DATA_mayCorrupt)) {
                    if (!world.isClientSide()) {
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:corrupted_corrupt")), SoundSource.HOSTILE, 2, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:corrupted_corrupt")), SoundSource.HOSTILE, 2, 1, false);
                            }
                        }
                    }
                    for (Entity entityiterator : new ArrayList<>(world.players())) {
                        if ((entityiterator != null ? distanceTo(entityiterator) : -1) < 32) {
                            if (entityiterator instanceof Player _player && !_player.level().isClientSide())
                                _player.displayClientMessage(Component.literal((Component.translatable("entity.caerula_arbor_reunite.skadi_corrupted.corrupted").getString())), false);
                        }
                    }
                    if (world instanceof ServerLevel _level) {
                        Entity entityToSpawn = CaerulaArborModEntities.ISHARMLA.get().spawn(_level, BlockPos.containing(x, y, z), MobSpawnType.MOB_SUMMONED);
                        if (entityToSpawn != null) {
                            entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
                        }
                    }
                } else {
                    if (!world.isClientSide()) {
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:corrupted_convert")), SoundSource.HOSTILE, 2, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:corrupted_convert")), SoundSource.HOSTILE, 2, 1, false);
                            }
                        }
                    }
                    for (Entity entityiterator : new ArrayList<>(world.players())) {
                        if ((entityiterator != null ? distanceTo(entityiterator) : -1) < 32) {
                            if (entityiterator instanceof Player _player && !_player.level().isClientSide())
                                _player.displayClientMessage(Component.literal((Component.translatable("entity.caerula_arbor_reunite.skadi_corrupted.convert").getString())), false);
                        }
                    }
                    if (world instanceof ServerLevel _level) {
                        ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack(CaerulaArborModItems.INCANDESCENT_ANIMA.get()));
                        entityToSpawn.setPickUpDelay(10);
                        entityToSpawn.setUnlimitedLifetime();
                        _level.addFreshEntity(entityToSpawn);
                    }
                    summonHurtSkadi(world, x, y, z);
                }
                if (world instanceof ServerLevel _level) {
                    ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack(CaerulaArborModItems.TEAR_ISHARMLA.get()));
                    entityToSpawn.setPickUpDelay(10);
                    _level.addFreshEntity(entityToSpawn);
                }
                if (world instanceof ServerLevel _level) {
                    ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, new ItemStack(CaerulaArborModItems.RECORD_UNDERTIDES.get()));
                    entityToSpawn.setPickUpDelay(10);
                    entityToSpawn.setUnlimitedLifetime();
                    _level.addFreshEntity(entityToSpawn);
                }
            }
            this.remove(SkadiCorruptedEntity.RemovalReason.KILLED);
			this.dropExperience();
		}
	}

	@Override
	public void setHealth(float pHealth){
		if (getPhase() < 2 && pHealth <= 0 && entityData.get(DATA_mayCorrupt)){
			entityData.set(DATA_convertP, 1);
			super.setHealth(this.getMaxHealth());
			return;
		}
		super.setHealth(pHealth);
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

	public int getPhase(){
		return entityData.get(DATA_phase);
	}

	private static boolean isCorruptedDurative(Entity entity) {
		if (entity == null)
			return false;
		if (!entity.isAlive()) {
			return false;
		}
		return (entity instanceof SkadiCorruptedEntity _datEntI ? _datEntI.getEntityData().get(SkadiCorruptedEntity.DATA_duration) : 0) <= 0;
	}
	private static void summonHurtSkadi(LevelAccessor world, double x, double y, double z) {
		if (world instanceof ServerLevel _level) {
			LivingEntity entityToSpawn = CaerulaArborModEntities.SKADI.get().spawn(_level, BlockPos.containing(x, y, z), MobSpawnType.MOB_SUMMONED);
			if (entityToSpawn != null) {
				entityToSpawn.setHealth(entityToSpawn.getMaxHealth() * 0.4f);
				entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
			}
		}
	}
}
