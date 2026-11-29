
package net.apocalypse.careunite.item;

import net.apocalypse.careunite.core.Echo;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

public class EchoStarterCreativeItem extends Item {
	public EchoStarterCreativeItem() {
		super(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player entity, InteractionHand hand) {
		InteractionResultHolder<ItemStack> ar = super.use(world, entity, hand);
        if (entity != null) {
            if (entity.isShiftKeyDown()) {
                for (int index0 = 0; index0 < Echo.BY_ID.size(); index0++) {
                    Echo.setDuration(entity, index0, -1);
                }
            } else {
                for (int index1 = 0; index1 < Echo.BY_ID.size(); index1++) {
                    Echo.setDuration(entity, index1, 4800);
                }
            }
        }
        return ar;
	}
}
