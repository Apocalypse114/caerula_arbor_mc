
package net.apocalypse.careunite.entity;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.configuration.CaerulaConfigsConfiguration;
import net.apocalypse.careunite.procedures.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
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

import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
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

import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.minecraft.world.item.Items;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import net.apocalypse.careunite.init.CaerulaArborModBlocks;

public class AegirMortarEntity extends Mob implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(AegirMortarEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(AegirMortarEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(AegirMortarEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_OPEN_TICK = SynchedEntityData.defineId(AegirMortarEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_CLOSE_TICK = SynchedEntityData.defineId(AegirMortarEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Boolean> DATA_WORKING = SynchedEntityData.defineId(AegirMortarEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<Integer> DATA_FIRE_COOLDOWN = SynchedEntityData.defineId(AegirMortarEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_COMMON_AMMO = SynchedEntityData.defineId(AegirMortarEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_SUPER_AMMO = SynchedEntityData.defineId(AegirMortarEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_TARGET_ANGLE = SynchedEntityData.defineId(AegirMortarEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_CURRENT_ANGLE = SynchedEntityData.defineId(AegirMortarEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_START_TICK = SynchedEntityData.defineId(AegirMortarEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Boolean> DATA_AUTO = SynchedEntityData.defineId(AegirMortarEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<Integer> DATA_FIRE_MODE = SynchedEntityData.defineId(AegirMortarEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}

	public AegirMortarEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.AEGIR_MORTAR.get(), world);
	}

	public AegirMortarEntity(EntityType<AegirMortarEntity> type, Level world) {
		super(type, world);
		xpReward = 0;
		setNoAi(false);
		setMaxUpStep(0.6f);
		setPersistenceRequired();
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(SHOOT, false);
		this.entityData.define(ANIMATION, "undefined");
		this.entityData.define(TEXTURE, "aegir_mortar");
		this.entityData.define(DATA_OPEN_TICK, 0);
		this.entityData.define(DATA_CLOSE_TICK, 0);
		this.entityData.define(DATA_WORKING, true);
		this.entityData.define(DATA_FIRE_COOLDOWN, 60);
		this.entityData.define(DATA_COMMON_AMMO, 0);
		this.entityData.define(DATA_SUPER_AMMO, 0);
		this.entityData.define(DATA_TARGET_ANGLE, 0);
		this.entityData.define(DATA_CURRENT_ANGLE, 0);
		this.entityData.define(DATA_START_TICK, 60);
		this.entityData.define(DATA_AUTO, true);
		this.entityData.define(DATA_FIRE_MODE, 0);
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
        return this !=null && isAlive();
	}

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();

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
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.armor_stand.hit"));
	}

	@Override
	public SoundEvent getDeathSound() {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.armor_stand.break"));
	}

	@Override
	public boolean hurt(DamageSource pSource, float pAmount){
		if (pSource.getEntity() == null){
			return false;
		}
		return super.hurt(pSource, pAmount);
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		mortarOutputGunpowder(this.level(), this.getX(), this.getY(), this.getZ(), this);
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
		SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
        LevelAccessor world1 = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (this != null) {
            if ((Entity) this instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(Attributes.MAX_HEALTH))
                _livingEntity1.getAttribute(Attributes.MAX_HEALTH).setBaseValue(CaerulaConfigsConfiguration.MORTAR_HEALTH.get());
            if ((Entity) this instanceof LivingEntity _entity)
                _entity.setHealth((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1);
            if ((Entity) this instanceof LivingEntity _livingEntity5 && _livingEntity5.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE))
                _livingEntity5.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(CaerulaConfigsConfiguration.MORTAR_ATTACK.get());
            if (world1 instanceof Level _level) {
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mortar_deploy")), SoundSource.BLOCKS, 2, 1);
                } else {
                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mortar_deploy")), SoundSource.BLOCKS, 2, 1, false);
                }
            }
            if (this instanceof AegirMortarEntity) {
                ((AegirMortarEntity) this).setAnimation("animation.aegir_mortar.start");
            }
        }
        return retval;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("DataOPEN_TICK", this.entityData.get(DATA_OPEN_TICK));
		compound.putInt("DataCLOSE_TICK", this.entityData.get(DATA_CLOSE_TICK));
		compound.putBoolean("DataWORKING", this.entityData.get(DATA_WORKING));
		compound.putInt("DataFIRE_COOLDOWN", this.entityData.get(DATA_FIRE_COOLDOWN));
		compound.putInt("DataCOMMON_AMMO", this.entityData.get(DATA_COMMON_AMMO));
		compound.putInt("DataSUPER_AMMO", this.entityData.get(DATA_SUPER_AMMO));
		compound.putInt("DataTARGET_ANGLE", this.entityData.get(DATA_TARGET_ANGLE));
		compound.putInt("DataCURRENT_ANGLE", this.entityData.get(DATA_CURRENT_ANGLE));
		compound.putInt("DataSTART_TICK", this.entityData.get(DATA_START_TICK));
		compound.putBoolean("DataAUTO", this.entityData.get(DATA_AUTO));
		compound.putInt("DataFIRE_MODE", this.entityData.get(DATA_FIRE_MODE));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("DataOPEN_TICK"))
			this.entityData.set(DATA_OPEN_TICK, compound.getInt("DataOPEN_TICK"));
		if (compound.contains("DataCLOSE_TICK"))
			this.entityData.set(DATA_CLOSE_TICK, compound.getInt("DataCLOSE_TICK"));
		if (compound.contains("DataWORKING"))
			this.entityData.set(DATA_WORKING, compound.getBoolean("DataWORKING"));
		if (compound.contains("DataFIRE_COOLDOWN"))
			this.entityData.set(DATA_FIRE_COOLDOWN, compound.getInt("DataFIRE_COOLDOWN"));
		if (compound.contains("DataCOMMON_AMMO"))
			this.entityData.set(DATA_COMMON_AMMO, compound.getInt("DataCOMMON_AMMO"));
		if (compound.contains("DataSUPER_AMMO"))
			this.entityData.set(DATA_SUPER_AMMO, compound.getInt("DataSUPER_AMMO"));
		if (compound.contains("DataTARGET_ANGLE"))
			this.entityData.set(DATA_TARGET_ANGLE, compound.getInt("DataTARGET_ANGLE"));
		if (compound.contains("DataCURRENT_ANGLE"))
			this.entityData.set(DATA_CURRENT_ANGLE, compound.getInt("DataCURRENT_ANGLE"));
		if (compound.contains("DataSTART_TICK"))
			this.entityData.set(DATA_START_TICK, compound.getInt("DataSTART_TICK"));
		if (compound.contains("DataAUTO"))
			this.entityData.set(DATA_AUTO, compound.getBoolean("DataAUTO"));
		if (compound.contains("DataFIRE_MODE"))
			this.entityData.set(DATA_FIRE_MODE, compound.getInt("DataFIRE_MODE"));
	}

	@Override
	public InteractionResult mobInteract(Player sourceentity, InteractionHand hand) {
		ItemStack itemstack = sourceentity.getItemInHand(hand);
		InteractionResult retval = InteractionResult.sidedSuccess(this.level().isClientSide());
		super.mobInteract(sourceentity, hand);
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (this == null || sourceentity == null)
            return InteractionResult.PASS;
        ItemStack mainHandItem = ItemStack.EMPTY;
        double itemSize = 0;
        double ammoCommon = 0;
        double ammoSuper = 0;
        double fMode = 0;
        String info = "";
        boolean toWorking = false;
        mainHandItem = ((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).copy();
        itemSize = mainHandItem.getCount();
        info = Component.translatable("entity.caerula_arbor_reunite.aegir_mortar.fill").getString();
        if (mainHandItem.getItem() == Items.GUNPOWDER) {
            ammoCommon = (Entity) this instanceof AegirMortarEntity _datEntI ? _datEntI.getEntityData().get(DATA_COMMON_AMMO) : 0;
            if (sourceentity.isShiftKeyDown()) {
                for (int index0 = 0; index0 < (int) itemSize; index0++) {
                    if (ammoCommon < 999 && ((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == Items.GUNPOWDER) {
                        if ((Entity) this instanceof AegirMortarEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_COMMON_AMMO, (int) (ammoCommon + 1));
                        ammoCommon = ammoCommon + 1;
                        ((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).shrink(1);
                    }
                }
            } else {
                if (ammoCommon < 999) {
                    if ((Entity) this instanceof AegirMortarEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_COMMON_AMMO, (int) (ammoCommon + 1));
                    ((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).shrink(1);
                }
            }
            info = info.replace("<name>", mainHandItem.getDisplayName().getString());
            info = info.replace("<num>", "" + (int) ammoCommon);
            if ((Entity) sourceentity instanceof Player _player && !_player.level().isClientSide())
                _player.displayClientMessage(Component.literal(info), true);
            if (world instanceof Level _level) {
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.villager.work_weaponsmith")), SoundSource.BLOCKS, 1, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
                } else {
                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.villager.work_weaponsmith")), SoundSource.BLOCKS, 1, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
                }
            }
            return InteractionResult.SUCCESS;
        } else if (mainHandItem.getItem() == CaerulaArborModItems.TRAIL_POWDER_CORE.get()) {
            ammoSuper = (Entity) this instanceof AegirMortarEntity _datEntI ? _datEntI.getEntityData().get(DATA_SUPER_AMMO) : 0;
            if (sourceentity.isShiftKeyDown()) {
                for (int index1 = 0; index1 < (int) itemSize; index1++) {
                    if (ammoSuper < 72 && ((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == CaerulaArborModItems.TRAIL_POWDER_CORE.get()) {
                        if ((Entity) this instanceof AegirMortarEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_SUPER_AMMO, (int) (ammoSuper + 1));
                        ammoSuper = ammoSuper + 1;
                        ((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).shrink(1);
                    }
                }
            } else {
                if (ammoSuper < 72) {
                    if ((Entity) this instanceof AegirMortarEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_SUPER_AMMO, (int) (ammoSuper + 1));
                    ammoSuper = ammoSuper + 1;
                    ((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).shrink(1);
                }
            }
            info = info.replace("<name>", mainHandItem.getDisplayName().getString());
            info = info.replace("<num>", "" + (int) ammoSuper);
            if ((Entity) sourceentity instanceof Player _player && !_player.level().isClientSide())
                _player.displayClientMessage(Component.literal(info), true);
            if (world instanceof Level _level) {
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.villager.work_weaponsmith")), SoundSource.BLOCKS, 1, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
                } else {
                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.villager.work_weaponsmith")), SoundSource.BLOCKS, 1, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
                }
            }
            return InteractionResult.SUCCESS;
        } else if (mainHandItem.getItem() == Items.IRON_INGOT || mainHandItem.getItem() == Items.COPPER_INGOT) {
            if (((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) < ((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1)) {
                if (world instanceof Level _level) {
                    if (!_level.isClientSide()) {
                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.iron_golem.repair")), SoundSource.PLAYERS, 1, 1);
                    } else {
                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.iron_golem.repair")), SoundSource.PLAYERS, 1, 1, false);
                    }
                }
                double amount = ((Entity) this instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * 0.25;
                if((Entity) this instanceof LivingEntity living){
                    living.heal((float) amount);
                }
                ((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).shrink(1);
                return InteractionResult.SUCCESS;
            }
        } else if (mainHandItem.getItem() == CaerulaArborModItems.AEGIR_MORTAR_GUNPOWDER_BOX.get()) {
            ammoCommon = (Entity) this instanceof AegirMortarEntity _datEntI ? _datEntI.getEntityData().get(DATA_COMMON_AMMO) : 0;
            ammoSuper = (Entity) this instanceof AegirMortarEntity _datEntI ? _datEntI.getEntityData().get(DATA_SUPER_AMMO) : 0;
            if ((Entity) this instanceof AegirMortarEntity _datEntSetI)
                _datEntSetI.getEntityData().set(DATA_COMMON_AMMO, (int) Math.min(ammoSuper + mainHandItem.getOrCreateTag().getDouble("gunpowder"), 999));
            if ((Entity) this instanceof AegirMortarEntity _datEntSetI)
                _datEntSetI.getEntityData().set(DATA_SUPER_AMMO, (int) Math.min(ammoSuper + mainHandItem.getOrCreateTag().getDouble("core"), 72));
            ((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).shrink(1);
            if (world instanceof Level _level) {
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.villager.work_weaponsmith")), SoundSource.BLOCKS, 1, 1);
                } else {
                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.villager.work_weaponsmith")), SoundSource.BLOCKS, 1, 1, false);
                }
            }
            return InteractionResult.SUCCESS;
        } else if (mainHandItem.getItem() instanceof PickaxeItem) {
            if (sourceentity.isShiftKeyDown()) {
                if (world instanceof Level _level) {
                    if (!_level.isClientSide()) {
                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.smithing_table.use")), SoundSource.BLOCKS, 1, 1);
                    } else {
                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.smithing_table.use")), SoundSource.BLOCKS, 1, 1, false);
                    }
                }
                mortarOutputGunpowder(world, x, y, z, this);
                if (!level().isClientSide())
                    discard();
                return InteractionResult.SUCCESS;
            }
        } else if (mainHandItem.getItem() == ItemStack.EMPTY.getItem()) {
            if (sourceentity.isShiftKeyDown()) {
                if (((Entity) this instanceof AegirMortarEntity _datEntI ? _datEntI.getEntityData().get(DATA_OPEN_TICK) : 0) <= 0
                        && ((Entity) this instanceof AegirMortarEntity _datEntI ? _datEntI.getEntityData().get(DATA_CLOSE_TICK) : 0) <= 0
                        && ((Entity) this instanceof AegirMortarEntity _datEntI ? _datEntI.getEntityData().get(DATA_START_TICK) : 0) <= 0) {
                    toWorking = (Entity) this instanceof AegirMortarEntity _datEntL68 && _datEntL68.getEntityData().get(DATA_WORKING);
                    if ((Entity) this instanceof AegirMortarEntity _datEntSetL)
                        _datEntSetL.getEntityData().set(DATA_WORKING, (!toWorking));
                    if ((Entity) this instanceof AegirMortarEntity _datEntSetI)
                        _datEntSetI.getEntityData().set(DATA_FIRE_COOLDOWN, 30);
                    if (toWorking) {
                        if ((Entity) this instanceof AegirMortarEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_CLOSE_TICK, 30);
                        if (this instanceof AegirMortarEntity) {
                            ((AegirMortarEntity) this).setAnimation("animation.aegir_mortar.idle_to_sleep");
                        }
                    } else {
                        if ((Entity) this instanceof AegirMortarEntity _datEntSetI)
                            _datEntSetI.getEntityData().set(DATA_OPEN_TICK, 30);
                        if (this instanceof AegirMortarEntity) {
                            ((AegirMortarEntity) this).setAnimation("animation.aegir_mortar.sleep_to_idle");
                        }
                    }
                    if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.villager.work_toolsmith")), SoundSource.BLOCKS, 1, 1);
                        } else {
                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.villager.work_toolsmith")), SoundSource.BLOCKS, 1, 1, false);
                        }
                    }
                    return InteractionResult.SUCCESS;
                }
            } else {
                fMode = (Entity) this instanceof AegirMortarEntity _datEntI ? _datEntI.getEntityData().get(DATA_FIRE_MODE) : 0;
                if ((Entity) this instanceof AegirMortarEntity _datEntSetI)
                    _datEntSetI.getEntityData().set(DATA_FIRE_MODE, (int) ((fMode + 1) % 3));
                fMode = (fMode + 1) % 3;
                if (fMode == 0) {
                    info = Component.translatable("entity.caerula_arbor_reunite.aegir_mortar.switch_0").getString();
                } else if (fMode == 1) {
                    info = Component.translatable("entity.caerula_arbor_reunite.aegir_mortar.switch_1").getString();
                } else if (fMode == 2) {
                    info = Component.translatable("entity.caerula_arbor_reunite.aegir_mortar.switch_2").getString();
                }
                if ((Entity) sourceentity instanceof Player _player && !_player.level().isClientSide())
                    _player.displayClientMessage(Component.literal(info), true);
                if (world instanceof Level _level) {
                    if (!_level.isClientSide()) {
                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.villager.work_toolsmith")), SoundSource.BLOCKS, 1, 1);
                    } else {
                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.villager.work_toolsmith")), SoundSource.BLOCKS, 1, 1, false);
                    }
                }
                return InteractionResult.SUCCESS;
            }
        } else {
            if (mainHandItem.getItem() == Items.AMETHYST_SHARD) {
                if ((Entity) this instanceof AegirMortarEntity animatable)
                    animatable.setTexture("aegir_mortar104");
                return InteractionResult.SUCCESS;
            } else if (mainHandItem.getItem() == Items.WHEAT_SEEDS) {
                if ((Entity) this instanceof AegirMortarEntity animatable)
                    animatable.setTexture("aegir_mortar1000");
                return InteractionResult.SUCCESS;
            } else if (mainHandItem.getItem() == Items.WHITE_DYE) {
                if ((Entity) this instanceof AegirMortarEntity animatable)
                    animatable.setTexture("aegir_mortar");
                return InteractionResult.SUCCESS;
            } else if (mainHandItem.getItem() == Blocks.TNT.asItem()) {
                if ((Entity) this instanceof AegirMortarEntity animatable)
                    animatable.setTexture("aegir_mortar_ew");
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
	}

	@Override
	public void baseTick() {
		super.baseTick();
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (this != null) {
            boolean working = false;
            boolean auto_mode = false;
            double opt = 0;
            double clst = 0;
            double cooldown = 0;
            double gunpowder = 0;
            double core = 0;
            double firemode = 0;
            double gunpowder_exhaustion = 0;
            double core_exhaustion = 0;
            double stdt = 0;
            Entity target = null;
            Entity target1 = null;
            Entity _ent = this;
            _ent.setYRot(0);
            _ent.setXRot(0);
            _ent.setYBodyRot(_ent.getYRot());
            _ent.setYHeadRot(_ent.getYRot());
            _ent.yRotO = _ent.getYRot();
            _ent.xRotO = _ent.getXRot();
            if (_ent instanceof LivingEntity _entity) {
                _entity.yBodyRotO = _entity.getYRot();
                _entity.yHeadRotO = _entity.getYRot();
            }
            setDeltaMovement(new Vec3(0, 0, 0));
            opt = (Entity) this instanceof AegirMortarEntity _datEntI ? _datEntI.getEntityData().get(DATA_OPEN_TICK) : 0;
            clst = (Entity) this instanceof AegirMortarEntity _datEntI ? _datEntI.getEntityData().get(DATA_CLOSE_TICK) : 0;
            stdt = (Entity) this instanceof AegirMortarEntity _datEntI ? _datEntI.getEntityData().get(DATA_START_TICK) : 0;
            cooldown = (Entity) this instanceof AegirMortarEntity _datEntI ? _datEntI.getEntityData().get(DATA_FIRE_COOLDOWN) : 0;
            auto_mode = (Entity) this instanceof AegirMortarEntity _datEntL6 && _datEntL6.getEntityData().get(DATA_AUTO);
            working = (Entity) this instanceof AegirMortarEntity _datEntL7 && _datEntL7.getEntityData().get(DATA_WORKING);
            if (opt > 0) {
                if ((Entity) this instanceof AegirMortarEntity _datEntSetI)
                    _datEntSetI.getEntityData().set(DATA_OPEN_TICK, (int) (opt - 1));
            }
            if (clst > 0) {
                if ((Entity) this instanceof AegirMortarEntity _datEntSetI)
                    _datEntSetI.getEntityData().set(DATA_CLOSE_TICK, (int) (clst - 1));
            }
            if (stdt > 0) {
                if ((Entity) this instanceof AegirMortarEntity _datEntSetI)
                    _datEntSetI.getEntityData().set(DATA_START_TICK, (int) (stdt - 1));
            }
            if (cooldown > 0) {
                if ((Entity) this instanceof AegirMortarEntity _datEntSetI)
                    _datEntSetI.getEntityData().set(DATA_FIRE_COOLDOWN, (int) (cooldown - 1));
            }
            if (working && auto_mode) {
                if (cooldown <= 0) {
                    firemode = (Entity) this instanceof AegirMortarEntity _datEntI ? _datEntI.getEntityData().get(DATA_FIRE_MODE) : 0;
                    gunpowder = (Entity) this instanceof AegirMortarEntity _datEntI ? _datEntI.getEntityData().get(DATA_COMMON_AMMO) : 0;
                    core = (Entity) this instanceof AegirMortarEntity _datEntI ? _datEntI.getEntityData().get(DATA_SUPER_AMMO) : 0;
                    if (firemode == 0) {
                        gunpowder_exhaustion = 3;
                    } else if (firemode == 1) {
                        gunpowder_exhaustion = 9;
                    } else if (firemode == 2) {
                        gunpowder_exhaustion = 12;
                        core_exhaustion = 1;
                    }
                    if (gunpowder >= gunpowder_exhaustion && core >= core_exhaustion) {
                        Entity result = null;
                        if (this != null) {
                            double minDist = 0;
                            Entity enemy = null;
                            minDist = 999;
                            for (Entity entityiterator : world.getEntities(this, new AABB((x + 72), (y + 64), (z + 72), (x - 72), (y - 72), (z - 72)))) {
                                if (!(entityiterator instanceof LivingEntity)) {
                                    continue;
                                }
                                if (!entityiterator.isAlive()) {
                                    continue;
                                }
                                if (entityiterator instanceof TamableAnimal _tamEnt ? _tamEnt.isTame() : false) {
                                    continue;
                                }
                                if (!(entityiterator instanceof Monster)) {
                                    if (!((entityiterator instanceof Mob _mobEnt ? (Entity) _mobEnt.getTarget() : null) instanceof Player || (entityiterator instanceof Mob _mobEnt ? (Entity) _mobEnt.getTarget() : null) instanceof AegirMortarEntity)) {
                                        continue;
                                    }
                                }
                                if (IsSameTeamProcedure.execute(this, entityiterator)) {
                                    continue;
                                }
                                if (distanceTo(entityiterator) < minDist) {
                                    minDist = distanceTo(entityiterator);
                                    enemy = entityiterator;
                                }
                            }
                            result = enemy;
                        }
                        target = result;
                        target1 = GetGoalAfterChangeProcedure.execute(world, x, y, z, target, this);
                        if (!(target1 == null)) {
                            target = target1;
                        }
                        if (target == null) {
                            if ((Entity) this instanceof AegirMortarEntity _datEntSetI)
                                _datEntSetI.getEntityData().set(DATA_FIRE_COOLDOWN, 20);
                        } else if (target.getY() >= y - 4 || world.canSeeSkyFromBelowWater(BlockPos.containing(target.getX(), target.getY(), target.getZ()))) {
                            if ((Entity) this instanceof AegirMortarEntity _datEntSetI) {
                                double result1 = 0;
                                if (this != null && target != null) {
                                    double dx = target.getX() - getX();
                                    double dz = target.getZ() - getZ();
                                    result1 = (Mth.atan2(dz, dx) * (180F / Math.PI)) - 90D;
                                }
                                _datEntSetI.getEntityData().set(DATA_TARGET_ANGLE, (int) result1);
                            }
                            double tX = target.getX();
                            double tY = target.getY();
                            double tZ = target.getZ();
                            if (this != null) {
                                double x1 = 0;
                                double y1 = 0;
                                double z1 = 0;
                                double commonCost = 0;
                                double superCost = 0;
                                double cooldown1 = 0;
                                if (this instanceof AegirMortarEntity) {
                                    ((AegirMortarEntity) this).setAnimation("animation.aegir_mortar.fire");
                                }
                                x1 = getX();
                                y1 = getY();
                                z1 = getZ();
                                final double mx = x1;
                                final double my = y1;
                                final double mz = z1;
                                final double mode = firemode;
                                if (world instanceof ServerLevel _level)
                                    _level.sendParticles(ParticleTypes.EXPLOSION, x1, (y1 + 4), z1, 4, 0.5, 0.5, 0.5, 0.1);
                                new Object() {
                                    void timedLoop(int timedloopiterator, int timedlooptotal, int ticks) {
                                        if (world instanceof ServerLevel _level1)
                                            _level1.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, mx, (my + 4 + timedloopiterator * 2), mz, 2, 0.1, 0.1, 0.1, 0.05);
                                        final int tick2 = ticks;
                                        CaerulaArborMod.queueServerWork(tick2, () -> {
                                            if (timedlooptotal > timedloopiterator + 1) {
                                                timedLoop(timedloopiterator + 1, timedlooptotal, tick2);
                                            }
                                        });
                                    }
                                }.timedLoop(0, 10, 1);
                                if (firemode == 0) {
                                    if (world instanceof Level _level) {
                                        if (!_level.isClientSide()) {
                                            _level.playSound(null, BlockPos.containing(x1, y1, z1), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mortar_shoot_0")), SoundSource.BLOCKS, (float) 1.5,
                                                    (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
                                        } else {
                                            _level.playLocalSound(x1, y1, z1, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mortar_shoot_0")), SoundSource.BLOCKS, (float) 1.5, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
                                        }
                                    }
                                    commonCost = 3;
                                    cooldown1 = 40;
                                } else if (firemode == 1) {
                                    if (world instanceof Level _level) {
                                        if (!_level.isClientSide()) {
                                            _level.playSound(null, BlockPos.containing(x1, y1, z1), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mortar_shoot_1")), SoundSource.BLOCKS, (float) 1.5,
                                                    (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
                                        } else {
                                            _level.playLocalSound(x1, y1, z1, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mortar_shoot_1")), SoundSource.BLOCKS, (float) 1.5, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
                                        }
                                    }
                                    commonCost = 9;
                                    cooldown1 = 70;
                                } else if (firemode == 2) {
                                    if (world instanceof Level _level) {
                                        if (!_level.isClientSide()) {
                                            _level.playSound(null, BlockPos.containing(x1, y1, z1), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mortar_shoot_2")), SoundSource.BLOCKS, (float) 1.5,
                                                    (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
                                        } else {
                                            _level.playLocalSound(x1, y1, z1, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:mortar_shoot_2")), SoundSource.BLOCKS, (float) 1.5, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
                                        }
                                    }
                                    commonCost = 12;
                                    superCost = 1;
                                    cooldown1 = 100;
                                }
                                CaerulaArborMod.queueServerWork(10, () -> {
                                    if (this == null)
                                        return;
                                    new Object() {
                                        void timedLoop(int timedloopiterator, int timedlooptotal, int ticks) {
                                            if (world instanceof ServerLevel _level)
                                                _level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, tX, (tY + 20 - timedloopiterator * 2), tZ, 2, 0.1, 0.1, 0.1, 0.05);
                                            final int tick2 = ticks;
                                            CaerulaArborMod.queueServerWork(tick2, () -> {
                                                if (timedlooptotal > timedloopiterator + 1) {
                                                    timedLoop(timedloopiterator + 1, timedlooptotal, tick2);
                                                }
                                            });
                                        }
                                    }.timedLoop(0, 10, 1);
                                    CaerulaArborMod.queueServerWork(10, () -> {
                                        if (mode == 0) {
                                            MortarFireExplodeProcedure.execute(world, tX, tY, tZ, this, 3, 1, mode);
                                        } else if (mode == 1) {
                                            MortarFireExplodeProcedure.execute(world, tX, tY, tZ, this, 6, 2, mode);
                                        } else if (mode == 2) {
                                            MortarFireExplodeProcedure.execute(world, tX, tY, tZ, this, 12, 2.5, mode);
                                            CaerulaArborMod.queueServerWork(2, () -> {
                                                MortarFireExplodeProcedure.execute(world, tX, tY, tZ, this, 12, 1.5, mode);
                                            });
                                            CaerulaArborMod.queueServerWork(4, () -> {
                                                MortarFireExplodeProcedure.execute(world, tX, tY, tZ, this, 12, 1.5, mode);
                                            });
                                        }
                                    });
                                });
                                if ((Entity) this instanceof AegirMortarEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_COMMON_AMMO, (int) (((Entity) this instanceof AegirMortarEntity _datEntI ? _datEntI.getEntityData().get(DATA_COMMON_AMMO) : 0) - commonCost));
                                if ((Entity) this instanceof AegirMortarEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_SUPER_AMMO, (int) (((Entity) this instanceof AegirMortarEntity _datEntI ? _datEntI.getEntityData().get(DATA_SUPER_AMMO) : 0) - superCost));
                                if ((Entity) this instanceof AegirMortarEntity _datEntSetI)
                                    _datEntSetI.getEntityData().set(DATA_FIRE_COOLDOWN, (int) cooldown1);
                            }
                        }
                    }
                }
            }
        }
        this.entityData.set(
			DATA_CURRENT_ANGLE,
			angleTick(this.entityData.get(DATA_CURRENT_ANGLE), 
				this.entityData.get(DATA_TARGET_ANGLE)
			)
		);
		if(this.level() instanceof ServerLevel s){
			final Vec3 _center = this.position().add(0,2,0);
			List<ItemEntity> items = s.getEntitiesOfClass(
				ItemEntity.class, new AABB(_center, _center).inflate(2.25), e -> true
				);
			for(ItemEntity item: items) mergeGunpowder(item);
		}
		this.refreshDimensions();
	}

	private void mergeGunpowder(ItemEntity item){
        ItemStack stack = item.getItem();
        int count = stack.getCount();
        if (count >= 999) return;
        if(stack.is(Items.GUNPOWDER)){
            int curNum = getCommonAmmo();
            while(curNum < 999 && count > 0) {
                curNum++; count--;
            }
            setCommonAmmo(curNum);
        } else if (stack.is(CaerulaArborModItems.TRAIL_POWDER_CORE.get())){
        		int curNum = getSuperAmmo();
            while(curNum < 72 && count > 0) {
                curNum++; count--;
            }
            setSuperAmmo(curNum);
        } else return;
        stack.setCount(count);
        item.setItem(stack);
	}

	@Override
	public EntityDimensions getDimensions(Pose p_33597_) {
		return super.getDimensions(p_33597_).scale((float) 1);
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
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3);
		builder = builder.add(Attributes.MAX_HEALTH, 500);
		builder = builder.add(Attributes.ARMOR, 20);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 15);
		builder = builder.add(Attributes.FOLLOW_RANGE, 64);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		//if (this.entityData.get(DATA_START_TICK) > 0){
		//	return event.setAndContinue(RawAnimation.begin().thenPlay("animation.aegir_mortar.start"));
		//} else if (this.entityData.get(DATA_OPEN_TICK) > 0){
		//	return event.setAndContinue(RawAnimation.begin().thenPlay("animation.aegir_mortar.sleep_to_idle"));
		//} else if (this.entityData.get(DATA_CLOSE_TICK) > 0){
		//	return event.setAndContinue(RawAnimation.begin().thenPlay("animation.aegir_mortar.idle_to_sleep"));
		//}
		if (this.animationprocedure.equals("empty")) {
			if (this.entityData.get(DATA_WORKING)){
				return event.setAndContinue(RawAnimation.begin().thenLoop("animation.aegir_mortar.idle"));
			} 
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.aegir_mortar.sleep"));
		}
		return PlayState.STOP;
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
		if (this.deathTime == 5) {
			this.remove(AegirMortarEntity.RemovalReason.KILLED);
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
		data.add(new AnimationController<>(this, "procedure", 0, this::procedurePredicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}

	public int getGunYRot(){
		return 360 - this.entityData.get(DATA_CURRENT_ANGLE);
	}

	public int angleTick(int currentAngle, int targetAngle){
		if (Math.abs(currentAngle - targetAngle) < 2) {
            return targetAngle;
        }
        int delta = targetAngle - currentAngle;
        
        if (delta > 180) {
            delta -= 360;
        } else if (delta < -180) {
            delta += 360;
        }

        if (delta > 0) {
            currentAngle += 1;
        } else {
            currentAngle -= 1;
        }

        return currentAngle;
	}

	private int getCommonAmmo(){return this.entityData.get(DATA_COMMON_AMMO);}
    private int getSuperAmmo(){return this.entityData.get(DATA_SUPER_AMMO);}
    private void setCommonAmmo(int value){this.entityData.set(DATA_COMMON_AMMO, Mth.clamp(value, 0, 999));}
    private void setSuperAmmo(int value){this.entityData.set(DATA_SUPER_AMMO, Mth.clamp(value, 0, 72));}

//	private boolean isWorking(){return this.entityData.get(DATA_WORKING);}
//
//    public static ItemStack getItemFromSlot(int slot, int count,Item item){
//        int filledSlot = count / 64 - 1;
//        int remainCount = count % 64;
//        if(slot <= filledSlot) return new ItemStack(item, 64);
//        else if (remainCount > 0) return new ItemStack(item, remainCount);
//        return ItemStack.EMPTY;
//    }
//
//    public int getContainerSize(){return 18;}
//    public boolean isEmpty(){return getCommonAmmo() + getSuperAmmo() <= 0;}
//
//    public @NotNull ItemStack getItem(int slot){
//        if(slot < 0 || slot >= getContainerSize()) return ItemStack.EMPTY;
//        return slot <= 15 ? getItemFromSlot(slot, getCommonAmmo(), Items.GUNPOWDER) : getItemFromSlot(slot - 16, getSuperAmmo(), CaerulaArborModItems.TRAIL_POWDER_CORE.get());
//    }
//    public @NotNull ItemStack removeItem(int slot, int amount){
//        if(slot < 0 || slot >= getContainerSize()) return ItemStack.EMPTY;
//        ItemStack toBeRemoved = getItem(slot);
//        int count = toBeRemoved.getCount();
//        amount  = Math.min(amount, count);
//        if(amount > 0){
//            if(slot <= 15) setCommonAmmo(getCommonAmmo() - amount);
//            else setSuperAmmo(getSuperAmmo() - amount);
//            toBeRemoved.setCount(amount);
//            return toBeRemoved;
//        }
//        return ItemStack.EMPTY;
//    }
//    public @NotNull ItemStack removeItemNoUpdate(int slot){
//        return removeItem(slot, 64);
//    }
//    public void setItem(int slot, @NotNull ItemStack itemstack){
//        int heCount = itemstack.getCount();
//        while (heCount > 0 && canPlaceItem(slot, itemstack)){
//            heCount --;
//            itemstack.setCount(heCount);
//            if(slot <= 15) setCommonAmmo(getCommonAmmo() + 1);
//            else setSuperAmmo(getSuperAmmo() + 1);
//        }
//    }
//    public void setChanged(){}
//    public boolean stillValid(@NotNull Player player){return true;}
//    private boolean isAcceptable(int slot, ItemStack itemstack){return slot <= 15 ? itemstack.is(Items.GUNPOWDER) : itemstack.is(CaerulaArborModItems.TRAIL_POWDER_CORE.get());}
//    public boolean canPlaceItem(int slot, @NotNull ItemStack itemstack) {
//        boolean unfilled = canTakeItem(this, slot, itemstack);
//        boolean whiteListed = isAcceptable(slot, itemstack);
//        return whiteListed && unfilled;
//    }
//    public boolean canTakeItem(@NotNull Container container, int slot, @NotNull ItemStack itemstack) {
//        if(!isAcceptable(slot, itemstack)) return false;
//        if(container instanceof AegirMortarEntity mortar && mortar.isWorking())
//            return slot <= 15 ? countItem(itemstack.getItem()) < 999 : countItem(itemstack.getItem()) < 72;
//        return false;
//    }
//    public int countItem(@NotNull Item item){
//        if(item == Items.GUNPOWDER) return getCommonAmmo();
//        else if (item == CaerulaArborModItems.TRAIL_POWDER_CORE.get()) return getSuperAmmo();
//        return 0;
//    }
//    public void clearContent(){
//        setSuperAmmo(0);
//        setCommonAmmo(0);
//    }
//    public boolean contains(ItemStack itemStack){
//    		return countItem(itemStack) > 0;
//    }
//    public boolean hasAnyOf(Set<Item> itemSet) {
//        return itemSet.contains(Items.GUNPOWDER) || itemSet.contains(CaerulaArborModItems.TRAIL_POWDER_CORE.get());
//    }

	private static void mortarOutputGunpowder(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
		double gunpowder = 0;
		double core = 0;
		ItemStack toDrop = ItemStack.EMPTY;
		gunpowder = Math.min(entity instanceof AegirMortarEntity _datEntI ? _datEntI.getEntityData().get(AegirMortarEntity.DATA_COMMON_AMMO) : 0, 999);
		core = Math.min(entity instanceof AegirMortarEntity _datEntI ? _datEntI.getEntityData().get(AegirMortarEntity.DATA_SUPER_AMMO) : 0, 72);
		for (int index0 = 0; index0 < 3; index0++) {
			if (world instanceof ServerLevel _level) {
				ItemEntity entityToSpawn = new ItemEntity(_level, (x + Mth.nextInt(RandomSource.create(), -1, 1)), y, (z + Mth.nextInt(RandomSource.create(), -1, 1)), new ItemStack(CaerulaArborModBlocks.MORTAR_MAIN_BLOCK.get()));
				entityToSpawn.setPickUpDelay(10);
				entityToSpawn.setUnlimitedLifetime();
				_level.addFreshEntity(entityToSpawn);
			}
		}
		for (int index1 = 0; index1 < 9; index1++) {
			if (world instanceof ServerLevel _level) {
				ItemEntity entityToSpawn = new ItemEntity(_level, (x + Mth.nextInt(RandomSource.create(), -1, 1)), y, (z + Mth.nextInt(RandomSource.create(), -1, 1)), new ItemStack(CaerulaArborModBlocks.MOTAR_BASE_BLOCK.get()));
				entityToSpawn.setPickUpDelay(10);
				entityToSpawn.setUnlimitedLifetime();
				_level.addFreshEntity(entityToSpawn);
			}
		}
		if (gunpowder > 0 || core > 0) {
			toDrop = new ItemStack(CaerulaArborModItems.AEGIR_MORTAR_GUNPOWDER_BOX.get()).copy();
			toDrop.getOrCreateTag().putDouble("gunpowder", gunpowder);
			toDrop.getOrCreateTag().putDouble("core", core);
			if (world instanceof ServerLevel _level) {
				ItemEntity entityToSpawn = new ItemEntity(_level, x, y, z, toDrop);
				entityToSpawn.setPickUpDelay(10);
				entityToSpawn.setUnlimitedLifetime();
				_level.addFreshEntity(entityToSpawn);
			}
		}
	}
}
