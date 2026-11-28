
package net.apocalypse.careunite.client.screens;

import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.procedures.IsFilledwithPersonnelProcedure;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.Minecraft;

@Mod.EventBusSubscriber({Dist.CLIENT})
public class EntityTransporterDisplayerOverlay {
	@SubscribeEvent(priority = EventPriority.NORMAL)
	public static void eventHandler(RenderGuiEvent.Pre event) {
		int w = event.getWindow().getGuiScaledWidth();
		int h = event.getWindow().getGuiScaledHeight();
		Player entity = Minecraft.getInstance().player;
        boolean result1 = false;
        if (entity != null) {
            ItemStack item = ItemStack.EMPTY;
            item = ((Entity) entity instanceof LivingEntity _livEnt1 ? _livEnt1.getMainHandItem() : ItemStack.EMPTY).copy();
            if (item.getItem() == CaerulaArborModItems.PERSONNEL_TRANSPORTER.get()) {
                result1 = IsFilledwithPersonnelProcedure.execute(item);
            }
        }
        if (result1) {
            Entity result;
            String emptyNameHolder = "apocata";
            ItemStack transp = ItemStack.EMPTY;
            String name = "";
            transp = ((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).copy();
            if (IsFilledwithPersonnelProcedure.execute(transp)) {
                name = transp.getOrCreateTag().getString("name");
                if (name.isEmpty() || name.equals(emptyNameHolder)) {
                    result = entity;
                } else {
                    ResourceLocation location = new ResourceLocation(name);
                    EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(location);
                    if (type == null) {
                        result = entity;
                    } else {
                        result = type.create(entity.level());
                    }
                }
            } else {
                result = entity;
            }
            if (result instanceof LivingEntity livingEntity) {
				InventoryScreen.renderEntityInInventoryFollowsAngle(event.getGuiGraphics(), w - 134, h - 22, 30, 1.1f, 0, livingEntity);
			}
		}
	}
}
