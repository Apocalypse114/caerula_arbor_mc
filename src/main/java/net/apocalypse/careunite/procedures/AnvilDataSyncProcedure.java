package net.apocalypse.careunite.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.AnvilRepairEvent;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

import net.apocalypse.careunite.init.CaerulaArborModItems;

@Mod.EventBusSubscriber
public class AnvilDataSyncProcedure {
	@SubscribeEvent
	public static void onItemTakenFromAnvil(AnvilRepairEvent event) {
		execute(event.getLeft(), event.getOutput(), event.getRight());
	}

    private static void execute(ItemStack leftItem, ItemStack output, ItemStack rightItem) {
		if (rightItem.getItem() == CaerulaArborModItems.KNIGHT_CORPSE.get() && leftItem.getItem() == Items.IRON_SWORD) {
            CompoundTag _nbtTag = leftItem.getTag();
            if (_nbtTag != null)
                output.setTag(_nbtTag.copy());
        }
	}
}
