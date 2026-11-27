package net.apocalypse.careunite.compat.caerulaarbor;

import net.apocalypse.careunite.configuration.CaerulaConfigsConfiguration;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.fml.ModList;

public class WarnScreen extends Screen {
    public static boolean thisScreenShown = false;

    public static boolean shouldShow(){
        return !thisScreenShown && CaerulaConfigsConfiguration.COMPATIBILITY.get() && isModLoaded();
    }

    private static boolean isModLoaded(){
        return ModList.get().isLoaded("caerula_arbor");
    }

    public WarnScreen() {
        super(Component.translatable("screen.ca_reunite.title"));
    }

    @Override
    protected void init() {
        super.init();

        this.addRenderableWidget(Button.builder(Component.translatable("screen.ca_reunite.ok"), (button) -> {
            Minecraft.getInstance().setScreen(new TitleScreen());
        }).bounds(this.width / 2 - 50, 170, 100, 20).build());

        this.addRenderableWidget(Button.builder(Component.translatable("screen.ca_reunite.ok_no_show"), (button) -> {
            Minecraft.getInstance().setScreen(new TitleScreen());
            CaerulaConfigsConfiguration.COMPATIBILITY.set(false);
            CaerulaConfigsConfiguration.SPEC.save();
        }).bounds(this.width / 2 - 60, 200, 120, 20).build());
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // 绘制背景和警告文字
        this.renderBackground(guiGraphics);
        int w = guiGraphics.guiWidth();
        guiGraphics.drawCenteredString(
                Minecraft.getInstance().font,
                Component.translatable("screen.ca_reunite.title").withStyle(ChatFormatting.BOLD)
                        .withStyle(ChatFormatting.RED),
                w / 2, 32, 0xffffff);
        int y = 54, gap = 16;
        guiGraphics.drawString(Minecraft.getInstance().font,
                Component.translatable("screen.ca_reunite.desc_1"),
                20, y, 0xffffff);
        y += gap;
        guiGraphics.drawString(Minecraft.getInstance().font,
                Component.translatable("screen.ca_reunite.desc_2"),
                20, y, 0xffffff);
        y += gap;
        guiGraphics.drawString(Minecraft.getInstance().font,
                Component.translatable("screen.ca_reunite.desc_3"),
                20, y, 0xffffff);
        y += gap;
        guiGraphics.drawString(Minecraft.getInstance().font,
                Component.translatable("screen.ca_reunite.desc_4"),
                20, y, 0xffffff);
        y += gap;
        guiGraphics.drawString(Minecraft.getInstance().font,
                Component.translatable("screen.ca_reunite.desc_5"),
                20, y, 0xffffff);
        y += gap;
        guiGraphics.drawString(Minecraft.getInstance().font,
                Component.translatable("screen.ca_reunite.desc_6"),
                20, y, 0xffffff);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }
}
