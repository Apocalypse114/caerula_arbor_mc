
package net.apocalypse.careunite.item.musicdisc;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.item.RecordItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.resources.ResourceLocation;

public class RecordStultiferaItem extends RecordItem {
	public RecordStultiferaItem() {
		super(4, () -> ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:stultifera")), new Properties().stacksTo(1).rarity(Rarity.RARE), 3940);
	}
}
