
package net.apocalypse.careunite.item.musicdisc;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.item.RecordItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.resources.ResourceLocation;

public class RecordValerioItem extends RecordItem {
	public RecordValerioItem() {
		super(7, () -> ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:baptised_with_fire")), new Properties().stacksTo(1).rarity(Rarity.RARE), 3660);
	}
}
