
package net.apocalypse.careunite.entity;

import net.apocalypse.careunite.core.IMCRSyncable;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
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

import java.util.Comparator;
import java.util.List;

public class RunvolutionWaveEntity extends Mob implements IMCRSyncable {
	public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(RunvolutionWaveEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(RunvolutionWaveEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(RunvolutionWaveEntity.class, EntityDataSerializers.STRING);
	public static final EntityDataAccessor<Integer> DATA_EXIST_TICK = SynchedEntityData.defineId(RunvolutionWaveEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private boolean swinging;
	private boolean lastloop;
	private long lastSwing;
	public String animationprocedure = "empty";
public void setAnimationProcedure(String an) {animationprocedure = an;}

	public RunvolutionWaveEntity(PlayMessages.SpawnEntity packet, Level world) {
		this(CaerulaArborModEntities.RUNVOLUTION_WAVE.get(), world);
	}

	public RunvolutionWaveEntity(EntityType<RunvolutionWaveEntity> type, Level world) {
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
		this.entityData.define(TEXTURE, "runvolution_wave");
		this.entityData.define(DATA_EXIST_TICK, 0);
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
	public void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putString("Texture", this.getTexture());
		compound.putInt("DataEXIST_TICK", this.entityData.get(DATA_EXIST_TICK));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("Texture"))
			this.setTexture(compound.getString("Texture"));
		if (compound.contains("DataEXIST_TICK"))
			this.entityData.set(DATA_EXIST_TICK, compound.getInt("DataEXIST_TICK"));
	}

	@Override
	public void baseTick() {
		this.clearFire();
		super.baseTick();
		this.setDeltaMovement(0,0,0);
        LevelAccessor world = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        if (this != null) {
            double ttt = 0;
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
            clearFire();
            ttt = (Entity) this instanceof RunvolutionWaveEntity _datEntI ? _datEntI.getEntityData().get(DATA_EXIST_TICK) : 0;
            if ((Entity) this instanceof RunvolutionWaveEntity _datEntSetI)
                _datEntSetI.getEntityData().set(DATA_EXIST_TICK, (int) (ttt + 1));
            if (ttt == 35) {
                if (world instanceof Level _level) {
                    if (!_level.isClientSide()) {
                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:runvolution_skill")), SoundSource.HOSTILE, 3, (float) 1.15);
                    } else {
                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:runvolution_skill")), SoundSource.HOSTILE, 3, (float) 1.15, false);
                    }
                }
                runvolutionMatrixAttack(world, x, y, z, this, 16, 10, 2);
            }
            if (ttt == 45) {
                if (world instanceof Level _level) {
                    if (!_level.isClientSide()) {
                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:runvolution_skill")), SoundSource.HOSTILE, 3, 1);
                    } else {
                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:runvolution_skill")), SoundSource.HOSTILE, 3, 1, false);
                    }
                }
                runvolutionMatrixAttack(world, x, y, z, this, 10, 4, 3);
            }
            if (ttt == 55) {
                if (world instanceof Level _level) {
                    if (!_level.isClientSide()) {
                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:runvolution_skill")), SoundSource.HOSTILE, 3, (float) 0.85);
                    } else {
                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:runvolution_skill")), SoundSource.HOSTILE, 3, (float) 0.85, false);
                    }
                }
                runvolutionMatrixAttack(world, x, y, z, this, 4, 0, 4);
            }
            if (ttt >= 70) {
                if (!level().isClientSide())
                    discard();
            }
        }
        this.setRemainingFireTicks(0);
		this.refreshDimensions();
	}

	@Override
	public void setSecondsOnFire(int pSeconds){
		return;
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
	public EntityDimensions getDimensions(Pose p_33597_) {
		return super.getDimensions(p_33597_).scale((float) 0.1);
	}

	public static void init() {
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0);
		builder = builder.add(Attributes.MAX_HEALTH, 1);
		builder = builder.add(Attributes.ARMOR, 0);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 7);
		builder = builder.add(Attributes.FOLLOW_RANGE, 16);
		return builder;
	}

	@Override
	public boolean hurt(DamageSource pSource, float pAmount){
		return false;
	}

	@Override
	protected void actuallyHurt(DamageSource pDamageSource,float pDamageAmount){
		return;
	}

	@Override
	public void setHealth(float pHealth){
		return;
	}

	private PlayState movementPredicate(AnimationState event) {
		if (this.animationprocedure.equals("empty")) {
			return event.setAndContinue(RawAnimation.begin().thenLoop("animation.runvolution_wave.idle"));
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
		if (this.deathTime == 1) {
			this.remove(RunvolutionWaveEntity.RemovalReason.KILLED);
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

	private static void runvolutionMatrixAttack(LevelAccessor world, double x, double y, double z, Entity entity, double D1, double D2, double rate) {
		if (entity == null)
			return;
		Entity owner = null;
		double d = 0;
		double n = 0;
		owner = world.getEntitiesOfClass(RunvolutionEntity.class, AABB.ofSize(new Vec3(x, y, z), 24, 24, 24), e -> true).stream().min(new Object() {
            Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
            }
        }.compareDistOf(x, y, z)).orElse(null);
		if (owner == null) {
			owner = entity;
			d = 7;
		} else {
            LivingEntity _livingEntity2 = (LivingEntity) owner;
            d = _livingEntity2.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity2.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0;
		}
        final Entity ownerFinal = owner;
        double result = 0;
        final Vec3 _center = new Vec3(x, y, z);
        List<LivingEntity> _entfound = world.getEntitiesOfClass(LivingEntity.class,
                new AABB(_center, _center).inflate(64 / 2d), e -> e != ownerFinal);
        result = _entfound.size();
        n = Math.min(result, 20);
		for (Entity entityiterator : world.getEntities(owner, new AABB((x - D1), (y - 1), (z - D1), (x + D1), (y + 4), (z + D1)))) {
			if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring")))) {
				if (!((entityiterator instanceof Mob _mobEnt ? (Entity) _mobEnt.getTarget() : null) == owner)) {
					continue;
				}
			}
			if (!(entityiterator instanceof LivingEntity)) {
				continue;
			}
			if (entityiterator instanceof RunvolutionWaveEntity) {
				continue;
			}
			if (entityiterator instanceof GladiiaWhirlEntity) {
				continue;
			}
			if (entityiterator.getY() > y && entityiterator.getDeltaMovement().y() > 0) {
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
			}.checkGamemode(entityiterator) || new Object() {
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
			if (Math.abs(x - entityiterator.getX()) >= D2 || Math.abs(z - entityiterator.getZ()) >= D2) {
				entityiterator.hurt(
						new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:runvolution_attack"))), entity, owner),
						(float) (d * rate * (1 + 0.1 * n)));
				if (n > 0) {
                    if(owner instanceof LivingEntity living){
                        living.heal((float) (d * rate * 0.05 * n));
                    }
                }
				if (D2 > 9) {
					runvolutionWaveRelocate(x, z, entityiterator, 0.625);
				} else if (D2 > 1) {
					runvolutionWaveRelocate(x, z, entityiterator, 0.4);
				}
			}
		}
	}


	private static void runvolutionWaveRelocate(double x, double z, Entity ent, double s) {

		if (ent == null)

			return;

		Vec2 delta = new Vec2((float) (ent.getX() - x), (float) (ent.getZ() - z));

		delta = delta.scale((float) s);

		ent.setDeltaMovement(Vec3.ZERO);

		ent.teleportTo(x + delta.x, ent.getY(), z + delta.y);

		if (ent instanceof ServerPlayer plr) {

			plr.connection.teleport(x + delta.x, ent.getY(), z + delta.y, ent.getYRot(), ent.getXRot());

		}

	}
}
