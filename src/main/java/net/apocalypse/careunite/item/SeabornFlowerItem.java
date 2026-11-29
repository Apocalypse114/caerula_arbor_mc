
package net.apocalypse.careunite.item;

import net.apocalypse.careunite.procedures.DeductPlayerSanityProcedure;
import net.apocalypse.careunite.procedures.GetOceanizeIndexProcedure;
import net.apocalypse.careunite.procedures.RevivesPlayerSanityProcedure;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class SeabornFlowerItem extends Item {
	public SeabornFlowerItem() {
		super(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Level level, List<Component> list, TooltipFlag flag) {
		super.appendHoverText(itemstack, level, list, flag);
		list.add(Component.translatable("item.caerula_arbor_reunite.seaborn_flower.description_0"));
		list.add(Component.translatable("item.caerula_arbor_reunite.seaborn_flower.description_1"));
	}

	@Override
	public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
		super.inventoryTick(itemstack, world, entity, slot, selected);
		if (selected)
			mereHealOneSanity(entity);
		mereHealOneSanity(entity);
	}

	private static void mereHealOneSanity(Entity entity) {
		if (entity == null)
			return;
		if (entity.tickCount % 5 == 0) {
			if (GetOceanizeIndexProcedure.execute(entity) >= 2.5) {
				RevivesPlayerSanityProcedure.execute(entity, 0.05);
			} else {
				DeductPlayerSanityProcedure.execute(entity, 0.05);
			}
		}
	}
}
