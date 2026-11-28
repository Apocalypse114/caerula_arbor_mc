
package net.apocalypse.careunite.entity;

import net.apocalypse.careunite.core.EnemyTargets;
import com.susen36.babel.init.BabelAttributes;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.init.CaerulaArborModAttributes;
import net.apocalypse.careunite.init.CaerulaArborModBlocks;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.procedures.*;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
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
import net.minecraftforge.common.ForgeMod;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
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
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.RandomSource;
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
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.apocalypse.careunite.init.CaerulaArborModGameRules;
import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;

public class MartusEntity extends Monster implements IMCRSyncable {
	private int releaseTime = 0;

	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(MartusEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(MartusEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(MartusEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_phase = SynchedEntityData.defineId(MartusEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_skillp1 = SynchedEntityData.defineId(MartusEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_skillp2 = SynchedEntityData.defineId(MartusEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}
	private final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(), ServerBossEvent.BossBarColor.BLUE, ServerBossEvent.BossBarOverlay.NOTCHED_6);

	public UUID linkedUUID1 = null;
	public UUID linkedUUID2 = null;
	public UUID linkedUUID3 = null;

	public static final EntityDataAccessor<Integer> CLT_ID_1 = SynchedEntityData.defineId(MartusEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> CLT_ID_2 = SynchedEntityData.defineId(MartusEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> CLT_ID_3 = SynchedEntityData.defineId(MartusEntity.class, EntityDataSerializers.INT);

	public Entity linkedEntity1 = null;
	public Entity linkedEntity2 = null;
	public Entity linkedEntity3 = null;

	public MartusEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.MARTUS.get(), world);
	}

	public void tryLinkEntity(Entity entity){
		for (int i = 0; i<3; i++){
			if (getLinkedEntity(i) == null){
				setLinkedEntity(i, entity);
				revertAndSyncLinkedEntities();
				return;
			}
		}
	}

	public Entity[] clientLinkingEntity(){
		int id1 = getLinkedID(0);
		int id2 = getLinkedID(1);
		int id3 = getLinkedID(2);
		return new Entity[]{
			id1 >= 0 ? this.level().getEntity(id1): null,
			id2 >= 0 ? this.level().getEntity(id2): null,
			id3 >= 0 ? this.level().getEntity(id3): null
		};
	}

	public void revertAndSyncLinkedEntities(){
		if (this.level() instanceof ServerLevel){
			ServerLevel sev = (ServerLevel) this.level();
			if (this.tickCount < 5){
				if (linkedUUID1 != null && linkedEntity1 == null) linkedEntity1 = sev.getEntity(linkedUUID1);
				if (linkedUUID2 != null && linkedEntity2 == null) linkedEntity2 = sev.getEntity(linkedUUID2);
				if (linkedUUID3 != null && linkedEntity3 == null) linkedEntity3 = sev.getEntity(linkedUUID3);
			}
			int curID;
			for (int i = 0; i<3; i++){
				curID = getLinkedID(i);
				Entity entity = getLinkedEntity(i);
				if (entity == null){
					setLinkedID(i, -1);
				} else if (!entity.isAlive() && isVanished(entity)){
					setLinkedID(i, -1);
					setLinkedEntity(i, null);
				} else {
					if (curID < 0) setLinkedID(i, entity.getId());
					else if (curID != entity.getId()) setLinkedID(i, entity.getId());
				}
			}
		}
	}

	public static boolean isVanished(Entity pEntity){
		Entity.RemovalReason removalReason = pEntity.getRemovalReason();
		return removalReason != null && !removalReason.shouldSave();
	}

	public Entity getLinkedEntity(int n){
		if (n == 0) return linkedEntity1;
		if (n == 1) return linkedEntity2;
		if (n == 2) return linkedEntity3;
		return null;
	}

	public void setLinkedEntity(int n, Entity entity){
		if (n == 0) linkedEntity1 = entity;
		if (n == 1) linkedEntity2 = entity;
		if (n == 2) linkedEntity3 = entity;
	}

	public int getLinkedID(int n){
		if (n == 0) return entityData.get(CLT_ID_1);
		if (n == 1) return entityData.get(CLT_ID_2);
		if (n == 2) return entityData.get(CLT_ID_3);
		return -1;
	}

	public void setLinkedID(int n, int id){
		if (n == 0) entityData.set(CLT_ID_1, id);
		if (n == 1) entityData.set(CLT_ID_2, id);
		if (n == 2) entityData.set(CLT_ID_3, id);
	}

	public MartusEntity(EntityType<MartusEntity> type, Level world) {
		super(type, world);
		xpReward = 64;
		setNoAi(false);
		setMaxUpStep(0.6f);
		setPersistenceRequired();
		this.moveControl = new FlyingMoveControl(this, 10, true);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "martus");
		this.entityData.define(DATA_phase, 0);
		this.entityData.define(DATA_skillp1, 200);
		this.entityData.define(DATA_skillp2, 200);
		entityData.define(CLT_ID_1, -1);
		entityData.define(CLT_ID_2, -1);
		entityData.define(CLT_ID_3, -1);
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
	protected PathNavigation createNavigation(Level world) {
		return new FlyingPathNavigation(this, world);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1, false) {
			@Override
			protected double getAttackReachSqr(LivingEntity entity) {
				return 4;
			}
		});
		this.goalSelector.addGoal(2, new RandomStrollGoal(this, 0.8, 20) {
			@Override
			protected Vec3 getPosition() {
				RandomSource random = MartusEntity.this.getRandom();
				double dir_x = MartusEntity.this.getX() + ((random.nextFloat() * 2 - 1) * 16);
				double dir_y = MartusEntity.this.getY() + ((random.nextFloat() * 2 - 1) * 16);
				double dir_z = MartusEntity.this.getZ() + ((random.nextFloat() * 2 - 1) * 16);
				return new Vec3(dir_x, dir_y, dir_z);
			}
		});
		this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
		this.goalSelector.addGoal(4, new FloatGoal(this));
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
	public boolean causeFallDamage(float l, float d, DamageSource source) {
		return false;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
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
		boolean isKiller = source.is(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:inv_killer")));
		if (isKiller){
			this.releaseTime = 10;
		}
		return super.hurt(source, amount);
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
        LevelAccessor world1 = this.level();
        if (this != null) {
            if ((Entity) this instanceof LivingEntity _livingEntity0 && _livingEntity0.getAttributes().hasAttribute(BabelAttributes.DEFENSE.get()))
                _livingEntity0.getAttribute(BabelAttributes.DEFENSE.get()).setBaseValue(16384);
            if ((Entity) this instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(BabelAttributes.MAGIC_RESISTANCE.get()))
                _livingEntity1.getAttribute(BabelAttributes.MAGIC_RESISTANCE.get()).setBaseValue(100);
            new Object() {
                void timedLoop(int timedloopiterator, int timedlooptotal, int ticks) {
                    double r = 0;
                    double d = 0;
                    double tx = 0;
                    double tz = 0;
                    double ty = 0;
                    if (world1.getLevelData().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
                        for (int index0 = 0; index0 < 8; index0++) {
                            r = Mth.nextDouble(RandomSource.create(), 0, 6.283);
                            d = Mth.nextDouble(RandomSource.create(), 6, 12);
                            tx = MartusEntity.this.getX() + d * Math.cos(r);
                            ty = MartusEntity.this.getY() + Mth.nextDouble(RandomSource.create(), 4, 9);
                            tz = MartusEntity.this.getZ() + d * Math.sin(r);
                            if ((world1.getBlockState(BlockPos.containing(tx, ty, tz))).canBeReplaced()) {
                                if (world1 instanceof ServerLevel _level)
                                    FallingBlockEntity.fall(_level, BlockPos.containing(tx, ty, tz), (new Object() {
                                        public BlockState with(BlockState _bs, Direction newValue) {
                                            Property<?> _prop = _bs.getBlock().getStateDefinition().getProperty("facing");
                                            if (_prop instanceof DirectionProperty _dp && _dp.getPossibleValues().contains(newValue))
                                                return _bs.setValue(_dp, newValue);
                                            _prop = _bs.getBlock().getStateDefinition().getProperty("axis");
                                            return _prop instanceof EnumProperty _ep && _ep.getPossibleValues().contains(newValue.getAxis()) ? _bs.setValue(_ep, newValue.getAxis()) : _bs;
                                        }
                                    }.with(CaerulaArborModBlocks.ABANDONED_SULPTURE.get().defaultBlockState(), new Object() {
                                        public Direction getValue() {
                                            Direction _dir = Direction.NORTH;
                                            int _num = Mth.nextInt(RandomSource.create(), 1, 4);
                                            if (_num == 1) {
                                                _dir = Direction.EAST;
                                            } else if (_num == 2) {
                                                _dir = Direction.SOUTH;
                                            } else if (_num == 3) {
                                                _dir = Direction.WEST;
                                            }
                                            return _dir;
                                        }
                                    }.getValue())));
                                break;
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
            }.timedLoop(0, 8, 1);
        }
        return retval;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("Dataphase", this.entityData.get(DATA_phase));
		compound.putInt("Dataskillp1", this.entityData.get(DATA_skillp1));
		compound.putInt("Dataskillp2", this.entityData.get(DATA_skillp2));
		if (linkedEntity1 != null) compound.putUUID("linkedUUID1", linkedEntity1.getUUID());
		if (linkedEntity2 != null) compound.putUUID("linkedUUID2", linkedEntity2.getUUID());
		if (linkedEntity3 != null) compound.putUUID("linkedUUID3", linkedEntity3.getUUID());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("Dataphase"))
			this.entityData.set(DATA_phase, compound.getInt("Dataphase"));
		if (compound.contains("Dataskillp1"))
			this.entityData.set(DATA_skillp1, compound.getInt("Dataskillp1"));
		if (compound.contains("Dataskillp2"))
			this.entityData.set(DATA_skillp2, compound.getInt("Dataskillp2"));
		if (compound.contains("linkedUUID1"))
			linkedUUID1 = compound.getUUID("linkedUUID1");
		if (compound.contains("linkedUUID2"))
			linkedUUID2 = compound.getUUID("linkedUUID2");
		if (compound.contains("linkedUUID3"))
			linkedUUID3 = compound.getUUID("linkedUUID3");
	}

	@Override
	public void baseTick() {
		super.baseTick();
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (this != null) {
            Entity tgt = null;
            double sklp1 = 0;
            double sklp2 = 0;
            double phase = 0;
            if (isAlive()) {
                sklp1 = (Entity) this instanceof MartusEntity _datEntI ? _datEntI.getEntityData().get(DATA_skillp1) : 0;
                sklp2 = (Entity) this instanceof MartusEntity _datEntI ? _datEntI.getEntityData().get(DATA_skillp2) : 0;
                phase = (Entity) this instanceof MartusEntity _datEntI ? _datEntI.getEntityData().get(DATA_phase) : 0;
                if (tickCount % 100 == 0) {
                    if (DistFromGroundProcedure.execute(world, x, y, z)) {
                        push(0, (-0.64), 0);
                    }
                }
                if (phase < 0.33) {
                    if (tickCount % 2 == 0) {
                        martusParticleRim(world, x, y, z);
                    }
                    if (!((Entity) this instanceof LivingEntity _livEnt7 && _livEnt7.hasEffect(CaerulaArborModMobEffects.INVULNERABLE.get()))) {
                        if ((Entity) this instanceof LivingEntity _entity && !_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 10000, 9, false, false));
                    }
                    if (sklp1 > 0) {
                        if ((Entity) this instanceof MartusEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_skillp1, (int) (sklp1 - 1));
                        if (CaerulaArborModVariables.MapVariables.get(world).strategy_subsisting > 3) {
                            if ((Entity) this instanceof MartusEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_skillp1, (int) (sklp1 - 1));
                        }
                    } else {
                        if (tickCount % 10 == 0) {
                            Entity result = null;
                            if (this != null) {
                                Entity tgt_ent = null;
                                double num = 0;
                                double max_h = 0;
                                double limit = 0;
                                limit = 2;
                                if (CaerulaArborModVariables.MapVariables.get(world).strategy_subsisting > 3) {
                                    limit = 3;
                                }
                                for (Entity entityiterator : world.getEntities(this, new AABB((x + 32), (y + 32), (z + 32), (x - 32), (y - 32), (z - 32)))) {
                                    if (NotSameTeamProcedure.execute(this, entityiterator)) {
                                        continue;
                                    }
                                    if (!(entityiterator instanceof Mob livEnt)) {
                                        continue;
                                    }
                                    if (!IsSeabornProcedure.execute(entityiterator)) {
                                        continue;
                                    }
                                    if (entityiterator instanceof MartusEntity) {
                                        continue;
                                    }
                                    if (entityiterator.getPersistentData().getBoolean("blessed")) {
                                        num = num + 1;
                                        continue;
                                    }
                                    if (num >= limit) {
                                        break;
                                    }
                                    if (livEnt.getMaxHealth() > max_h) {
                                        max_h = livEnt.getMaxHealth();
                                        tgt_ent = entityiterator;
                                    }
                                }
                                result = tgt_ent;
                            }
                            tgt = result;
							if (this != null && tgt != null) {
								if (tgt.isAlive() && !tgt.getPersistentData().getBoolean("blessed") && (Entity) this instanceof MartusEntity _datEntSetI && tgt instanceof LivingEntity _livEnt) {
									_datEntSetI.getEntityData().set(DATA_skillp1, 400);
									_datEntSetI.setAnimation("animation.martus.buff");
									tgt.getPersistentData().putBoolean("blessed", true);
									float perc = _livEnt.getHealth() / _livEnt.getMaxHealth();
									AttributeInstance ai2 = _livEnt.getAttribute(Attributes.ATTACK_DAMAGE);
									if (ai2 != null) {
										ai2.setBaseValue(ai2.getBaseValue() * 2.5);
									}
									AttributeInstance ai1 = _livEnt.getAttribute(Attributes.MAX_HEALTH);
									if (ai1 != null) {
										ai1.setBaseValue(ai1.getBaseValue() * 2.5);
									}
									Attribute attr = CaerulaArborModAttributes.SANITY_RATE.get();
									AttributeInstance ai = _livEnt.getAttribute(attr);
									if (ai != null) {
										ai.setBaseValue(ai.getBaseValue() + (double) 25);
									}
									_livEnt.setHealth(_livEnt.getMaxHealth() * perc);
									_livEnt.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.GUIDED_EVO.get(), -1, 0));
									_datEntSetI.tryLinkEntity(tgt);
								}
							}
						}
                    }
                    if (tickCount % 300 == 0) {
                        martusTimedSpawn(world, x, y, z, this);
                    }
                } else {
                    LivingEntity _livEnt = (LivingEntity) this;
                    if (_livEnt.getHealth() > _livEnt.getMaxHealth() * 0.33) {
                        LivingEntity _livEnt15 = (LivingEntity) this;
                        if (!_livEnt15.hasEffect(CaerulaArborModMobEffects.INVULNERABLE.get())) {
                            LivingEntity _entity = (LivingEntity) this;
                            if (!_entity.level().isClientSide())
                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 20, 9, false, false));
                        }
                        if (tickCount % 2 == 0) {
                            martusParticleRim(world, x, y, z);
                        }
                    }
                    if (sklp1 > 0) {
                        if ((Entity) this instanceof MartusEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_skillp1, (int) (sklp1 - 1));
                    } else {
                        if (tickCount % 10 == 0 && GetSeabornAroundProcedure.execute(world, x, y, z, this) > 0) {
                            if ((Entity) this instanceof MartusEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_skillp1, 1000);
                            if (this instanceof MartusEntity) {
                                ((MartusEntity) this).setAnimation("animation.martus.cure");
                            }
                            new Object() {
                                void timedLoop(int timedloopiterator, int timedlooptotal, int ticks) {
                                    LivingEntity _livEnt = (LivingEntity) MartusEntity.this;
                                    if (_livEnt.getHealth() > _livEnt.getMaxHealth() * 0.02) {
                                        HurtMartusProcedure.execute(world, MartusEntity.this, null, 0, 0.02);
                                    }
                                    final int tick2 = ticks;
                                    CaerulaArborMod.queueServerWork(tick2, () -> {
                                        if (timedlooptotal > timedloopiterator + 1) {
                                            timedLoop(timedloopiterator + 1, timedlooptotal, tick2);
                                        }
                                    });
                                }
                            }.timedLoop(0, 10, 20);
                            CaerulaArborMod.queueServerWork(10, () -> {
                                if (this == null)
                                    return;
                                final Vec3 _center = new Vec3(x, y, z);
                                List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(64 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                                for (Entity entityiterator : _entfound) {
                                    if (!(entityiterator instanceof Mob entity1)) {
                                        continue;
                                    }
                                    if (!entityiterator.isAlive()) {
                                        continue;
                                    }
                                    if (EnemyTargets.forSeaborn(entityiterator, this)) {
                                        continue;
                                    }
                                    if (IsSeabornProcedure.execute(entityiterator) && !IsSeabornBossProcedure.execute(entityiterator)) {
                                        if (!entity1.level().isClientSide())
                                            entity1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.FAKE_DEATH.get(), 200, 1));
                                        if (!entity1.level().isClientSide())
                                            entity1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INVULNERABLE.get(), 200, 0));
                                        if (world instanceof ServerLevel _level)
                                            _level.sendParticles(ParticleTypes.DOLPHIN, (entityiterator.getX()), (entityiterator.getY()), (entityiterator.getZ()), 32, 0.85, 0.85, 0.85, 0.1);
                                    }
                                }
                            });
                        }
                    }
                    if (sklp2 > 0) {
                        if ((Entity) this instanceof MartusEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_skillp2, (int) (sklp2 - 1));
                    } else {
                        if ((Entity) this instanceof MartusEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_skillp2, 600);
                        if (this instanceof MartusEntity) {
                            ((MartusEntity) this).setAnimation("animation.martus.reject");
                        }
                        CaerulaArborMod.queueServerWork(15, () -> {
                            if (this == null)
                                return;
                            Entity tgt_ent = null;
                            double max_h = 0;
                            tgt_ent = (Entity) this instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
                            if (tgt_ent == null || tgt_ent instanceof LivingEntity _livEnt2 && _livEnt2.hasEffect(CaerulaArborModMobEffects.SUB_HAEMO.get())) {
                                tgt_ent = ((Entity) this instanceof LivingEntity _entity) ? _entity.getLastHurtByMob() : null;
                            }
                            if (tgt_ent == null || tgt_ent instanceof LivingEntity _livEnt5 && _livEnt5.hasEffect(CaerulaArborModMobEffects.SUB_HAEMO.get())) {
                                for (Entity entityiterator : world.getEntities(this, new AABB((x + 32), (y + 32), (z + 32), (x - 32), (y - 32), (z - 32)))) {
                                    if (!(entityiterator instanceof Mob livEnt)) {
                                        continue;
                                    }
                                    if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
                                        continue;
                                    }
                                    if (livEnt.hasEffect(CaerulaArborModMobEffects.SUB_HAEMO.get())) {
                                        continue;
                                    }
                                    if (livEnt.getMaxHealth() > max_h) {
                                        max_h = livEnt.getMaxHealth();
                                        tgt_ent = entityiterator;
                                    }
                                }
                            }
                            if (!(tgt_ent == null) && !(tgt_ent instanceof LivingEntity _livEnt13 && _livEnt13.hasEffect(CaerulaArborModMobEffects.SUB_HAEMO.get()))) {
                                if (tgt_ent instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                    _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.SUB_HAEMO.get(), 800, 0));
                            }
                        });
                    }
                    if (tickCount % 200 == 0) {
                        martusTimedSpawn(world, x, y, z, this);
                    }
                }
            }
        }
        this.refreshDimensions();
		if(this.releaseTime > 0) this.releaseTime --;
	}

	public void tick(){
		super.tick();
		revertAndSyncLinkedEntities();
	}

	@Override
	public EntityDimensions getDimensions(Pose p_33597_) {
		return super.getDimensions(p_33597_).scale((float) 1);
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean checkSpawnObstruction(LevelReader world) {
		return world.isUnobstructed(this);
	}

	@Override
	public boolean isPushedByFluid() {
		return false;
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
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.5);
		builder = builder.add(Attributes.MAX_HEALTH, 500);
		builder = builder.add(Attributes.ARMOR, 30);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 2);
		builder = builder.add(Attributes.FOLLOW_RANGE, 24);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 10);
		builder = builder.add(Attributes.FLYING_SPEED, 0.5);
		builder = builder.add(ForgeMod.SWIM_SPEED.get(), 0.5);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.animationprocedure.equals("empty")) {
			if (this.isDeadOrDying()) {
				return event.setAndContinue(RawAnimation.begin().thenPlay("animation.martus.die"));
			}
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.martus.idle"));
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
		if (this.swinging && this.lastSwing + 20L <= level().getGameTime()) {
			this.swinging = false;
		}
		if (this.swinging && event.getController().getAnimationState() == AnimationController.State.STOPPED) {
			event.getController().forceAnimationReset();
			return event.setAndContinue(RawAnimation.begin().thenPlay("animation.martus.attack"));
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
		if (this.deathTime == 25) {
			this.remove(MartusEntity.RemovalReason.KILLED);
			this.dropExperience();
		}
	}

	@Override
	public void remove(RemovalReason pReason){
		if(this.level().getDifficulty() != Difficulty.PEACEFUL && pReason == RemovalReason.DISCARDED){
			this.hurt(
				new DamageSource(
					this.level().registryAccess().
					registryOrThrow(Registries.DAMAGE_TYPE).
					getHolderOrThrow(
						ResourceKey.create(
							Registries.DAMAGE_TYPE, 
							new ResourceLocation("caerula_arbor_reunite:oceankiller_damage")
						)
					)
				),
				20
			);
			return;
		}
		super.remove(pReason);
	}

	@Override
    public void heal(float amount){
        super.heal(0);
    }

	@Override
    public void setHealth(float pHealth){
    	if(this.releaseTime > 0) super.setHealth(pHealth);
        if(this.hasEffect(CaerulaArborModMobEffects.INVULNERABLE.get()) && pHealth < this.getHealth()) return;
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
		data.add(new AnimationController<>(this, "movement", 4, this::movementPredicate));
		data.add(new AnimationController<>(this, "attacking", 4, this::attackingPredicate));
		data.add(new AnimationController<>(this, "procedure", 4, this::procedurePredicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}

	private static void martusParticleRim(LevelAccessor world, double x, double y, double z) {
		double r = 0;
		double t = 0;
		double tx = 0;
		double yz = 0;
		double randint = 0;
		randint = Mth.nextInt(RandomSource.create(), 0, 59);
		for (int index0 = 0; index0 < 60; index0++) {
			t = randint + index0 * 6;
			r = 2.5 + 0.5 * Math.sin(Math.toRadians(index0 * 24));
			tx = x + r * Math.sin(Math.toRadians(t));
			yz = z + r * Math.cos(Math.toRadians(t));
			world.addParticle(CaerulaArborModParticleTypes.MARTUS_CHARS.get(), tx, (y + 1), yz, 0, 0.15, 0);
			world.addParticle(CaerulaArborModParticleTypes.MARTUS_CHARS.get(), tx, (y + 0.8), yz, 0, (-0.08), 0);
		}
	}
	private static void martusTimedSpawn(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
		Entity eee = null;
		if (GetSeabornAroundProcedure.execute(world, x, y, z, entity) < (world.getLevelData().getGameRules().getInt(CaerulaArborModGameRules.CLONE_NUMBER_LIMIT))) {
			for (int index0 = 0; index0 < 2; index0++) {
				eee = SummonRandomSeabornProcedure.execute(world, 0.33, x, y, z);
				EmrelySyncTeamProcedure.execute(entity, eee);
				if (world instanceof ServerLevel _level)
					_level.sendParticles(ParticleTypes.CLOUD, x, y, z, 18, 0.6, 0.6, 0.6, 0.16);
			}
		}
	}
}