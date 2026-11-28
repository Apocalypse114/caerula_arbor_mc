
package net.apocalypse.careunite.client.screens;

import net.apocalypse.careunite.client.EchoIcons;
import net.apocalypse.careunite.core.Echo;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.Minecraft;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.gui.GuiGraphics;

import net.apocalypse.careunite.procedures.IfShowProcedure;

import net.apocalypse.careunite.configuration.CaerulaConfigsConfiguration;

@Mod.EventBusSubscriber({Dist.CLIENT})
public class EchoOnScreenOverlay {


	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void eventHandler(RenderGuiEvent.Pre event) {
		int h = event.getWindow().getGuiScaledHeight();
		Player entity = Minecraft.getInstance().player;
		if (!IfShowProcedure.execute(entity)) return;
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.enableBlend();
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		RenderSystem.setShaderColor(1, 1, 1, 1);
		GuiGraphics gui = event.getGuiGraphics();

		boolean[] visible = new boolean[Echo.BY_ID.size()];
		int count = 0;
		for (int id = 0; id < visible.length; id++) {
			visible[id] = (int) Echo.BY_ID.get(id).duration(entity) != 0;
			if (visible[id]) {
				count++;
			}
		}
		int dy = -getDy(count) + CaerulaConfigsConfiguration.Y_OFFSET_ECHO.get().intValue();
		int dx = CaerulaConfigsConfiguration.X_OFFSET_ECHO.get().intValue();
		for (int id = 0; id < visible.length; id++) {
			if (visible[id]) {
				blitEcho(gui, EchoIcons.get(Echo.BY_ID.get(id)), dx, dy, h);
				dy += 22;
			}
		}

		RenderSystem.depthMask(true);
		RenderSystem.defaultBlendFunc();
		RenderSystem.enableDepthTest();
		RenderSystem.disableBlend();
		RenderSystem.setShaderColor(1, 1, 1, 1);
	}

	public static void blitEcho(GuiGraphics gui, ResourceLocation res, int dx, int dy, int h){
		gui.blit(res, 2 + dx, h / 2 + dy - 9, 0, 0, 18, 18, 18, 18);
	}

	public static int getDy(int n){
		if (n % 2 == 0) return 20 * (n / 2);
		return 20 * (n / 2) + 9;
	}
}