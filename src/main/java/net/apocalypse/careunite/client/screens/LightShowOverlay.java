
package net.apocalypse.careunite.client.screens;

import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.Minecraft;

import net.apocalypse.careunite.procedures.LightIsWavingProcedure;
import net.apocalypse.careunite.procedures.LightIsDimProcedure;
import net.apocalypse.careunite.procedures.LightIsCeasedProcedure;
import net.apocalypse.careunite.procedures.LightIsBrightProcedure;
import net.apocalypse.careunite.procedures.IfShowProcedure;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.platform.GlStateManager;

import net.apocalypse.careunite.configuration.CaerulaConfigsConfiguration;
import net.minecraft.client.gui.Font;

@Mod.EventBusSubscriber({Dist.CLIENT})
public class LightShowOverlay {
	public static final ResourceLocation EXTINGUISH = new ResourceLocation("caerula_arbor_reunite:textures/screens/light_extinguish.png");
	public static final ResourceLocation DIM = new ResourceLocation("caerula_arbor_reunite:textures/screens/light_dim.png");
	public static final ResourceLocation WAVING = new ResourceLocation("caerula_arbor_reunite:textures/screens/light_waving.png");
	public static final ResourceLocation BRIGHT = new ResourceLocation("caerula_arbor_reunite:textures/screens/light.png");

	public static final ResourceLocation LIFE_POINT = new ResourceLocation("caerula_arbor_reunite:textures/screens/target_health.png");
	public static final ResourceLocation SHIELD_POINT = new ResourceLocation("caerula_arbor_reunite:textures/screens/target_shield.png");

	public static final ResourceLocation NEAT = new ResourceLocation("caerula_arbor_reunite:textures/screens/lights_neat.png");

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void eventHandler(RenderGuiEvent.Pre event) {
		int w = event.getWindow().getGuiScaledWidth();
		int h = event.getWindow().getGuiScaledHeight();
		Level world = null;
		double x = 0;
		double y = 0;
		double z = 0;
		Player entity = Minecraft.getInstance().player;
		if (entity.isSpectator()) return; 
		if (entity != null) {
			world = entity.level();
			x = entity.getX();
			y = entity.getY();
			z = entity.getZ();
		}
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.enableBlend();
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
		RenderSystem.setShaderColor(1, 1, 1, 1);
		if (IfShowProcedure.execute(entity)) {
			boolean isNeat = CaerulaConfigsConfiguration.LIGHTS_NEAT_STYLE.get();
			int lightDx = CaerulaConfigsConfiguration.X_OFFSET_LIGHT.get().intValue();
			int lightDy = CaerulaConfigsConfiguration.Y_OFFSET_LIGHT.get().intValue();
			Font mcFont = Minecraft.getInstance().font;
			if (LightIsCeasedProcedure.execute(entity)) {
				if (isNeat){
					event.getGuiGraphics().blit(NEAT,
					w / 2 - 9 + lightDx, 2 + lightDy, 18, 0, 6, 13, 24, 13);
				} else {
					event.getGuiGraphics().blit(EXTINGUISH,
					w / 2 - 32 + lightDx, lightDy, 0, 0, 64, 32, 64, 32);
				}
			}
			if (LightIsDimProcedure.execute(entity)) {
				if (isNeat){
					event.getGuiGraphics().blit(NEAT,
					w / 2 - 9 + lightDx, 2 + lightDy, 12, 0, 6, 13, 24, 13);
				} else {
					event.getGuiGraphics().blit(DIM, 
					w / 2 - 32 + lightDx, lightDy, 0, 0, 64, 32, 64, 32);
				}
			}
			if (LightIsWavingProcedure.execute(entity)) {
				if (isNeat) {
					event.getGuiGraphics().blit(NEAT,
					w / 2 - 9 + lightDx, 2 + lightDy, 6, 0, 6, 13, 24, 13);
				} else {
					event.getGuiGraphics().blit(WAVING, 
					w / 2 + -32 + lightDx, lightDy, 0, 0, 64, 32, 64, 32);
				}
			}
			if (LightIsBrightProcedure.execute(entity)) {
				if (isNeat) {
					event.getGuiGraphics().blit(NEAT,
					w / 2 - 9 + lightDx, 2 + lightDy, 0, 0, 6, 13, 24, 13);
				} else {
					event.getGuiGraphics().blit(BRIGHT,
					w / 2 + -32 + lightDx, lightDy, 0, 0, 64, 32, 64, 32);
				}
			}

            String light = "";
            if (entity != null) {
                light = "" + Math.round((entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).player_light);
            }
            if (isNeat) {
				event.getGuiGraphics().drawString(mcFont,
						light, w / 2 - 1 + lightDx, 7 + lightDy, -13421773, false);
				event.getGuiGraphics().drawString(Minecraft.getInstance().font,
						light, w / 2 - 2 + lightDx, 7 + lightDy, -1, false);
			} else {
				event.getGuiGraphics().drawString(mcFont,
						light, w / 2 - 5 + lightDx, 26 + lightDy, -13421773, false);
				event.getGuiGraphics().drawString(mcFont,
						light, w / 2 - 6 + lightDx, 26 + lightDy, -1, false);
			}
		}
		RenderSystem.depthMask(true);
		RenderSystem.defaultBlendFunc();
		RenderSystem.enableDepthTest();
		RenderSystem.disableBlend();
		RenderSystem.setShaderColor(1, 1, 1, 1);
	}

	private static int rainbow(int t, int C1, int C2){
		return C2 + (int) ((C1 - C2) * circle(t * 3, 200) * 0.005f);
	}

	private static int circle(int t, int c){
		t %= 2 * c;
		return t < c ? t : 2 * c - t;
	}
}
