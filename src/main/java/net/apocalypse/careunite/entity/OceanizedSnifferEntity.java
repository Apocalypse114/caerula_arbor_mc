
package net.apocalypse.careunite.entity;

import net.apocalypse.careunite.core.EnemyTargets;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.procedures.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelAccessor;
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

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;

import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.world.level.block.Block;

public class OceanizedSnifferEntity extends Monster implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(OceanizedSnifferEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(OceanizedSnifferEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(OceanizedSnifferEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_duration = SynchedEntityData.defineId(OceanizedSnifferEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_skillp1 = SynchedEntityData.defineId(OceanizedSnifferEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_skillp2 = SynchedEntityData.defineId(OceanizedSnifferEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_dig_time = SynchedEntityData.defineId(OceanizedSnifferEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_phase = SynchedEntityData.defineId(OceanizedSnifferEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}
	private final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(), ServerBossEvent.BossBarColor.BLUE, ServerBossEvent.BossBarOverlay.PROGRESS);

	public OceanizedSnifferEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.OCEANIZED_SNIFFER.get(), world);
	}

	public OceanizedSnifferEntity(EntityType<OceanizedSnifferEntity> type, Level world) {
		super(type, world);
		xpReward = 28;
		setNoAi(false);
		setMaxUpStep(1.25f);
		setPersistenceRequired();
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "oceanized_sniffer");
		this.entityData.define(DATA_duration, 0);
		this.entityData.define(DATA_skillp1, 0);
		this.entityData.define(DATA_skillp2, 200);
		this.entityData.define(DATA_dig_time, 0);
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
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.5, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 12.25;
			}

			@Override
			public boolean canUse() {
				double x = OceanizedSnifferEntity.this.getX();
				double y = OceanizedSnifferEntity.this.getY();
				double z = OceanizedSnifferEntity.this.getZ();
				Entity entity = OceanizedSnifferEntity.this;
				Level world = OceanizedSnifferEntity.this.level();
				return super.canUse() && isSnifferDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = OceanizedSnifferEntity.this.getX();
				double y = OceanizedSnifferEntity.this.getY();
				double z = OceanizedSnifferEntity.this.getZ();
				Entity entity = OceanizedSnifferEntity.this;
				Level world = OceanizedSnifferEntity.this.level();
				return super.canContinueToUse() && isSnifferDurative(entity);
			}

		});
		this.goalSelector.addGoal(3, new TemptGoal(this, 1, Ingredient.of(Blocks.TORCHFLOWER.asItem()), false) {
			@Override
			public boolean canUse() {
				double x = OceanizedSnifferEntity.this.getX();
				double y = OceanizedSnifferEntity.this.getY();
				double z = OceanizedSnifferEntity.this.getZ();
				Entity entity = OceanizedSnifferEntity.this;
				Level world = OceanizedSnifferEntity.this.level();
				return super.canUse() && isSnifferDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = OceanizedSnifferEntity.this.getX();
				double y = OceanizedSnifferEntity.this.getY();
				double z = OceanizedSnifferEntity.this.getZ();
				Entity entity = OceanizedSnifferEntity.this;
				Level world = OceanizedSnifferEntity.this.level();
				return super.canContinueToUse() && isSnifferDurative(entity);
			}
		});
		this.goalSelector.addGoal(4, new RandomStrollGoal(this, 1) {
			@Override
			public boolean canUse() {
				double x = OceanizedSnifferEntity.this.getX();
				double y = OceanizedSnifferEntity.this.getY();
				double z = OceanizedSnifferEntity.this.getZ();
				Entity entity = OceanizedSnifferEntity.this;
				Level world = OceanizedSnifferEntity.this.level();
				return super.canUse() && isSnifferDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = OceanizedSnifferEntity.this.getX();
				double y = OceanizedSnifferEntity.this.getY();
				double z = OceanizedSnifferEntity.this.getZ();
				Entity entity = OceanizedSnifferEntity.this;
				Level world = OceanizedSnifferEntity.this.level();
				return super.canContinueToUse() && isSnifferDurative(entity);
			}
		});
		this.goalSelector.addGoal(5, new RandomLookAroundGoal(this) {
			@Override
			public boolean canUse() {
				double x = OceanizedSnifferEntity.this.getX();
				double y = OceanizedSnifferEntity.this.getY();
				double z = OceanizedSnifferEntity.this.getZ();
				Entity entity = OceanizedSnifferEntity.this;
				Level world = OceanizedSnifferEntity.this.level();
				return super.canUse() && isSnifferDurative(entity);
			}

			@Override
			public boolean canContinueToUse() {
				double x = OceanizedSnifferEntity.this.getX();
				double y = OceanizedSnifferEntity.this.getY();
				double z = OceanizedSnifferEntity.this.getZ();
				Entity entity = OceanizedSnifferEntity.this;
				Level world = OceanizedSnifferEntity.this.level();
				return super.canContinueToUse() && isSnifferDurative(entity);
			}
		});
		this.goalSelector.addGoal(6, new FloatGoal(this));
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
		return SoundEvents.SNIFFER_IDLE;
	}

	@Override
	public void playStepSound(BlockPos pos, BlockState blockIn) {
		this.playSound(SoundEvents.SNIFFER_STEP, 0.15f, 1);
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.SNIFFER_HURT;
	}

	@Override
	public SoundEvent getDeathSound() {
		return SoundEvents.SNIFFER_DEATH;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
        LevelAccessor world = this.level();
        final Vec3 _center = new Vec3(this.getX(), this.getY(), this.getZ());
        List<OceanizedSnifferEggEntity> _entfound = world.getEntitiesOfClass(OceanizedSnifferEggEntity.class,
            new AABB(_center, _center).inflate(48 / 2d),
            e -> e.isAlive());
        int egg = _entfound.size();
		if (source.is(DamageTypes.DROWN))
			return false;
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(source, amount);
		float rate = Math.max(1 - egg * 0.2f, 0.2f);
		int p = this.phase();
		if (p==1) rate *= 0.75f;
		else if (p==2) rate *= 0.5f;
		if (isDiging()) rate *= 0.5f;
		return super.hurt(source, amount * rate);
	}

	@Override
	public boolean doHurtTarget(Entity pEntity){
        LevelAccessor world = this.level();
        if (pEntity != null && this != null) {
            CaerulaArborMod.queueServerWork(14, () -> {
                pEntity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:general_seaborn_attack"))), this),
                        (float) ((Entity) this instanceof LivingEntity _livingEntity0 && _livingEntity0.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity0.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0));
            });
            if ((Entity) this instanceof OceanizedSnifferEntity _datEntSetI)
                _datEntSetI.getEntityData().set(DATA_duration, ((Entity) this instanceof OceanizedSnifferEntity _datEntI ? _datEntI.getEntityData().get(DATA_duration) : 0) + 25);
            if ((Entity) this instanceof OceanizedSnifferEntity _datEntSetI)
                _datEntSetI.getEntityData().set(DATA_skillp1, ((Entity) this instanceof OceanizedSnifferEntity _datEntI ? _datEntI.getEntityData().get(DATA_skillp1) : 0) + 1);
        }
        return true;
	}

	@Override
	public void setHealth(float pHealth){
		float h = this.getMaxHealth();
		float ch = this.getHealth();
		float finalValue = pHealth;
		int p = phase();
		if (p <= 0 && ch > h * 0.67f) finalValue = Math.max(pHealth, h * 0.67f);
		else if (p <= 1 && ch > h * 0.33f) finalValue = Math.max(pHealth, h * 0.33f);
		super.setHealth(finalValue);
	}

	private int phase(){
		return this.entityData.get(DATA_phase);
	}

	private boolean isDiging(){
		return this.entityData.get(DATA_dig_time) > 0;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("Dataduration", this.entityData.get(DATA_duration));
		compound.putInt("Dataskillp1", this.entityData.get(DATA_skillp1));
		compound.putInt("Dataskillp2", this.entityData.get(DATA_skillp2));
		compound.putInt("Datadig_time", this.entityData.get(DATA_dig_time));
		compound.putInt("Dataphase", this.entityData.get(DATA_phase));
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
		if (compound.contains("Datadig_time"))
			this.entityData.set(DATA_dig_time, compound.getInt("Datadig_time"));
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
            Entity enemy = null;
            double sklp1 = 0;
            double sklp2 = 0;
            double dura = 0;
            double dTime = 0;
            double P = 0;
            double perc = 0;
            if (isAlive()) {
                sklp1 = (Entity) this instanceof OceanizedSnifferEntity _datEntI ? _datEntI.getEntityData().get(DATA_skillp1) : 0;
                sklp2 = (Entity) this instanceof OceanizedSnifferEntity _datEntI ? _datEntI.getEntityData().get(DATA_skillp2) : 0;
                dura = (Entity) this instanceof OceanizedSnifferEntity _datEntI ? _datEntI.getEntityData().get(DATA_duration) : 0;
                dTime = (Entity) this instanceof OceanizedSnifferEntity _datEntI ? _datEntI.getEntityData().get(DATA_dig_time) : 0;
                P = (Entity) this instanceof OceanizedSnifferEntity _datEntI ? _datEntI.getEntityData().get(DATA_phase) : 0;
                perc = GetHealthPercProcedure.execute(this);
                enemy = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                if (perc <= 0.671 && P == 0) {
                    if ((Entity) this instanceof OceanizedSnifferEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_phase, 1);
                    if ((Entity) this instanceof OceanizedSnifferEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_skillp1, 9);
                    if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
                        _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 36, 0, false, false));
                    P = 1;
                    snifferCallAnimals(world, x, y, z, this);
                } else if (perc <= 0.331 && P == 1) {
                    if ((Entity) this instanceof OceanizedSnifferEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_phase, 2);
                    if ((Entity) this instanceof OceanizedSnifferEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_skillp2, 0);
                    if ((Entity) this instanceof OceanizedSnifferEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_skillp1, 9);
                    LivingEntity _entity = (LivingEntity) this;
                    if (!_entity.level().isClientSide())
                        _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 60, 0, false, false));
                    P = 2;
                    snifferCallAnimals(world, x, y, z, this);
                }
                if (dura > 0) {
                    if ((Entity) this instanceof OceanizedSnifferEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_duration, (int) (dura - 1));
                }
                if (dTime > 0) {
                    if (dTime == 45 || dTime == 42 || dTime == 35 || dTime == 32) {
                        snifferDigParticle(world, x, y, z);
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.sniffer.digging")), SoundSource.HOSTILE, (float) 1.5,
                                        (float) Mth.nextDouble(RandomSource.create(), 0.95, 1.05));
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.sniffer.digging")), SoundSource.HOSTILE, (float) 1.5, (float) Mth.nextDouble(RandomSource.create(), 0.95, 1.05), false);
                            }
                        }
                    } else if (dTime == 25 || dTime == 22) {
                        snifferDigParticle(world, x, y, z);
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.sniffer.digging_stop")), SoundSource.HOSTILE, (float) 1.75, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.sniffer.digging_stop")), SoundSource.HOSTILE, (float) 1.75, 1, false);
                            }
                        }
                    } else if (dTime == 20) {
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.sniffer.drop_seed")), SoundSource.HOSTILE, (float) 1.25, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.sniffer.drop_seed")), SoundSource.HOSTILE, (float) 1.25, 1, false);
                            }
                        }
                        if (this != null) {
                            double res = 0;
                            double detail = 0;
                            double atk = 0;
                            ItemStack result = ItemStack.EMPTY;
                            String tag = "";
                            res = Mth.nextInt(RandomSource.create(), 0, 2);
                            atk = (Entity) this instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity1.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0;
                            final Vec3 _center = new Vec3(x, y, z);
                            List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(48 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                            for (Entity entityiterator : _entfound) {
                                if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:animal_seaborn")))) {
                                    detail = Mth.nextInt(RandomSource.create(), 0, 2);
                                    if (res == 0) {
                                        if (detail == 0) {
                                            if (entityiterator instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.REGENERATION_PERCLY.get(), 40, 0, false, false));
                                        } else if (detail == 1) {
                                            if (entityiterator instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.IMMORTAL.get(), 40, 0, false, false));
                                        } else if (detail == 2) {
                                            AddLivingBarrierProcedure.execute(entityiterator, atk * 2);
                                        }
                                    } else if (res == 1) {
                                        if (detail == 0) {
                                            if (entityiterator instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.COUNTER_BACK.get(), 200, 1, false, true));
                                        } else if (detail == 1) {
                                            if (entityiterator instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_ATTACK_PERCLY.get(), 300, 0, false, false));
                                        } else if (detail == 2) {
                                            if (entityiterator instanceof LivingEntity _livingEntity9 && _livingEntity9.getAttributes().hasAttribute(CaerulaArborModAttributes.SANITY_RATE.get()))
                                                _livingEntity9.getAttribute(CaerulaArborModAttributes.SANITY_RATE.get())
                                                        .setBaseValue(((entityiterator instanceof LivingEntity _livingEntity8 && _livingEntity8.getAttributes().hasAttribute(CaerulaArborModAttributes.SANITY_RATE.get())
                                                                ? _livingEntity8.getAttribute(CaerulaArborModAttributes.SANITY_RATE.get()).getBaseValue()
                                                                : 0) + 5));
                                        }
                                    } else if (res == 2) {
                                        if (detail == 0) {
                                            if (entityiterator instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_DEF_TINY.get(), 400, 3, false, true));
                                        } else if (detail == 1) {
                                            if (entityiterator instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_MISS_RATE.get(), 400, 29, false, false));
                                        } else if (detail == 2) {
                                            if (entityiterator instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_RESIS_TINY.get(), 400, 4, false, false));
                                        }
                                    }
                                }
                            }
                            if (res == 0) {
                                tag = "caerula_arbor_reunite:sniffer_result_1";
                            } else if (res == 1) {
                                tag = "caerula_arbor_reunite:sniffer_result_2";
                            } else if (res == 2) {
                                tag = "caerula_arbor_reunite:sniffer_result_3";
                            }
                            result = new ItemStack((ForgeRegistries.ITEMS.tags().getTag(ItemTags.create(new ResourceLocation((tag).toLowerCase(Locale.ENGLISH)))).getRandomElement(RandomSource.create()).orElseGet(() -> Items.AIR))).copy();
                            if (world instanceof ServerLevel _level) {
                                ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, result);
                                entityToSpawn.setPickUpDelay(10);
                                _level.addFreshEntity(entityToSpawn);
                            }
                        }
                    } else if (dTime == 55 || dTime == 48) {
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.sniffer.sniffing")), SoundSource.HOSTILE, 1, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.sniffer.sniffing")), SoundSource.HOSTILE, 1, 1, false);
                            }
                        }
                    }
                    setDeltaMovement(new Vec3(0, 0, 0));
                    if ((Entity) this instanceof OceanizedSnifferEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_dig_time, (int) (dTime - 1));
                }
                if (sklp1 >= 3 && dura <= 0) {
                    if (!(enemy == null) && enemy.isAlive()) {
                        if (distanceTo(enemy) <= 18) {
                            if (world instanceof Level _level) {
                                if (!_level.isClientSide()) {
                                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.sniffer.happy")), SoundSource.HOSTILE, (float) 1.5, 1);
                                } else {
                                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.sniffer.happy")), SoundSource.HOSTILE, (float) 1.5, 1, false);
                                }
                            }
                            if (this instanceof OceanizedSnifferEntity) {
                                ((OceanizedSnifferEntity) this).setAnimation("animation.oceanized_sniffer.hatch");
                            }
                            if ((Entity) this instanceof OceanizedSnifferEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_skillp1, 0);
                            if ((Entity) this instanceof OceanizedSnifferEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_duration, 36);
                            dura = 36;
                            CaerulaArborMod.queueServerWork(25, () -> {
                                if (isAlive()) {
                                    double x1 = getX();
                                    double y1 = getY();
                                    double z1 = getZ();
                                    if (this == null)
                                        return;
                                    Entity enemy1 = null;
                                    double ddd = 0;
                                    if (world instanceof Level _level) {
                                        if (!_level.isClientSide()) {
                                            _level.playSound(null, BlockPos.containing(x1, y1, z1), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.pointed_dripstone.land")), SoundSource.HOSTILE, 3, 1);
                                        } else {
                                            _level.playLocalSound(x1, y1, z1, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.pointed_dripstone.land")), SoundSource.HOSTILE, 3, 1, false);
                                        }
                                    }
                                    ddd = (Entity) this instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity1.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0;
                                    enemy1 = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                                    snifferDigParticle(world, x1, y1, z1);
                                    final Vec3 _center = new Vec3(x1, y1, z1);
                                    List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(8 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                                    for (Entity entityiterator : _entfound) {
                                        if (!(entityiterator instanceof LivingEntity)) {
                                            continue;
                                        }
                                        if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
                                            if (!(entityiterator == enemy1)) {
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
                                        if (distanceTo(entityiterator) <= 4 && EnemyTargets.forSeaborn(entityiterator, this)) {
                                            entityiterator.hurt(
                                                    new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:general_seaborn_attack"))), this),
                                                    (float) (ddd * 1.5));
                                            entityiterator.push(0, 0.45, 0);
                                            if (entityiterator instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.DIZZY.get(), 30, 0, false, false));
                                        }
                                    }
                                    ddd = ((Entity) this instanceof OceanizedSnifferEntity _datEntI ? _datEntI.getEntityData().get(DATA_phase) : 0) + 1;
                                    for (int index0 = 0; index0 < (int) ddd; index0++) {
if (this == null)
continue;
double r = Mth.nextDouble(RandomSource.create(), 0, 6.283);
if (world instanceof ServerLevel _level) {
Entity entityToSpawn = CaerulaArborModEntities.OCEANIZED_SNIFFER_EGG.get().spawn(_level, BlockPos.containing(x1, y1, z1), MobSpawnType.MOB_SUMMONED);
if (entityToSpawn != null) {
entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
entityToSpawn.push(Math.sin(r), 1, Math.cos(r));
EmrelySyncTeamProcedure.execute(this, entityToSpawn);
}
}
}
                                }
                            });
                        }
                    }
                }
                if (sklp2 > 0) {
                    if (sklp2 == 100) {
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.sniffer.sniffing")), SoundSource.HOSTILE, (float) 1.5, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.sniffer.sniffing")), SoundSource.HOSTILE, (float) 1.5, 1, false);
                            }
                        }
                    }
                    if (sklp2 == 40) {
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.sniffer.scenting")), SoundSource.HOSTILE, (float) 1.5, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.sniffer.scenting")), SoundSource.HOSTILE, (float) 1.5, 1, false);
                            }
                        }
                    }
                    if ((Entity) this instanceof OceanizedSnifferEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_skillp2, (int) (sklp2 - 1));
                } else if (dura <= 0) {
                    if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.sniffer.searching")), SoundSource.HOSTILE, (float) 1.5, 1);
                        } else {
                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.sniffer.searching")), SoundSource.HOSTILE, (float) 1.5, 1, false);
                        }
                    }
                    if (this instanceof OceanizedSnifferEntity) {
                        ((OceanizedSnifferEntity) this).setAnimation("animation.oceanized_sniffer.dig");
                    }
                    if ((Entity) this instanceof OceanizedSnifferEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_dig_time, 60);
                    if ((Entity) this instanceof OceanizedSnifferEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_duration, 60);
                    dura = 90;
                    if ((Entity) this instanceof OceanizedSnifferEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_skillp2, 400);
                    if (!(enemy == null) && enemy.isAlive()) {
                        if (distanceTo(enemy) <= 24) {
                            if ((Entity) this instanceof OceanizedSnifferEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_skillp2, 300);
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
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
		this.setAnimation("animation.oceanized_sniffer.merge");
		this.entityData.set(DATA_duration, 40);
		AttributeInstance brr = this.getAttribute(CaerulaArborModAttributes.LIVING_BARRIER.get());
		if (brr != null) brr.setBaseValue(this.getMaxHealth());
		return retval;
	}

	public static void init() {
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.16);
		builder = builder.add(Attributes.MAX_HEALTH, 72);
		builder = builder.add(Attributes.ARMOR, 0);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 7);
		builder = builder.add(Attributes.FOLLOW_RANGE, 16);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.isDeadOrDying()) {
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.oceanized_sniffer.die"));
		}
		if (this.animationprocedure.equals("empty")) {
			if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.075F && event.getLimbSwingAmount() < 0.075F))
					&& !this.isAggressive()) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.oceanized_sniffer.move"));
			}
			if (this.isAggressive() && event.isMoving()) {
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.oceanized_sniffer.sprint"));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.oceanized_sniffer.idle"));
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
		if (this.swinging && this.lastSwing + 25L <= level().getGameTime()) {
			this.swinging = false;
		}
		if (this.swinging && event.getController().getAnimationState() == AnimationController.State.STOPPED) {
			event.getController().forceAnimationReset();
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.oceanized_sniffer.attack"));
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
			this.remove(OceanizedSnifferEntity.RemovalReason.KILLED);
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

	private static boolean isSnifferDurative(Entity entity) {
		if (entity == null)
			return false;
		if (!entity.isAlive()) {
			return false;
		}
		return (entity instanceof OceanizedSnifferEntity _datEntI ? _datEntI.getEntityData().get(OceanizedSnifferEntity.DATA_duration) : 0) <= 0;
	}
	private static void snifferDigParticle(LevelAccessor world, double x, double y, double z) {
		BlockState bst = Blocks.AIR.defaultBlockState();
		for (int index0 = 0; index0 < 3; index0++) {
			for (int index1 = 0; index1 < 3; index1++) {
				bst = (world.getBlockState(BlockPos.containing(x + index0 - 1, y - 1, z + index1 - 1)));
				world.levelEvent(2001, BlockPos.containing(x + index0 - 1, y, z + index1 - 1), Block.getId(bst));
			}
		}
	}

	private static void snifferCallAnimals(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
        Entity eee = null;
		eee = entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
		if (eee == null) {
			return;
		}
		if (eee.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:animal_seaborn")))) {
			return;
		}
        final Vec3 _center = new Vec3(x, y, z);
        List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(48 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
        for (Entity entityiterator : _entfound) {
            if (entityiterator == entity) {
                continue;
            }
            if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:animal_seaborn")))) {
                if (entityiterator instanceof Mob _entity && eee instanceof LivingEntity _ent)
                    _entity.setTarget(_ent);
            }
        }
	}
}