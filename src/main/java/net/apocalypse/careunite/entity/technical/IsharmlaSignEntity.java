
package net.apocalypse.careunite.entity.technical;

import net.apocalypse.careunite.entity.seaborn.IsharmlaEntity;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.network.NetworkHooks;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;

import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.util.GeckoLibUtil;
import net.minecraft.nbt.CompoundTag;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.server.level.ServerLevel;

import java.util.UUID;
import software.bernie.geckolib.core.animation.AnimationController;
import net.minecraft.world.entity.Entity;

public class IsharmlaSignEntity extends Entity implements GeoEntity {

	public IsharmlaSignEntity(PlayMessages.SpawnEntity packet, Level world) {
		super(CaerulaArborModEntities.ISHARMLA_SIGN.get(), world);
	}

	public IsharmlaSignEntity(EntityType<? extends IsharmlaSignEntity> type, Level world) {
		super(type, world);
	}

	public UUID ownerUUID = null;
	public Entity owner = null;

	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	public static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(IsharmlaSignEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Float> RANGE = SynchedEntityData.defineId(IsharmlaSignEntity.class, EntityDataSerializers.FLOAT);
	private double rate = 1;

	public void setOwner(Entity owner){
		this.ownerUUID = owner.getUUID();
	}

	public Entity getOwner(){
		if (owner == null && this.level() instanceof ServerLevel sss && ownerUUID != null) owner = sss.getEntity(ownerUUID);
		return owner;
	}

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	public int getAge(){
		return entityData.get(AGE);
	}

	public void setAge(int s){
		entityData.set(AGE, s);
	}

	public void setRange(double r, double rate){
		this.entityData.set(RANGE, (float)r);
		this.rate = rate;
	}

	private PlayState movementPredicate(AnimationState event) {
		return event.setAndContinue(RawAnimation.begin().thenPlay("drop"));
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar data) {
		data.add(new AnimationController<>(this, "idle", 0, this::movementPredicate));
	}

	public float getRan(){
		return (float)entityData.get(RANGE);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level() instanceof ServerLevel sss){
			int g = getAge();
			setAge(g + 1);
			if (g == 20){
				IsharmlaEntity.rangedIsharmlaAttack(
					this.level(), this.getX(), this.getY(), this.getZ(), 
					getOwner(), entityData.get(RANGE), rate);
			} else if (g >= 35){
				this.discard();
            }
		}
	}

	public void defineSynchedData(){
		entityData.define(AGE, 0);
		entityData.define(RANGE, 1.5f);
    }

    @Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}

    public void readAdditionalSaveData(CompoundTag tag){
        setAge(tag.getInt("age"));
        setRange(tag.getDouble("range"), tag.getDouble("rate"));
        if (tag.contains("owner"))
			ownerUUID = tag.getUUID("owner");
    }

    public void addAdditionalSaveData(CompoundTag tag){
        tag.putInt("age", getAge());
        tag.putDouble("range", entityData.get(RANGE));
        tag.putDouble("rate", rate);
        if (ownerUUID != null) tag.putUUID("owner", ownerUUID);
    }
}
