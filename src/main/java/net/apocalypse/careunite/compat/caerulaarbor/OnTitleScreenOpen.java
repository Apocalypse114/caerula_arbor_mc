package net.apocalypse.careunite.compat.caerulaarbor;

import net.apocalypse.careunite.CaerulaArborMod;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CaerulaArborMod.MODID, value = Dist.CLIENT)
public class OnTitleScreenOpen {
    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        if (!event.isCanceled() && event.getNewScreen() instanceof TitleScreen && WarnScreen.shouldShow()) {
            WarnScreen.thisScreenShown = true;
            event.setNewScreen(new WarnScreen()); // 替换即将打开的屏幕
        }
    }
}
