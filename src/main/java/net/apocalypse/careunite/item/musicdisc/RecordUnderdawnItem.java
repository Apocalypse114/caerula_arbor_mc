
package net.apocalypse.careunite.item.musicdisc;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.item.RecordItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item;
import net.minecraft.resources.ResourceLocation;

public class RecordUnderdawnItem extends RecordItem {
	public RecordUnderdawnItem() {
		super(9, () -> ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:operation_underdawn")), new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 1480);
	}
}