
package net.apocalypse.careunite.entity;

import net.apocalypse.careunite.init.CaerulaArborModAttributes;
import net.apocalypse.careunite.init.CaerulaArborModBlocks;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.procedures.EmrelySyncTeamProcedure;
import net.apocalypse.careunite.procedures.IsPalsyProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.Comparator;
import net.minecraft.server.level.ServerLevel;

public class OceanizedSnifferEggEntity extends PathfinderMob {
	public static final EntityDataAccessor<Integer> DATA_HATCH_TIME = SynchedEntityData.defineId(OceanizedSnifferEggEntity.class, EntityDataSerializers.INT);
	public final AnimationState animationState0 = new AnimationState();

	public OceanizedSnifferEggEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.OCEANIZED_SNIFFER_EGG.get(), world);
	}

	public OceanizedSnifferEggEntity(EntityType<OceanizedSnifferEggEntity> type, Level world) {
		super(type, world);
		setMaxUpStep(0f);
		xpReward = 4;
		setNoAi(false);
		setPersistenceRequired();
	}

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(DATA_HATCH_TIME, 100);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(1, new FloatGoal(this));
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
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.sniffer_egg.crack"));
	}

	@Override
	public SoundEvent getDeathSound() {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.zombie.break_wooden_door"));
	}

	@Override
	public boolean hurt(DamageSource damagesource, float amount) {
		double x = this.getX();
		double y = this.getY();
		double z = this.getZ();
		Level world = this.level();
		Entity entity = this;
		Entity sourceentity = damagesource.getEntity();
		Entity immediatesourceentity = damagesource.getDirectEntity();
        boolean result = true;
        if (sourceentity != null) {
            if (Math.random() < 0.25) {
                if (!IsPalsyProcedure.execute(sourceentity)) {
                    if (sourceentity instanceof LivingEntity _livingEntity0 && _livingEntity0.getAttributes().hasAttribute(CaerulaArborModAttributes.NUMB.get()))
                        _livingEntity0.getAttribute(CaerulaArborModAttributes.NUMB.get()).setBaseValue(1);
                    result = false;
                }
            }
        }
        if (!result)
			return false;
		if (damagesource.is(DamageTypes.FALL))
			return false;
		return super.hurt(damagesource, amount);
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (this == null)
            return;
        Entity animal = null;
        animal = summonRandonAnimal(world, x, y, z);
        if (animal instanceof LivingEntity _entity)
            _entity.setHealth((float) ((animal instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 0.5));
        EmrelySyncTeamProcedure.execute(this, animal);
        world.levelEvent(2001, BlockPos.containing(x, y, z), Block.getId(CaerulaArborModBlocks.PHLOEM_BLOCK.get().defaultBlockState()));
        if (!level().isClientSide())
            discard();
    }

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (this != null) {
            if ((Entity) this instanceof OceanizedSnifferEggEntity _datEntSetI)
                _datEntSetI.getEntityData().set(DATA_HATCH_TIME, Mth.nextInt(RandomSource.create(), 100, 240));
            if ((LevelAccessor) world instanceof Level _level) {
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.sniffer_egg.plop")), SoundSource.HOSTILE, 2, 1);
                } else {
                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.sniffer_egg.plop")), SoundSource.HOSTILE, 2, 1, false);
                }
            }
        }
        return retval;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putInt("DataHATCH_TIME", this.entityData.get(DATA_HATCH_TIME));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("DataHATCH_TIME"))
			this.entityData.set(DATA_HATCH_TIME, compound.getInt("DataHATCH_TIME"));
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) {
			this.animationState0.animateWhen(true, this.tickCount);
		}
	}

	@Override
	public void baseTick() {
		super.baseTick();
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (this == null)
            return;
        double h = 0;
        Entity animal = null;
        Entity sniffer = null;
        h = (Entity) this instanceof OceanizedSnifferEggEntity _datEntI ? _datEntI.getEntityData().get(DATA_HATCH_TIME) : 0;
        if (h > 0) {
            if ((Entity) this instanceof OceanizedSnifferEggEntity _datEntSetI)
                _datEntSetI.getEntityData().set(DATA_HATCH_TIME, (int) (h - 1));
        } else {
            animal = summonRandonAnimal(world, x, y, z);
            if (!(animal == null)) {
                if (animal instanceof LivingEntity _entity && !_entity.level().isClientSide())
                    _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ANGER_OF_BISHOP.get(), 999999, 0, false, false));
                if (animal instanceof LivingEntity _entity && !_entity.level().isClientSide())
                    _entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 999999, 0, false, true));
                EmrelySyncTeamProcedure.execute(this, animal);
            }
            if (!level().isClientSide())
                discard();
            if (world instanceof Level _level) {
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.sniffer_egg.hatch")), SoundSource.NEUTRAL, 2, 1);
                } else {
                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.sniffer_egg.hatch")), SoundSource.NEUTRAL, 2, 1, false);
                }
            }
            world.levelEvent(2001, BlockPos.containing(x, y, z), Block.getId(CaerulaArborModBlocks.PHLOEM_BLOCK.get().defaultBlockState()));
            sniffer = world.getEntitiesOfClass(OceanizedSnifferEntity.class, AABB.ofSize(new Vec3(x, y, z), 48, 48, 48), e -> true).stream().sorted(new Object() {
                Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                    return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
                }
            }.compareDistOf(x, y, z)).findFirst().orElse(null);
            if (!(sniffer == null)) {
LivingEntity _livEnt = (LivingEntity) sniffer;
                double amount = _livEnt.getMaxHealth() * 0.05;
                if(sniffer instanceof LivingEntity living){
                    living.heal((float) amount);
                }
                LivingEntity _livingEntity12 = (LivingEntity) sniffer;
if (_livingEntity12.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE)) {
_livingEntity12.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(
(_livingEntity12.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity12.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() : 0) + 1.5);
}
            }
        }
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

	public static void init() {
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0);
		builder = builder.add(Attributes.MAX_HEALTH, 40);
		builder = builder.add(Attributes.ARMOR, 5);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 1);
		builder = builder.add(Attributes.FOLLOW_RANGE, 16);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1);
		return builder;
	}

	private static Entity summonRandonAnimal(LevelAccessor world, double xx, double yy, double zz) {
		Entity animal = null;
		int rand = Mth.nextInt(world.getRandom(), 0, 11);
		EntityType<?> type = null;
		if (world instanceof ServerLevel _level) {
			if (rand == 0) {
				type = CaerulaArborModEntities.OCEANIZED_PIG.get();
			} else if (rand == 1) {
				type = CaerulaArborModEntities.OCEANIZED_COW.get();
			}
 else if (rand == 2) {
				type = CaerulaArborModEntities.OCEANIZED_SHEEP.get();
			}
 else if (rand == 3) {
				type = CaerulaArborModEntities.OCEANIZED_HORSE.get();
			}
 else if (rand == 4) {
				type = CaerulaArborModEntities.OCEANIZED_WOLF.get();
			}
 else if (rand == 5) {
				type = CaerulaArborModEntities.OCEANIZED_FOX.get();
			}
 else if (rand == 6) {
				type = CaerulaArborModEntities.OCEANIZED_POLAR_BEAR.get();
			}
 else if (rand == 7) {
				type = CaerulaArborModEntities.OCEANIZE_RABBIT.get();
			}
 else if (rand == 8) {
				type = CaerulaArborModEntities.OCEANIZED_CAT.get();
			}
 else if (rand == 9) {
				type = CaerulaArborModEntities.OCEANIZED_CHICKEN.get();
			}
 else if (rand == 10) {
				type = CaerulaArborModEntities.OCEANIZED_LLAMA.get();
			} else if (rand == 11) {
				type = CaerulaArborModEntities.OCEANIZED_BEE.get();
			}

			if (type != null){
				animal = type.spawn(_level, BlockPos.containing(xx, yy, zz), MobSpawnType.MOB_SUMMONED);
			}
			if (animal != null) {
				animal.setYRot(world.getRandom().nextFloat() * 360F);
			}

		}
		return animal;
	}
}
