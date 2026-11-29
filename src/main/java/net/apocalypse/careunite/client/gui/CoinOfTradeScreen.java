package net.apocalypse.careunite.client.gui;

import com.susen36.babel.client.collectible.CollectiblesScreen;
import net.apocalypse.careunite.world.inventory.CoinOfTradeMenu;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.lwjgl.glfw.GLFW;

public class CoinOfTradeScreen extends CollectiblesScreen implements MenuAccess<CoinOfTradeMenu> {
    private final CoinOfTradeMenu menu;

    public CoinOfTradeScreen(CoinOfTradeMenu menu, Inventory inventory, Component title) {
        super(inventory.player, menu.containerId);
        this.menu = menu;
    }

    @Override
    public CoinOfTradeMenu getMenu() {
        return menu;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        boolean handled;
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            onClose();
            handled = true;
        } else {
            handled = super.keyPressed(keyCode, scanCode, modifiers);
        }
        return handled;
    }

    @Override
    public void onClose() {
        if (minecraft.player != null && minecraft.player.containerMenu == menu) {
            minecraft.player.closeContainer();
        } else {
            super.onClose();
        }
    }
}
