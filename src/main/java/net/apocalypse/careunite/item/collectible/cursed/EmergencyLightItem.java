package net.apocalypse.careunite.item.collectible.cursed;

import com.susen36.babel.collectible.CollectibleActivation;
import com.susen36.babel.collectible.CollectibleItem;
import com.susen36.babel.collectible.CollectibleTiers;
import com.susen36.babel.collectible.Collectibles;
import com.susen36.babel.item.RoyalFateItem;
import net.apocalypse.careunite.block.EmergencyLightBlock;
import net.apocalypse.careunite.init.CaerulaArborModBlocks;
import net.apocalypse.careunite.procedures.ReducePlayerLightsProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

public class EmergencyLightItem extends CollectibleItem.CustomCollectibleItem {
    public EmergencyLightItem() {
        super(new Properties().stacksTo(1), 25, false, CollectibleTiers.CURSED, new Levels(0, 1, 0),
                CollectibleActivation.builder()
                        .sound(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_MOOD.value(), 2F, 1F)
                        .particle(ParticleTypes.CRIMSON_SPORE, 99).autoUseOnGain(false).build());
    }

    @Override
    protected InteractionResultHolder<ItemStack> onSneakUse(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        CompoundTag tag = stack.getTag();
        boolean previouslyUsed = tag != null && tag.contains("used") && tag.getBoolean("used");
        InteractionResultHolder<ItemStack> result = InteractionResultHolder.pass(stack);
        if (previouslyUsed || Collectibles.isUsed(player, this)) {
            HitResult hit = player.pick(player.getBlockReach(), 1.0F, false);
            if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
                Direction face = blockHit.getDirection();
                BlockPos clicked = blockHit.getBlockPos();
                BlockPos target = clicked.relative(face);
                BlockState light = CaerulaArborModBlocks.EMERGENCY_LIGHT.get().defaultBlockState();
                if (light.canSurvive(level, target) && level.getBlockState(target).canBeReplaced()) {
                    if (!level.isClientSide) {
                        boolean waterlogged = level.getFluidState(target).createLegacyBlock().is(Blocks.WATER);
                        level.setBlock(target, light.setValue(EmergencyLightBlock.WATERLOGGED, waterlogged)
                                .setValue(EmergencyLightBlock.BLOCKSTATE, face == Direction.DOWN ? 2 : 1), 3);
                        level.playSound(null, clicked, SoundEvents.LANTERN_PLACE, SoundSource.NEUTRAL, 1, 1);
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                    }
                    result = InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
                }
            }
        }
        return result;
    }

    @Override
    public void onPlayerKill(LivingDeathEvent event, Player player, Entity victim, int layer) {
        if (player instanceof ServerPlayer && !event.isCanceled()) {
            double loss = Mth.nextDouble(player.getRandom(), 0.1, 0.2);
            ReducePlayerLightsProcedure.execute(player.level(), player, loss);
        }
    }
}