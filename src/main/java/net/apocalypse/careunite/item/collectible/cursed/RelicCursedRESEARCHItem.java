
package net.apocalypse.careunite.item.collectible.cursed;

import net.apocalypse.careunite.core.CaerulaUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class RelicCursedRESEARCHItem extends Item {
	public RelicCursedRESEARCHItem() {
		super(new Item.Properties().stacksTo(1).rarity(CaerulaUtil.RelicRarity.CURSED));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Level level, List<Component> list, TooltipFlag flag) {
		super.appendHoverText(itemstack, level, list, flag);
		Entity entity = itemstack.getEntityRepresentation();
        String hoverText;
        String first_two = "";
        String locId = "";
        locId = itemstack.getDescriptionId();
        first_two = Component.translatable((locId + ".description_0")).getString() + "\n" + Component.translatable((locId + ".description_1")).getString();
        if (itemstack.getOrCreateTag().getBoolean("used")) {
            hoverText = first_two + "\n" + Component.translatable("item.caerula_arbor_reunite.cursed.used").getString();
        } else {
            hoverText = first_two;
        }
        if (hoverText != null) {
			for (String line : hoverText.split("\n")) {
				list.add(Component.literal(line));
			}
		}
	}
}
