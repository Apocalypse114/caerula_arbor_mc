
package net.apocalypse.careunite.entity.technical;

import net.apocalypse.careunite.core.IMCRSyncable;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import software.bernie.geckolib.util.GeckoLibUtil;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.GeoEntity;

import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.network.NetworkHooks;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.core.BlockPos;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.Vec3;

public class OpfoFinShadowEntity extends PathfinderMob implements IMCRSyncable {
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

	public OpfoFinShadowEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.OPFO_FIN_SHADOW.get(), world);
	}

	public OpfoFinShadowEntity(EntityType<OpfoFinShadowEntity> type, Level world) {
		super(type, world);
		setNoAi(false);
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

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	public MobType getMobType() {
		return MobType.UNDEFINED;
	}

	@Override
	public boolean causeFallDamage(float l, float d, DamageSource source) {
		return false;
	}

	@Override
	protected void checkFallDamage(double y, boolean onGroundIn, BlockState state, BlockPos pos) {
	}

	@Override
	public void setNoGravity(boolean ignored) {
		super.setNoGravity(true);
	}

	public void baseTick(){
		super.baseTick();
		if (this.tickCount >= 20){this.discard();}
		this.clearFire();
		this.noPhysics = true;
		this.setDeltaMovement(Vec3.ZERO);
		this.removeAllEffects();
	}

	public boolean canBeAffected(MobEffectInstance pEffectInstance){
		return false;
	}

	public String getSyncedAnimation(){return "undefined";}

	@Override
	public void setAnimation(String s) {
	}

	@Override
	public void setAnimationProcedure(String s) {
	}

	public String animationprocedure = "";

	public boolean canBeSeenAsEnemy(){return false;}
	public boolean canBeSeenByAnyone(){return false;}
	public float getHealth(){
		return Math.max(1, 20 - this.tickCount);
	}
	public boolean hurt(DamageSource pSource,float pAmount){
		return true;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		this.updateSwingTime();
		this.setNoGravity(true);
	}

	public static void init() {
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0);
		builder = builder.add(Attributes.MAX_HEALTH, 20);
		builder = builder.add(Attributes.ARMOR, 0);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 1);
		builder = builder.add(Attributes.FOLLOW_RANGE, 24);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 99);
		builder = builder.add(Attributes.FLYING_SPEED, 0);
		return builder;
	}

	private PlayState movementPredicate(AnimationState event) {
		return event.setAndContinue(RawAnimation.begin().thenLoop("idle"));
	}

	@Override
	protected void tickDeath() {
		++this.deathTime;
		if (this.deathTime >= 1) {
			this.remove(RemovalReason.KILLED);
			this.dropExperience();
		}
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar data) {
		data.add(new AnimationController<>(this, "movement", 0, this::movementPredicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}
}
