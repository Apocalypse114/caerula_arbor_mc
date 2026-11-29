package net.apocalypse.careunite.item.collectible;

import com.susen36.babel.collectible.CollectibleActivation;
import com.susen36.babel.collectible.CollectibleItem;
import com.susen36.babel.collectible.CollectibleTiers;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.CriticalHitEvent;

public class HandOfBarrenItem extends CollectibleItem.CustomCollectibleItem {
    public HandOfBarrenItem() {
        super((new Item.Properties()).stacksTo(1),
                25, false,
                CollectibleTiers.ADVANCED,
                new CollectibleItem.Levels(0, 1, 0),
                CollectibleActivation
                        .builder()
                        .sound(SoundEvents.PLAYER_LEVELUP, 2.0F, 1.0F)
                        .particle(ParticleTypes.CLOUD, 72).showOverlay(true).build());
    }

    @Override
    public void onCriticalHit(CriticalHitEvent event, Player sourceentity, int layer) {
        if (event.isVanillaCritical()) {
            ItemStack item_temp = sourceentity.getMainHandItem();
            if (item_temp.getItem() instanceof AxeItem || item_temp.is(ItemTags.AXES)) {
                if (sourceentity.hasEffect(CaerulaArborModMobEffects.BUTCHERS_POWER.get())) {
                    MobEffectInstance effectInstance = sourceentity.getEffect(CaerulaArborModMobEffects.BUTCHERS_POWER.get());
                    int lvl = effectInstance == null ? 0 : effectInstance.getAmplifier();
                    if (lvl < 7) {
                        sourceentity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.BUTCHERS_POWER.get(),
                                160,
                                lvl + 1,
                                false, false));
                    } else {
                        sourceentity.addEffect(
                                new MobEffectInstance(CaerulaArborModMobEffects.BUTCHERS_POWER.get(),
                                        160, 7, false, false));
                    }
                } else {
                    sourceentity.addEffect(
                            new MobEffectInstance(CaerulaArborModMobEffects.BUTCHERS_POWER.get(),
                                    160, 0, false, false));
                }
            }
        }
    }
}
