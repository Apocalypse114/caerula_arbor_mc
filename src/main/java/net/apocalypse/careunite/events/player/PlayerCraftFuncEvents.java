package net.apocalypse.careunite.events.player;

import net.apocalypse.careunite.core.EchoRewards;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashSet;
import java.util.Set;

@Mod.EventBusSubscriber
public class PlayerCraftFuncEvents {
	@SubscribeEvent
	public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
		Player entity = event.getEntity();
		double x = entity.getX(), y = entity.getY(), z = entity.getZ();
		Level world = entity.level();

        if (count(event.getInventory()) >= 2) EchoRewards.onCraftOrSmelt(world, x, y, z, entity);
		
		syncNetherseaSword(event);
	}

    private static void syncNetherseaSword(PlayerEvent.ItemCraftedEvent event){
		ItemStack output = event.getCrafting();
        ItemStack sword = ItemStack.EMPTY;
        Container inv = event.getInventory();
        int size = inv.getContainerSize();
        for (int i=0; i<size; i++){
            ItemStack tempItem = inv.getItem(i);
            if(tempItem.is(ItemTags.SWORDS) || tempItem.getItem() instanceof SwordItem){
                sword = tempItem.copy();
                if(i < size-1 && inv.getItem(i+1).is(CaerulaArborModItems.TRAIL_CREAM.get())) break;
                else return;
            }
        }
        if (sword.isEmpty()) return;
        
        CompoundTag _nbtTag = sword.getTag();
        if (_nbtTag != null)
            output.setTag(_nbtTag.copy());
	}

	public static int count(Container container){
        if (container.isEmpty()) return 0;
        Set<Item> itemSet = new HashSet<>();
        for(int i = 0; i < container.getContainerSize();i++){
        	if (container.getItem(i).isEmpty()) continue;
            Item item = container.getItem(i).getItem();
            itemSet.add(item);
        }
        return itemSet.size();
    }
}