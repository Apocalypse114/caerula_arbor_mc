package net.apocalypse.careunite.item.collectible.cursed;

import com.susen36.babel.collectible.CollectibleActivation;
import com.susen36.babel.collectible.CollectibleItem;
import com.susen36.babel.collectible.CollectibleTiers;
import net.apocalypse.careunite.procedures.DeductPlayerSanityProcedure;
import net.apocalypse.careunite.procedures.ReducePlayerLightsProcedure;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

public class LuminousCorpseItem extends CollectibleItem.CustomCollectibleItem {
    public LuminousCorpseItem() {
        super(new Properties().stacksTo(1), 60, false, CollectibleTiers.CURSED, new Levels(0, 1, 0),
                CollectibleActivation.builder()
                        .sound(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_MOOD.value(), 2F, 1F)
                        .particle(ParticleTypes.CRIMSON_SPORE, 99).autoUseOnGain(false).build());
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.EAT;
    }

    @Override
    public void onEffectStarted(ItemStack stack, Level world, Player player) {
        if (world instanceof ServerLevel level) {
            player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY(), player.getZ(), 72, 1, 2, 1, 0.1);
            DeductPlayerSanityProcedure.execute(player, 25);
            //player.getCooldowns().addCooldown(this, 200);
        }
    }

    @Override
    public void onPlayerKill(LivingDeathEvent event, Player player, Entity victim, int layer) {
        if (player instanceof ServerPlayer && !event.isCanceled()) {
            double loss = Mth.nextDouble(player.getRandom(), 0.2, 0.3);
            ReducePlayerLightsProcedure.execute(player.level(), player, loss);
        }
    }
}
