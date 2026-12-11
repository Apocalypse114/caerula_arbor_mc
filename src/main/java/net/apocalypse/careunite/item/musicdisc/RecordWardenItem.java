
package net.apocalypse.careunite.item.musicdisc;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.item.RecordItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.resources.ResourceLocation;

public class RecordWardenItem extends RecordItem {
	public RecordWardenItem() {
		super(3, () -> ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:unseen_dream")), new Properties().stacksTo(1).rarity(Rarity.RARE), 2880);
	}
}
