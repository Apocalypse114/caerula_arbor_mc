package net.apocalypse.careunite.client;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.core.Echo;
import net.minecraft.resources.ResourceLocation;

import java.util.EnumMap;

public final class EchoIcons {
	private static final EnumMap<Echo, ResourceLocation> ICONS = new EnumMap<>(Echo.class);

	static {
		for (Echo echo : Echo.BY_ID) {
			String texture = echo == Echo.VISSIS ? "vissisitude" : echo.key();
			ICONS.put(echo, new ResourceLocation(CaerulaArborMod.MODID, "textures/screens/echo_" + texture + ".png"));
		}
	}

	private EchoIcons() {
	}

	public static ResourceLocation get(Echo echo) {
		return ICONS.get(echo);
	}
}
