
package net.apocalypse.careunite.entity;
import net.apocalypse.careunite.init.CaerulaArborModSounds;

import com.susen36.babel.util.EPUtils;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.core.EnemyTargets;
import net.apocalypse.careunite.core.IMCRSyncable;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.procedures.*;
import net.minecraft.commands.arguments.EntityAnchorArgument;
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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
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
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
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
import java.util.Comparator;
import java.util.List;

public class UlpiansEntity extends TamableAnimal implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(UlpiansEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(UlpiansEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(UlpiansEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_duration = SynchedEntityData.defineId(UlpiansEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_skillp1 = SynchedEntityData.defineId(UlpiansEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_skillp2 = SynchedEntityData.defineId(UlpiansEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_bonus = SynchedEntityData.defineId(UlpiansEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}

	public UlpiansEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.ULPIANS.get(), world);
	}

	public UlpiansEntity(EntityType<UlpiansEntity> type, Level world) {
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
		this.entityData.define(TEXTURE, "hunter_ulpians");
		this.entityData.define(DATA_duration, 0);
		this.entityData.define(DATA_skillp1, 80);
		this.entityData.define(DATA_skillp2, 160);
		this.entityData.define(DATA_bonus, 0);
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
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 9;
			}

			@Override
			public boolean canUse() {
				double x = UlpiansEntity.this.getX();
				double y = UlpiansEntity.this.getY();
				double z = UlpiansEntity.this.getZ();
				Entity entity = UlpiansEntity.this;
				Level world = UlpiansEntity.this.level();
				return super.canUse() && isUlpuansDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = UlpiansEntity.this.getX();
				double y = UlpiansEntity.this.getY();
				double z = UlpiansEntity.this.getZ();
				Entity entity = UlpiansEntity.this;
				Level world = UlpiansEntity.this.level();
				return super.canContinueToUse() && isUlpuansDurative(entity);
			}

		});
		this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Monster.class, true, false));
		this.goalSelector.addGoal(4, new OpenDoorGoal(this, false));
		this.goalSelector.addGoal(5, new OpenDoorGoal(this, true));
		this.goalSelector.addGoal(6, new RandomStrollGoal(this, 1) {
			@Override
			public boolean canUse() {
				double x = UlpiansEntity.this.getX();
				double y = UlpiansEntity.this.getY();
				double z = UlpiansEntity.this.getZ();
				Entity entity = UlpiansEntity.this;
				Level world = UlpiansEntity.this.level();
				return super.canUse() && isUlpuansDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = UlpiansEntity.this.getX();
				double y = UlpiansEntity.this.getY();
				double z = UlpiansEntity.this.getZ();
				Entity entity = UlpiansEntity.this;
				Level world = UlpiansEntity.this.level();
				return super.canContinueToUse() && isUlpuansDurative(entity);
			}
		});
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this) {
			@Override
			public boolean canUse() {
				double x = UlpiansEntity.this.getX();
				double y = UlpiansEntity.this.getY();
				double z = UlpiansEntity.this.getZ();
				Entity entity = UlpiansEntity.this;
				Level world = UlpiansEntity.this.level();
				return super.canUse() && isUlpuansDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = UlpiansEntity.this.getX();
				double y = UlpiansEntity.this.getY();
				double z = UlpiansEntity.this.getZ();
				Entity entity = UlpiansEntity.this;
				Level world = UlpiansEntity.this.level();
				return super.canContinueToUse() && isUlpuansDurative(entity);
			}
		});
		this.goalSelector.addGoal(8, new FloatGoal(this));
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
		return CaerulaArborModSounds.ULPIANS_HIT.get();
	}

	@Override
	public SoundEvent getDeathSound() {
		return CaerulaArborModSounds.ULPIANS_DIE.get();
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
        double healAmoun = 0;
        if (isAlive()) {
            if (invulnerableTime <= 15) {
                healAmoun = 8;
                if (this.getHealth() < this.getMaxHealth() * 0.6) {
                    healAmoun = 12;
                }
                                    this.setHealth((float) Math.min(this.getHealth() + healAmoun, this.getMaxHealth()));
            }
        }
        if (source.is(DamageTypes.FALL))
			return false;
		if (source.is(DamageTypes.DROWN))
			return false;
		return super.hurt(source, amount);
	}

	@Override
	public boolean doHurtTarget(Entity pEntity){
		AbyssalHunterDoHurtTargetProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), pEntity, this);
		return true;
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
		HunterInitNewProcedure.execute(this);
		return retval;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("Dataduration", this.entityData.get(DATA_duration));
		compound.putInt("Dataskillp1", this.entityData.get(DATA_skillp1));
		compound.putInt("Dataskillp2", this.entityData.get(DATA_skillp2));
		compound.putInt("Databonus", this.entityData.get(DATA_bonus));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("Dataduration"))
			this.entityData.set(DATA_duration, compound.getInt("Dataduration"));
		if (compound.contains("Dataskillp1"))
			this.entityData.set(DATA_skillp1, compound.getInt("Dataskillp1"));
		if (compound.contains("Dataskillp2"))
			this.entityData.set(DATA_skillp2, compound.getInt("Dataskillp2"));
		if (compound.contains("Databonus"))
			this.entityData.set(DATA_bonus, compound.getInt("Databonus"));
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
		return retval;
	}

	@Override
	public void awardKillScore(Entity entity, int score, DamageSource damageSource) {
		super.awardKillScore(entity, score, damageSource);
        LevelAccessor world = this.level();
        double bns = 0;
        double perc = 0;
        bns = this.getEntityData().get(DATA_bonus);
        if (bns < 10) {
                            this.getEntityData().set(DATA_bonus, (int) (bns + 1));
final Vec3 _center = new Vec3(this.getX(), this.getY(), this.getZ());
List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(48 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
for (Entity entityiterator : _entfound) {
if (!(entityiterator instanceof LivingEntity)) {
continue;
}
if (entityiterator.isAlive()) {
if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:hunters")))) {
perc = (entityiterator instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) / (entityiterator instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1);
if (entityiterator instanceof LivingEntity _livingEntity8 && _livingEntity8.getAttributes().hasAttribute(Attributes.MAX_HEALTH))
_livingEntity8.getAttribute(Attributes.MAX_HEALTH).setBaseValue(
((entityiterator instanceof LivingEntity _livingEntity7 && _livingEntity7.getAttributes().hasAttribute(Attributes.MAX_HEALTH) ? _livingEntity7.getAttribute(Attributes.MAX_HEALTH).getBaseValue() : 0) + 10));
if (entityiterator instanceof LivingEntity _entity)
_entity.setHealth((float) ((entityiterator instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * perc));
if (entityiterator instanceof LivingEntity _livingEntity12 && _livingEntity12.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE))
_livingEntity12.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(
((entityiterator instanceof LivingEntity _livingEntity11 && _livingEntity11.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity11.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() : 0)
+ 2));
}
}
}
}
    }

	@Override
	public void baseTick() {
		super.baseTick();
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        Entity enemy = null;
        double sklp1 = 0;
        double dura = 0;
        double skillp2 = 0;
        if (isAlive()) {
            sklp1 = this.getEntityData().get(DATA_skillp1);
            skillp2 = this.getEntityData().get(DATA_skillp2);
            dura = this.getEntityData().get(DATA_duration);
            enemy = this.getTarget();
            if (dura > 0) {
                                    this.getEntityData().set(DATA_duration, (int) (dura - 1));
            }
            if (sklp1 > 0) {
                                    this.getEntityData().set(DATA_skillp1, (int) (sklp1 - 1));
            } else {
                if (!(enemy == null) && enemy.isAlive()) {
                    if (distanceTo(enemy) <= 3.5) {
                        this.setAnimation("animation.ulpians.pull");
                                                    this.getEntityData().set(DATA_skillp1, 120);
                                                    this.getEntityData().set(DATA_duration, (int) (dura + 40));
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), CaerulaArborModSounds.ULPIANS_PUL_PRE.get(), SoundSource.NEUTRAL, (float) 2.2, 1);
                            } else {
                                _level.playLocalSound(x, y, z, CaerulaArborModSounds.ULPIANS_PUL_PRE.get(), SoundSource.NEUTRAL, (float) 2.2, 1, false);
                            }
                        }
                        lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3((enemy.getX()), (enemy.getY() + 1.6), (enemy.getZ())));
                        CaerulaArborMod.queueServerWork(13, () -> {
                            if (isAlive()) {
                                if (world instanceof Level _level) {
                                    if (!_level.isClientSide()) {
                                        _level.playSound(null, BlockPos.containing(x, y, z), CaerulaArborModSounds.ULPIANS_PULL_THROW.get(), SoundSource.NEUTRAL, 3, 1);
                                    } else {
                                        _level.playLocalSound(x, y, z, CaerulaArborModSounds.ULPIANS_PULL_THROW.get(), SoundSource.NEUTRAL, 3, 1, false);
                                    }
                                }
                            }
                        });
                        CaerulaArborMod.queueServerWork(20, () -> {
                            if (isAlive()) {
                                Entity enemy1 = null;
                                double damage = 0;
                                double r = 0;
                                double d = 0;
                                enemy1 = this.getTarget();
                                r = 6;
                                damage = (this.getAttribute(Attributes.ATTACK_DAMAGE) != null ? this.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * 2.7;
                                if (world instanceof Level _level) {
                                    if (!_level.isClientSide()) {
                                        _level.playSound(null, BlockPos.containing(getX(), getY(), getZ()), CaerulaArborModSounds.ULPIANS_PULL_HIT.get(), SoundSource.NEUTRAL, 3, 1);
                                    } else {
                                        _level.playLocalSound((getX()), (getY()), (getZ()), CaerulaArborModSounds.ULPIANS_PULL_HIT.get(), SoundSource.NEUTRAL, 3, 1, false);
                                    }
                                }
                                final Vec3 _center = new Vec3((getX()), (getY()), (getZ()));
                                List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(12 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                                for (Entity entityiterator : _entfound) {
                                    if (!(entityiterator instanceof LivingEntity)) {
                                        continue;
                                    }
                                    if (entityiterator instanceof Player || (entityiterator instanceof TamableAnimal _tamEnt ? _tamEnt.isTame() : false)) {
                                        if (!(entityiterator == enemy1)) {
                                            continue;
                                        }
                                    }
                                    if (entityiterator == this) {
                                        continue;
                                    }
                                    d = distanceTo(entityiterator);
                                    if (d <= r && (GetEntityCosineProcedure.execute(this, entityiterator) > 0.5 || d <= 3) && EnemyTargets.forIrene(entityiterator, this)) {
                                        if (entityiterator instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.DIZZY.get(), 40, 0, false, false));
                                        entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:anchor_smash"))), this),
                                                (float) damage);
                                    }
                                }
                            }
                        });
                        CaerulaArborMod.queueServerWork(24, () -> {
                            if (isAlive()) {
                                Entity enemy1 = null;
                                double r = 0;
                                enemy1 = this.getTarget();
                                r = 4.5;
                                final Vec3 _center = new Vec3(x, y, z);
                                List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(9 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                                for (Entity entityiterator : _entfound) {
                                    if (!(entityiterator instanceof LivingEntity)) {
                                        continue;
                                    }
                                    if (!entityiterator.isAlive()) {
                                        continue;
                                    }
                                    if (entityiterator instanceof Player || (entityiterator instanceof TamableAnimal _tamEnt ? _tamEnt.isTame() : false)) {
                                        if (!(entityiterator == enemy1)) {
                                            continue;
                                        }
                                    }
                                    if (entityiterator == this) {
                                        continue;
                                    }
                                    if (distanceTo(entityiterator) <= r && GetEntityCosineProcedure.execute(this, entityiterator) > 0.6 && EnemyTargets.forIrene(entityiterator, this)) {
                                        PullToMEProcedure.execute(entityiterator, this);
                                    }
                                }
                            }
                        });
                        CaerulaArborMod.queueServerWork(26, () -> {
                            if (isAlive()) {
                                if (world instanceof Level _level) {
                                    if (!_level.isClientSide()) {
                                        _level.playSound(null, BlockPos.containing(x, y, z), CaerulaArborModSounds.ULPIANS_PULL_PULL.get(), SoundSource.NEUTRAL, (float) 2.5, 1);
                                    } else {
                                        _level.playLocalSound(x, y, z, CaerulaArborModSounds.ULPIANS_PULL_PULL.get(), SoundSource.NEUTRAL, (float) 2.5, 1, false);
                                    }
                                }
                            }
                        });
                    }
                }
            }
            if (skillp2 > 0) {
                                    this.getEntityData().set(DATA_skillp2, (int) (skillp2 - 1));
            } else {
                if (!(enemy == null) && enemy.isAlive()) {
                    if (distanceTo(enemy) <= 24) {
                        this.setAnimation("animation.ulpians.skill");
                        if (IsSpecterAroundProcedure.execute(world, x, y, z)) {
                                                            this.getEntityData().set(DATA_skillp2, 820);
                        } else {
                                                            this.getEntityData().set(DATA_skillp2, 900);
                        }
                                                    this.getEntityData().set(DATA_duration, (int) (dura + 40));
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), CaerulaArborModSounds.ULPIANS_PUL_PRE.get(), SoundSource.NEUTRAL, (float) 2.2, 1);
                            } else {
                                _level.playLocalSound(x, y, z, CaerulaArborModSounds.ULPIANS_PUL_PRE.get(), SoundSource.NEUTRAL, (float) 2.2, 1, false);
                            }
                        }
                        lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3((enemy.getX()), (enemy.getY() + 1.6), (enemy.getZ())));
                        LivingEntity _entity = this;
                        if (!_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 25, 9, false, false));
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), CaerulaArborModSounds.ULPIANS_SKILL.get(), SoundSource.NEUTRAL, (float) 2.5, 1);
                            } else {
                                _level.playLocalSound(x, y, z, CaerulaArborModSounds.ULPIANS_SKILL.get(), SoundSource.NEUTRAL, (float) 2.5, 1, false);
                            }
                        }
                        CaerulaArborMod.queueServerWork(16, () -> {
                            if (world instanceof Level _level) {
                                if (!_level.isClientSide()) {
                                    _level.playSound(null, BlockPos.containing(x, y, z), CaerulaArborModSounds.ANCHOR_THROW.get(), SoundSource.NEUTRAL, (float) 2.2, 1);
                                } else {
                                    _level.playLocalSound(x, y, z, CaerulaArborModSounds.ANCHOR_THROW.get(), SoundSource.NEUTRAL, (float) 2.2, 1, false);
                                }
                            }
                        });
                        CaerulaArborMod.queueServerWork(22, () -> {
                            if (isAlive()) {
                                Entity enemy1 = null;
                                double perc = 0;
                                double damage = 0;
                                double noeX = 0;
                                double nowY = 0;
                                double nowZ = 0;
                                perc = this.getHealth() / this.getMaxHealth();
                                if (!this.level().isClientSide())
                                    this.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.PATH_TO_UNCOVER.get(), 500, 0, false, true));
                                                                    this.setHealth((float) (this.getMaxHealth() * perc));
                                enemy1 = this.getTarget();
                                damage = (this.getAttribute(Attributes.ATTACK_DAMAGE) != null ? this.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * 1.5;
                                if (!(enemy1 == null)) {
                                    Entity _ent = this;
                                    _ent.teleportTo((enemy1.getX()), (enemy1.getY()), (enemy1.getZ()));
                                    if (enemy1 instanceof LivingEntity _entity1 && !_entity1.level().isClientSide())
                                        _entity1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.DIZZY.get(), 120, 0, false, false));
                                    enemy1.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:anchor_smash"))), this), (float) damage);
                                }
                                noeX = getX();
                                nowY = getY();
                                nowZ = getZ();
                                final Vec3 _center = new Vec3(noeX, nowY, nowZ);
                                List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(12 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                                for (Entity entityiterator : _entfound) {
                                    if (!(entityiterator instanceof LivingEntity)) {
                                        continue;
                                    }
                                    if (entityiterator instanceof Player || (entityiterator instanceof TamableAnimal _tamEnt ? _tamEnt.isTame() : false)) {
                                        continue;
                                    }
                                    if (entityiterator == this) {
                                        continue;
                                    }
                                    if (entityiterator == enemy1) {
                                        continue;
                                    }
                                    if (distanceTo(entityiterator) <= 6 && EnemyTargets.forIrene(entityiterator, this)) {
                                        if (entityiterator instanceof LivingEntity _entity1 && !_entity1.level().isClientSide())
                                            _entity1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.DIZZY.get(), 120, 0, false, false));
                                        entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:anchor_smash"))), this),
                                                (float) damage);
                                    }
                                }
                                                                    this.removeEffect(CaerulaArborModMobEffects.DIZZY.get());
                                                                    this.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                                                                    this.removeEffect(MobEffects.DIG_SLOWDOWN);
                                EPUtils.healSanity(this, 499.95);
                                if (world instanceof ServerLevel _level)
                                    _level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, noeX, nowY, nowZ, 72, 3, 3, 3, 0.5);
                                if (world instanceof Level _level) {
                                    if (!_level.isClientSide()) {
                                        _level.playSound(null, BlockPos.containing(noeX, nowY, nowZ), CaerulaArborModSounds.ANCHOR_SKILL.get(), SoundSource.PLAYERS, 3, 1);
                                    } else {
                                        _level.playLocalSound(noeX, nowY, nowZ, CaerulaArborModSounds.ANCHOR_SKILL.get(), SoundSource.PLAYERS, 3, 1, false);
                                    }
                                }
                            }
                        });
                    }
                }
            }
            HealFromGladiiaProcedure.execute(world, x, y, z, this);
        }
        this.refreshDimensions();
	}

	@Override
	public EntityDimensions getDimensions(Pose p_33597_) {
		return super.getDimensions(p_33597_).scale((float) 1);
	}

	@Override
	public AgeableMob getBreedOffspring(ServerLevel serverWorld, AgeableMob ageable) {
		UlpiansEntity retval = CaerulaArborModEntities.ULPIANS.get().create(serverWorld);
		retval.finalizeSpawn(serverWorld, serverWorld.getCurrentDifficultyAt(retval.blockPosition()), MobSpawnType.BREEDING, null, null);
		return retval;
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return List.of().contains(stack.getItem());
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
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.18);
		builder = builder.add(Attributes.MAX_HEALTH, 430);
		builder = builder.add(Attributes.ARMOR, 0);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 55);
		builder = builder.add(Attributes.FOLLOW_RANGE, 32);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 5);
		return builder;
	}

	private PlayState movementPredicate(AnimationState<?> event) {
		if (this.animationprocedure.equals("empty")) {
			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.15F && event.getLimbSwingAmount() < 0.15F))

			) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.ulpians.move"));
			}
			if (this.isDeadOrDying()) {
				return event.setAndContinue(RawAnimation.begin().thenPlay("animation.ulpians.die"));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.ulpians.idle"));
		}
		return PlayState.STOP;
	}

	private PlayState attackingPredicate(AnimationState<?> event) {
		if (getAttackAnim(event.getPartialTick()) > 0f && !this.swinging) {
			this.swinging = true;
			this.lastSwing = level().getGameTime();
		}
		if (this.swinging && this.lastSwing + 30L <= level().getGameTime()) {
			this.swinging = false;
		}
		if (this.swinging && event.getController().getAnimationState() == AnimationController.State.STOPPED) {
			event.getController().forceAnimationReset();
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.ulpians.attack"));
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
			SkadiEntity.generateTransporter(this, 1400);
			this.remove(UlpiansEntity.RemovalReason.KILLED);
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
		data.add(new AnimationController<>(this, "movement", 0, this::movementPredicate));
		data.add(new AnimationController<>(this, "attacking", 0, this::attackingPredicate));
		data.add(new AnimationController<>(this, "procedure", 0, this::procedurePredicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}

	private static boolean isUlpuansDurative(Entity entity) {
		if (entity == null)
			return false;
		if (!entity.isAlive()) {
			return false;
		}
		return (entity instanceof UlpiansEntity _datEntI ? _datEntI.getEntityData().get(UlpiansEntity.DATA_duration) : 0) <= 0;
	}
}