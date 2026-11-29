package net.apocalypse.careunite.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.AbstractSchoolingFish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class PathfinderFinsEntity extends AbstractSchoolingFish implements GeoEntity {
	private static final RawAnimation SWIM = RawAnimation.begin().thenLoop("animation.pathfinder_fins.swim");
	private static final RawAnimation LAND_FLOP = RawAnimation.begin().thenLoop("animation.pathfinder_fins.land_flop");
	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);

	public PathfinderFinsEntity(EntityType<? extends PathfinderFinsEntity> type, Level level) {
		super(type, level);
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		// The vanilla pickup path discards the fish even if the bucket stack is empty.
		return player.getItemInHand(hand).is(Items.WATER_BUCKET) ? InteractionResult.FAIL : super.mobInteract(player, hand);
	}

	@Override
	public ItemStack getBucketItemStack() {
		return ItemStack.EMPTY;
	}

	@Override
	protected SoundEvent getFlopSound() {
		return SoundEvents.COD_FLOP;
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<PathfinderFinsEntity>(this, "swim", 0,
				state -> state.setAndContinue(isInWaterOrBubble() ? SWIM : LAND_FLOP))
				.setAnimationSpeedHandler(fish -> fish.isInWaterOrBubble() ? 1.25D : 1.0D));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return animationCache;
	}
}
