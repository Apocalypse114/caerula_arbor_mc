
package net.apocalypse.careunite.item.musicdisc;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.item.RecordItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.resources.ResourceLocation;

public class RecordEnderinaItem extends RecordItem {
	public RecordEnderinaItem() {
		super(8, () -> ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:ending_preamble")), new Properties().stacksTo(1).rarity(Rarity.RARE), 3060);
	}
}
