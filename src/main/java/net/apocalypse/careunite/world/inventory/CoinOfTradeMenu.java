package net.apocalypse.careunite.world.inventory;

import com.susen36.babel.menu.CannotMenu;
import net.apocalypse.careunite.init.CaerulaArborModMenus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;

public class CoinOfTradeMenu extends CannotMenu {
    public CoinOfTradeMenu(int id, Inventory inventory) {
        super(id, inventory);
    }

    @Override
    public MenuType<?> getType() {
        return CaerulaArborModMenus.COIN_OF_TRADE.get();
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        boolean exchanged = false;
        if (player instanceof ServerPlayer serverPlayer && serverPlayer.containerMenu == this
                && !player.isSpectator() && stillValid(player) && buttonId >= LOST_AND_FOUND_ID && buttonId != ATTACK_BUTTON_ID) {
            exchanged = super.clickMenuButton(player, buttonId);
            if (exchanged && serverPlayer.containerMenu == this) {
                serverPlayer.closeContainer();
            }
        }
        return exchanged;
    }
}
