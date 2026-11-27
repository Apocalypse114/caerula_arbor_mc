
package net.apocalypse.careunite.item;

import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.material.Fluids;

public class BucketBonefishItem extends MobBucketItem {
	public BucketBonefishItem() {
		super(CaerulaArborModEntities.BONE_FISH, 
			() -> Fluids.WATER, 
			() -> SoundEvents.BUCKET_EMPTY_FISH,
			new Item.Properties().stacksTo(1).rarity(Rarity.COMMON));
	}
}
