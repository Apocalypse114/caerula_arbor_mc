package net.apocalypse.careunite.item.collectible;

import com.susen36.babel.collectible.CollectibleActivation;
import com.susen36.babel.collectible.CollectibleItem;
import com.susen36.babel.collectible.CollectibleTiers;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.core.PlayerRejections;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class OilAndCreamItem extends CollectibleItem {
    public OilAndCreamItem() {
        super(new Properties().stacksTo(64).food(new FoodProperties.Builder().nutrition(1).saturationMod(0F).alwaysEat().build()),
                32, false, CollectibleTiers.RARE, new Levels(0, 1, 0),
                CollectibleActivation.builder().particle(ParticleTypes.FLAME, 32).autoUseOnGain(false).build());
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
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.EAT;
    }

    @Override
    public void onEffectStarted(ItemStack stack, Level level, Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.eat(level, stack.copy());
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
