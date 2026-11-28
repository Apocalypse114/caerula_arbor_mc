
package net.apocalypse.careunite.entity;

import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.core.EnemyTargets;
import net.apocalypse.careunite.core.IMCRSyncable;
import net.apocalypse.careunite.init.*;
import net.apocalypse.careunite.procedures.*;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.Minecraft;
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
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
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

public class IsharmlaEntity extends Monster implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(IsharmlaEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(IsharmlaEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(IsharmlaEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Boolean> DATA_IS_MONSTER = SynchedEntityData.defineId(IsharmlaEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<Integer> DATA_SKILLP_1 = SynchedEntityData.defineId(IsharmlaEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_SKILLP_2 = SynchedEntityData.defineId(IsharmlaEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_DURATION = SynchedEntityData.defineId(IsharmlaEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_RECORDED_HEALTH = SynchedEntityData.defineId(IsharmlaEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_ABSORPTION = SynchedEntityData.defineId(IsharmlaEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_HEAL_P = SynchedEntityData.defineId(IsharmlaEntity.class, EntityDataSerializers.INT);
	private boolean IS_ANGERED;
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}
	private final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(), ServerBossEvent.BossBarColor.YELLOW, ServerBossEvent.BossBarOverlay.NOTCHED_6);

	//public static final SoundEvent SKADI_HIT = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:skadi_hit"));
	
	public IsharmlaEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.ISHARMLA.get(), world);
	}

	public IsharmlaEntity(EntityType<IsharmlaEntity> type, Level world) {
		super(type, world);
		xpReward = 64;
		setNoAi(false);
		setMaxUpStep(1.5f);
		setPersistenceRequired();
		IS_ANGERED = false;
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "isharmla_corrupted_heart");
		this.entityData.define(DATA_IS_MONSTER, false);
		this.entityData.define(DATA_SKILLP_1, 400);
		this.entityData.define(DATA_SKILLP_2, 240);
		this.entityData.define(DATA_DURATION, 60);
		this.entityData.define(DATA_RECORDED_HEALTH, 1000);
		this.entityData.define(DATA_ABSORPTION, 60);
		this.entityData.define(DATA_HEAL_P, 60);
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
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 576;
			}

			@Override
			public boolean canUse() {
				double x = IsharmlaEntity.this.getX();
				double y = IsharmlaEntity.this.getY();
				double z = IsharmlaEntity.this.getZ();
				Entity entity = IsharmlaEntity.this;
				Level world = IsharmlaEntity.this.level();
				return super.canUse() && isIsharmlaMonster(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = IsharmlaEntity.this.getX();
				double y = IsharmlaEntity.this.getY();
				double z = IsharmlaEntity.this.getZ();
				Entity entity = IsharmlaEntity.this;
				Level world = IsharmlaEntity.this.level();
				return super.canContinueToUse() && isIsharmlaMonster(entity);
			}

		});
		this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
		this.goalSelector.addGoal(3, new RandomStrollGoal(this, 1) {
			@Override
			public boolean canUse() {
				double x = IsharmlaEntity.this.getX();
				double y = IsharmlaEntity.this.getY();
				double z = IsharmlaEntity.this.getZ();
				Entity entity = IsharmlaEntity.this;
				Level world = IsharmlaEntity.this.level();
				return super.canUse() && isIsharmlaDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = IsharmlaEntity.this.getX();
				double y = IsharmlaEntity.this.getY();
				double z = IsharmlaEntity.this.getZ();
				Entity entity = IsharmlaEntity.this;
				Level world = IsharmlaEntity.this.level();
				return super.canContinueToUse() && isIsharmlaDurative(entity);
			}
		});
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this) {
			@Override
			public boolean canUse() {
				double x = IsharmlaEntity.this.getX();
				double y = IsharmlaEntity.this.getY();
				double z = IsharmlaEntity.this.getZ();
				Entity entity = IsharmlaEntity.this;
				Level world = IsharmlaEntity.this.level();
				return !isMonster() && super.canUse() && isIsharmlaDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = IsharmlaEntity.this.getX();
				double y = IsharmlaEntity.this.getY();
				double z = IsharmlaEntity.this.getZ();
				Entity entity = IsharmlaEntity.this;
				Level world = IsharmlaEntity.this.level();
				return super.canContinueToUse() && isIsharmlaDurative(entity);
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

	@Override
	public SoundEvent getAmbientSound() {
		if (isMonster()) CaerulaArborModSounds.SEABORN_MASSIVE_AMBIENT.get();
		return super.getAmbientSound();
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		if (isMonster()) return CaerulaArborModSounds.SEABORN_MASSIVE_HURT.get();
		return CaerulaArborModSounds.SKADI_HIT.get();
	}

	@Override
	public SoundEvent getDeathSound() {
		return CaerulaArborModSounds.SEABORN_MASSIVE_DEATH.get();
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (source.is(DamageTypes.DROWN) || source.is(DamageTypes.IN_WALL)
)
			return false;
		return super.hurt(source, amount);
	}

	@Override
	public boolean doHurtTarget(Entity pEntity){
        LevelAccessor world = this.level();
        if (pEntity != null && this != null) {
            if (world instanceof Level _level) {
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing(getX(), getY(), getZ()), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:isharmla_attack_pre")), SoundSource.HOSTILE,
                            (float) 2.5, 1);
                } else {
                    _level.playLocalSound((getX()), (getY()), (getZ()), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:isharmla_attack_pre")), SoundSource.HOSTILE, (float) 2.5, 1, false);
                }
            }
            CaerulaArborMod.queueServerWork(13, () -> {
                if (isAlive()) {
                    if (this == null)
                        return;
                    double sX = 0;
                    double sY = 0;
                    double sZ = 0;
                    sX = getX();
                    sY = getY();
                    sZ = getZ();
                    for (int index0 = 0; index0 < 12; index0++) {
                        if (world instanceof ServerLevel _level)
                            _level.sendParticles(CaerulaArborModParticleTypes.MOIST_BOOM.get(), sX, (sY + 10 + index0), sZ, 6, (index0 * 0.1), (index0 * 0.1), (index0 * 0.1), 0);
                    }
                }
            });
            CaerulaArborMod.queueServerWork(15, () -> {
                if (isAlive()) {
                    if (distanceTo(pEntity) <= 32) {
                        double x = this.getX();
                        double y = this.getY();
                        double z = this.getZ();
                        if (this == null)
                            return;
                        Entity enemy = null;
                        double r = 0;
                        double count = 0;
                        enemy = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                        r = 24;
                        if ((Entity) this instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE)) {
                            _livingEntity1.getAttribute(Attributes.ATTACK_DAMAGE).getValue();
                        }
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:isharmla_attack_launch")), SoundSource.HOSTILE, (float) 2.5, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:isharmla_attack_launch")), SoundSource.HOSTILE, (float) 2.5, 1, false);
                            }
                        }
                        if (!(enemy == null)) {
                            isharmlaDroppedAttack(world, enemy.getX(), enemy.getY(), enemy.getZ(), this, Mth.nextDouble(RandomSource.create(), 1.5, 3), 1);
                        }
                        for (int index0 = 0; index0 < 5; index0++) {
                            if (count > 5) {
                                break;
                            }
final Vec3 _center = new Vec3((getX()), (getY()), (getZ()));
List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(48 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
for (Entity entityiterator : _entfound) {
if (count > 5) {
break;
}
if (!(entityiterator instanceof LivingEntity)) {
continue;
}
if (this == entityiterator) {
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
}
if (EnemyTargets.forSeaborn(entityiterator, this) && distanceTo(entityiterator) <= r) {
count = count + 1;
CaerulaArborMod.queueServerWork((int) (2 * count), () -> {
isharmlaDroppedAttack(world, entityiterator.getX(), entityiterator.getY(), entityiterator.getZ(), this, Mth.nextDouble(RandomSource.create(), 1.5, 3), 1);
});
}
}
}
                    }
                }
            });
            if ((Entity) this instanceof IsharmlaEntity _datEntSetI)
                _datEntSetI.getEntityData().set(DATA_DURATION, 60);
        }
        return true;
	}

	private int switchCount = 0;

	@Override
	public void die(DamageSource source) {
		if (isharmlaToHuman(this.level(), this.getX(), this.getY(), this.getZ(), this)){
			AddLivingBarrierProcedure.execute(this, this.getMaxHealth() * (0.25f + switchCount * 0.05f));
			if (switchCount < 15) switchCount ++;
			return;
		}
		super.die(source);
	}

	@Override
	public void setHealth(float pHealth){
		float deletion = Math.min(this.getHealth() - pHealth, this.getMaxHealth() * 0.51f);
		float newHealth = this.getHealth() - deletion;
		if (newHealth <= 0 
		&& isharmlaToHuman(this.level(), this.getX(), this.getY(), this.getZ(), this)){
			AddLivingBarrierProcedure.execute(this, this.getMaxHealth() * (0.25f + switchCount * 0.05f));
			if (switchCount < 15) switchCount ++;
			return;
		}
		super.setHealth(newHealth);
	}

	@Override
	public InteractionResult mobInteract(Player pPlayer, InteractionHand pHand){
		ItemStack item = pPlayer.getMainHandItem();
		if (item.is(CaerulaArborModItems.ISHARMLA_SPAWNER.get())){
			isharmlaToMonster(this.level(), this.getX(), this.getY(), this.getZ(), this);
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(pPlayer, pHand);
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (this != null) {
            if (this instanceof IsharmlaEntity) {
                ((IsharmlaEntity) this).setAnimation("animation.isharmla.start");
            }
            if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 60, 9, false, false));
            if ((LevelAccessor) world instanceof Level _level) {
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:isharmla_to_human")), SoundSource.HOSTILE, 2, 1);
                } else {
                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:isharmla_to_human")), SoundSource.HOSTILE, 2, 1, false);
                }
            }
            if ((Entity) this instanceof LivingEntity _livingEntity3 && _livingEntity3.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get()))
                _livingEntity3.getAttribute(BabelAttributes.DEFENSE.get()).setBaseValue(4);
            if ((Entity) this instanceof LivingEntity _livingEntity4 && _livingEntity4.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get()))
                _livingEntity4.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get()).setBaseValue(50);
            if ((Entity) this instanceof LivingEntity _livingEntity5 && _livingEntity5.getAttributes().hasAttribute(CaerulaArborModAttributes.SANITY_MODIFIER.get()))
                _livingEntity5.getAttribute(CaerulaArborModAttributes.SANITY_MODIFIER.get()).setBaseValue(0.01);
            for (Entity entityiterator : new ArrayList<>(world.players())) {
                if ((level().dimension()) == (entityiterator.level().dimension())) {
                    if (entityiterator instanceof ServerPlayer _player) {
                        Advancement _adv = _player.server.getAdvancements().getAdvancement(new ResourceLocation("caerula_arbor_reunite:we_many_orienting"));
                        AdvancementProgress _ap = _player.getAdvancements().getOrStartProgress(_adv);
                        if (!_ap.isDone()) {
                            for (String criteria : _ap.getRemainingCriteria())
                                _player.getAdvancements().award(_adv, criteria);
                        }
                    }
                }
            }
        }
        return retval;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putBoolean("DataIS_MONSTER", this.entityData.get(DATA_IS_MONSTER));
		compound.putInt("DataSKILLP_1", this.entityData.get(DATA_SKILLP_1));
		compound.putInt("DataSKILLP_2", this.entityData.get(DATA_SKILLP_2));
		compound.putInt("DataDURATION", this.entityData.get(DATA_DURATION));
		compound.putInt("DataRECORDED_HEALTH", this.entityData.get(DATA_RECORDED_HEALTH));
		compound.putInt("DataABSORPTION", this.entityData.get(DATA_ABSORPTION));
		compound.putInt("DataHEAL_P", this.entityData.get(DATA_HEAL_P));
		compound.putBoolean("IsAngered", IS_ANGERED);
		compound.putInt("switchCount", switchCount);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("DataIS_MONSTER"))
			this.entityData.set(DATA_IS_MONSTER, compound.getBoolean("DataIS_MONSTER"));
		if (compound.contains("DataSKILLP_1"))
			this.entityData.set(DATA_SKILLP_1, compound.getInt("DataSKILLP_1"));
		if (compound.contains("DataSKILLP_2"))
			this.entityData.set(DATA_SKILLP_2, compound.getInt("DataSKILLP_2"));
		if (compound.contains("DataDURATION"))
			this.entityData.set(DATA_DURATION, compound.getInt("DataDURATION"));
		if (compound.contains("DataRECORDED_HEALTH"))
			this.entityData.set(DATA_RECORDED_HEALTH, compound.getInt("DataRECORDED_HEALTH"));
		if (compound.contains("DataABSORPTION"))
			this.entityData.set(DATA_ABSORPTION, compound.getInt("DataABSORPTION"));
		if (compound.contains("DataHEAL_P"))
			this.entityData.set(DATA_HEAL_P, compound.getInt("DataHEAL_P"));
		if (compound.contains("IsAngered"))
			this.IS_ANGERED = compound.getBoolean("IsAngered");
		this.switchCount = compound.getInt("switchCount");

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
            double healP = 0;
            double absP = 0;
            boolean isMonster = false;
            boolean canAttack = false;
            if (isAlive()) {
                sklp1 = (Entity) this instanceof IsharmlaEntity _datEntI ? _datEntI.getEntityData().get(DATA_SKILLP_1) : 0;
                sklp2 = (Entity) this instanceof IsharmlaEntity _datEntI ? _datEntI.getEntityData().get(DATA_SKILLP_2) : 0;
                dura = (Entity) this instanceof IsharmlaEntity _datEntI ? _datEntI.getEntityData().get(DATA_DURATION) : 0;
                absP = (Entity) this instanceof IsharmlaEntity _datEntI ? _datEntI.getEntityData().get(DATA_ABSORPTION) : 0;
                isMonster = (Entity) this instanceof IsharmlaEntity _datEntL5 && _datEntL5.getEntityData().get(DATA_IS_MONSTER);
                enemy = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                if (dura > 0) {
                    if ((Entity) this instanceof IsharmlaEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_DURATION, (int) (dura - 1));
                }
                if (absP > 0) {
                    if (this != null) {
                        double damage = 0;
                        double d = 0;
                        double healthBonus = 0;
                        double attackBonus = 0;
                        double itrHealth = 0;
                        double itrAttack = 0;
                        double beforeHealth = 0;
                        double beforeAttack = 0;
                        double t = 0;
                        t = 60 - absP;
                        damage = ((Entity) this instanceof LivingEntity _livingEntity0 && _livingEntity0.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity0.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * 0.15;
                        final Vec3 _center = new Vec3(x, y, z);
                        List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(64 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                        for (Entity entityiterator : _entfound) {
                            if (!(entityiterator instanceof LivingEntity)) {
                                continue;
                            }
                            if (entityiterator instanceof GladiiaWhirlEntity) {
                                continue;
                            }
                            if (entityiterator instanceof Player) {
                                continue;
                            }
                            if (entityiterator instanceof IsharmlaTearEntity) {
                                continue;
                            }
                            if (this == entityiterator) {
                                continue;
                            }
                            if (!entityiterator.isAlive()) {
                                continue;
                            }
                            d = distanceTo(entityiterator);
                            if (d <= 32) {
                                TurnRoundsProcedure.execute(entityiterator, this);
                                if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))
                                        && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:bossoffspring")))) {
                                    itrHealth = (entityiterator instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 0.01;
                                    itrAttack = ((Entity) this instanceof LivingEntity _livingEntity11 && _livingEntity11.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity11.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() : 0) * 0.01;
                                    if (Math.random() < 0.25) {
                                        IsharmlaLinkPtcToEntityProcedure.execute(world, x - 0.5, y + 0.5, z - 0.5, entityiterator);
                                        if (d >= 3) {
                                            PullToGladiiaProcedure.execute(entityiterator, this);
                                        }
                                    }
                                    entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:oceankiller_damage")))),
                                            (float) damage);
                                    healthBonus = healthBonus + itrHealth;
                                    attackBonus = attackBonus + itrAttack;
                                }
                            }
                        }
                        beforeHealth = (Entity) this instanceof LivingEntity _livingEntity15 && _livingEntity15.getAttributes().hasAttribute(Attributes.MAX_HEALTH) ? _livingEntity15.getAttribute(Attributes.MAX_HEALTH).getBaseValue() : 0;
                        beforeAttack = (Entity) this instanceof LivingEntity _livingEntity16 && _livingEntity16.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity16.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() : 0;
                        if ((Entity) this instanceof LivingEntity _livingEntity17 && _livingEntity17.getAttributes().hasAttribute(Attributes.MAX_HEALTH))
                            _livingEntity17.getAttribute(Attributes.MAX_HEALTH).setBaseValue((beforeHealth + Math.min(beforeHealth * 0.025, healthBonus)));
                        if ((Entity) this instanceof LivingEntity _livingEntity18 && _livingEntity18.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE))
                            _livingEntity18.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue((beforeAttack + Math.min(beforeAttack * 0.025, attackBonus)));
                        if ((Entity) this instanceof LivingEntity _entity)
                            _entity.setHealth((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1);
                    }
                    if ((Entity) this instanceof IsharmlaEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_ABSORPTION, (int) (absP - 1));
                }
                canAttack = !(enemy == null) && enemy.isAlive();
                if (isMonster) {
                    if (this != null) {
                        double r = 0;
                        double t = 0;
                        double ang = 0;
                        t = tickCount % 90;
                        for (int index0 = 0; index0 < 20; index0++) {
                            ang = Math.toRadians(index0 * 6 + t * 4);
                            r = 12 + Math.sin(index0 * 12);
                            if (Math.random() < 0.33) {
                                if (world instanceof ServerLevel _level1)
                                    _level1.sendParticles(ParticleTypes.END_ROD, (x + r * Math.sin(ang)), (y + 0.125), (z + r * Math.cos(ang)), 1, 0, 0.25, 0, 0.2);
                            }
                            if (world instanceof ServerLevel _level1)
                                _level1.sendParticles(CaerulaArborModParticleTypes.EDERMAN_PTC.get(), (x + r * Math.sin(ang)), (y + 0.15), (z + r * Math.cos(ang)), 1, 0, 0.25, 0, 0.2);
                            r = 23 + Math.sin(index0 * 12);
                            if (Math.random() < 0.33) {
                                if (world instanceof ServerLevel _level1)
                                    _level1.sendParticles(ParticleTypes.END_ROD, (x + r * Math.sin(ang)), (y + 0.125), (z + r * Math.cos(ang)), 1, 0, 0.25, 0, 0.2);
                            }
                            if (world instanceof ServerLevel _level1)
                                _level1.sendParticles(CaerulaArborModParticleTypes.EDERMAN_PTC.get(), (x + r * Math.sin(ang)), (y + 0.15), (z + r * Math.cos(ang)), 1, 0, 0.25, 0, 0.2);
                        }
                    }
                    LivingEntity _livingEntity11 = (LivingEntity) this;
                    if (_livingEntity11.getAttributes().hasAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get()))
                        _livingEntity11.getAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get()).setBaseValue(0);
                    if (sklp1 > 0) {
                        if ((Entity) this instanceof IsharmlaEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_SKILLP_1, (int) (sklp1 - 1));
                    } else if (dura <= 0) {
                        if (canAttack) {
                            if (distanceTo(enemy) <= 32) {
                                if (this instanceof IsharmlaEntity) {
                                    ((IsharmlaEntity) this).setAnimation("animation.isharmla.tail_monster");
                                }
                                if ((Entity) this instanceof IsharmlaEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_SKILLP_1, 300);
                                if ((Entity) this instanceof IsharmlaEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_DURATION, 26);
                                dura = 26;
                                CaerulaArborMod.queueServerWork(10, () -> {
                                    rangedIsharmlaAttack(world, x, y, z, this, 32, 2.5);
                                });
                            }
                        }
                    }
                    if (sklp2 > 0) {
                        if ((Entity) this instanceof IsharmlaEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_SKILLP_2, (int) (sklp2 - 1));
                    } else if (dura <= 0) {
                        if (canAttack) {
                            if (distanceTo(enemy) <= 32) {
                                if (this instanceof IsharmlaEntity) {
                                    ((IsharmlaEntity) this).setAnimation("animation.isharmla.bite_monster");
                                }
                                if ((Entity) this instanceof IsharmlaEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_SKILLP_2, 200);
                                if ((Entity) this instanceof IsharmlaEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_DURATION, 40);
                                dura = 40;
                                LivingEntity _entity = (LivingEntity) this;
                                if (!_entity.level().isClientSide())
                                    _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 30, 9, false, false));
                                CaerulaArborMod.queueServerWork(15, () -> {
                                    if (this == null)
                                        return;
                                    Entity enemy1 = null;
                                    double d = 0;
                                    enemy1 = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                                    d = (Entity) this instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity1.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0;
                                    if (world instanceof Level _level) {
                                        if (!_level.isClientSide()) {
                                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:isharmla_tear_hurt_1")), SoundSource.HOSTILE, 3, 1);
                                        } else {
                                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:isharmla_tear_hurt_1")), SoundSource.HOSTILE, 3, 1, false);
                                        }
                                    }
                                    if (!(enemy1 == null)) {
                                        if ((enemy1 instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) <= d) {
                                            enemy1.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:isharmla_attack"))), this),
                                                    (float) (d * 16));
                                        } else {
                                            enemy1.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:isharmla_attack"))), this),
                                                    (float) (d * 3.5));
                                        }
                                    }
                                });
                            }
                        }
                    }
                } else {
                    if ((Entity) this instanceof LivingEntity _livingEntity25 && _livingEntity25.getAttributes().hasAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get()))
                        _livingEntity25.getAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get()).setBaseValue(33);
                    healP = (Entity) this instanceof IsharmlaEntity _datEntI ? _datEntI.getEntityData().get(DATA_HEAL_P) : 0;
                    if (healP > 0) {
                        if ((Entity) this instanceof IsharmlaEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_HEAL_P, (int) (healP - 1));
                    } else if (dura <= 0) {
                        if (this instanceof IsharmlaEntity) {
                            ((IsharmlaEntity) this).setAnimation("animation.isharmla.heal_human");
                        }
                        if ((Entity) this instanceof IsharmlaEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_HEAL_P, 120);
                        if ((Entity) this instanceof IsharmlaEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_DURATION, 30);
                        dura = 30;
                        CaerulaArborMod.queueServerWork(15, () -> {
                            if (this == null)
                                return;
                            double atk = 0;
                            double count = 0;
                            atk = (Entity) this instanceof LivingEntity _livingEntity0 && _livingEntity0.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity0.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0;
                            if (world instanceof Level _level) {
                                if (!_level.isClientSide()) {
                                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:isharmla_heal")), SoundSource.HOSTILE, 3, 1);
                                } else {
                                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:isharmla_heal")), SoundSource.HOSTILE, 3, 1, false);
                                }
                            }
                            final Vec3 _center = new Vec3(x, y, z);
                            List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(16 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                            for (Entity entityiterator : _entfound) {
                                if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
                                    if ((entityiterator instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) < (entityiterator instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1)) {
                                        if(entityiterator instanceof LivingEntity living){
                                            living.heal((float) atk);
                                        }
                                        if (world instanceof ServerLevel _level)
                                            _level.sendParticles(ParticleTypes.HAPPY_VILLAGER, (entityiterator.getX()), (entityiterator.getY() + 0.75), (entityiterator.getZ()), 24, 0.75, 0.75, 0.75, 0.1);
                                        if (!(this == entityiterator)) {
                                            count = count + 1;
                                            if (count >= 6) {
                                                break;
                                            }
                                        }
                                    }
                                }
                            }
                        });
                    }
                    if (sklp1 > 0) {
                        if ((Entity) this instanceof IsharmlaEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_SKILLP_1, (int) (sklp1 - 1));
                    } else if (dura <= 0) {
                        isharmlaToMonster(world, x, y, z, this);
                        dura = 40;
                    }
                    if (sklp2 > 0) {
                        if ((Entity) this instanceof IsharmlaEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_SKILLP_2, (int) (sklp2 - 1));
                    } else if (dura <= 0) {
                        if (this instanceof IsharmlaEntity) {
                            ((IsharmlaEntity) this).setAnimation("animation.isharmla.heal_human");
                        }
                        if ((Entity) this instanceof IsharmlaEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_SKILLP_2, 600);
                        if ((Entity) this instanceof IsharmlaEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_DURATION, 30);
                        dura = 30;
                        LivingEntity _entity = (LivingEntity) this;
                        if (!_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 30, 9, false, false));
                        distributeIsharmlaTear(world, x, y, z);
                    }
                    if (tickCount % 400 == 80) {
                        CorruptedSpawnMobsProcedure.execute(world, x, y, z, this, 3);
                    }
                }
            }
        }
        this.refreshDimensions();
	}

	public void aiStep(){
		super.aiStep();
		if (isMonster()) bossInfo.setColor(ServerBossEvent.BossBarColor.WHITE);
		else{
			bossInfo.setColor(ServerBossEvent.BossBarColor.YELLOW);
			if (this.getHealth() < this.getMaxHealth() * 0.5 && !IS_ANGERED){
				AttributeInstance inst = this.getAttribute(Attributes.ATTACK_DAMAGE);
				if (inst != null) inst.setBaseValue(inst.getBaseValue() * 1.5);
				AddLayeredBarrierProcedure.execute(this, 3);
				this.entityData.set(DATA_SKILLP_2, 1);
				distributeIsharmlaTear(this.level(), this.getX(), this.getY(), this.getZ());
				this.IS_ANGERED = true;
			}
		}
	}

	@Override
	public EntityDimensions getDimensions(Pose p_33597_) {
		if (isMonster()) return super.getDimensions(p_33597_).scale(10, 4f);
		return super.getDimensions(p_33597_);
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
	public boolean isPushable() {
		if (isMonster()) return false;
		return true;
	}

	@Override
	protected void doPush(Entity entityIn) {
		if (isMonster()) return;
		super.doPush(entityIn);
	}


	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.18);
		builder = builder.add(Attributes.MAX_HEALTH, 320);
		builder = builder.add(Attributes.ARMOR, 12);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 16);
		builder = builder.add(Attributes.FOLLOW_RANGE, 64);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1);
		builder = builder.add(BabelAttributes.DEFENSE.get(), 4);
		builder = builder.add(BabelAttributes.MAGIC_RESISTANCE.get(), 50);
		builder = builder.add(CaerulaArborModAttributes.SANITY_MODIFIER.get(), 0.01);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		boolean isM3 = isMonster();
		if (this.animationprocedure.equals("empty")) {
			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.05F && event.getLimbSwingAmount() < 0.05F))
) {
				if (isM3) return event.setAndContinue(RawAnimation.begin().thenLoop("animation.isharmla.idle_monster"));
				else return event.setAndContinue(RawAnimation.begin().thenLoop("animation.isharmla.move_human"));
			}
			if (this.isDeadOrDying()) {
				return event.setAndContinue(RawAnimation.begin().thenPlay("animation.isharmla.die"));
			}
			if (isM3) return event.setAndContinue(RawAnimation.begin().thenLoop("animation.isharmla.idle_monster"));
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.isharmla.idle_human"));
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
		if (this.swinging && this.lastSwing + 42L <= level().getGameTime()) {
			this.swinging = false;
		}
		if (this.swinging && event.getController().getAnimationState() == AnimationController.State.STOPPED) {
			event.getController().forceAnimationReset();
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.isharmla.attack_monster"));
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
		if (this.deathTime >= 20) {
            LevelAccessor world = this.level();
            if (world.getLevelData().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
                for (int index0 = 0; index0 < 96; index0++) {
                    if (world instanceof ServerLevel _level)
                        _level.addFreshEntity(new ExperienceOrb(_level, (this.getX() + Mth.nextDouble(RandomSource.create(), -1, 1)), this.getY(), (this.getZ() + Mth.nextDouble(RandomSource.create(), -1, 1)), Mth.nextInt(RandomSource.create(), 16, 48)));
                }
            }
            this.remove(IsharmlaEntity.RemovalReason.KILLED);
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

	public boolean isMonster(){
		return this.entityData.get(DATA_IS_MONSTER);
	}

	private static boolean isIsharmlaMonster(Entity entity) {
		if (entity == null)
			return false;
		return isIsharmlaDurative(entity) && entity instanceof IsharmlaEntity _datEntL0 && _datEntL0.getEntityData().get(IsharmlaEntity.DATA_IS_MONSTER);
	}

	private static void distributeIsharmlaTear(LevelAccessor world, double x, double y, double z) {
		double r = 0;
		double d = 0;
		double tx = 0;
		double tz = 0;
		double ty = 0;
		for (int index0 = 0; index0 < 8; index0++) {
			r = Mth.nextDouble(RandomSource.create(), 0, 6.283);
			d = Mth.nextDouble(RandomSource.create(), 4, 18);
			tx = x + d * Math.cos(r);
			tz = z + d * Math.sin(r);
			ty = FindYzforTearProcedure.execute(world, tx, y, tz);
			if (ty < 114110) {
				if (world instanceof ServerLevel _level) {
					Entity entityToSpawn = CaerulaArborModEntities.ISHARMLA_TEAR.get().spawn(_level, BlockPos.containing(tx, ty, tz), MobSpawnType.MOB_SUMMONED);
					if (entityToSpawn != null) {
						entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
					}
				}
				break;
			}
		}
	}
	private static boolean isIsharmlaDurative(Entity entity) {
		if (entity == null)
			return false;
		if (!entity.isAlive()) {
			return false;
		}
		return (entity instanceof IsharmlaEntity _datEntI ? _datEntI.getEntityData().get(IsharmlaEntity.DATA_DURATION) : 0) <= 0;
	}
	private static void isharmlaDroppedAttack(LevelAccessor world, double x, double y, double z, Entity obj, double R, double rate) {
		if (obj == null)
			return;
		for (int index0 = 0; index0 < 20; index0++) {
            final int delay = index0;
            CaerulaArborMod.queueServerWork(delay, () -> {
                if (world instanceof ServerLevel _level)
                    _level.sendParticles(CaerulaArborModParticleTypes.MOIST_BOOM.get(), x, (y + 10 - (double) delay * 0.5), z, 1, 0, 0, 0, 0);
                if (world instanceof ServerLevel _level)
                    _level.sendParticles(ParticleTypes.END_ROD, (x + R * Math.cos(Math.toRadians((double) delay * 9))), y, (z + R * Math.sin(Math.toRadians((double) delay * 9))), 1, 0, 0, 0, 0);
                if (world instanceof ServerLevel _level)
                    _level.sendParticles(ParticleTypes.END_ROD, (x + R * Math.cos(Math.toRadians((double) delay * 9 + 180))), (y + 0.125), (z + R * Math.sin(Math.toRadians((double) delay * 9 + 180))), 1, 0, 0, 0, 0);
            });
        }
		CaerulaArborMod.queueServerWork(20, () -> {
			rangedIsharmlaAttack(world, x, y, z, obj, R, rate);
		});
	}
	private static boolean isharmlaToHuman(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return false;
		double p = 0;
		double mH = 0;
		if (entity instanceof IsharmlaEntity _datEntL0 && _datEntL0.getEntityData().get(IsharmlaEntity.DATA_IS_MONSTER)) {
            new Object() {
                void timedLoop(int timedloopiterator, int timedlooptotal, int ticks) {
                    for (int index0 = 0; index0 < 120; index0++) {
                        if (world instanceof ServerLevel _level1)
                            _level1.sendParticles(CaerulaArborModParticleTypes.EDERMAN_PTC.get(), (x + (10 - timedloopiterator) * Math.sin(Math.toRadians(3 * index0))), (y + 0.125),
                                    (z + (10 - timedloopiterator) * Math.cos(Math.toRadians(3 * index0))), 2, 0.05, 0.05, 0.05, 0.1);
                        if (world instanceof ServerLevel _level1)
                            _level1.sendParticles(ParticleTypes.END_ROD, (x + (10 - timedloopiterator) * Math.sin(Math.toRadians(3 * index0))), (y + 0.125), (z + (10 - timedloopiterator) * Math.cos(Math.toRadians(3 * index0))), 1, 0.05, 0.05, 0.05, 0.1);
                        if (world instanceof ServerLevel _level1)
                            _level1.sendParticles(CaerulaArborModParticleTypes.EDERMAN_PTC.get(), (x + 2 * Math.sin(Math.toRadians(3 * index0))), (y + (10 - timedloopiterator) * 0.5), (z + 2 * Math.cos(Math.toRadians(3 * index0))),
                                    2, 0.05, 0.05, 0.05, 0.1);
                        if (world instanceof ServerLevel _level1)
                            _level1.sendParticles(ParticleTypes.END_ROD, (x + 2 * Math.sin(Math.toRadians(3 * index0))), (y + (10 - timedloopiterator) * 0.5), (z + 2 * Math.cos(Math.toRadians(3 * index0))), 1, 0.05, 0.05, 0.05, 0.1);
                    }
                    final int tick2 = ticks;
                    CaerulaArborMod.queueServerWork(tick2, () -> {
                        if (timedlooptotal > timedloopiterator + 1) {
                            timedLoop(timedloopiterator + 1, timedlooptotal, tick2);
                        }
                    });
                }
            }.timedLoop(0, 10, 2);
            if (world instanceof Level _level) {
				if (!_level.isClientSide()) {
					_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:isharmla_to_human")), SoundSource.HOSTILE, 3, 1);
				} else {
					_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:isharmla_to_human")), SoundSource.HOSTILE, 3, 1, false);
				}
			}
			p = entity instanceof IsharmlaEntity _datEntI ? _datEntI.getEntityData().get(IsharmlaEntity.DATA_RECORDED_HEALTH) : 0;
			mH = _datEntL0.getMaxHealth();
			if (entity instanceof IsharmlaEntity) {
				((IsharmlaEntity) entity).setAnimation("animation.isharmla.to_human");
			}
            _datEntL0.removeEffect(MobEffects.MOVEMENT_SPEED);
			if (entity instanceof IsharmlaEntity _datEntSetI)
				_datEntSetI.getEntityData().set(IsharmlaEntity.DATA_DURATION, 40);
			if (entity instanceof IsharmlaEntity _datEntSetI)
				_datEntSetI.getEntityData().set(IsharmlaEntity.DATA_SKILLP_1, 2400);
			if (entity instanceof IsharmlaEntity _datEntSetI)
				_datEntSetI.getEntityData().set(IsharmlaEntity.DATA_SKILLP_2, 280);
			if (entity instanceof IsharmlaEntity _datEntSetL)
				_datEntSetL.getEntityData().set(IsharmlaEntity.DATA_IS_MONSTER, false);
            _datEntL0.removeEffect(CaerulaArborModMobEffects.INVULNERABLE.get());
            _datEntL0.setHealth((float) Math.max(mH * Math.min(p * 0.001 + 0.03, 1), 1));
			if (!_datEntL0.level().isClientSide())
				_datEntL0.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 40, 9, false, false));
			return true;
		}
		return false;
	}
	private static void isharmlaToMonster(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
		double mH = 0;
		double cH = 0;
		if (!(entity instanceof IsharmlaEntity _datEntL0 && _datEntL0.getEntityData().get(IsharmlaEntity.DATA_IS_MONSTER))) {
			if (world instanceof Level _level) {
				if (!_level.isClientSide()) {
					_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:isharmla_to_monsterr")), SoundSource.HOSTILE, 3, 1);
				} else {
					_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:isharmla_to_monsterr")), SoundSource.HOSTILE, 3, 1, false);
				}
			}
            new Object() {
                void timedLoop(int timedloopiterator, int timedlooptotal, int ticks) {
                    for (int index0 = 0; index0 < 120; index0++) {
                        if (world instanceof ServerLevel _level)
                            _level.sendParticles(CaerulaArborModParticleTypes.EDERMAN_PTC.get(), (x + timedloopiterator * Math.sin(Math.toRadians(3 * index0))), (y + 0.125),
                                    (z + timedloopiterator * Math.cos(Math.toRadians(3 * index0))), 2, 0.05, 0.05, 0.05, 0.1);
                        if (world instanceof ServerLevel _level)
                            _level.sendParticles(ParticleTypes.END_ROD, (x + timedloopiterator * Math.sin(Math.toRadians(3 * index0))), (y + 0.125), (z + timedloopiterator * Math.cos(Math.toRadians(3 * index0))), 1, 0.05, 0.05, 0.05, 0.1);
                        if (world instanceof ServerLevel _level)
                            _level.sendParticles(CaerulaArborModParticleTypes.EDERMAN_PTC.get(), (x + 2 * Math.sin(Math.toRadians(3 * index0))), (y + timedloopiterator * 0.5), (z + 2 * Math.cos(Math.toRadians(3 * index0))), 2,
                                    0.05, 0.05, 0.05, 0.1);
                        if (world instanceof ServerLevel _level)
                            _level.sendParticles(ParticleTypes.END_ROD, (x + 2 * Math.sin(Math.toRadians(3 * index0))), (y + timedloopiterator * 0.5), (z + 2 * Math.cos(Math.toRadians(3 * index0))), 1, 0.05, 0.05, 0.05, 0.1);
                    }
                    final int tick2 = ticks;
                    CaerulaArborMod.queueServerWork(tick2, () -> {
                        if (timedlooptotal > timedloopiterator + 1) {
                            timedLoop(timedloopiterator + 1, timedlooptotal, tick2);
                        }
                    });
                }
            }.timedLoop(0, 10, 2);
            cH = entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1;
			mH = entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1;
			if (entity instanceof IsharmlaEntity) {
				((IsharmlaEntity) entity).setAnimation("animation.isharmla.to_monster");
			}
			if (entity instanceof IsharmlaEntity _datEntSetI)
				_datEntSetI.getEntityData().set(IsharmlaEntity.DATA_DURATION, 40);
			if (entity instanceof IsharmlaEntity _datEntSetI)
				_datEntSetI.getEntityData().set(IsharmlaEntity.DATA_SKILLP_1, 200);
			if (entity instanceof IsharmlaEntity _datEntSetI)
				_datEntSetI.getEntityData().set(IsharmlaEntity.DATA_SKILLP_2, 100);
			if (entity instanceof IsharmlaEntity _datEntSetI)
				_datEntSetI.getEntityData().set(IsharmlaEntity.DATA_RECORDED_HEALTH, (int) ((cH / mH) * 1000));
			if (entity instanceof IsharmlaEntity _datEntSetL)
				_datEntSetL.getEntityData().set(IsharmlaEntity.DATA_IS_MONSTER, true);
			if (entity instanceof LivingEntity _entity)
				_entity.setHealth((float) mH);
			if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
				_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 40, 9, false, false));
			if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
				_entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 99999, 2, false, false));
            final Vec3 _center = new Vec3(x, y, z);
            List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(64 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
            for (Entity entityiterator : _entfound) {
                if (entityiterator instanceof IsharmlaTearEntity) {
                    entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:oceankiller_damage")))),
                            114514);
                }
            }
        }
	}

	private static void rangedIsharmlaAttack(LevelAccessor world, double x, double y, double z, Entity obj, double R, double rate) {
		if (obj == null)
			return;
        double d = 0;
        d = (obj instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity1.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * rate;
		if (world instanceof Level _level) {
			if (!_level.isClientSide()) {
				_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:isharmla_attack_hit")), SoundSource.HOSTILE, 2, (float) Mth.nextDouble(RandomSource.create(), 0.85, 1.1));
			} else {
				_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:isharmla_attack_hit")), SoundSource.HOSTILE, 2, (float) Mth.nextDouble(RandomSource.create(), 0.85, 1.1), false);
			}
		}
        final Vec3 _center = new Vec3(x, y, z);
        List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate((R * 2) / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
        for (Entity entityiterator : _entfound) {
            if (!(entityiterator instanceof LivingEntity)) {
                continue;
            }
            if (EnemyTargets.forSeaborn(entityiterator, obj)) {
                if (new Vec3(x, y, z).distanceTo(new Vec3((entityiterator.getX()), (entityiterator.getY()), (entityiterator.getZ()))) <= R) {
                    entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:isharmla_attack"))), obj),
                            (float) d);
                }
            }
        }
	}
}