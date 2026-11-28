
package net.apocalypse.careunite.entity;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.procedures.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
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
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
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
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;

import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;

import javax.annotation.Nullable;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.server.level.ServerLevel;

import java.util.Comparator;
import java.util.List;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import java.util.ArrayList;

public class IzumikEntity extends Monster implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(IzumikEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(IzumikEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(IzumikEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_growth_p = SynchedEntityData.defineId(IzumikEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_skillp = SynchedEntityData.defineId(IzumikEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_phase = SynchedEntityData.defineId(IzumikEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_wave = SynchedEntityData.defineId(IzumikEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_skillp_1 = SynchedEntityData.defineId(IzumikEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_deal = SynchedEntityData.defineId(IzumikEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> T_SINCE_SKILL = SynchedEntityData.defineId(IzumikEntity.class, EntityDataSerializers.INT);

	public int attackCooldown = 0;
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}
	private final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(), ServerBossEvent.BossBarColor.PINK, ServerBossEvent.BossBarOverlay.NOTCHED_12);
	
	public IzumikEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.IZUMIK.get(), world);
	}

	public static final ResourceLocation bgm = new ResourceLocation("caerula_arbor_reunite:endospore");

	public ResourceLocation getBgm(){
		return bgm;
	}

	public IzumikEntity(EntityType<IzumikEntity> type, Level world) {
		super(type, world);
		xpReward = 128;
		setNoAi(false);
		setMaxUpStep(2f);
		setPersistenceRequired();
		this.moveControl = new FlyingMoveControl(this, 10, true);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "izumik_base");
		this.entityData.define(DATA_growth_p, 0);
		this.entityData.define(DATA_skillp, 5);
		this.entityData.define(DATA_phase, 0);
		this.entityData.define(DATA_wave, 8);
		this.entityData.define(DATA_skillp_1, 100);
		this.entityData.define(DATA_deal, 0);
		this.entityData.define(T_SINCE_SKILL, -1);
	}

	public int tickSinceSkill(){
		int t = entityData.get(T_SINCE_SKILL);
		if (t<0) return -99;
		return this.tickCount - t;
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
	protected PathNavigation createNavigation(Level world) {
		return new FlyingPathNavigation(this, world);
	}


	public static boolean getCanAttack(Entity entity){
		boolean result = false;
		if (entity != null) {
			result = (entity instanceof IzumikEntity _datEntI ? _datEntI.getEntityData().get(DATA_phase) : 0) > 0 && IsNotFakeDyingProcedure.execute(entity);
		}
		return result && entity instanceof IzumikEntity izumik && izumik.attackCooldown <= 0;
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
			@Override
			public boolean canUse() {
				Entity entity = IzumikEntity.this;
				Level world = IzumikEntity.this.level();
				return super.canUse() && getCanAttack(entity);
			}

			@Override
			public boolean canContinueToUse() {
				Entity entity = IzumikEntity.this;
				Level world = IzumikEntity.this.level();
				return super.canContinueToUse() && getCanAttack(entity);
			}
		});
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 156.25;
			}

			@Override
			public boolean canUse() {
				Entity entity = IzumikEntity.this;
				Level world = IzumikEntity.this.level();
				return super.canUse() && getCanAttack(entity);
			}

			@Override
			public boolean canContinueToUse() {
				Entity entity = IzumikEntity.this;
				Level world = IzumikEntity.this.level();
				return super.canContinueToUse() && getCanAttack(entity);
			}

		});
		this.goalSelector.addGoal(3, new RandomStrollGoal(this, 1));
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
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

	@Override
	public SoundEvent getAmbientSound() {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:izumik_ambient"));
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:izumik_hit"));
	}

	@Override
	public SoundEvent getDeathSound() {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:izumik_die"));
	}

	@Override
	public boolean causeFallDamage(float l, float d, DamageSource source) {
		return false;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		giveAdvIzumik(this.level(), this);
		if (source.is(DamageTypes.IN_FIRE))
			return false;
		if (source.getDirectEntity() instanceof ThrownPotion || source.getDirectEntity() instanceof AreaEffectCloud)
			return false;
		if (source.is(DamageTypes.CACTUS))
			return false;
		if (source.is(DamageTypes.DROWN))
			return false;
		if (source.is(DamageTypes.LIGHTNING_BOLT))
			return false;
		if (source.is(DamageTypes.EXPLOSION))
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
		this.attackCooldown = 50;
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (pEntity != null && this != null) {
            CaerulaArborMod.queueServerWork(16, () -> {
                if (world instanceof Level _level) {
                    if (!_level.isClientSide()) {
                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:izumik_attack")), SoundSource.HOSTILE, 1, (float) Mth.nextDouble(RandomSource.create(), 0.85, 0.15));
                    } else {
                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:izumik_attack")), SoundSource.HOSTILE, 1, (float) Mth.nextDouble(RandomSource.create(), 0.85, 0.15), false);
                    }
                }
                if (isAlive()) {
                    if (distanceTo(pEntity) <= 13) {
                        pEntity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:izumik_normal_attack"))), this),
                                (float) ((Entity) this instanceof LivingEntity _livingEntity4 && _livingEntity4.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity4.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
                        if (((Entity) this instanceof IzumikEntity _datEntI ? _datEntI.getEntityData().get(DATA_phase) : 0) >= 1) {
                            if (CaerulaArborModVariables.MapVariables.get(world).strategy_grow >= 4) {
                                LivingEntity _livingEntity8 = (LivingEntity) this;
                                pEntity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ocean_magic"))), this),
                                        (float) ((_livingEntity8.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity8.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0)
                                                * 1.5));
                            } else {
                                LivingEntity _livingEntity11 = (LivingEntity) this;
                                pEntity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ocean_magic"))), this),
                                        (float) (_livingEntity11.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity11.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
                            }
                            if (((Entity) this instanceof IzumikEntity _datEntI ? _datEntI.getEntityData().get(DATA_phase) : 0) >= 2 && Math.random() < 0.15) {
                                if (pEntity instanceof LivingEntity _livingEntity16 && _livingEntity16.getAttributes().hasAttribute(CaerulaArborModAttributes.NUMB.get()))
                                    _livingEntity16.getAttribute(CaerulaArborModAttributes.NUMB.get())
                                            .setBaseValue(((pEntity instanceof LivingEntity _livingEntity15 && _livingEntity15.getAttributes().hasAttribute(CaerulaArborModAttributes.NUMB.get())
                                                    ? _livingEntity15.getAttribute(CaerulaArborModAttributes.NUMB.get()).getBaseValue()
                                                    : 0) + 1));
                                if (world instanceof ServerLevel _level)
                                    _level.sendParticles(ParticleTypes.FIREWORK, x, (y + 0.75), z, 16, 0.75, 0.75, 0.75, 0.1);
                            }
                        }
                    }
                }
            });
        }
        return true;
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		giveAdvIzumik(this.level(), this);
	}

	@Override
    protected void dropCustomDeathLoot(DamageSource p_21018_, int p_21019_, boolean p_21020_) {
    	if(this.level() instanceof ServerLevel _level){
    		Entity entityToSpawn = CaerulaArborModEntities.IZUMIL_DOLL.get()
    			.spawn(_level, this.blockPosition(), MobSpawnType.MOB_SUMMONED);
    		if (entityToSpawn instanceof IzumilDollEntity _datEntSetL)
				_datEntSetL.getEntityData().set(IzumilDollEntity.DATA_CanLoot, true);

    	}
    }

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
        if (this != null) {
            if (this instanceof IzumikEntity) {
                ((IzumikEntity) this).setAnimation("animation.izumik.start");
            }
            if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 30, 1, false, false));
            if ((Entity) this instanceof LivingEntity _livingEntity3 && _livingEntity3.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get()))
                _livingEntity3.getAttribute(BabelAttributes.DEFENSE.get())
                        .setBaseValue((((Entity) this instanceof LivingEntity _livingEntity2 && _livingEntity2.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())
                                ? _livingEntity2.getAttribute(BabelAttributes.DEFENSE.get()).getBaseValue()
                                : 0) + 10));
            if ((Entity) this instanceof LivingEntity _livingEntity5 && _livingEntity5.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get()))
                _livingEntity5.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get())
                        .setBaseValue((((Entity) this instanceof LivingEntity _livingEntity4 && _livingEntity4.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get())
                                ? _livingEntity4.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get()).getBaseValue()
                                : 0) + 50));
            if ((Entity) this instanceof LivingEntity _livingEntity6 && _livingEntity6.getAttributes().hasAttribute(CaerulaArborModAttributes.SANITY_MODIFIER.get()))
                _livingEntity6.getAttribute(CaerulaArborModAttributes.SANITY_MODIFIER.get()).setBaseValue(0.01);
        }
        return retval;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("Datagrowth_p", this.entityData.get(DATA_growth_p));
		compound.putInt("Dataskillp", this.entityData.get(DATA_skillp));
		compound.putInt("Dataphase", this.entityData.get(DATA_phase));
		compound.putInt("Datawave", this.entityData.get(DATA_wave));
		compound.putInt("Dataskillp_1", this.entityData.get(DATA_skillp_1));
		compound.putInt("Datadeal", this.entityData.get(DATA_deal));
		compound.putInt("DataCooldown", this.attackCooldown);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("Datagrowth_p"))
			this.entityData.set(DATA_growth_p, compound.getInt("Datagrowth_p"));
		if (compound.contains("Dataskillp"))
			this.entityData.set(DATA_skillp, compound.getInt("Dataskillp"));
		if (compound.contains("Dataphase"))
			this.entityData.set(DATA_phase, compound.getInt("Dataphase"));
		if (compound.contains("Datawave"))
			this.entityData.set(DATA_wave, compound.getInt("Datawave"));
		if (compound.contains("Dataskillp_1"))
			this.entityData.set(DATA_skillp_1, compound.getInt("Dataskillp_1"));
		if (compound.contains("Datadeal"))
			this.entityData.set(DATA_deal, compound.getInt("Datadeal"));
		if (compound.contains("DataCooldown"))
			this.attackCooldown = compound.getInt("DataCooldown");

	}

	@Override
	public InteractionResult mobInteract(Player sourceentity, InteractionHand hand) {
		InteractionResult res = super.mobInteract(sourceentity, hand);
		Level world = this.level();
		if (!world.isClientSide()) {
            if (this == null || sourceentity == null)
                return InteractionResult.PASS;
            if (((Entity) this instanceof IzumikEntity _datEntI ? _datEntI.getEntityData().get(DATA_phase) : 0) == 0) {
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
                }.checkGamemode((Entity) sourceentity)) {
                    if ((Entity) sourceentity instanceof Player _player && !_player.level().isClientSide())
                        _player.displayClientMessage(Component.literal((Component.translatable("izumik.fastlearn").getString())), false);
                    if ((Entity) sourceentity instanceof Player _player && !_player.level().isClientSide())
                        _player.displayClientMessage(Component.literal((Component.translatable("izumik.saying").getString())), false);
                    if ((Entity) this instanceof IzumikEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_growth_p, 20);
                }
            }
            return InteractionResult.PASS;
        }
		return res;
	}

	@Override
	public void baseTick() {
		super.baseTick();
		this.attackCooldown --;
        boolean shocking = false;
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (this != null) {
            double sklp = 0;
            double grow = 0;
            double phase = 0;
            double sklp1 = 0;
            double waves = 0;
            double amplifi = 0;
            if (isAlive()) {
                if ((Entity) this instanceof LivingEntity _entity)
                    _entity.removeEffect(CaerulaArborModMobEffects.DIZZY.get());
                if ((Entity) this instanceof LivingEntity _entity)
                    _entity.removeEffect(CaerulaArborModMobEffects.FROZEN.get());
                sklp = (Entity) this instanceof IzumikEntity _datEntI ? _datEntI.getEntityData().get(DATA_skillp) : 0;
                sklp1 = (Entity) this instanceof IzumikEntity _datEntI ? _datEntI.getEntityData().get(DATA_skillp_1) : 0;
                grow = (Entity) this instanceof IzumikEntity _datEntI ? _datEntI.getEntityData().get(DATA_growth_p) : 0;
                phase = (Entity) this instanceof IzumikEntity _datEntI ? _datEntI.getEntityData().get(DATA_phase) : 0;
                waves = (Entity) this instanceof IzumikEntity _datEntI ? _datEntI.getEntityData().get(DATA_wave) : 0;
                if (GetSpeedProcedure.execute(this) > ((Entity) this instanceof LivingEntity _livingEntity9 && _livingEntity9.getAttributes().hasAttribute(Attributes.MOVEMENT_SPEED) ? _livingEntity9.getAttribute(Attributes.MOVEMENT_SPEED).getValue() : 0)
                        * 1.2) {
                    setDeltaMovement(new Vec3(0, 0, 0));
                }
                if (!((Entity) this instanceof LivingEntity _livEnt11 && _livEnt11.hasEffect(CaerulaArborModMobEffects.IZUMIK_LEARN.get()))) {
                    amplifi = Math.floor(grow / 5);
                    if (CaerulaArborModVariables.MapVariables.get(world).strategy_silence > 3) {
                        amplifi = amplifi * 4;
                    } else if (CaerulaArborModVariables.MapVariables.get(world).strategy_grow > 3) {
                        amplifi = amplifi * 3;
                    } else {
                        amplifi = amplifi * 2;
                    }
                    if (amplifi > 0) {
                        if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.IZUMIK_LEARN.get(), 20, (int) (amplifi - 1), false, false));
                    }
                }
                if (phase == 0) {
                    if ((Entity) this instanceof LivingEntity _entity)
                        _entity.removeEffect(MobEffects.REGENERATION);
                    if (!((Entity) this instanceof LivingEntity _livEnt14 && _livEnt14.hasEffect(CaerulaArborModMobEffects.INVULNERABLE.get()))) {
                        if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 35, 2, false, false));
                    }
                    if (grow < 20) {
                        final Vec3 _center = new Vec3(x, y, z);
                        List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(14 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                        for (Entity entityiterator : _entfound) {
                            if (entityiterator instanceof IzumikOffspringEntity && distanceTo(entityiterator) <= 7) {
                                if (!entityiterator.level().isClientSide())
                                    entityiterator.discard();
                                if ((Entity) this instanceof IzumikEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_growth_p, (int) (grow + 1));
                                if ((Entity) this instanceof IzumikEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_skillp, (int) (sklp - 1));
                                if (world instanceof ServerLevel _level)
                                    _level.sendParticles(ParticleTypes.CLOUD, (entityiterator.getX()), (entityiterator.getY()), (entityiterator.getZ()), 32, 0.6, 0.6, 0.6, 0.1);
                                break;
                            }
                        }
                    } else {
                        if (this instanceof IzumikEntity) {
                            ((IzumikEntity) this).setAnimation("animation.izumik.revive");
                        }
                        if ((Entity) this instanceof IzumikEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_phase, 1);
                        LivingEntity _entity = (LivingEntity) this;
                        _entity.removeEffect(CaerulaArborModMobEffects.INVULNERABLE.get());
                        if (!_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 300, 1, false, false));
                        if ((Entity) this instanceof IzumikEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_skillp, 300);
                        final Vec3 _center = new Vec3(x, y, z);
                        List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(72 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                        for (Entity entityiterator : _entfound) {
                            if (entityiterator instanceof Player _player && !_player.level().isClientSide())
                                _player.displayClientMessage(Component.literal((Component.translatable("izumik.saying").getString())), false);
                        }
                    }
                    if (sklp <= 0) {
                        if ((Entity) this instanceof IzumikEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_skillp, 5);
                        if (grow + 1 < 20) {
                            if (this instanceof IzumikEntity) {
                                ((IzumikEntity) this).setAnimation("animation.izumik.grow");
                            }
                        }
                        CaerulaArborMod.queueServerWork(25, () -> {
                            if (this == null)
                                return;
                            double rate = 0;
                            double range = 0;
                            if (world instanceof Level _level) {
                                if (!_level.isClientSide()) {
                                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:izumik_learn")), SoundSource.HOSTILE, (float) 2.5, 1);
                                } else {
                                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:izumik_learn")), SoundSource.HOSTILE, (float) 2.5, 1, false);
                                }
                            }
                            rate = 1;
                            range = 16;
                            if (CaerulaArborModVariables.MapVariables.get(world).strategy_grow >= 4) {
                                rate = 1.5;
                                range = 24;
                            }
                            for (int index0 = 0; index0 < 120; index0++) {
                                if (world instanceof ServerLevel _level)
                                    _level.sendParticles(ParticleTypes.END_ROD, (x + range * Math.sin(Math.toRadians(index0 * 3))), (y + 0.5), (z + range * Math.cos(Math.toRadians(index0 * 3))), 3, 0.15, 0.5, 0.15, 0.15);
                            }
                            final Vec3 _center = new Vec3(x, y, z);
                            List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate((2 * range) / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                            for (Entity entityiterator : _entfound) {
                                if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
                                    if (!(entityiterator == ((Entity) this instanceof Mob _mobEnt ? (Entity) _mobEnt.getTarget() : null))) {
                                        continue;
                                    }
                                }
                                if (!(entityiterator instanceof Mob) && !(entityiterator instanceof Player)) {
                                    continue;
                                }
                                if (distanceTo(entityiterator) <= range) {
                                    entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:izumik_skill")))),
                                            (float) (((Entity) this instanceof LivingEntity _livingEntity8 && _livingEntity8.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity8.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * rate));
                                }
                            }
                        });
                        shocking = true;
                    } else {
                        if (waves <= 0) {
                            if (this instanceof IzumikEntity) {
                                ((IzumikEntity) this).setAnimation("animation.izumik.revive");
                            }
                            if ((Entity) this instanceof IzumikEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_phase, 1);
                            LivingEntity _entity = (LivingEntity) this;
                            _entity.removeEffect(CaerulaArborModMobEffects.INVULNERABLE.get());
                            if (!_entity.level().isClientSide())
                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 300, 1, false, false));
                            if ((Entity) this instanceof IzumikEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_skillp, 300);
                            final Vec3 _center = new Vec3(x, y, z);
                            List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(72 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                            for (Entity entityiterator : _entfound) {
                                if (entityiterator instanceof Player _player && !_player.level().isClientSide())
                                    _player.displayClientMessage(Component.literal((Component.translatable("izumik.saying").getString())), false);
                            }
                        }
                        if (sklp1 <= 0 && waves > 0) {
                            for (int index0 = 0; index0 < 12; index0++) {
                                if (this == null)
                                    continue;
                                double range = 0;
                                double t = 0;
                                double tgtX = 0;
                                double tgtZ = 0;
                                double validY = 0;
                                validY = 114514;
                                for (int index2 = 0; index2 < 24; index2++) {
                                    range = Mth.nextInt(RandomSource.create(), 28, 42);
                                    t = Mth.nextDouble(RandomSource.create(), 0, 6.283);
                                    tgtX = x + range * Math.sin(t);
                                    tgtZ = z + range * Math.cos(t);
                                    double result = 114514;
                                    double y_found = 0;
                                    if (world instanceof Level _level) {
                                        if (!_level.isClientSide()) {
                                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.azalea.hit")), SoundSource.NEUTRAL, 0, 1);
                                        } else {
                                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.azalea.hit")), SoundSource.NEUTRAL, 0, 1, false);
                                        }
                                    }
                                    y_found = y + 4;
                                    for (int index1 = 0; index1 < 12; index1++) {
                                        y_found = y + 4 + index1;
                                        if (!(world.getBlockFloorHeight(BlockPos.containing(tgtX, y_found, tgtZ)) > 0)) {
                                            result = y_found;
                                            break;
                                        }
                                        y_found = (y + 4) - index1 - 1;
                                        if (!(world.getBlockFloorHeight(BlockPos.containing(tgtX, y_found, tgtZ)) > 0)) {
                                            result = y_found;
                                            break;
                                        }
                                    }
                                    validY = result;
                                    if (validY < 114513) {
                                        break;
                                    }
                                }
                                if (validY < 114513) {
                                    if (world instanceof ServerLevel _level) {
                                        Entity entityToSpawn = CaerulaArborModEntities.IZUMIK_OFFSPRING.get().spawn(_level, BlockPos.containing(tgtX, validY, tgtZ), MobSpawnType.MOB_SUMMONED);
                                        if (entityToSpawn != null) {
                                            entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
                                            EmrelySyncTeamProcedure.execute(this, entityToSpawn);
                                            _level.sendParticles(ParticleTypes.CLOUD, tgtX, validY, tgtZ, 32, 0.5, 0.5, 0.5, 0.15);
                                        }
                                    }
                                }
                            }
                            if ((Entity) this instanceof IzumikEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_wave, (int) (waves - 1));
                            if ((Entity) this instanceof IzumikEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_skillp_1, 600);
                        } else {
                            if ((Entity) this instanceof IzumikEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_skillp_1, (int) (sklp1 - 1));
                        }
                    }
                } else if (sklp <= 0) {
                    Mob _mobEnt = (Mob) this;
                    if (!((Entity) _mobEnt.getTarget() == null)) {
                        if (((Entity) _mobEnt.getTarget()).isAlive()) {
                            if (((Entity) _mobEnt.getTarget() != null ? distanceTo((Entity) _mobEnt.getTarget()) : -1) <= 24) {
                                if (phase >= 2) {
                                    if ((Entity) this instanceof IzumikEntity _datEntSetI)
                                        _datEntSetI.getEntityData().set(DATA_skillp, 400);
                                } else {
                                    if ((Entity) this instanceof IzumikEntity _datEntSetI)
                                        _datEntSetI.getEntityData().set(DATA_skillp, 600);
                                }
                                LivingEntity _entity = (LivingEntity) this;
                                if (!_entity.level().isClientSide())
                                    _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 50, 0, false, false));
                                if (this instanceof IzumikEntity) {
                                    ((IzumikEntity) this).setAnimation("animation.izumik.skill");
                                }
                                CaerulaArborMod.queueServerWork(35, () -> {
                                    if (isAlive()) {
                                        _entity.setHealth((float) (((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) + _entity.getMaxHealth() * 0.03));
                                        LivingEntity _livingEntity65 = (LivingEntity) this;
                                        if (_livingEntity65.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())) {
                                            _livingEntity65.getAttribute(BabelAttributes.DEFENSE.get())
                                                    .setBaseValue(Math.min(((Entity) this instanceof LivingEntity _livingEntity63 && _livingEntity63.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())
                                                            ? _livingEntity63.getAttribute(BabelAttributes.DEFENSE.get()).getBaseValue()
                                                            : 0) + 1, _livingEntity65.getMaxHealth() * 0.05));
                                        }
                                        if (this == null)
                                            return;
                                        double range = 0;
                                        if (world instanceof Level _level) {
                                            if (!_level.isClientSide()) {
                                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:izumik_shock")), SoundSource.HOSTILE, (float) 3.5, 1);
                                            } else {
                                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:izumik_shock")), SoundSource.HOSTILE, (float) 3.5, 1, false);
                                            }
                                        }
                                        range = 11;
                                        if (CaerulaArborModVariables.MapVariables.get(world).strategy_grow >= 4) {
                                            range = 14;
                                        }
                                        if (((Entity) this instanceof IzumikEntity _datEntI ? _datEntI.getEntityData().get(DATA_phase) : 0) >= 2) {
                                            range = range + 3;
                                        }
                                        new Object() {
                                            void timedLoop(int timedloopiterator, int timedlooptotal, int ticks) {
                                                if (IzumikEntity.this != null) {
                                                    double rate = 0;
                                                    rate = 0.25;
                                                    if (CaerulaArborModVariables.MapVariables.get(world).strategy_grow >= 4) {
                                                        rate = 0.35;
                                                    }
                                                    for (int index0 = 0; index0 < 120; index0++) {
                                                        if (world instanceof ServerLevel _level)
                                                            _level.sendParticles(ParticleTypes.END_ROD, (x + (double) ((timedloopiterator + 1) * 2) * Math.sin(Math.toRadians(index0 * 3))), (y + 0.5), (z + (double) ((timedloopiterator + 1) * 2) * Math.cos(Math.toRadians(index0 * 3))), 3, 0.15, 0.5, 0.15, 0.15);
                                                    }
                                                    final Vec3 _center = new Vec3(x, y, z);
                                                    List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate((2 * (double) ((timedloopiterator + 1) * 2)) / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                                                    for (Entity entityiterator : _entfound) {
                                                        if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
                                                            if (!(entityiterator == ((Entity) IzumikEntity.this instanceof Mob _mobEnt1 ? (Entity) _mobEnt1.getTarget() : null))) {
                                                                continue;
                                                            }
                                                        }
                                                        if (!(entityiterator instanceof Mob) && !(entityiterator instanceof Player)) {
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
                                                        if (IsSameTeamProcedure.execute(IzumikEntity.this, entityiterator)) {
                                                            continue;
                                                        }
                                                        if (distanceTo(entityiterator) <= (double) ((timedloopiterator + 1) * 2)) {
                                                            entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:izumik_skill")))),
                                                                    (float) (((Entity) IzumikEntity.this instanceof LivingEntity _livingEntity9 && _livingEntity9.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity9.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * rate));
                                                            if (!(entityiterator instanceof LivingEntity _livEnt12 && _livEnt12.hasEffect(CaerulaArborModMobEffects.IZUMIK_SHOCK.get()))) {
                                                                if (entityiterator instanceof LivingEntity _entity1 && !_entity1.level().isClientSide())
                                                                    _entity1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.IZUMIK_SHOCK.get(), 160, 0, false, false));
                                                            }
                                                            if (!(entityiterator instanceof LivingEntity _livEnt14 && _livEnt14.hasEffect(CaerulaArborModMobEffects.DIZZY.get()))) {
                                                                if (entityiterator instanceof LivingEntity _entity1 && !_entity1.level().isClientSide())
                                                                    _entity1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.DIZZY.get(), 160, 0, false, false));
                                                            }
                                                            if ((Entity) IzumikEntity.this instanceof LivingEntity _livingEntity18 && _livingEntity18.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get()))
                                                                _livingEntity18.getAttribute(BabelAttributes.DEFENSE.get())
                                                                        .setBaseValue(Math.min(((Entity) IzumikEntity.this instanceof LivingEntity _livingEntity16 && _livingEntity16.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())
                                                                                ? _livingEntity16.getAttribute(BabelAttributes.DEFENSE.get()).getBaseValue()
                                                                                : 0) + 0.25, ((Entity) IzumikEntity.this instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 0.05));
                                                            if (((Entity) IzumikEntity.this instanceof IzumikEntity _datEntI ? _datEntI.getEntityData().get(DATA_phase) : 0) >= 2) {
                                                                if (Math.random() < 0.33) {
                                                                    if (CaerulaArborModVariables.MapVariables.get(world).strategy_grow >= 4) {
                                                                        if (entityiterator instanceof LivingEntity _livingEntity21 && _livingEntity21.getAttributes().hasAttribute(CaerulaArborModAttributes.NUMB.get()))
                                                                            _livingEntity21.getAttribute(CaerulaArborModAttributes.NUMB.get())
                                                                                    .setBaseValue(((entityiterator instanceof LivingEntity _livingEntity20 && _livingEntity20.getAttributes().hasAttribute(CaerulaArborModAttributes.NUMB.get())
                                                                                            ? _livingEntity20.getAttribute(CaerulaArborModAttributes.NUMB.get()).getBaseValue()
                                                                                            : 0) + 2));
                                                                    } else {
                                                                        if (entityiterator instanceof LivingEntity _livingEntity23 && _livingEntity23.getAttributes().hasAttribute(CaerulaArborModAttributes.NUMB.get()))
                                                                            _livingEntity23.getAttribute(CaerulaArborModAttributes.NUMB.get())
                                                                                    .setBaseValue(((entityiterator instanceof LivingEntity _livingEntity22 && _livingEntity22.getAttributes().hasAttribute(CaerulaArborModAttributes.NUMB.get())
                                                                                            ? _livingEntity22.getAttribute(CaerulaArborModAttributes.NUMB.get()).getBaseValue()
                                                                                            : 0) + 1));
                                                                    }
                                                                }
                                                                LivingEntity _entity1 = (LivingEntity) IzumikEntity.this;
                                                                _entity1.setHealth((float) (((Entity) IzumikEntity.this instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) + _entity1.getMaxHealth() * 0.01));
                                                            }
                                                        }
                                                    }
                                                }
                                                final int tick2 = ticks;
                                                CaerulaArborMod.queueServerWork(tick2, () -> {
                                                    if (timedlooptotal > timedloopiterator + 1) {
                                                        timedLoop(timedloopiterator + 1, timedlooptotal, tick2);
                                                    }
                                                });
                                            }
                                        }.timedLoop(0, (int) range, 1);
                                    }
                                });
                                shocking = true;
                            }
                        }
                    }
                } else {
                    LivingEntity _livEnt = (LivingEntity) this;
                    if (_livEnt.getHealth() < _livEnt.getMaxHealth() * 0.33) {
                        if ((Entity) this instanceof IzumikEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_skillp, (int) (sklp - 2));
                    } else {
                        if ((Entity) this instanceof IzumikEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_skillp, (int) (sklp - 1));
                    }
                }
            }
        }
        if (!this.level().isClientSide() && shocking && this.entityData.get(T_SINCE_SKILL) < this.tickCount){
			this.entityData.set(T_SINCE_SKILL, this.tickCount);
		}
		this.refreshDimensions();
	}

	@Override
	public EntityDimensions getDimensions(Pose p_33597_) {
		return super.getDimensions(p_33597_).scale((float) 1);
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

	public void push(double pX,double pY,double pZ){
		super.push(pX * 0.25, pY * 0.125, pZ * 0.25);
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
		builder = builder.add(Attributes.MAX_HEALTH, 600);
		builder = builder.add(Attributes.ARMOR, 18);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 22);
		builder = builder.add(Attributes.FOLLOW_RANGE, 64);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 10);
		builder = builder.add(Attributes.FLYING_SPEED, 0.6);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.animationprocedure.equals("empty")) {
			if (this.isDeadOrDying()) {
				return event.setAndContinue(RawAnimation.begin().thenPlay("animation.izumik.die1"));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.izumik.idle"));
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
		if (this.swinging && this.lastSwing + 30L <= level().getGameTime()) {
			this.swinging = false;
		}
		if (this.swinging && event.getController().getAnimationState() == AnimationController.State.STOPPED) {
			event.getController().forceAnimationReset();
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.izumik.attack_1"));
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
		if (this.deathTime >= 30) {
			this.remove(IzumikEntity.RemovalReason.KILLED);
			this.dropExperience();
            LevelAccessor world = this.level();
            if (world.getLevelData().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
                for (int index0 = 0; index0 < 128; index0++) {
                    if (world instanceof ServerLevel _level)
                        _level.addFreshEntity(new ExperienceOrb(_level, (this.getX() + Mth.nextDouble(RandomSource.create(), -1, 1)), this.getY(), (this.getZ() + Mth.nextDouble(RandomSource.create(), -1, 1)), Mth.nextInt(RandomSource.create(), 16, 64)));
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

	public ResourceKey<DamageType> oceankiller = ResourceKey.create(Registries.DAMAGE_TYPE, 
							new ResourceLocation("caerula_arbor_reunite:oceankiller_damage"));

	@Override
	public void remove(RemovalReason pReason){
		if(this.level().getDifficulty() != Difficulty.PEACEFUL && pReason == RemovalReason.DISCARDED){
			this.hurt(
				new DamageSource(
					this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(oceankiller)
				),
				20
			);
			return;
		} else if (pReason == RemovalReason.KILLED && !this.isDeadOrDying()) return;	
		super.remove(pReason);
	}

	@Override
    public void setHealth(float pHealth){
    	float hlth = this.getHealth();
    	float mhlth = this.getMaxHealth();
        if(this.hasEffect(CaerulaArborModMobEffects.INVULNERABLE.get()) && pHealth < this.getHealth()) return;
        float reduction = hlth - pHealth;
        float finalV = reduction >= mhlth * 0.33f ? hlth - mhlth * 0.33f : hlth - reduction;
        super.setHealth(finalV);
    }

    public int getPhase(){
    	return this.entityData.get(DATA_phase);
    }

	private static void giveAdvIzumik(LevelAccessor world, Entity entity) {
		if (entity == null)
			return;
		for (Entity entityiterator : new ArrayList<>(world.players())) {
			if ((entity.level().dimension()) == (entityiterator.level().dimension())) {
				if (entityiterator instanceof ServerPlayer _player) {
					Advancement _adv = _player.server.getAdvancements().getAdvancement(new ResourceLocation("caerula_arbor_reunite:boiling_sea"));
					AdvancementProgress _ap = _player.getAdvancements().getOrStartProgress(_adv);
					if (!_ap.isDone()) {
						for (String criteria : _ap.getRemainingCriteria())
							_player.getAdvancements().award(_adv, criteria);
					}
				}
			}
		}
	}
}
