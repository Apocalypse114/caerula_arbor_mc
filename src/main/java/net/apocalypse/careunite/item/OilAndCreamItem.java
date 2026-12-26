package net.apocalypse.careunite.item;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.core.PlayerRejections;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class OilAndCreamItem extends Item {
    public OilAndCreamItem() {
        super(new Properties().stacksTo(64)
                .food(new FoodProperties.Builder().nutrition(1)
                        .saturationMod(0F).alwaysEat().build()));
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        super.appendHoverText(pStack, pLevel, pTooltipComponents, pIsAdvanced);
        pTooltipComponents.add(Component.translatable("item.caerula_arbor_reunite.oil_cream.description_0"));
        pTooltipComponents.add(Component.translatable("item.caerula_arbor_reunite.oil_cream.description_1"));
    }

    @Override
    public boolean hasCraftingRemainingItem() {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack itemstack) {
        return new ItemStack(CaerulaArborModItems.EMPTY_CAN.get());
    }

    @Override
    public ItemStack finishUsingItem(ItemStack pStack, Level pLevel, LivingEntity pLivingEntity) {
        onEffectStarted(pLevel, pLivingEntity);
        return super.finishUsingItem(pStack, pLevel, pLivingEntity);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.EAT;
    }

    @Override
    public int getUseDuration(ItemStack pStack) {
        return 30;
    }

    public void onEffectStarted(Level level, LivingEntity player) {
        if (player instanceof ServerPlayer serverPlayer) {
            PlayerRejections.setRandom(serverPlayer, false);
            serverPlayer.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY).ifPresent(data -> {
                data.player_light = Math.max(0.0, data.player_light - 30.0);
                data.syncPlayerVariables(serverPlayer);
            });
            serverPlayer.hurt(level.damageSources().inFire(), 12F);
            serverPlayer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 2));
            serverPlayer.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
            serverPlayer.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 200, 1));
            serverPlayer.addEffect(new MobEffectInstance(MobEffects.HUNGER, 1200, 0));
            serverPlayer.setSecondsOnFire(8);
            ItemEntity stick = new ItemEntity(level, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(), new ItemStack(Items.STICK));
            stick.setPickUpDelay(10);
            level.addFreshEntity(stick);
            Advancement advancement = serverPlayer.server.getAdvancements().getAdvancement(
                    new ResourceLocation(CaerulaArborMod.MODID, "but_i_refuse"));
            if (advancement != null) {
                AdvancementProgress progress = serverPlayer.getAdvancements().getOrStartProgress(advancement);
                if (!progress.isDone()) {
                    for (String criterion : progress.getRemainingCriteria()) {
                        serverPlayer.getAdvancements().award(advancement, criterion);
                    }
                }
            }
        }
    }
}