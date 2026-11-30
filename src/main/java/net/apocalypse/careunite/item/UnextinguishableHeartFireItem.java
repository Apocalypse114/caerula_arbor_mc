
package net.apocalypse.careunite.item;

import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item;

public class UnextinguishableHeartFireItem extends Item {
	public UnextinguishableHeartFireItem() {
		super(new Properties().stacksTo(64).rarity(Rarity.UNCOMMON));
	}
}
