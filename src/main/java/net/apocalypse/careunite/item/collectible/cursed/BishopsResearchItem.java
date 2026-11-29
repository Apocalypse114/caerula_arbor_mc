package net.apocalypse.careunite.item.collectible.cursed;

import com.susen36.babel.collectible.CollectibleActivation;
import com.susen36.babel.collectible.CollectibleItem;
import com.susen36.babel.collectible.CollectibleTiers;
import net.apocalypse.careunite.procedures.ReducePlayerLightsProcedure;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

public class BishopsResearchItem extends CollectibleItem.CustomCollectibleItem {
    public BishopsResearchItem() {
        super(new Properties().stacksTo(1), 25, false, CollectibleTiers.CURSED, new Levels(0, 1, 0),
                CollectibleActivation.cursed());
    }

    @Override
    public void onPlayerKill(LivingDeathEvent event, Player player, Entity victim, int layer) {
        if (player instanceof ServerPlayer && !event.isCanceled()) {
            double loss = Mth.nextDouble(player.getRandom(), 0.3, 0.5);
            ReducePlayerLightsProcedure.execute(player.level(), player, loss);
        }
    }
}
