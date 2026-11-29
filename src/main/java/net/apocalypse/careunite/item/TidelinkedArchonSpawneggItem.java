
package net.apocalypse.careunite.item;

import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;

public class TidelinkedArchonSpawneggItem extends ForgeSpawnEggItem {
	public TidelinkedArchonSpawneggItem() {
		super(CaerulaArborModEntities.TIDELINKED_ARCHON, -1, -1, new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON));
	}
}
