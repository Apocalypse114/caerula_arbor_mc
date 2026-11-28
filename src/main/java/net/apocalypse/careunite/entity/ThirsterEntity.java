
package net.apocalypse.careunite.entity;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.core.IMCRSyncable;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;
import net.apocalypse.careunite.init.CaerulaArborModSounds;
import net.apocalypse.careunite.procedures.DeductPlayerSanityProcedure;
import net.apocalypse.careunite.procedures.FindYzforTearProcedure;
import net.apocalypse.careunite.procedures.ThirsterRimedParticleProcedure;
import net.minecraft.client.Minecraft;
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
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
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
import java.util.Comparator;
import java.util.List;

public class ThirsterEntity extends Monster implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(ThirsterEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(ThirsterEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(ThirsterEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_DURATION = SynchedEntityData.defineId(ThirsterEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_SKILL_P = SynchedEntityData.defineId(ThirsterEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_INTEGRATION = SynchedEntityData.defineId(ThirsterEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_DIZZY_NUM = SynchedEntityData.defineId(ThirsterEntity.class, EntityDataSerializers.INT);
	//public static final EntityDataAccessor<Integer> BARRIER_NOTE = SynchedEntityData.defineId(ThirsterEntity.class, EntityDataSerializers.INT);

	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}
	private final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(), ServerBossEvent.BossBarColor.BLUE, ServerBossEvent.BossBarOverlay.PROGRESS);

	public ThirsterEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.THIRSTER.get(), world);
	}

	public ThirsterEntity(EntityType<ThirsterEntity> type, Level world) {
		super(type, world);
		xpReward = 24;
		setNoAi(false);
		setMaxUpStep(1.25f);
		setPersistenceRequired();
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "thirster");
		this.entityData.define(DATA_DURATION, 0);
		this.entityData.define(DATA_SKILL_P, 0);
		this.entityData.define(DATA_INTEGRATION, 0);
		this.entityData.define(DATA_DIZZY_NUM, 2);
		//this.entityData.define(BARRIER_NOTE, 0);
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
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 4;
			}
		});
		this.goalSelector.addGoal(3, new RandomStrollGoal(this, 1) {
			@Override
			public boolean canUse() {
				double x = ThirsterEntity.this.getX();
				double y = ThirsterEntity.this.getY();
				double z = ThirsterEntity.this.getZ();
				Entity entity = ThirsterEntity.this;
				Level world = ThirsterEntity.this.level();
				return super.canUse() && isThirsterDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = ThirsterEntity.this.getX();
				double y = ThirsterEntity.this.getY();
				double z = ThirsterEntity.this.getZ();
				Entity entity = ThirsterEntity.this;
				Level world = ThirsterEntity.this.level();
				return super.canContinueToUse() && isThirsterDurative(entity);
			}
		});
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this) {
			@Override
			public boolean canUse() {
				double x = ThirsterEntity.this.getX();
				double y = ThirsterEntity.this.getY();
				double z = ThirsterEntity.this.getZ();
				Entity entity = ThirsterEntity.this;
				Level world = ThirsterEntity.this.level();
				return super.canUse() && isThirsterDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = ThirsterEntity.this.getX();
				double y = ThirsterEntity.this.getY();
				double z = ThirsterEntity.this.getZ();
				Entity entity = ThirsterEntity.this;
				Level world = ThirsterEntity.this.level();
				return super.canContinueToUse() && isThirsterDurative(entity);
			}
		});
		this.goalSelector.addGoal(5, new FloatGoal(this));
	}

	@Override
	public MobType getMobType() {
		return MobType.WATER;
	}

	@Override
	public boolean removeWhenFarAway(double distanceToClosestPlayer) {
		return false;
	}

	public SoundEvent HURT = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:seaborn_generic_hit"));
	public SoundEvent DIE = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:seaborn_death"));
	
	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return HURT;
	}

	@Override
	public SoundEvent getDeathSound() {
		return DIE;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (source.is(DamageTypes.DROWN))
			return false;
		return super.hurt(source, amount);
	}

	@Override
	public boolean doHurtTarget(Entity pEntity){
		Level _level = this.level();
		if (!_level.isClientSide()) {
			_level.playSound(null, this.blockPosition(), CaerulaArborModSounds.THIRSTER_ATTACK.get(), SoundSource.HOSTILE, 
				2.5f, 0.9f + 0.2f * _level.getRandom().nextFloat());
		} else {
			_level.playLocalSound(this.getX(), this.getY(), this.getZ(), CaerulaArborModSounds.THIRSTER_ATTACK.get(), SoundSource.HOSTILE, 
				2.5f, 0.9f + 0.2f * _level.getRandom().nextFloat(), false);
		}
		return super.doHurtTarget(pEntity);
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
        if (this != null) {
            if ((Entity) this instanceof LivingEntity _livingEntity0 && _livingEntity0.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get()))
                _livingEntity0.getAttribute(BabelAttributes.DEFENSE.get()).setBaseValue(10);
            if ((Entity) this instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get()))
                _livingEntity1.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get()).setBaseValue(95);
            if ((Entity) this instanceof LivingEntity _livingEntity3 && _livingEntity3.getAttributes().hasAttribute(CaerulaArborModAttributes.SANITY_RATE.get()))
                _livingEntity3.getAttribute(CaerulaArborModAttributes.SANITY_RATE.get())
                        .setBaseValue((((Entity) this instanceof LivingEntity _livingEntity2 && _livingEntity2.getAttributes().hasAttribute(CaerulaArborModAttributes.SANITY_RATE.get())
                                ? _livingEntity2.getAttribute(CaerulaArborModAttributes.SANITY_RATE.get()).getBaseValue()
                                : 0) + 50));
        }
        return retval;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("DataDURATION", this.entityData.get(DATA_DURATION));
		compound.putInt("DataSKILL_P", this.entityData.get(DATA_SKILL_P));
		compound.putInt("DataINTEGRATION", this.entityData.get(DATA_INTEGRATION));
		compound.putInt("DataDIZZY_NUM", this.entityData.get(DATA_DIZZY_NUM));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("DataDURATION"))
			this.entityData.set(DATA_DURATION, compound.getInt("DataDURATION"));
		if (compound.contains("DataSKILL_P"))
			this.entityData.set(DATA_SKILL_P, compound.getInt("DataSKILL_P"));
		if (compound.contains("DataINTEGRATION"))
			this.entityData.set(DATA_INTEGRATION, compound.getInt("DataINTEGRATION"));
		if (compound.contains("DataDIZZY_NUM"))
			this.entityData.set(DATA_DIZZY_NUM, compound.getInt("DataDIZZY_NUM"));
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
            double barr = 0;
            double sklp1 = 0;
            double dura = 0;
            if (!world.isClientSide()) {
                if (isAlive()) {
                    sklp1 = (Entity) this instanceof ThirsterEntity _datEntI ? _datEntI.getEntityData().get(DATA_SKILL_P) : 0;
                    dura = (Entity) this instanceof ThirsterEntity _datEntI ? _datEntI.getEntityData().get(DATA_DURATION) : 0;
                    if ((Entity) this instanceof ThirsterEntity _datEntI) {
                        _datEntI.getEntityData().get(DATA_INTEGRATION);
                    }
                    enemy = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                    barr = (Entity) this instanceof LivingEntity _livingEntity6 && _livingEntity6.getAttributes().hasAttribute(CaerulaArborModAttributes.LIVING_BARRIER.get())
                            ? _livingEntity6.getAttribute(CaerulaArborModAttributes.LIVING_BARRIER.get()).getBaseValue()
                            : 0;
                    if (dura > 0) {
                        if ((Entity) this instanceof ThirsterEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_DURATION, (int) (dura - 1));
                        if (barr <= 0) {
                            if ((Entity) this instanceof ThirsterEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_DURATION, 0);
                            if ((Entity) this instanceof ThirsterEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_DIZZY_NUM, 2);
                        }
                    } else {
                        if (barr > 0) {
                            if ((Entity) this instanceof LivingEntity _livingEntity10 && _livingEntity10.getAttributes().hasAttribute(CaerulaArborModAttributes.LIVING_BARRIER.get()))
                                _livingEntity10.getAttribute(CaerulaArborModAttributes.LIVING_BARRIER.get()).setBaseValue(0);
                            if (this != null) {
                                new Object() {
                                    void timedLoop(int timedloopiterator, int timedlooptotal, int ticks) {
                                        ThirsterRimedParticleProcedure.execute(world, x, y, z, timedloopiterator * 4);
                                        final int tick2 = ticks;
                                        CaerulaArborMod.queueServerWork(tick2, () -> {
                                            if (timedlooptotal > timedloopiterator + 1) {
                                                timedLoop(timedloopiterator + 1, timedlooptotal, tick2);
                                            }
                                        });
                                    }
                                }.timedLoop(0, 5, 1);
                                if (world instanceof Level _level) {
                                    if (!_level.isClientSide()) {
                                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:thirster_shield_blast")), SoundSource.HOSTILE, 3, 1);
                                    } else {
                                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:thirster_shield_blast")), SoundSource.HOSTILE, 3, 1, false);
                                    }
                                }
                                if ((Entity) this instanceof ThirsterEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_DIZZY_NUM, ((Entity) this instanceof ThirsterEntity _datEntI ? _datEntI.getEntityData().get(DATA_DIZZY_NUM) : 0) + 1);
                                final Vec3 _center = new Vec3(x, y, z);
                                List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(40 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                                for (Entity entityiterator : _entfound) {
                                    if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
                                        continue;
                                    }
                                    if (!(entityiterator instanceof LivingEntity)) {
                                        continue;
                                    }
                                    if (distanceTo(entityiterator) < 20) {
                                        DeductPlayerSanityProcedure.execute(entityiterator, 1000);
                                    }
                                }
                            }
                        }
                    }
                    if (sklp1 > 0) {
                        if ((Entity) this instanceof ThirsterEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_SKILL_P, (int) (sklp1 - 1));
                    } else {
                        if (!(enemy == null) && enemy.isAlive()) {
                            if ((Entity) this instanceof ThirsterEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_SKILL_P, 600);
                            if (this instanceof ThirsterEntity) {
                                ((ThirsterEntity) this).setAnimation("animation.thirster.skill");
                            }
                            CaerulaArborMod.queueServerWork(5, () -> {
                                if (this == null)
                                    return;
                                Entity enemy1 = null;
                                double num = 0;
                                double tX = 0;
                                double tZ = 0;
                                double tY = 0;
                                num = 2;
                                enemy1 = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                                if (world instanceof Level _level) {
                                    if (!_level.isClientSide()) {
                                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:thirster_spit")), SoundSource.HOSTILE, 2, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
                                    } else {
                                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:thirster_spit")), SoundSource.HOSTILE, 2, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
                                    }
                                }
                                final Vec3 _center = new Vec3(x, y, z);
                                List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(40 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                                for (Entity entityiterator : _entfound) {
                                    if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
                                        if (!(entityiterator == enemy1)) {
                                            continue;
                                        }
                                    }
                                    if (!(entityiterator instanceof LivingEntity)) {
                                        continue;
                                    }
                                    if (entityiterator instanceof Player) {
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
                                        }.checkGamemode(entityiterator) || new Object() {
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
                                    }
                                    if (distanceTo(entityiterator) < 20) {
                                        num = num - 1;
                                        tX = tX + entityiterator.getX();
                                        tZ = tZ + entityiterator.getZ();
                                        if (world instanceof ServerLevel _level)
                                            _level.sendParticles(CaerulaArborModParticleTypes.MOIST_BOOM.get(), (entityiterator.getX()), (entityiterator.getY() + 0.75), (entityiterator.getZ()), 8, 0.75, 0.75, 0.75, 0.1);
                                        CaerulaArborMod.queueServerWork(15, () -> {
                                            entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ocean_magic"))), this),
                                                    (float) ((Entity) this instanceof LivingEntity _livingEntity16 && _livingEntity16.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity16.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
                                        });
                                        if (num <= 0) {
                                            break;
                                        }
                                    }
                                }
                                if (num < 2) {
                                    tX = tX / (2 - num);
                                    tZ = tZ / (2 - num);
                                    tY = FindYzforTearProcedure.execute(world, tX, y, tZ);
                                    if (tY < 1111) {
                                        if (world instanceof ServerLevel _level) {
                                            Entity entityToSpawn = CaerulaArborModEntities.ABSORBER_LIMB.get().spawn(_level, BlockPos.containing(tX, tY, tZ), MobSpawnType.MOB_SUMMONED);
                                            if (entityToSpawn != null) {
                                                entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
                                            }
                                        }
                                    }
                                }
                            });
                        }
                    }
                    if (tickCount % 20 == 10) {
                        if (this != null) {
                            double num = 0;
                            Entity enemy1 = null;
                            double result = 0;
                            if (this != null) {
                                final Vec3 _center1 = new Vec3(x, y, z);
                                List<AbsorberLimbEntity> _entfound1 = world.getEntitiesOfClass(AbsorberLimbEntity.class,
                                        new AABB(_center1, _center1).inflate(48 / 2d), AbsorberLimbEntity::isAlive);
                                result = _entfound1.size();
                            }
                            num = result;
                            enemy1 = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                            if (num > 0) {
                                final Vec3 _center = new Vec3(x, y, z);
                                List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(40 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                                for (Entity entityiterator : _entfound) {
                                    if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
                                        if (!(entityiterator == enemy1)) {
                                            continue;
                                        }
                                    }
                                    if (!(entityiterator instanceof LivingEntity)) {
                                        continue;
                                    }
                                    if (entityiterator instanceof Player) {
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
                                        }.checkGamemode(entityiterator) || new Object() {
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
                                    }
                                    if (distanceTo(entityiterator) < 20) {
                                        entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ocean_real")))), (float) num);
                                        DeductPlayerSanityProcedure.execute(entityiterator, num * 25);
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
		return super.getDimensions(p_33597_).scale((float) 1.2);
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
		float p = (float) this.entityData.get(DATA_DURATION) / 400f;
		if (p > 0 && !this.isDeadOrDying()) {
			this.bossInfo.setColor(ServerBossEvent.BossBarColor.WHITE);
			this.bossInfo.setProgress(p);
		} else {
			this.bossInfo.setColor(ServerBossEvent.BossBarColor.BLUE);
			float m = this.getMaxHealth();
			if(m > 0) this.bossInfo.setProgress(this.getHealth() / m);
		}
	}

	public static void init() {
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.2);
		builder = builder.add(Attributes.MAX_HEALTH, 340);
		builder = builder.add(Attributes.ARMOR, 15);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 5);
		builder = builder.add(Attributes.FOLLOW_RANGE, 36);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.animationprocedure.equals("empty")) {
			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.15F && event.getLimbSwingAmount() < 0.15F))

			) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.thirster.move"));
			}
			if (this.isDeadOrDying()) {
				return event.setAndContinue(RawAnimation.begin().thenPlay("animation.thirster.die"));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.thirster.idle"));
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
		if (this.swinging && this.lastSwing + 13L <= level().getGameTime()) {
			this.swinging = false;
		}
		if (this.swinging && event.getController().getAnimationState() == AnimationController.State.STOPPED) {
			event.getController().forceAnimationReset();
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.thirster.attack"));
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
			this.remove(ThirsterEntity.RemovalReason.KILLED);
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

	private static boolean isThirsterDurative(Entity entity) {
		if (entity == null)
			return false;
		if (!entity.isAlive()) {
			return false;
		}
		return (entity instanceof ThirsterEntity _datEntI ? _datEntI.getEntityData().get(ThirsterEntity.DATA_DURATION) : 0) <= 0;
	}
}
