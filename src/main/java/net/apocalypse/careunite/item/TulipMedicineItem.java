package net.apocalypse.careunite.item;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.core.PlayerRejections;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class TulipMedicineItem extends Item {
    public TulipMedicineItem() {
        super(new Properties().stacksTo(64)
                        .food(new FoodProperties.Builder().nutrition(3)
                                .saturationMod(2F).alwaysEat().build()));

    }

    @Override
    public ItemStack finishUsingItem(ItemStack pStack, Level pLevel, LivingEntity pLivingEntity) {
        onEffectStarted(pLivingEntity);
        return super.finishUsingItem(pStack, pLevel, pLivingEntity);
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        super.appendHoverText(pStack, pLevel, pTooltipComponents, pIsAdvanced);
        pTooltipComponents.add(Component.translatable("item.caerula_arbor_reunite.tulip_medicine.description_0"));
        pTooltipComponents.add(Component.translatable("item.caerula_arbor_reunite.tulip_medicine.description_1"));
    }

    @Override
    public int getUseDuration(ItemStack pStack) {
        return 40;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.EAT;
    }

    public void onEffectStarted(LivingEntity player) {
        if (player instanceof ServerPlayer serverPlayer) {
            PlayerRejections.clear(serverPlayer);
            serverPlayer.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 400, 2));
            serverPlayer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 400, 1));
            serverPlayer.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 600, 1));
            serverPlayer.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 600, 2));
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