
package net.apocalypse.careunite.entity.technical;

import net.apocalypse.careunite.core.EnemyTargets;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.network.NetworkHooks;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;

import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.util.GeckoLibUtil;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.nbt.CompoundTag;
import software.bernie.geckolib.core.animation.AnimationState;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.Attributes;
import java.util.UUID;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.resources.ResourceLocation;

public class OpforLightningEntity extends Entity implements GeoEntity{
	public OpforLightningEntity(PlayMessages.SpawnEntity packet, Level world) {
		super(CaerulaArborModEntities.OPFOR_LIGHTNING.get(), world);
	}

	public OpforLightningEntity(EntityType<? extends OpforLightningEntity> type, Level world) {
		super(type, world);
	}

	public UUID ownerUUID = null;
	public Entity owner = null;

	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	public static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(OpforLightningEntity.class, EntityDataSerializers.INT);
	private double rate = 1;

	@Override
	public void tick() {
		super.tick();
		if (this.level() instanceof ServerLevel sss){
			int g = getAge();
			setAge(g + 1);
			if (g == 15){
				thunderrr(sss, this.getX(), this.getY(), this.getZ(), getOwner());
			} else if (g >= 24){
				this.discard();
			}
		}
	}

	public static final ResourceKey<DamageType> type = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:ocean_real"));

	private DamageSource getDamageSource(LivingEntity sourceentity){
		return new DamageSource(
			this.level().registryAccess()
				.registryOrThrow(Registries.DAMAGE_TYPE)
				.getHolderOrThrow(type), this, sourceentity);
	}

	private void thunderrr(ServerLevel world, double x, double y, double z, LivingEntity owner){
		LightningBolt entityToSpawn = EntityType.LIGHTNING_BOLT.create(world);
		entityToSpawn.moveTo(this.position());
		entityToSpawn.setVisualOnly(true);
		world.addFreshEntity(entityToSpawn);
		if (owner == null) return;
		List<LivingEntity> livings = world.getEntitiesOfClass(LivingEntity.class, 
			new AABB(x + 6, y + 4, z + 1.5, x - 6, y - 2, z - 1.5),
			e -> !this.is(e) && EnemyTargets.forSeaborn(e, owner));
		for (LivingEntity entityiterator : livings) {
			entityiterator.hurt(
				getDamageSource(owner),
				(float) owner.getAttributeValue(Attributes.ATTACK_DAMAGE)
			);
		}
		List<LivingEntity> livings1 = world.getEntitiesOfClass(LivingEntity.class, 
			new AABB(x + 1.5, y + 4, z + 6, x - 1.5, y - 2, z - 6),
			e -> !livings.contains(e) && !this.is(e) && EnemyTargets.forSeaborn(e, owner));
		for (LivingEntity entityiterator : livings1) {
			entityiterator.hurt(
				new DamageSource(
					world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
						.getHolderOrThrow(DamageTypes.LIGHTNING_BOLT), this, owner),
				(float) owner.getAttributeValue(Attributes.ATTACK_DAMAGE)
			);
		}
	}

	public int getAge(){
		return entityData.get(AGE);
	}

	public void setAge(int s){
		entityData.set(AGE, s);
	}

	public void setOwner(Entity owner){
		this.ownerUUID = owner.getUUID();
	}

	public LivingEntity getOwner(){
		if (owner == null && this.level() instanceof ServerLevel sss && ownerUUID != null) owner = sss.getEntity(ownerUUID);
		return owner instanceof LivingEntity liv? liv: null;
	}

	public void defineSynchedData(){
		entityData.define(AGE, 0);
    }

    @Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}

    public void readAdditionalSaveData(CompoundTag tag){
        setAge(tag.getInt("age"));
        if (tag.contains("owner"))
			ownerUUID = tag.getUUID("owner");
    }

    public void addAdditionalSaveData(CompoundTag tag){
        tag.putInt("age", getAge());
        tag.putDouble("rate", rate);
        if (ownerUUID != null) tag.putUUID("owner", ownerUUID);
    }

    private PlayState movementPredicate(AnimationState event) {
		return event.setAndContinue(RawAnimation.begin().thenPlay("idle"));
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar data) {
		data.add(new AnimationController<>(this, "idle", 0, this::movementPredicate));
	}

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}
}
