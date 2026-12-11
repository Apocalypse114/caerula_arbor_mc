
package net.apocalypse.careunite.item.musicdisc;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.item.RecordItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.resources.ResourceLocation;

public class RecordWitherItem extends RecordItem {
	public RecordWitherItem() {
		super(6, () -> ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:roaring_silence")), new Properties().stacksTo(1).rarity(Rarity.RARE), 4860);
	}
}
