
package net.apocalypse.careunite.entity;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.core.EnemyTargets;
import net.apocalypse.careunite.core.IMCRSyncable;
import net.apocalypse.careunite.core.Seaborn;
import net.apocalypse.careunite.init.CaerulaArborModBlocks;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.npc.Villager;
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

public class OceanizedEndermanEntity extends Monster implements IMCRSyncable, Seaborn {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(OceanizedEndermanEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(OceanizedEndermanEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(OceanizedEndermanEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_skillp = SynchedEntityData.defineId(OceanizedEndermanEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_cooldown = SynchedEntityData.defineId(OceanizedEndermanEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Boolean> DATA_HOLDING_CrEEPER = SynchedEntityData.defineId(OceanizedEndermanEntity.class, EntityDataSerializers.BOOLEAN);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	private boolean creeperCharged;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}

	public OceanizedEndermanEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.OCEANIZED_ENDERMAN.get(), world);
	}

	public Seaborn.Type getSeabornType() {
    	return Seaborn.Type.CONVERTED;
    }

    public Seaborn.Tier getTier(){
        return Seaborn.Tier.ELITE;
    }

	public OceanizedEndermanEntity(EntityType<OceanizedEndermanEntity> type, Level world) {
		super(type, world);
		xpReward = 8;
		setNoAi(false);
		setMaxUpStep(1f);
		setPersistenceRequired();
		creeperCharged = false;
	}

	public boolean getCreeperCharged(){
		return creeperCharged;
	}

	public void setCreeperCharged(){
		creeperCharged = true;
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "oceanzied_enderman");
		this.entityData.define(DATA_skillp, 150);
		this.entityData.define(DATA_cooldown, 200);
		this.entityData.define(DATA_HOLDING_CrEEPER, false);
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
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.33, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 6.25;
			}
		});
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Endermite.class, true, false));
		this.targetSelector.addGoal(4, new NearestAttackableTargetGoal(this, IronGolem.class, true, false));
		this.targetSelector.addGoal(5, new NearestAttackableTargetGoal(this, SnowGolem.class, true, false));
		this.targetSelector.addGoal(6, new NearestAttackableTargetGoal(this, Villager.class, true, false));
		this.targetSelector.addGoal(7, new NearestAttackableTargetGoal(this, Illusioner.class, true, false));
		this.targetSelector.addGoal(8, new NearestAttackableTargetGoal(this, Pillager.class, true, false));
		this.targetSelector.addGoal(9, new NearestAttackableTargetGoal(this, Vindicator.class, true, false));
		this.targetSelector.addGoal(10, new NearestAttackableTargetGoal(this, Witch.class, true, false));
		this.targetSelector.addGoal(11, new NearestAttackableTargetGoal(this, Piglin.class, true, false));
		this.targetSelector.addGoal(12, new NearestAttackableTargetGoal(this, PiglinBrute.class, true, false));
		this.targetSelector.addGoal(13, new NearestAttackableTargetGoal(this, ZombifiedPiglin.class, true, false));
		this.goalSelector.addGoal(14, new RandomStrollGoal(this, 1));
		this.goalSelector.addGoal(15, new RandomLookAroundGoal(this));
		this.goalSelector.addGoal(16, new FloatGoal(this));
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
		return SoundEvents.ENDERMAN_AMBIENT;
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENDERMAN_HURT;
	}

	@Override
	public SoundEvent getDeathSound() {
		return SoundEvents.ENDERMAN_DEATH;
	}

	private int tpCooldown = 0;
	private int immuneToArrowTpCooldown = 0;
	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (tpCooldown <= 0){
            LevelAccessor world = this.level();
            Entity sourceentity = source.getEntity();
            if (this != null && sourceentity != null) {
                double sx = 0;
                double sy = 0;
                double sz = 0;
                if (!world.isClientSide()) {
                    if (distanceTo(sourceentity) >= 6) {
                        sx = sourceentity.getX();
                        sy = sourceentity.getY();
                        sz = sourceentity.getZ();
                        if (isValidPlace(world, sx, sy, sz)) {
                            if (EnemyTargets.forSeaborn(sourceentity, this) || ((Entity) this instanceof Mob _mobEnt ? (Entity) _mobEnt.getTarget() : null) == sourceentity) {
                                teleportTo(world, this, this.getX(), this.getY(), this.getZ(), sx, sy, sz);
                                DeductPlayerSanityProcedure.execute(sourceentity,
                                        ((Entity) this instanceof LivingEntity _livingEntity7 && _livingEntity7.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity7.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * 0.75);
                                if ((Entity) this instanceof Mob _entity && sourceentity instanceof LivingEntity _ent)
                                    _entity.setTarget(_ent);
                                sourceentity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ocean_magic"))), this),
                                        (float) (((Entity) this instanceof LivingEntity _livingEntity9 && _livingEntity9.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity9.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * 0.75));
                            }
                        }
                    }
                }
            }
            tpCooldown = 5;
		}
		if (source.is(DamageTypes.FALL))
			return false;
		if (source.is(DamageTypes.DROWN))
			return false;
		boolean flag;
		if (immuneToArrow(source)){
			flag = false;
		} else if (this.isHolding() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)){
			flag = super.hurt(source, amount * 0.8f);
		} else {
			flag = super.hurt(source, amount);
		}
		if (flag) {
            LevelAccessor world = this.level();
            double x = this.getX();
            double y = this.getY();
            double z = this.getZ();
            if (this != null) {
                double ratio = 0;
                double angl = 0;
                double dist = 0;
                double validY = 0;
                double tX = 0;
                double tZ = 0;
                if (!world.isClientSide()) {
                    if (isAlive()) {
                        ratio = 0.2;
                        if (((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) <= ((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 0.5) {
                            ratio = 0.45;
                        }
                        if (Math.random() < ratio) {
                            for (int index0 = 0; index0 < 64; index0++) {
                                angl = Mth.nextDouble(RandomSource.create(), 0, 6.283);
                                dist = Mth.nextDouble(RandomSource.create(), 3, 6);
                                tX = x + dist * Math.sin(angl);
                                tZ = z + dist * Math.cos(angl);
                                validY = findValidY(world, tX, y, tZ);
                                if (validY <= 114513) {
                                    teleportTo(world, this, x, y, z, tX, validY, tZ);
                                    if ((Entity) this instanceof LivingEntity _entity)
                                        _entity.setHealth((float) (((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) + ((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 0.075));
                                    break;
                                }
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
        if (pEntity != null && this != null) {
            CaerulaArborMod.queueServerWork(9, () -> {
                if (isAlive()) {
                    if (distanceTo(pEntity) <= 2.5) {
                        pEntity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:general_seaborn_attack"))), this),
                                (float) ((Entity) this instanceof LivingEntity _livingEntity2 && _livingEntity2.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity2.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
                    }
                }
            });
        }
        return true;
	}

	TagKey<DamageType> ANTI_ENDER = TagKey.create(Registries.DAMAGE_TYPE, 
			new ResourceLocation("caerula_arbor_reunite:bypasses_enderman"));

	public boolean immuneToArrow(DamageSource damageSource){
		if (damageSource.is(ANTI_ENDER))
			return false;
		if (this.hasEffect(CaerulaArborModMobEffects.DIZZY.get()) || this.hasEffect(CaerulaArborModMobEffects.MUTE.get()))
			return false;
		Entity immediatesourceentity = damageSource.getDirectEntity();
		Entity sourceentity = damageSource.getEntity();
		if (sourceentity == null) return false;
		if (immediatesourceentity != sourceentity || !(sourceentity instanceof LivingEntity)) {
			if (sourceentity instanceof LivingEntity _ent)
				this.setTarget(_ent);
			if (immuneToArrowTpCooldown <= 0){
                LevelAccessor world = this.level();
                double x = this.getX();
                double y = this.getY();
                double z = this.getZ();
                if (this != null) {
                    double tX = 0;
                    double tZ = 0;
                    double validY = 0;
                    double dist = 0;
                    double angl = 0;
                    if (isAlive()) {
                        for (int index0 = 0; index0 < 64; index0++) {
                            angl = Mth.nextDouble(RandomSource.create(), 0, 6.283);
                            dist = Mth.nextDouble(RandomSource.create(), 3, 6);
                            tX = x + dist * Math.sin(angl);
                            tZ = z + dist * Math.cos(angl);
                            validY = findValidY(world, tX, y, tZ);
                            if (validY <= 114513) {
                                teleportTo(world, this, x, y, z, tX, validY, tZ);
                                break;
                            }
                        }
                    }
                }
                immuneToArrowTpCooldown = 5;
			}
			return true;
		}
		return false;
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
        LevelAccessor world = this.level();
        if (this == null)
            return;
        if ((Entity) this instanceof OceanizedEndermanEntity _datEntL0 && _datEntL0.getEntityData().get(DATA_HOLDING_CrEEPER)) {
            if (world instanceof ServerLevel _level) {
                Entity entityToSpawn = CaerulaArborModEntities.CREEPER_FISH.get().spawn(_level, BlockPos.containing(this.getX(), this.getY(), this.getZ()), MobSpawnType.MOB_SUMMONED);
                if (entityToSpawn instanceof CreeperFishEntity creeper) {
                    entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
                    if (_datEntL0.getCreeperCharged()) creeper.setCharged();
                    EmrelySyncTeamProcedure.execute(this, entityToSpawn);
                }
            }
        }
    }

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
		if (!isHolding() && this.getRandom().nextDouble() < 0.05) this.entityData.set(DATA_HOLDING_CrEEPER, true);
		InitSmagicProcedure.execute(this);
		return retval;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("Dataskillp", this.entityData.get(DATA_skillp));
		compound.putInt("Datacooldown", this.entityData.get(DATA_cooldown));
		compound.putBoolean("DataHOLDING_CrEEPER", this.entityData.get(DATA_HOLDING_CrEEPER));
		compound.putBoolean("CreeperCharged", getCreeperCharged());
	}

	public void tick(){
		super.tick();
		tpCooldown--;
		immuneToArrowTpCooldown--;
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("Dataskillp"))
			this.entityData.set(DATA_skillp, compound.getInt("Dataskillp"));
		if (compound.contains("Datacooldown"))
			this.entityData.set(DATA_cooldown, compound.getInt("Datacooldown"));
		if (compound.contains("DataHOLDING_CrEEPER"))
			this.entityData.set(DATA_HOLDING_CrEEPER, compound.getBoolean("DataHOLDING_CrEEPER"));
		if (compound.contains("CreeperCharged") && compound.getBoolean("CreeperCharged"))
			this.setCreeperCharged();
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
            double sklp = 0;
            double cool = 0;
            if ((Entity) this instanceof OceanizedEndermanEntity _datEntL0 && _datEntL0.getEntityData().get(DATA_HOLDING_CrEEPER)) {
                if ((Entity) this instanceof OceanizedEndermanEntity animatable)
                    animatable.setTexture("oceanzied_enderman_creeper");
            } else {
                if ((Entity) this instanceof OceanizedEndermanEntity animatable)
                    animatable.setTexture("oceanzied_enderman");
            }
            if (isAlive()) {
                sklp = (Entity) this instanceof OceanizedEndermanEntity _datEntI ? _datEntI.getEntityData().get(DATA_skillp) : 0;
                cool = (Entity) this instanceof OceanizedEndermanEntity _datEntI ? _datEntI.getEntityData().get(DATA_cooldown) : 0;
                enemy = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                if (!(enemy == null) && enemy.isAlive()) {
                    if (sklp <= 0) {
                        if ((Entity) this instanceof OceanizedEndermanEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_skillp, 300);
                        if (this instanceof OceanizedEndermanEntity) {
                            ((OceanizedEndermanEntity) this).setAnimation("animation.oceanzied_enderman.skill");
                        }
                        LivingEntity _entity = (LivingEntity) this;
                        if (!_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 35, 0, false, false));
                        if (!_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 35, 9, false, false));
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.enderman.stare")), SoundSource.HOSTILE, 1, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.enderman.stare")), SoundSource.HOSTILE, 1, 1, false);
                            }
                        }
                        CaerulaArborMod.queueServerWork(13, () -> {
                            if (this == null)
                                return;
                            Entity enemy1 = null;
                            enemy1 = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                            if (!(enemy1 == null)) {
                                lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3((enemy1.getX()), (enemy1.getY()), (enemy1.getZ())));
                            }
                            new Object() {
                                void timedLoop(int timedloopiterator, int timedlooptotal, int ticks) {
if (OceanizedEndermanEntity.this != null) {
double tgtX = 0;
double tgtY = 0;
double tgtZ = 0;
double ctX = 0;
double ctZ = 0;
ctX = x + getLookAngle().x * (double) (2 * (timedloopiterator + 1));
ctZ = z + getLookAngle().z * (double) (2 * (timedloopiterator + 1));
final Vec3 _center = new Vec3(ctX, y, ctZ);
List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(6 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
for (Entity entityiterator : _entfound) {
tgtX = entityiterator.getX();
tgtY = entityiterator.getY();
tgtZ = entityiterator.getZ();
if (new Vec3(ctX, y, ctZ).distanceTo(new Vec3(tgtX, tgtY, tgtZ)) <= 3) {
if (!(entityiterator instanceof Mob)) {
continue;
}
if (EnemyTargets.forSeaborn(entityiterator, OceanizedEndermanEntity.this)) {
entityiterator.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ocean_magic"))), OceanizedEndermanEntity.this),
(float) (((Entity) OceanizedEndermanEntity.this instanceof LivingEntity _livingEntity7 && _livingEntity7.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity7.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * 0.9));
if (ModGriefSettingsProcedure.execute(world)) {
if ((world.getBlockState(BlockPos.containing(tgtX, tgtY, tgtZ))).canBeReplaced() && CaerulaArborModBlocks.SEA_TRAIL_INIT.get().defaultBlockState().canSurvive(world, BlockPos.containing(tgtX, tgtY, tgtZ))) {
world.setBlock(BlockPos.containing(tgtX, tgtY, tgtZ), CaerulaArborModBlocks.SEA_TRAIL_INIT.get().defaultBlockState(), 3);
}
}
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
                            }.timedLoop(0, 12, 1);
                        });
                    } else {
                        if ((Entity) this instanceof OceanizedEndermanEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_skillp, (int) (sklp - 1));
                    }
                    if (cool <= 0 && enemy.isAlive()) {
                        if (distanceTo(enemy) >= 8 && distanceTo(enemy) <= 64) {
                            LivingEntity _livEnt19 = (LivingEntity) this;
                            if (!_livEnt19.hasEffect(CaerulaArborModMobEffects.COOLDOWN_SINAL.get())) {
                                if ((Entity) this instanceof OceanizedEndermanEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_cooldown, 100);
                                teleportTo(world, this, x, y, z, enemy.getX(), enemy.getY(), enemy.getZ());
                                LivingEntity _entity = (LivingEntity) this;
                                if (!_entity.level().isClientSide())
                                    _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.COOLDOWN_SINAL.get(), 100, 0, false, false));
                            }
                        }
                    } else {
                        if ((Entity) this instanceof OceanizedEndermanEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_cooldown, (int) (cool - 1));
                    }
                } else {
                    CreeperFishEntity ravager = null;
                    if (isAlive()) {
                        if (!((Entity) this instanceof OceanizedEndermanEntity _datEntL1) || !_datEntL1.getEntityData().get(DATA_HOLDING_CrEEPER)) {
                            if (tickCount % 40 == 10 && Math.random() < 0.67) {
                                ravager = world.getEntitiesOfClass(CreeperFishEntity.class,
                                                AABB.ofSize(new Vec3(x, y, z), 48, 48, 48), e -> EndermnaPickCreeperProcedure.isUnamed(e) && EndermnaPickCreeperProcedure.checkSameTeam(this, e))
                                        .stream().sorted(EndermnaPickCreeperProcedure.compareDistOf(x, y, z)).findFirst().orElse(null);
                                if (!(ravager == null) && ravager.isAlive()) {
                                    if ((Entity) this instanceof Mob _entity)
                                        _entity.getNavigation().moveTo((ravager.getX()), (ravager.getY()), (ravager.getZ()), 1);
                                }
                            }
                            if (tickCount % 20 == 10) {
                                ravager = world.getEntitiesOfClass(CreeperFishEntity.class,
                                                AABB.ofSize(new Vec3(x, y, z), 5, 5, 5), e -> EndermnaPickCreeperProcedure.isUnamed(e) && EndermnaPickCreeperProcedure.checkSameTeam(this, e))
                                        .stream().sorted(EndermnaPickCreeperProcedure.compareDistOf(x, y, z)).findFirst().orElse(null);
                                if (!(ravager == null) && ravager.isAlive()) {
                                    if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 9, false, false));
                                    if (!ravager.level().isClientSide())
                                        ravager.discard();
                                    if (world instanceof Level _level) {
                                        if (!_level.isClientSide()) {
                                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.armor.equip_leather")), SoundSource.HOSTILE, 2, 1);
                                        } else {
                                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.armor.equip_leather")), SoundSource.HOSTILE, 2, 1, false);
                                        }
                                    }
                                    if ((Entity) this instanceof OceanizedEndermanEntity _datEntSetL) {
                                        _datEntSetL.getEntityData().set(DATA_HOLDING_CrEEPER, true);
                                        if (ravager.charged()) _datEntSetL.setCreeperCharged();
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
		return super.getDimensions(p_33597_).scale((float) 1);
	}

	public static void init() {
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3);
		builder = builder.add(Attributes.MAX_HEALTH, 95);
		builder = builder.add(Attributes.ARMOR, 0);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 14);
		builder = builder.add(Attributes.FOLLOW_RANGE, 32);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 0.45);
		return builder;
	}

	public boolean isHolding(){
		return this.entityData.get(DATA_HOLDING_CrEEPER);
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.isDeadOrDying()) {
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.oceanzied_enderman.die"));
		}
		if (this.animationprocedure.equals("empty")) {
			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.1F && event.getLimbSwingAmount() < 0.1F))
					&& !this.isAggressive()) {
				if (this.isHolding()) return event.setAndContinue(RawAnimation.begin().thenLoop("animation.oceanzied_enderman.walk_hold"));
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.oceanzied_enderman.walk"));
			}
			if (this.isAggressive() && event.isMoving()) {
				if (this.isHolding()) return event.setAndContinue(RawAnimation.begin().thenLoop("animation.oceanzied_enderman.sprint_hold"));
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.oceanzied_enderman.sprint"));
			}
			if (this.isHolding()) return event.setAndContinue(RawAnimation.begin().thenLoop("animation.oceanzied_enderman.idle_hold"));
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.oceanzied_enderman.idle"));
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
			if (this.isHolding()) return event.setAndContinue(RawAnimation.begin().thenPlay("animation.oceanzied_enderman.attack_hold"));
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.oceanzied_enderman.attack"));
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
            LevelAccessor world = this.level();
            double x = this.getX();
            double y = this.getY();
            double z = this.getZ();
            if (this != null) {
                if (world instanceof ServerLevel _level)
                    _level.sendParticles(ParticleTypes.CLOUD, x, (y + 1.8), z, 32, 1, 1, 1, 0.1);
                if (world instanceof ServerLevel _level) {
                    Entity entityToSpawn = CaerulaArborModEntities.OCEANIZED_ENDERMITE.get().spawn(_level, BlockPos.containing(x, y + 1.8, z), MobSpawnType.MOB_SUMMONED);
                    if (entityToSpawn != null) {
                        entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
                        EmrelySyncTeamProcedure.execute(this, entityToSpawn);
                    }
                }
            }
            this.remove(OceanizedEndermanEntity.RemovalReason.KILLED);
			this.dropExperience();
		}
	}

	public String getSyncedAnimation() {
		return this.entityData.get(ANIMATION);
	}

	public void setAnimation(String animation) {
		if (animation.equals("animation.oceanzied_enderman.skill") && this.isHolding()) animation += "_hold";
		this.entityData.set(ANIMATION, animation);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar data) {
		data.add(new AnimationController<>(this, "movement", 1, this::movementPredicate));
		data.add(new AnimationController<>(this, "attacking", 0, this::attackingPredicate));
		data.add(new AnimationController<>(this, "procedure", 1, this::procedurePredicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}

	private static double findValidY(LevelAccessor world, double xx, double yy, double zz) {
		double y_found = 0;
		y_found = yy;
		for (int index0 = 0; index0 < 12; index0++) {
			y_found = yy + index0;
			if (isValidPlace(world, xx, y_found, zz)) {
				return y_found;
			}
			y_found = yy - index0 - 1;
			if (isValidPlace(world, xx, y_found, zz)) {
				return y_found;
			}
		}
		return 114514;
	}

	private static boolean isValidPlace(LevelAccessor world, double xx, double yy, double zz) {
		if (world instanceof Level _level) {
			if (_level.isClientSide()) {
				_level.playLocalSound(xx, yy, zz, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.enderman.ambient")), SoundSource.HOSTILE, 0, 1, false);
			}
		}
		for (int dy = 0; dy <= 3; dy++) {
			if (world.getBlockFloorHeight(BlockPos.containing(xx, yy + dy, zz)) > 0) {
				return false;
			}
		}
		return true;
	}
	private static void teleportTo(LevelAccessor world, Entity obj, double fromX, double fromY, double fromZ, double toX, double toY, double toZ) {
		if (obj == null)
			return;
		double vx = 0;
		double vy = 0;
		double vz = 0;
		double size = 0;
		if (obj.isAlive()) {
			vx = toX - fromX;
			vy = toY - fromY;
			vz = toZ - fromZ;
			size = Math.max(Math.min(Math.round(Math.sqrt(Math.pow(vx, 2) + Math.pow(vy, 2) + Math.pow(vz, 2))), 32), 1);
			if (world instanceof Level _level) {
				if (!_level.isClientSide()) {
					_level.playSound(null, BlockPos.containing(fromX, fromY, fromZ), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.enderman.teleport")), SoundSource.HOSTILE, 1, 1);
				} else {
					_level.playLocalSound(fromX, fromY, fromZ, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.enderman.teleport")), SoundSource.HOSTILE, 1, 1, false);
				}
			}
			for (int index0 = 0; index0 < (int) size; index0++) {
				if (world instanceof ServerLevel _level)
					_level.sendParticles(CaerulaArborModParticleTypes.EDERMAN_PTC.get(), (fromX + (vx / size) * index0), (fromY + (vy / size) * index0 + 0.65), (fromZ + (vz / size) * index0), 32, 0.65, 0.65, 0.65, 0.05);
			}
            Entity _ent = obj;
            _ent.teleportTo(toX, toY, toZ);
            if (_ent instanceof ServerPlayer _serverPlayer)
                _serverPlayer.connection.teleport(toX, toY, toZ, _ent.getYRot(), _ent.getXRot());
            obj.clearFire();
		}
	}
}