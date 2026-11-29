package net.apocalypse.careunite.mixins;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.client.gui.CoinOfTradeScreen;
import net.apocalypse.careunite.network.CoinOfTradeButtonMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public abstract class CoinOfTradeButtonMixin {
    // 1.20.1 原版按钮包只传一个字节，无法携带 Babel 的 1000 + 藏品序号。
    @Inject(method = "handleInventoryButtonClick(II)V", at = @At("HEAD"), cancellable = true)
    private void sendCoinSelection(int containerId, int buttonId, CallbackInfo callback) {
        if (Minecraft.getInstance().screen instanceof CoinOfTradeScreen screen && screen.getMenu().containerId == containerId) {
            CaerulaArborMod.PACKET_HANDLER.sendToServer(new CoinOfTradeButtonMessage(containerId, buttonId));
            callback.cancel();
        }
    }
}
