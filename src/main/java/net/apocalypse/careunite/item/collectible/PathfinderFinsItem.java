package net.apocalypse.careunite.item.collectible;

import com.susen36.babel.collectible.CollectibleActivation;
import com.susen36.babel.collectible.CollectibleItem;
import com.susen36.babel.collectible.CollectibleTiers;
import net.apocalypse.careunite.core.CaerulaUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class PathfinderFinsItem extends CollectibleItem {
    public PathfinderFinsItem() {
        super(new Properties().stacksTo(1), 25, false, CollectibleTiers.RARE, new Levels(0, 1, 0),
                CollectibleActivation.builder().showOverlay(true).build());
    }

    @Override
    public void onEffectStarted(ItemStack stack, Level level, Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            CaerulaUtil.PlayerData.reviveLights(serverPlayer, 30.0);
        }
    }
}
