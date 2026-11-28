
package net.apocalypse.careunite.entity;

import net.apocalypse.careunite.core.EnemyTargets;
import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.procedures.*;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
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

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.nbt.CompoundTag;

import net.apocalypse.careunite.init.CaerulaArborModEntities;

import javax.annotation.Nullable;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.tags.DamageTypeTags;

import java.util.Comparator;
import java.util.List;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.AbstractArrow;

public class IberiaMonstrosityEntity extends AbstractGolem implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(IberiaMonstrosityEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(IberiaMonstrosityEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(IberiaMonstrosityEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_DURATION = SynchedEntityData.defineId(IberiaMonstrosityEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_MELEE_SKILL_P = SynchedEntityData.defineId(IberiaMonstrosityEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_RANGED_SKILL_P = SynchedEntityData.defineId(IberiaMonstrosityEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_SHOOT_P = SynchedEntityData.defineId(IberiaMonstrosityEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_MELEE_SKILL_TICK = SynchedEntityData.defineId(IberiaMonstrosityEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_RANGED_SKILL_TICK = SynchedEntityData.defineId(IberiaMonstrosityEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}

	public static final EntityDataAccessor<Float> GUN_X = SynchedEntityData.defineId(IberiaMonstrosityEntity.class, EntityDataSerializers.FLOAT);
	public static final EntityDataAccessor<Float> GUN_Y = SynchedEntityData.defineId(IberiaMonstrosityEntity.class, EntityDataSerializers.FLOAT);
	public static final EntityDataAccessor<Float> GUN_Z = SynchedEntityData.defineId(IberiaMonstrosityEntity.class, EntityDataSerializers.FLOAT);

	public IberiaMonstrosityEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.IBERIA_MONSTROSITY.get(), world);
	}

	public IberiaMonstrosityEntity(EntityType<IberiaMonstrosityEntity> type, Level world) {
		super(type, world);
		xpReward = 0;
		setNoAi(false);
		setMaxUpStep(1.5f);
		setPersistenceRequired();
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "iberia_monstrosity");
		this.entityData.define(DATA_DURATION, 0);
		this.entityData.define(DATA_MELEE_SKILL_P, 200);
		this.entityData.define(DATA_RANGED_SKILL_P, 300);
		this.entityData.define(DATA_SHOOT_P, 80);
		this.entityData.define(DATA_MELEE_SKILL_TICK, 0);
		this.entityData.define(DATA_RANGED_SKILL_TICK, 0);
		this.entityData.define(GUN_X, 0F);
		this.entityData.define(GUN_Y, 0F);
		this.entityData.define(GUN_Z, 0F);
	}

	public void setTexture(String texture) {
		this.entityData.set(TEXTURE, texture);
	}

	public String getTexture() {
		return this.entityData.get(TEXTURE);
	}

	public void setGunPos(float x, float y, float z){
		this.entityData.set(GUN_X, x);
		this.entityData.set(GUN_Y, y);
		this.entityData.set(GUN_Z, z);
	}

	public Vec3 getGunPos(){
		return new Vec3(
			(double)this.entityData.get(GUN_X), 
			(double)this.entityData.get(GUN_Y), 
			(double)this.entityData.get(GUN_Z));
	}

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 2, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 16;
			}

			@Override
			public boolean canUse() {
				IberiaMonstrosityEntity entity = IberiaMonstrosityEntity.this;
				return super.canUse() && entity.shouldAttack();
			}

			@Override
			public boolean canContinueToUse() {
				IberiaMonstrosityEntity entity = IberiaMonstrosityEntity.this;
				return super.canContinueToUse() && entity.shouldAttack();
			}

		});
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Monster.class, true, false));
		this.goalSelector.addGoal(7, new RandomStrollGoal(this, 1) {
			@Override
			public boolean canUse() {
				IberiaMonstrosityEntity entity = IberiaMonstrosityEntity.this;
				return super.canUse() && entity.shouldAttack();
			}

			@Override
			public boolean canContinueToUse() {
				IberiaMonstrosityEntity entity = IberiaMonstrosityEntity.this;
				return super.canContinueToUse() && entity.shouldAttack();
			}
		});
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this) {
			@Override
			public boolean canUse() {
				IberiaMonstrosityEntity entity = IberiaMonstrosityEntity.this;
				return super.canUse() && entity.shouldAttack();
			}

			@Override
			public boolean canContinueToUse() {
				IberiaMonstrosityEntity entity = IberiaMonstrosityEntity.this;
				return super.canContinueToUse() && entity.shouldAttack();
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
	public double getPassengersRidingOffset() {
		return super.getPassengersRidingOffset() + 1;
	}

	public SoundEvent HURT = null;
	public SoundEvent DIE = null;

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		if (HURT == null) HURT = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mons_hit"));
		return HURT;
	}

	@Override
	public SoundEvent getDeathSound() {
		if (DIE == null) DIE = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mons_die"));
		return DIE;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (source.is(DamageTypes.FALL))
			return false;
		if (source.is(DamageTypes.CACTUS))
			return false;
		if (source.is(DamageTypes.DROWN))
			return false;
		if (source.is(DamageTypes.EXPLOSION))
			return false;
		if (source.is(DamageTypes.FALLING_ANVIL))
			return false;
		if (source.is(DamageTypeTags.IS_FIRE)) return false;
		if (this.withinMeleeSkill() || this.withinRangedSkill()) amount *= 0.25f;
		return super.hurt(source, amount);
	}

	@Override
	public boolean doHurtTarget(Entity pEntity){
        LevelAccessor world = this.level();
        if (pEntity != null && this != null) {
            if (isMonstrosityDurative(this)) {
                if (world instanceof Level _level) {
                    if (!_level.isClientSide()) {
                        _level.playSound(null, BlockPos.containing(getX(), getY(), getZ()), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mons_attack_pre")), SoundSource.NEUTRAL, 2,
                                (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
                    } else {
                        _level.playLocalSound((getX()), (getY()), (getZ()), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mons_attack_pre")), SoundSource.NEUTRAL, 2,
                                (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
                    }
                }
                CaerulaArborMod.queueServerWork(15, () -> {
                    if (isAlive() && pEntity.distanceTo(this) < 5) {
                        double rate = Mth.nextDouble(RandomSource.create(), 1, 1.5);
                        if (this == null || pEntity == null)
                            return;
                        double damage = 0;
                        double r = 0;
                        r = 4;
                        damage = ((Entity) this instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity1.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * rate;
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(pEntity.getX(), pEntity.getY(), pEntity.getZ()), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mons_attack")), SoundSource.NEUTRAL, 2,
                                        (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
                            } else {
                                _level.playLocalSound((pEntity.getX()), (pEntity.getY()), (pEntity.getZ()), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mons_attack")), SoundSource.NEUTRAL, 2, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1),
                                        false);
                            }
                        }
                        final Vec3 _center = new Vec3((pEntity.getX()), (pEntity.getY()), (pEntity.getZ()));
                        List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate((2 * r) / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                        for (Entity entityiterator : _entfound) {
                            if (!(entityiterator instanceof LivingEntity)) {
                                continue;
                            }
                            if (EnemyTargets.forIrene(entityiterator, this)) {
                                if (pEntity.distanceTo(entityiterator) <= r) {
                                    entityiterator.hurt(
                                            new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:generic_warrior_attack"))), this),
                                            (float) damage);
                                }
                            }
                        }
                    }
                });
                if ((Entity) this instanceof IberiaMonstrosityEntity _datEntSetI)
                    _datEntSetI.getEntityData().set(DATA_DURATION, (pEntity instanceof IberiaMonstrosityEntity _datEntI ? _datEntI.getEntityData().get(DATA_DURATION) : 0) + 40);
            }
        }
        return true;
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
        if (this != null) {
            if ((Entity) this instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get()))
                _livingEntity1.getAttribute(BabelAttributes.DEFENSE.get())
                        .setBaseValue((((Entity) this instanceof LivingEntity _livingEntity0 && _livingEntity0.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get())
                                ? _livingEntity0.getAttribute(BabelAttributes.DEFENSE.get()).getBaseValue()
                                : 0) + 15));
            if ((Entity) this instanceof LivingEntity _livingEntity3 && _livingEntity3.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get()))
                _livingEntity3.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get())
                        .setBaseValue((((Entity) this instanceof LivingEntity _livingEntity2 && _livingEntity2.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get())
                                ? _livingEntity2.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get()).getBaseValue()
                                : 0) + 25));
        }
        this.setGunPos((float)this.getX(), (float)(this.getY()+2.375), (float)this.getZ());
		return retval;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("DataDURATION", this.entityData.get(DATA_DURATION));
		compound.putInt("DataMELEE_SKILL_P", this.entityData.get(DATA_MELEE_SKILL_P));
		compound.putInt("DataRANGED_SKILL_P", this.entityData.get(DATA_RANGED_SKILL_P));
		compound.putInt("DataSHOOT_P", this.entityData.get(DATA_SHOOT_P));
		compound.putInt("DataMELEE_SKILL_TICK", this.entityData.get(DATA_MELEE_SKILL_TICK));
		compound.putInt("DataRANGED_SKILL_TICK", this.entityData.get(DATA_RANGED_SKILL_TICK));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("DataDURATION"))
			this.entityData.set(DATA_DURATION, compound.getInt("DataDURATION"));
		if (compound.contains("DataMELEE_SKILL_P"))
			this.entityData.set(DATA_MELEE_SKILL_P, compound.getInt("DataMELEE_SKILL_P"));
		if (compound.contains("DataRANGED_SKILL_P"))
			this.entityData.set(DATA_RANGED_SKILL_P, compound.getInt("DataRANGED_SKILL_P"));
		if (compound.contains("DataSHOOT_P"))
			this.entityData.set(DATA_SHOOT_P, compound.getInt("DataSHOOT_P"));
		if (compound.contains("DataMELEE_SKILL_TICK"))
			this.entityData.set(DATA_MELEE_SKILL_TICK, compound.getInt("DataMELEE_SKILL_TICK"));
		if (compound.contains("DataRANGED_SKILL_TICK"))
			this.entityData.set(DATA_RANGED_SKILL_TICK, compound.getInt("DataRANGED_SKILL_TICK"));
	}

	@Override
	public InteractionResult mobInteract(Player sourceentity, InteractionHand hand) {
		double x = this.getX();
		double y = this.getY();
		double z = this.getZ();
		Entity entity = this;
		Level world = this.level();

        InteractionResult res = InteractionResult.PASS;
        if (entity != null && sourceentity != null) {
            double scale = 0;
            ItemStack itemmain = ItemStack.EMPTY;
            if (!((entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) >= (entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1))) {
                itemmain = ((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).copy();
                if (itemmain.getItem() == Items.COPPER_INGOT || itemmain.getItem() == Items.IRON_INGOT) {
                    scale = 0.05;
                } else if (itemmain.getItem() == CaerulaArborModItems.COMPLEX_CHITIN.get()) {
                    scale = 0.25;
                } else if (itemmain.getItem() == CaerulaArborModItems.TRAILRITE_NUGGET.get()) {
                    scale = 0.25;
                } else if (itemmain.getItem() == CaerulaArborModItems.TRAILRITE.get()) {
                    scale = 1;
                }
                if (scale > 0) {
                    if (entity instanceof LivingEntity _entity)
                        _entity.setHealth((float) ((entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) + (entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * scale));
                    if ((LevelAccessor) world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.iron_golem.repair")), SoundSource.PLAYERS, 1, 1);
                        } else {
                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.iron_golem.repair")), SoundSource.PLAYERS, 1, 1, false);
                        }
                    }
                    if (!(new Object() {
                        public boolean checkGamemode(Entity _ent) {
                            if (_ent instanceof ServerPlayer _serverPlayer) {
                                return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.CREATIVE;
                            } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                                return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null
                                        && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.CREATIVE;
                            }
                            return false;
                        }
                    }.checkGamemode((Entity) sourceentity))) {
                        ((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).shrink(1);
                    }
                    res = InteractionResult.SUCCESS;
                }
            }
        }

        if (sourceentity.getItemInHand(hand).isEmpty()){
			sourceentity.startRiding(this);
			return InteractionResult.sidedSuccess(world.isClientSide());
		}
		super.mobInteract(sourceentity, hand);
		return res;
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
            double meleeT = 0;
            double rangedT = 0;
            double shootP = 0;
            if (isAlive()) {
                sklp1 = (Entity) this instanceof IberiaMonstrosityEntity _datEntI ? _datEntI.getEntityData().get(DATA_MELEE_SKILL_P) : 0;
                sklp2 = (Entity) this instanceof IberiaMonstrosityEntity _datEntI ? _datEntI.getEntityData().get(DATA_RANGED_SKILL_P) : 0;
                dura = (Entity) this instanceof IberiaMonstrosityEntity _datEntI ? _datEntI.getEntityData().get(DATA_DURATION) : 0;
                meleeT = (Entity) this instanceof IberiaMonstrosityEntity _datEntI ? _datEntI.getEntityData().get(DATA_MELEE_SKILL_TICK) : 0;
                rangedT = (Entity) this instanceof IberiaMonstrosityEntity _datEntI ? _datEntI.getEntityData().get(DATA_RANGED_SKILL_TICK) : 0;
                shootP = (Entity) this instanceof IberiaMonstrosityEntity _datEntI ? _datEntI.getEntityData().get(DATA_SHOOT_P) : 0;
                clearFire();
                enemy = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                if (dura > 0) {
                    if ((Entity) this instanceof IberiaMonstrosityEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_DURATION, (int) (dura - 1));
                }
                if (shootP > 0) {
                    if ((Entity) this instanceof IberiaMonstrosityEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_SHOOT_P, (int) (shootP - 1));
                } else if (meleeT <= 0) {
                    if (!(enemy == null) && enemy.isAlive()) {
                        if (distanceTo(enemy) <= 32) {
                            if ((Entity) this instanceof IberiaMonstrosityEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_SHOOT_P, Mth.nextInt(RandomSource.create(), 60, 80));
                            if (world instanceof Level _level) {
                                if (!_level.isClientSide()) {
                                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mons_shoot")), SoundSource.NEUTRAL, 2,
                                            (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
                                } else {
                                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mons_shoot")), SoundSource.NEUTRAL, 2, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
                                }
                            }
                            shootRocketTo(this, enemy);
                        }
                    }
                }
                if (sklp1 > 0) {
                    if ((Entity) this instanceof IberiaMonstrosityEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_MELEE_SKILL_P, (int) (sklp1 - 1));
                } else if (rangedT <= 0) {
                    if (!(enemy == null) && enemy.isAlive()) {
                        if (distanceTo(enemy) <= 5) {
                            if ((Entity) this instanceof IberiaMonstrosityEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_MELEE_SKILL_P, 375);
                            if ((Entity) this instanceof IberiaMonstrosityEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_MELEE_SKILL_TICK, 75);
                            if ((Entity) this instanceof IberiaMonstrosityEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_DURATION, 75);
                            dura = 75;
                            meleeT = 75;
                            LivingEntity _entity = (LivingEntity) this;
                            if (!_entity.level().isClientSide())
                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_DEF_PERCLY_TINY.get(), 75, 9, false, false));
                            if (world instanceof Level _level) {
                                if (!_level.isClientSide()) {
                                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mons_skill_pre")), SoundSource.NEUTRAL, 2,
                                            (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
                                } else {
                                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mons_skill_pre")), SoundSource.NEUTRAL, 2, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
                                }
                            }
                            if (world instanceof Level _level) {
                                if (!_level.isClientSide()) {
                                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mons_skill_charge")), SoundSource.NEUTRAL, 2,
                                            (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
                                } else {
                                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mons_skill_charge")), SoundSource.NEUTRAL, 2, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
                                }
                            }
                        }
                    }
                }
                if (sklp2 > 0) {
                    if ((Entity) this instanceof IberiaMonstrosityEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_RANGED_SKILL_P, (int) (sklp2 - 1));
                } else if (meleeT <= 0) {
                    if (!(enemy == null) && enemy.isAlive()) {
                        if (distanceTo(enemy) <= 32) {
                            if ((Entity) this instanceof IberiaMonstrosityEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_RANGED_SKILL_TICK, 70);
                            if ((Entity) this instanceof IberiaMonstrosityEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_RANGED_SKILL_P, 405);
                            if ((Entity) this instanceof IberiaMonstrosityEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_DURATION, 70);
                            dura = 70;
                            LivingEntity _entity = (LivingEntity) this;
                            if (!_entity.level().isClientSide())
                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_ATTACK_PERCLY.get(), 70, 1, false, false));
                            if (world instanceof Level _level) {
                                if (!_level.isClientSide()) {
                                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mons_skill_pre")), SoundSource.NEUTRAL, 2,
                                            (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
                                } else {
                                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mons_skill_pre")), SoundSource.NEUTRAL, 2, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
                                }
                            }
                        }
                    }
                }
                if (meleeT > 0) {
                    if ((Entity) this instanceof IberiaMonstrosityEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_MELEE_SKILL_TICK, (int) (meleeT - 1));
                    if (!(enemy == null) && enemy.isAlive()) {
                        lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3((enemy.getX()), (enemy.getY()), (enemy.getZ())));
                    }
                    if (meleeT == 25) {
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mons_skill_hit")), SoundSource.NEUTRAL, 2,
                                        (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mons_skill_hit")), SoundSource.NEUTRAL, 2, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
                            }
                        }
                        monstrosityAimlessRanged(world, x, y, z, this, 2.25);
                    }
                    if (meleeT == 23) {
                        monstrosityAimlessRanged(world, x, y, z, this, 3);
                    }
                    if (meleeT == 21) {
                        monstrosityAimlessRanged(world, x, y, z, this, 2.25);
                    }
                }
                if (rangedT > 0) {
                    if ((Entity) this instanceof IberiaMonstrosityEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_RANGED_SKILL_TICK, (int) (rangedT - 1));
                    if (rangedT >= 20 && rangedT <= 50) {
                        if ((70 - rangedT) % 4 == 2) {
                            if (world instanceof Level _level) {
                                if (!_level.isClientSide()) {
                                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mons_shoot")), SoundSource.NEUTRAL, 2,
                                            (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
                                } else {
                                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mons_shoot")), SoundSource.NEUTRAL, 2, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
                                }
                            }
                            shootRocketTo(this, GetRandomEnemyForIshmaelProcedure.execute(world, this));
                            shootRocketTo(this, enemy);
                        }
                    }
                }
                if (tickCount % 20 == 10) {
                    if (!(enemy == null) && enemy.isAlive()) {
                        double dx = 0;
                        double dy = 0;
                        double dz = 0;
                        double hardness = 0;
                        BlockState block = Blocks.AIR.defaultBlockState();
                        if (ModGriefSettingsProcedure.execute(world)) {
                            dx = -1;
                            for (int index0 = 0; index0 < 3; index0++) {
                                dz = -1;
                                for (int index1 = 0; index1 < 3; index1++) {
                                    dy = 0;
                                    for (int index2 = 0; index2 < 5; index2++) {
                                        block = (world.getBlockState(BlockPos.containing(x + dx, y + dy, z + dz)));
                                        hardness = block.getDestroySpeed(world, BlockPos.containing(0, 0, 0));
                                        if (hardness == 0 && world.getBlockFloorHeight(BlockPos.containing(x + dx, y + dy, z + dz)) > 0) {
                                            BlockPos _pos = BlockPos.containing(x + dx, y + dy, z + dz);
                                            Block.dropResources(world.getBlockState(_pos), world, BlockPos.containing(x, y, z), null);
                                            world.destroyBlock(_pos, false);
                                        }
                                        dy = dy + 1;
                                    }
                                    dz = dz + 1;
                                }
                                dx = dx + 1;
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
	public void travel(Vec3 dir) {
		Entity entity = this.getPassengers().isEmpty() ? null : this.getPassengers().get(0);
		if (this.isVehicle()) {
			this.setYRot(entity.getYRot());
			this.yRotO = this.getYRot();
			this.setXRot(entity.getXRot() * 0.5F);
			this.setRot(this.getYRot(), this.getXRot());
			this.yBodyRot = entity.getYRot();
			this.yHeadRot = entity.getYRot();
			if (entity instanceof LivingEntity passenger) {
				this.setSpeed((float) this.getAttributeValue(Attributes.MOVEMENT_SPEED));
				float forward = passenger.zza;
				float strafe = 0;
				super.travel(new Vec3(strafe, 0, forward));
			}
			double d1 = this.getX() - this.xo;
			double d0 = this.getZ() - this.zo;
			float f1 = (float) Math.sqrt(d1 * d1 + d0 * d0) * 4;
			if (f1 > 1.0F)
				f1 = 1.0F;
			this.walkAnimation.setSpeed(this.walkAnimation.speed() + (f1 - this.walkAnimation.speed()) * 0.4F);
			this.walkAnimation.position(this.walkAnimation.position() + this.walkAnimation.speed());
			this.calculateEntityAnimation(true);
			return;
		}
		super.travel(dir);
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
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.2);
		builder = builder.add(Attributes.MAX_HEALTH, 500);
		builder = builder.add(Attributes.ARMOR, 22);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 19);
		builder = builder.add(Attributes.FOLLOW_RANGE, 31);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 10);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.isDeadOrDying()) {
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.iberia_monstrosity.die"));
		}
		if (this.withinMeleeSkill()){
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.iberia_monstrosity.melee_skill"));
		}
		if (this.withinRangedSkill()){
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.iberia_monstrosity.shoot"));
		}

		if (this.animationprocedure.equals("empty")) {
			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.05F && event.getLimbSwingAmount() < 0.05F))
&& !this.isAggressive()) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.iberia_monstrosity.move"));
			}
			if (this.isAggressive() && event.isMoving()) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.iberia_monstrosity.run"));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.iberia_monstrosity.idle"));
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
			float anim = this.level().getRandom().nextFloat();
			if (anim < 0.33f){
				return event.setAndContinue(RawAnimation.begin().thenPlay("animation.iberia_monstrosity.melee"));
			} else if (anim < 0.67f){
				return event.setAndContinue(RawAnimation.begin().thenPlay("animation.iberia_monstrosity.melee_1"));
			}
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.iberia_monstrosity.melee_2"));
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
			this.remove(IberiaMonstrosityEntity.RemovalReason.KILLED);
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
	public boolean withinMeleeSkill(){
		return this.entityData.get(DATA_MELEE_SKILL_TICK) > 0;
	}
	public boolean withinRangedSkill(){
		return this.entityData.get(DATA_RANGED_SKILL_TICK) > 0;
	}
	public float deathProgress(float partialTick){
		if (!this.isDeadOrDying()) return 0.75f;
		return Math.max(0.75f - (this.deathTime + partialTick) * 0.025f, 0);
	}
	public boolean shouldAttack(){
		return isMonstrosityDurative(this) && !withinMeleeSkill() && !withinRangedSkill();
	}

	private static boolean isMonstrosityDurative(Entity entity) {
		if (entity == null)
			return false;
		if (!entity.isAlive()) {
			return false;
		}
		return (entity instanceof IberiaMonstrosityEntity _datEntI ? _datEntI.getEntityData().get(IberiaMonstrosityEntity.DATA_DURATION) : 0) <= 0;
	}

	private static void monstrosityAimlessRanged(LevelAccessor world, double x, double y, double z, Entity entity, double rate) {
		if (entity == null)
			return;
        double damage = 0;
		double r = 0;
		double tx = 0;
		double tz = 0;
        r = 4.5;
		damage = (entity instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity1.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0) * rate;
		tx = x + entity.getLookAngle().x * 4;
		tz = z + entity.getLookAngle().z * 4;
        final Vec3 _center = new Vec3(tx, y, tz);
        List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate((2 * r) / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
        for (Entity entityiterator : _entfound) {
            if (!(entityiterator instanceof LivingEntity)) {
                continue;
            }
            if (EnemyTargets.forIrene(entityiterator, entity)) {
                if (new Vec3(tx, y, tz).distanceTo(new Vec3((entityiterator.getX()), (entityiterator.getY()), (entityiterator.getZ()))) <= r) {
                    entityiterator.hurt(
                            new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:generic_warrior_attack"))), entity),
                            (float) damage);
                }
            }
        }
	}
	private static void shootRocketTo(Entity entity, Entity target) {
		if (entity == null)
			return;
		if (entity instanceof IberiaMonstrosityEntity _shootFrom){
			double dada = _shootFrom.getAttribute(Attributes.ATTACK_DAMAGE).getValue();
			Level projectileLevel = _shootFrom.level();
			if (!projectileLevel.isClientSide()) {
				Projectile _entityToSpawn = getArrow(projectileLevel, entity, 5, 0);
				if (_entityToSpawn instanceof MonstrosityRocketEntity rocket){
					_entityToSpawn.setPos(entity.position().add(0, 2.375, 0));
					rocket.setRocketDamage(dada);
					rocket.setRocketTarget(target);
					_entityToSpawn.shoot(_shootFrom.getLookAngle().x, _shootFrom.getLookAngle().y, _shootFrom.getLookAngle().z, 1.5f, 25);
					projectileLevel.addFreshEntity(_entityToSpawn);
				}
			}
		}
	}

	private static Projectile getArrow(Level level, Entity shooter, float damage, int knockback) {
		AbstractArrow entityToSpawn = new MonstrosityRocketEntity(CaerulaArborModEntities.MONSTROSITY_ROCKET.get(), level);
		entityToSpawn.setOwner(shooter);
		entityToSpawn.setBaseDamage(damage);
		entityToSpawn.setKnockback(knockback);
		entityToSpawn.setSilent(true);
		return entityToSpawn;
	}
}
