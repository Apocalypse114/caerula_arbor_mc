package net.apocalypse.careunite.item.collectible.cursed;

import com.susen36.babel.collectible.CollectibleActivation;
import com.susen36.babel.collectible.CollectibleItem;
import com.susen36.babel.collectible.CollectibleTiers;
import net.apocalypse.careunite.core.PlayerRejections;
import net.apocalypse.careunite.procedures.ReducePlayerLightsProcedure;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class CaerulaAnimusItem extends CollectibleItem {
    public CaerulaAnimusItem() {
        super(new Properties().stacksTo(1).fireResistant(), 25, false, CollectibleTiers.CURSED,
                new Levels(0, 1, 0), CollectibleActivation.cursed());
    }

    @Override
    public void onEffectStarted(ItemStack stack, Level level, Player player) {
        if (level instanceof ServerLevel) {
            ReducePlayerLightsProcedure.execute(level, player, 50);
            PlayerRejections.setRandom(player, true);
        }
    }
}
