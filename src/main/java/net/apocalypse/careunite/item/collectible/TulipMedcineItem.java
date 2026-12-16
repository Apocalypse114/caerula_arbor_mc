package net.apocalypse.careunite.item.collectible;

import com.susen36.babel.collectible.CollectibleActivation;
import com.susen36.babel.collectible.CollectibleItem;
import com.susen36.babel.collectible.CollectibleTiers;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.core.PlayerRejections;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class TulipMedcineItem extends CollectibleItem {
    public TulipMedcineItem() {
        super(new Properties().stacksTo(64)
                        .food(new FoodProperties.Builder().nutrition(3).saturationMod(2F).alwaysEat().build()),
                60, false, CollectibleTiers.RARE, new Levels(0, 1, 0),
                CollectibleActivation.builder().particle(ParticleTypes.CLOUD, 32).particleYOffset(0.75).particleSpeed(0.15).autoUseOnGain(false).build());
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.EAT;
    }

    @Override
    public void onEffectStarted(ItemStack stack, Level level, Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.eat(level, stack.copy());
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