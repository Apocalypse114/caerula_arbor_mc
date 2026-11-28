
package net.apocalypse.careunite.entity;

import net.apocalypse.careunite.core.EnemyTargets;
import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.init.*;
import net.apocalypse.careunite.procedures.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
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
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Illusioner;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.nbt.CompoundTag;

import javax.annotation.Nullable;

public class BishopFishEntity extends Monster implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(BishopFishEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(BishopFishEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(BishopFishEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_sklp = SynchedEntityData.defineId(BishopFishEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_endp = SynchedEntityData.defineId(BishopFishEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_locx = SynchedEntityData.defineId(BishopFishEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_locy = SynchedEntityData.defineId(BishopFishEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_locz = SynchedEntityData.defineId(BishopFishEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_summonp = SynchedEntityData.defineId(BishopFishEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_duration = SynchedEntityData.defineId(BishopFishEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}
	private final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(), ServerBossEvent.BossBarColor.BLUE, ServerBossEvent.BossBarOverlay.NOTCHED_10);

	public BishopFishEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.BISHOP_FISH.get(), world);
	}

	public BishopFishEntity(EntityType<BishopFishEntity> type, Level world) {
		super(type, world);
		xpReward = 64;
		setNoAi(false);
		setMaxUpStep(2f);
		setPersistenceRequired();
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "bishop");
		this.entityData.define(DATA_sklp, 200);
		this.entityData.define(DATA_endp, 1200);
		this.entityData.define(DATA_locx, 0);
		this.entityData.define(DATA_locy, 0);
		this.entityData.define(DATA_locz, 0);
		this.entityData.define(DATA_summonp, 280);
		this.entityData.define(DATA_duration, 0);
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
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 0, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 144;
			}

			@Override
			public boolean canUse() {
				double x = BishopFishEntity.this.getX();
				double y = BishopFishEntity.this.getY();
				double z = BishopFishEntity.this.getZ();
				Entity entity = BishopFishEntity.this;
				Level world = BishopFishEntity.this.level();
				return super.canUse() && isBishopStarted(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = BishopFishEntity.this.getX();
				double y = BishopFishEntity.this.getY();
				double z = BishopFishEntity.this.getZ();
				Entity entity = BishopFishEntity.this;
				Level world = BishopFishEntity.this.level();
				return super.canContinueToUse() && isBishopStarted(entity);
			}

		});
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, IronGolem.class, true, false));
		this.targetSelector.addGoal(4, new NearestAttackableTargetGoal(this, SnowGolem.class, true, false));
		this.targetSelector.addGoal(5, new NearestAttackableTargetGoal(this, Villager.class, true, false));
		this.targetSelector.addGoal(6, new NearestAttackableTargetGoal(this, Illusioner.class, true, false));
		this.targetSelector.addGoal(7, new NearestAttackableTargetGoal(this, Pillager.class, true, false));
		this.targetSelector.addGoal(8, new NearestAttackableTargetGoal(this, Vindicator.class, true, false));
		this.targetSelector.addGoal(9, new NearestAttackableTargetGoal(this, Witch.class, true, false));
		this.targetSelector.addGoal(10, new NearestAttackableTargetGoal(this, Piglin.class, true, false));
		this.targetSelector.addGoal(11, new NearestAttackableTargetGoal(this, PiglinBrute.class, true, false));
		this.targetSelector.addGoal(12, new NearestAttackableTargetGoal(this, ZombifiedPiglin.class, true, false));
		this.targetSelector.addGoal(13, new RunFishEntity.AttackPlayerGoal(this));
		this.goalSelector.addGoal(14, new RandomLookAroundGoal(this));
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
	public SoundEvent getAmbientSound() {
		return CaerulaArborModSounds.SEABORN_MASSIVE_AMBIENT.get();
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
		if (source.is(DamageTypes.FALL))
			return false;
		if (source.is(DamageTypes.DROWN))
			return false;
		if (source.is(DamageTypes.LIGHTNING_BOLT))
			return false;
		if (source.is(DamageTypes.FALLING_ANVIL))
			return false;
		boolean flag = super.hurt(source, amount);
		if (flag) {
            LevelAccessor world = this.level();
            double x = this.getX();
            double y = this.getY();
            double z = this.getZ();
            if (this != null) {
                double rate = 0;
                double dx = 0;
                double dz = 0;
                double yfnl = 0;
                if (isAlive()) {
                    if (((Entity) this instanceof BishopFishEntity _datEntI ? _datEntI.getEntityData().get(DATA_sklp) : 0) <= 0) {
                        if (this instanceof BishopFishEntity) {
                            ((BishopFishEntity) this).setAnimation("animation.bishop.skill");
                        }
                        if ((Entity) this instanceof LivingEntity _livEnt28 && _livEnt28.hasEffect(CaerulaArborModMobEffects.ANGER_OF_BISHOP.get())) {
                            if (((Entity) this instanceof LivingEntity _livEnt && _livEnt.hasEffect(CaerulaArborModMobEffects.ANGER_OF_BISHOP.get()) ? _livEnt.getEffect(CaerulaArborModMobEffects.ANGER_OF_BISHOP.get()).getAmplifier() : 0) >= 1) {
                                if ((Entity) this instanceof BishopFishEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_sklp, 100);
                            } else {
                                if ((Entity) this instanceof BishopFishEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_sklp, 300);
                            }
                        } else {
                            if ((Entity) this instanceof BishopFishEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_sklp, 500);
                        }
                        if ((Entity) this instanceof BishopFishEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_duration, ((Entity) this instanceof BishopFishEntity _datEntI ? _datEntI.getEntityData().get(DATA_duration) : 0) + 20);
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:bishopfish_flap")), SoundSource.HOSTILE, 3, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:bishopfish_flap")), SoundSource.HOSTILE, 3, 1, false);
                            }
                        }
                        new Object() {
                            void timedLoop(int timedloopiterator, int timedlooptotal, int ticks) {
                                for (int index0 = 0; index0 < 180; index0++) {
                                    if (world instanceof ServerLevel _level)
                                        _level.sendParticles(ParticleTypes.ELECTRIC_SPARK, (x + timedloopiterator * 2 * Math.sin(Math.toRadians(2 * index0))), (y + 0.5), (z + timedloopiterator * 2 * Math.cos(Math.toRadians(2 * index0))), 16, 0.15, 0.5, 0.15,
                                                0.1);
                                }
                                final int tick2 = ticks;
                                CaerulaArborMod.queueServerWork(tick2, () -> {
                                    if (timedlooptotal > timedloopiterator + 1) {
                                        timedLoop(timedloopiterator + 1, timedlooptotal, tick2);
                                    }
                                });
                            }
                        }.timedLoop(0, 10, 2);
                        for (Entity entityiterator : world.getEntities(this, new AABB((x + 20), (y - 4), (z + 20), (x - 20), (y + 8), (z - 20)))) {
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
                            if (EnemyTargets.forSeaborn(entityiterator, this) && distanceTo(entityiterator) <= 20) {
                                dx = entityiterator.getX() - getX();
                                if ((dx) > (0) && (dx) < (1)) {
                                    dx = 1;
                                } else if ((dx) > ((-1)) && (dx) < (0)) {
                                    dx = -1;
                                } else if (dx == 0) {
                                    dx = 1;
                                }
                                dz = entityiterator.getZ() - getZ();
                                if ((dz) > (0) && (dz) < (1)) {
                                    dz = 1;
                                } else if ((dz) > ((-1)) && (dz) < (0)) {
                                    dz = -1;
                                } else if (dz == 0) {
                                    dz = 1;
                                }
                                entityiterator.push((1.5 / dx), 0.25, (1.5 / dz));
                                entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ocean_magic")))),
                                        (float) (((Entity) this instanceof LivingEntity _livingEntity21 && _livingEntity21.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity21.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * 1.5));
                                DeductPlayerSanityProcedure.execute(entityiterator,
                                        ((Entity) this instanceof LivingEntity _livingEntity24 && _livingEntity24.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity24.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0)
                                                * ((Entity) this instanceof LivingEntity _livingEntity25 && _livingEntity25.getAttributes().hasAttribute(CaerulaArborModAttributes.SANITY_RATE.get())
                                                ? _livingEntity25.getAttribute(CaerulaArborModAttributes.SANITY_RATE.get()).getValue()
                                                : 0)
                                                * 1.5);
                                if (entityiterator instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                    _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.DIZZY.get(), 60, 0, false, false));
                            }
                        }
                    }
                    if (((Entity) this instanceof BishopFishEntity _datEntI ? _datEntI.getEntityData().get(DATA_summonp) : 0) <= 0) {
                        for (Entity entityiterator : world.getEntities(this, new AABB((x - 32), (y - 16), (z - 32), (x + 32), (y + 16), (z + 32)))) {
                            if (entityiterator instanceof SonsEntity) {
                                if (distanceTo(entityiterator) <= 6) {
                                    entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.FELL_OUT_OF_WORLD)), 99999);
                                } else {
                                    rate = rate + 1;
                                }
                            }
                        }
                        if (rate < 32) {
                            for (int index1 = 0; index1 < 8; index1++) {
                                dx = Mth.nextDouble(RandomSource.create(), -22, 22);
                                dz = Mth.nextDouble(RandomSource.create(), -22, 22);
                                yfnl = world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) (x + dx), (int) (z + dz));
                                if (yfnl > y + 3) {
                                    yfnl = y + 3;
                                }
                                if (world instanceof ServerLevel _level) {
                                    Entity entityToSpawn = CaerulaArborModEntities.SONS.get().spawn(_level, BlockPos.containing(x + dx, yfnl, z + dz), MobSpawnType.MOB_SUMMONED);
                                    if (entityToSpawn != null) {
                                        entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
                                    }
                                }
                                if (world instanceof ServerLevel _level)
                                    _level.sendParticles(ParticleTypes.SMOKE, (x + dx), (yfnl + 0.5), (z + dz), 16, 0.5, 0.5, 0.5, 0.2);
                                if (world instanceof Level _level) {
                                    if (!_level.isClientSide()) {
                                        _level.playSound(null, BlockPos.containing(x + dx, yfnl, z + dz), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.guardian.flop")), SoundSource.HOSTILE, 1, 1);
                                    } else {
                                        _level.playLocalSound((x + dx), yfnl, (z + dz), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.guardian.flop")), SoundSource.HOSTILE, 1, 1, false);
                                    }
                                }
                            }
                            if ((Entity) this instanceof LivingEntity _livEnt45 && _livEnt45.hasEffect(CaerulaArborModMobEffects.ANGER_OF_BISHOP.get())) {
                                if ((Entity) this instanceof BishopFishEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_summonp, 360);
                            } else {
                                if ((Entity) this instanceof BishopFishEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_summonp, 600);
                            }
                        }
                    }
                }
            }
        }
		return flag;
	}

	@Override
	public boolean doHurtTarget(Entity pEntity){
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (this != null) {
            if ((Entity) this instanceof BishopFishEntity _datEntSetI)
                _datEntSetI.getEntityData().set(DATA_duration, ((Entity) this instanceof BishopFishEntity _datEntI ? _datEntI.getEntityData().get(DATA_duration) : 0) + 40);
            CaerulaArborMod.queueServerWork(12, () -> {
                for (int index0 = 0; index0 < 120; index0++) {
                    if (world instanceof ServerLevel _level)
                        _level.sendParticles(ParticleTypes.SMOKE, (getX() + 12 * Math.sin(Math.toRadians(3 * index0))), (getY() + 0.15), (getZ() + 12 * Math.cos(Math.toRadians(3 * index0))), 16, 0.15, 0.15, 0.15,
                                0.1);
                }
                if (world instanceof Level _level) {
                    if (!_level.isClientSide()) {
                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:bishopfish_attack")), SoundSource.HOSTILE, (float) 2.5, 1);
                    } else {
                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:bishopfish_attack")), SoundSource.HOSTILE, (float) 2.5, 1, false);
                    }
                }
                for (Entity entityiterator : world.getEntities(this,
                        new AABB((getX() + 12), (getY() - 4), (getZ() + 12), (getX() - 12), (getY() + 6), (getZ() - 12)))) {
                    if (entityiterator instanceof LivingEntity) {
                        if (distanceTo(entityiterator) <= 13 && EnemyTargets.forSeaborn(entityiterator, this)) {
                            entityiterator.hurt(
                                    new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:general_seaborn_attack"))), this),
                                    (float) ((Entity) this instanceof LivingEntity _livingEntity15 && _livingEntity15.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity15.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
                        }
                    }
                }
            });
        }
        return true;
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (this != null) {
            if ((Entity) this instanceof BishopFishEntity _datEntSetI)
                _datEntSetI.getEntityData().set(DATA_locx, (int) Math.round(x));
            if ((Entity) this instanceof BishopFishEntity _datEntSetI)
                _datEntSetI.getEntityData().set(DATA_locy, (int) Math.round(y));
            if ((Entity) this instanceof BishopFishEntity _datEntSetI)
                _datEntSetI.getEntityData().set(DATA_locz, (int) Math.round(z));
            if ((Entity) this instanceof LivingEntity _livingEntity4 && _livingEntity4.getAttributes().hasAttribute(CaerulaArborModAttributes.SANITY_RATE.get()))
                _livingEntity4.getAttribute(CaerulaArborModAttributes.SANITY_RATE.get())
                        .setBaseValue((((Entity) this instanceof LivingEntity _livingEntity3 && _livingEntity3.getAttributes().hasAttribute(CaerulaArborModAttributes.SANITY_RATE.get())
                                ? _livingEntity3.getAttribute(CaerulaArborModAttributes.SANITY_RATE.get()).getBaseValue()
                                : 0) + 10));
            if ((Entity) this instanceof LivingEntity _livingEntity5 && _livingEntity5.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get()))
                _livingEntity5.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get()).setBaseValue(24);
            setNoGravity(true);
            if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 80, 1, false, false));
            if ((LevelAccessor) world instanceof Level _level) {
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.emerge")), SoundSource.HOSTILE, 3, 1);
                } else {
                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.emerge")), SoundSource.HOSTILE, 3, 1, false);
                }
            }
            if (this instanceof BishopFishEntity) {
                ((BishopFishEntity) this).setAnimation("animation.bishop.start1");
            }
        }
        return retval;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("Datasklp", this.entityData.get(DATA_sklp));
		compound.putInt("Dataendp", this.entityData.get(DATA_endp));
		compound.putInt("Datalocx", this.entityData.get(DATA_locx));
		compound.putInt("Datalocy", this.entityData.get(DATA_locy));
		compound.putInt("Datalocz", this.entityData.get(DATA_locz));
		compound.putInt("Datasummonp", this.entityData.get(DATA_summonp));
		compound.putInt("Dataduration", this.entityData.get(DATA_duration));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("Datasklp"))
			this.entityData.set(DATA_sklp, compound.getInt("Datasklp"));
		if (compound.contains("Dataendp"))
			this.entityData.set(DATA_endp, compound.getInt("Dataendp"));
		if (compound.contains("Datalocx"))
			this.entityData.set(DATA_locx, compound.getInt("Datalocx"));
		if (compound.contains("Datalocy"))
			this.entityData.set(DATA_locy, compound.getInt("Datalocy"));
		if (compound.contains("Datalocz"))
			this.entityData.set(DATA_locz, compound.getInt("Datalocz"));
		if (compound.contains("Datasummonp"))
			this.entityData.set(DATA_summonp, compound.getInt("Datasummonp"));
		if (compound.contains("Dataduration"))
			this.entityData.set(DATA_duration, compound.getInt("Dataduration"));
	}

	@Override
	public void baseTick() {
		super.baseTick();
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (this != null) {
            double skl = 0;
            double end = 0;
            double smm = 0;
            double d = 0;
            if (((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) <= ((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 0.67) {
                if (!((Entity) this instanceof LivingEntity _livEnt2 && _livEnt2.hasEffect(CaerulaArborModMobEffects.ANGER_OF_BISHOP.get()))) {
                    if (((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) <= ((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 0.33) {
                        if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ANGER_OF_BISHOP.get(), 20, 1));
                    } else {
                        if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ANGER_OF_BISHOP.get(), 20, 0));
                    }
                }
            }
            skl = (Entity) this instanceof BishopFishEntity _datEntI ? _datEntI.getEntityData().get(DATA_sklp) : 0;
            smm = (Entity) this instanceof BishopFishEntity _datEntI ? _datEntI.getEntityData().get(DATA_summonp) : 0;
            end = (Entity) this instanceof BishopFishEntity _datEntI ? _datEntI.getEntityData().get(DATA_endp) : 0;
            d = (Entity) this instanceof BishopFishEntity _datEntI ? _datEntI.getEntityData().get(DATA_duration) : 0;
            if (d > 0) {
                if ((Entity) this instanceof BishopFishEntity _datEntSetI)
                    _datEntSetI.getEntityData().set(DATA_duration, (int) (d - 1));
            }
            if (skl > 0) {
                if ((Entity) this instanceof BishopFishEntity _datEntSetI)
                    _datEntSetI.getEntityData().set(DATA_sklp, (int) (skl - 1));
            }
            if (smm > 0) {
                if ((Entity) this instanceof BishopFishEntity _datEntSetI)
                    _datEntSetI.getEntityData().set(DATA_summonp, (int) (smm - 1));
            }
            if (end <= 0) {
                if (GetSeabornAroundProcedure.execute(world, x, y, z, this) < 32) {
                    if (this instanceof BishopFishEntity) {
                        ((BishopFishEntity) this).setAnimation("animation.bishop.blast");
                    }
                    if ((Entity) this instanceof BishopFishEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_duration, (int) (d + 40));
                    if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:bishopfish_blast")), SoundSource.HOSTILE, 4, 1);
                        } else {
                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:bishopfish_blast")), SoundSource.HOSTILE, 4, 1, false);
                        }
                    }
                    if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
                        _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 40, 0));
                    if ((Entity) this instanceof BishopFishEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_endp, 2400);
                    new Object() {
                        void timedLoop(int timedloopiterator, int timedlooptotal, int ticks) {
                            if (BishopFishEntity.this != null) {
                                double dx = 0;
                                double dz = 0;
                                double yfnl = 0;
                                Entity sss = null;
                                dx = Mth.nextInt(RandomSource.create(), -18, 18);
                                dz = Mth.nextInt(RandomSource.create(), -18, 18);
                                yfnl = world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) (x + dx), (int) (z + dz));
                                if (yfnl < y - 6) {
                                    yfnl = y;
                                }
                                if (yfnl > y + 3) {
                                    yfnl = y + 3;
                                }
                                sss = SummonRandomSeabornProcedure.execute(world, 0.75, x + dx, yfnl, z + dz);
                                EmrelySyncTeamProcedure.execute(BishopFishEntity.this, sss);
                                if (world instanceof ServerLevel _level)
                                    _level.sendParticles(ParticleTypes.CLOUD, (x + dx), (yfnl + 1), (z + dz), 64, 1, 1, 1, 0.1);
                                if (world instanceof Level _level) {
                                    if (!_level.isClientSide()) {
                                        _level.playSound(null, BlockPos.containing(x + dx, yfnl + 1, z + dz), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("ambient.underwater.enter")), SoundSource.NEUTRAL, (float) 1.5, 1);
                                    } else {
                                        _level.playLocalSound((x + dx), (yfnl + 1), (z + dz), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("ambient.underwater.enter")), SoundSource.NEUTRAL, (float) 1.5, 1, false);
                                    }
                                }
                                if (ModGriefSettingsProcedure.execute(world)) {
                                    if (world instanceof ServerLevel _level)
                                        FallingBlockEntity.fall(_level, BlockPos.containing(x + dx, yfnl + 6, z + dz), CaerulaArborModBlocks.SEA_TRAIL_GROWN.get().defaultBlockState());
                                }
                            }
                            for (Entity entityiterator : world.getEntities(BishopFishEntity.this, new AABB((x + 18), y, (z + 18), (x - 18), (y + 12), (z - 18)))) {
                                if (EnemyTargets.forSeaborn(entityiterator, BishopFishEntity.this) && distanceTo(entityiterator) <= 20) {
                                    entityiterator.hurt(
                                            new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ocean_magic"))), BishopFishEntity.this),
                                            (float) (((Entity) BishopFishEntity.this instanceof LivingEntity _livingEntity20 && _livingEntity20.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity20.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * 3));
                                }
                            }
                            final int tick2 = ticks;
                            CaerulaArborMod.queueServerWork(tick2, () -> {
                                if (timedlooptotal > timedloopiterator + 1) {
                                    timedLoop(timedloopiterator + 1, timedlooptotal, tick2);
                                }
                            });
                        }
                    }.timedLoop(0, 16, 5);
                }
            } else {
                if ((Entity) this instanceof BishopFishEntity _datEntSetI)
                    _datEntSetI.getEntityData().set(DATA_endp, (int) (end - 1));
            }
            if (tickCount % 10 == 0 && new Vec3(x, y, z).distanceTo(new Vec3(((Entity) this instanceof BishopFishEntity _datEntI ? _datEntI.getEntityData().get(DATA_locx) : 0),
                    ((Entity) this instanceof BishopFishEntity _datEntI ? _datEntI.getEntityData().get(DATA_locy) : 0), ((Entity) this instanceof BishopFishEntity _datEntI ? _datEntI.getEntityData().get(DATA_locz) : 0))) >= 3) {
                setDeltaMovement(new Vec3(0, 0, 0));
                Entity _ent = this;
                _ent.teleportTo(((Entity) this instanceof BishopFishEntity _datEntI ? _datEntI.getEntityData().get(DATA_locx) : 0),
                        ((Entity) this instanceof BishopFishEntity _datEntI ? _datEntI.getEntityData().get(DATA_locy) : 0), ((Entity) this instanceof BishopFishEntity _datEntI ? _datEntI.getEntityData().get(DATA_locz) : 0));
                if (_ent instanceof ServerPlayer _serverPlayer) {
                    _serverPlayer.connection.teleport(((Entity) this instanceof BishopFishEntity _datEntI ? _datEntI.getEntityData().get(DATA_locx) : 0),
                            ((Entity) this instanceof BishopFishEntity _datEntI ? _datEntI.getEntityData().get(DATA_locy) : 0), 0,
                            _ent.getYRot(), _ent.getXRot());
                }
            }
            for (Entity entityiterator : world.getEntities(this, new AABB((x - 6), (y - 6), (z - 6), (x + 6), (y + 6), (z + 6)))) {
                if (entityiterator instanceof SonsEntity) {
                    if (distanceTo(entityiterator) <= 6) {
                        entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.FELL_OUT_OF_WORLD)), 99999);
                    }
                }
            }
        }
        this.refreshDimensions();
	}

	@Override
	public EntityDimensions getDimensions(Pose p_33597_) {
		return super.getDimensions(p_33597_).scale((float) 5);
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
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0);
		builder = builder.add(Attributes.MAX_HEALTH, 560);
		builder = builder.add(Attributes.ARMOR, 8);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 7);
		builder = builder.add(Attributes.FOLLOW_RANGE, 64);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 10);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.isDeadOrDying()) {
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.bishop.die"));
		}
		if (this.animationprocedure.equals("empty")) {
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.bishop.idle"));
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
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.bishop.attack"));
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
		if (this.deathTime == 40) {
			this.remove(BishopFishEntity.RemovalReason.KILLED);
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

	private static boolean isBishopStarted(Entity entity) {
		if (entity == null)
			return false;
        if (entity.tickCount < 80) return false;
        if (!entity.isAlive()) {
            return false;
        }
        return (entity instanceof BishopFishEntity _datEntI ? _datEntI.getEntityData().get(BishopFishEntity.DATA_duration) : 0) <= 0;
	}
}