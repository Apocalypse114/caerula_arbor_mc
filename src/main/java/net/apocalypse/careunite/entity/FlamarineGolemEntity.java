
package net.apocalypse.careunite.entity;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.procedures.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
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

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerBossEvent;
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
import java.util.Comparator;
import java.util.List;
import net.minecraft.commands.arguments.EntityAnchorArgument;

public class FlamarineGolemEntity extends Monster implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(FlamarineGolemEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(FlamarineGolemEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(FlamarineGolemEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_duration = SynchedEntityData.defineId(FlamarineGolemEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_skillP1 = SynchedEntityData.defineId(FlamarineGolemEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_skillP2 = SynchedEntityData.defineId(FlamarineGolemEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_addition = SynchedEntityData.defineId(FlamarineGolemEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}
	private final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(), ServerBossEvent.BossBarColor.BLUE, ServerBossEvent.BossBarOverlay.PROGRESS);

	public FlamarineGolemEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.FLAMARINE_GOLEM.get(), world);
	}

	public FlamarineGolemEntity(EntityType<FlamarineGolemEntity> type, Level world) {
		super(type, world);
		xpReward = 48;
		setNoAi(false);
		setMaxUpStep(1.5f);
		setPersistenceRequired();
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "flamarine_golem");
		this.entityData.define(DATA_duration, 0);
		this.entityData.define(DATA_skillP1, 6);
		this.entityData.define(DATA_skillP2, 100);
		this.entityData.define(DATA_addition, 40);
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
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 2.25, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 20.25;
			}

			@Override
			public boolean canUse() {
				double x = FlamarineGolemEntity.this.getX();
				double y = FlamarineGolemEntity.this.getY();
				double z = FlamarineGolemEntity.this.getZ();
				Entity entity = FlamarineGolemEntity.this;
				Level world = FlamarineGolemEntity.this.level();
				return super.canUse() && isFlamarineDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = FlamarineGolemEntity.this.getX();
				double y = FlamarineGolemEntity.this.getY();
				double z = FlamarineGolemEntity.this.getZ();
				Entity entity = FlamarineGolemEntity.this;
				Level world = FlamarineGolemEntity.this.level();
				return super.canContinueToUse() && isFlamarineDurative(entity);
			}

		});
		this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Player.class, true, false));
		this.goalSelector.addGoal(4, new RandomStrollGoal(this, 1) {
			@Override
			public boolean canUse() {
				double x = FlamarineGolemEntity.this.getX();
				double y = FlamarineGolemEntity.this.getY();
				double z = FlamarineGolemEntity.this.getZ();
				Entity entity = FlamarineGolemEntity.this;
				Level world = FlamarineGolemEntity.this.level();
				return super.canUse() && isFlamarineDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = FlamarineGolemEntity.this.getX();
				double y = FlamarineGolemEntity.this.getY();
				double z = FlamarineGolemEntity.this.getZ();
				Entity entity = FlamarineGolemEntity.this;
				Level world = FlamarineGolemEntity.this.level();
				return super.canContinueToUse() && isFlamarineDurative(entity);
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
	public void playStepSound(BlockPos pos, BlockState blockIn) {
		this.playSound(ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.iron_golem.step")), 0.15f, 1);
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.iron_golem.hurt"));
	}

	@Override
	public SoundEvent getDeathSound() {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.iron_golem.death"));
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
        LevelAccessor world = this.level();
        Entity sourceentity = source.getEntity();
        if (this != null && sourceentity != null) {
            double sklp = 0;
            if (isAlive()) {
                sklp = (Entity) this instanceof FlamarineGolemEntity _datEntI ? _datEntI.getEntityData().get(DATA_skillP1) : 0;
                if (sklp > 0) {
                    if ((Entity) this instanceof FlamarineGolemEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_skillP1, (int) (sklp - 1));
                }
            }
            if (!(sourceentity instanceof FlamarineGolemEntity || sourceentity instanceof FlamarineStatueEntity)) {
                final Vec3 _center = new Vec3(this.getX(), this.getY(), this.getZ());
                List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(32 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                for (Entity entityiterator : _entfound) {
                    if (entityiterator instanceof FlamarineStatueEntity entity1) {
                        if (sourceentity instanceof LivingEntity _ent)
                            entity1.setTarget(_ent);
                    }
                }
            }
        }
        if (source.is(DamageTypes.IN_FIRE))
			return false;
		if (source.getDirectEntity() instanceof ThrownPotion || source.getDirectEntity() instanceof AreaEffectCloud)
			return false;
		if (source.is(DamageTypes.FALL))
			return false;
		if (source.is(DamageTypes.CACTUS))
			return false;
		if (source.is(DamageTypes.DROWN))
			return false;
		if (source.is(DamageTypes.EXPLOSION))
			return false;
		if (source.is(DamageTypes.TRIDENT))
			return false;
		if (source.is(DamageTypes.FALLING_ANVIL))
			return false;
		if (source.is(DamageTypes.DRAGON_BREATH))
			return false;
		if (source.is(DamageTypes.WITHER))
			return false;
		if (source.is(DamageTypes.WITHER_SKULL))
			return false;
		return super.hurt(source, amount);
	}

	@Override
	public boolean doHurtTarget(Entity pEntity){
        LevelAccessor world = this.level();
        if (pEntity != null && this != null) {
            CaerulaArborMod.queueServerWork(20, () -> {
                if (isAlive()) {
                    if (distanceTo(pEntity) <= 5.75) {
                        pEntity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:golem_attack"))), this),
                                (float) ((Entity) this instanceof LivingEntity _livingEntity2 && _livingEntity2.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity2.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
                        ShieldBreakProcedure.execute(world, this.getX(), this.getY(), this.getZ(), pEntity, 120);
                    }
                }
            });
            if ((Entity) this instanceof FlamarineGolemEntity _datEntSetI)
                _datEntSetI.getEntityData().set(DATA_duration, 35);
        }
        return true;
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
        if (this != null) {
            if ((Entity) this instanceof LivingEntity _livingEntity0 && _livingEntity0.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get()))
                _livingEntity0.getAttribute(BabelAttributes.DEFENSE.get()).setBaseValue(5);
            if ((Entity) this instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get()))
                _livingEntity1.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get()).setBaseValue(15);
            if ((Entity) this instanceof LivingEntity _livingEntity2 && _livingEntity2.getAttributes().hasAttribute(BabelAttributes.ELEMENTAL_RESISTANCE.get()))
                _livingEntity2.getAttribute(BabelAttributes.ELEMENTAL_RESISTANCE.get()).setBaseValue(60);
            if (this instanceof FlamarineGolemEntity) {
                ((FlamarineGolemEntity) this).setAnimation("animation.flamarine_golem.start");
            }
            if ((Entity) this instanceof FlamarineGolemEntity _datEntSetI)
                _datEntSetI.getEntityData().set(DATA_duration, 60);
        }
        return retval;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("Dataduration", this.entityData.get(DATA_duration));
		compound.putInt("DataskillP1", this.entityData.get(DATA_skillP1));
		compound.putInt("DataskillP2", this.entityData.get(DATA_skillP2));
		compound.putInt("Dataaddition", this.entityData.get(DATA_addition));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("Dataduration"))
			this.entityData.set(DATA_duration, compound.getInt("Dataduration"));
		if (compound.contains("DataskillP1"))
			this.entityData.set(DATA_skillP1, compound.getInt("DataskillP1"));
		if (compound.contains("DataskillP2"))
			this.entityData.set(DATA_skillP2, compound.getInt("DataskillP2"));
		if (compound.contains("Dataaddition"))
			this.entityData.set(DATA_addition, compound.getInt("Dataaddition"));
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
            double sklp1 = 0;
            double sklp2 = 0;
            double dura = 0;
            if (((Entity) this instanceof LivingEntity _livEnt ? _livEnt.deathTime : 0) == 46) {
                if (!world.isClientSide()) {
                    if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.trident.hit_ground")), SoundSource.HOSTILE, 2, 1);
                        } else {
                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.trident.hit_ground")), SoundSource.HOSTILE, 2, 1, false);
                        }
                    }
                }
            }
            if (isAlive()) {
                sklp1 = (Entity) this instanceof FlamarineGolemEntity _datEntI ? _datEntI.getEntityData().get(DATA_skillP1) : 0;
                sklp2 = (Entity) this instanceof FlamarineGolemEntity _datEntI ? _datEntI.getEntityData().get(DATA_skillP2) : 0;
                dura = (Entity) this instanceof FlamarineGolemEntity _datEntI ? _datEntI.getEntityData().get(DATA_duration) : 0;
                enemy = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                if (dura > 0) {
                    if ((Entity) this instanceof FlamarineGolemEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_duration, (int) (dura - 1));
                }
                if (sklp1 <= 0 && dura <= 0) {
                    if (!(enemy == null) && enemy.isAlive()) {
                        if (distanceTo(enemy) <= 6) {
                            if (this instanceof FlamarineGolemEntity) {
                                ((FlamarineGolemEntity) this).setAnimation("animation.flamarine_golem.heavy");
                            }
                            if ((Entity) this instanceof FlamarineGolemEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_skillP1, 11);
                            if ((Entity) this instanceof FlamarineGolemEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_duration, 40);
                            dura = 40;
                            CaerulaArborMod.queueServerWork(20, () -> {
                                if (isAlive()) {
                                    if (this == null)
                                        return;
                                    Entity enemy1 = null;
                                    double damage = 0;
                                    double r = 0;
                                    double h = 0;
                                    double d = 0;
                                    enemy1 = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                                    r = 6;
                                    damage = (Entity) this instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity1.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0;
                                    if (world instanceof Level _level) {
                                        if (!_level.isClientSide()) {
                                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.anvil.land")), SoundSource.HOSTILE, 1, 1);
                                        } else {
                                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.anvil.land")), SoundSource.HOSTILE, 1, 1, false);
                                        }
                                    }
                                    final Vec3 _center = new Vec3(x, y, z);
                                    List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(12 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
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
                                        if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:is_humanside")))) {
                                            if (!(entityiterator == enemy1)) {
                                                continue;
                                            }
                                        }
                                        if (entityiterator == this) {
                                            continue;
                                        }
                                        if (distanceTo(entityiterator) <= r) {
                                            h = entityiterator instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1;
                                            d = Math.min(damage * 4.5, Math.max(h * 0.25, damage * 1.5));
                                            entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:golem_attack"))), this),
                                                    (float) d);
                                            ShieldBreakProcedure.execute(world, x, y, z, entityiterator, 120);
                                        }
                                    }
                                }
                            });
                        }
                    }
                }
                if (sklp2 > 0) {
                    if ((Entity) this instanceof FlamarineGolemEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_skillP2, (int) (sklp2 - 1));
                } else if (dura <= 0) {
                    if (!(enemy == null) && enemy.isAlive()) {
                        if (distanceTo(enemy) <= 5) {
                            if (this instanceof FlamarineGolemEntity) {
                                ((FlamarineGolemEntity) this).setAnimation("animation.flamarine_golem.combo");
                            }
                            if ((Entity) this instanceof FlamarineGolemEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_skillP2, 380);
                            if ((Entity) this instanceof FlamarineGolemEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_duration, 60);
                            LivingEntity _entity = (LivingEntity) this;
                            if (!_entity.level().isClientSide())
                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 30, 9, false, false));
                            dura = 40;
                            CaerulaArborMod.queueServerWork(22, () -> {
                                if (isAlive()) {
                                    flamarineCombo(world, x, y, z, this, 5.75, 2);
                                }
                            });
                            CaerulaArborMod.queueServerWork(35, () -> {
                                if (isAlive()) {
                                    flamarineCombo(world, x, y, z, this, 6.5, 2.5);
                                }
                            });
                        }
                    }
                }
                if (tickCount % 20 == 10) {
                    if (!(enemy == null) && enemy.isAlive()) {
                        boolean once = false;
                        double dx = 0;
                        double dy = 0;
                        double dz = 0;
                        double hardness = 0;
                        BlockState block = Blocks.AIR.defaultBlockState();
                        if (ModGriefSettingsProcedure.execute(world)) {
                            once = false;
                            dx = -1;
                            for (int index0 = 0; index0 < 3; index0++) {
                                dz = -1;
                                for (int index1 = 0; index1 < 3; index1++) {
                                    dy = 0;
                                    for (int index2 = 0; index2 < 4; index2++) {
                                        block = (world.getBlockState(BlockPos.containing(x + dx, y + dy, z + dz)));
                                        if (block.is(BlockTags.create(new ResourceLocation("caerula_arbor_reunite:flamarine_destroyable")))) {
                                            hardness = block.getDestroySpeed(world, BlockPos.containing(0, 0, 0));
                                            if (hardness <= 2.5 && hardness >= 0 && world.getBlockFloorHeight(BlockPos.containing(x + dx, y + dy, z + dz)) > 0) {
                                                BlockPos _pos = BlockPos.containing(x + dx, y + dy, z + dz);
                                                Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                                                world.destroyBlock(_pos, false);
                                                if (world instanceof Level _level)
                                                    _level.updateNeighborsAt(BlockPos.containing(x + dx, y + dy, z + dz), _level.getBlockState(BlockPos.containing(x + dx, y + dy, z + dz)).getBlock());
                                                once = true;
                                            }
                                        }
                                        dy = dy + 1;
                                    }
                                    dz = dz + 1;
                                }
                                dx = dx + 1;
                            }
                            if (once) {
                                if (world instanceof Level _level) {
                                    if (!_level.isClientSide()) {
                                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.wither.break_block")), SoundSource.NEUTRAL, 1, 1);
                                    } else {
                                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.wither.break_block")), SoundSource.NEUTRAL, 1, 1, false);
                                    }
                                }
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
		return super.getDimensions(p_33597_).scale((float) 1.25);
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
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.18);
		builder = builder.add(Attributes.MAX_HEALTH, 270);
		builder = builder.add(Attributes.ARMOR, 23);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 19);
		builder = builder.add(Attributes.FOLLOW_RANGE, 32);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 10);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.isDeadOrDying()) {
				return event.setAndContinue(RawAnimation.begin().thenPlay("animation.flamarine_golem.die"));
			}

		if (this.animationprocedure.equals("empty")) {
			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.15F && event.getLimbSwingAmount() < 0.15F))

					&& !this.isAggressive() && !this.isSprinting()) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.flamarine_golem.move"));
			}
			if (this.isSprinting()) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.flamarine_golem.sprint"));
			}
			if (this.isAggressive() && event.isMoving()) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.flamarine_golem.sprint"));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.flamarine_golem.idle"));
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
		if (this.swinging && this.lastSwing + 35L <= level().getGameTime()) {
			this.swinging = false;
		}
		if (this.swinging && event.getController().getAnimationState() == AnimationController.State.STOPPED) {
			event.getController().forceAnimationReset();
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.flamarine_golem.attack"));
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
		if (this.deathTime == 60) {
			this.remove(FlamarineGolemEntity.RemovalReason.KILLED);
			this.dropExperience();
            LevelAccessor world = this.level();
            double x = this.getX();
            double y = this.getY();
            double z = this.getZ();
            if (world.getLevelData().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
                if (world instanceof ServerLevel _level) {
                    ItemEntity entityToSpawn = new ItemEntity(_level, x, (y + 1), z, new ItemStack(CaerulaArborModItems.FLAMARINE_UPGRADE_TEMPLATE.get()));
                    entityToSpawn.setPickUpDelay(5);
                    _level.addFreshEntity(entityToSpawn);
                }
                for (int index0 = 0; index0 < 4; index0++) {
                    if (!world.isClientSide() && world.getServer() != null) {
                        for (ItemStack itemstackiterator : world.getServer().getLootData().getLootTable(new ResourceLocation("caerula_arbor_reunite:entities/flamarine_statue"))
                                .getRandomItems(new LootParams.Builder((ServerLevel) world).create(LootContextParamSets.EMPTY))) {
                            if (world instanceof ServerLevel _level) {
                                ItemEntity entityToSpawn = new ItemEntity(_level, x, (y + 1), z, itemstackiterator);
                                entityToSpawn.setPickUpDelay(5);
                                _level.addFreshEntity(entityToSpawn);
                            }
                        }
                    }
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

	private static boolean isFlamarineDurative(Entity entity) {
		if (entity == null)
			return false;
		if (!entity.isAlive()) {
			return false;
		}
		return (entity instanceof FlamarineGolemEntity _datEntI ? _datEntI.getEntityData().get(FlamarineGolemEntity.DATA_duration) : 0) <= 0;
	}

	private static void flamarineCombo(LevelAccessor world, double x, double y, double z, Entity entity, double dist, double rate) {
		if (entity == null)
			return;
		Entity enemy = null;
		double damage = 0;
		enemy = entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
		damage = (entity instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity1.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * rate;
		if (world instanceof Level _level) {
			if (!_level.isClientSide()) {
				_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.trident.hit")), SoundSource.HOSTILE, 1, 1);
			} else {
				_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.trident.hit")), SoundSource.HOSTILE, 1, 1, false);
			}
		}
		if (!(enemy == null)) {
			entity.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3((enemy.getX()), (enemy.getY()), (enemy.getZ())));
			if (entity.distanceTo(enemy) <= dist) {
				enemy.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:golem_attack"))), entity), (float) damage);
				ShieldBreakProcedure.execute(world, x, y, z, enemy, 120);
			}
		}
	}
}
