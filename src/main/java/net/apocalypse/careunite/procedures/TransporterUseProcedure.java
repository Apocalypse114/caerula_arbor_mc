package net.apocalypse.careunite.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

@Mod.EventBusSubscriber
public class TransporterUseProcedure {

    @SubscribeEvent
	public static void onRightClickEntity(PlayerInteractEvent.EntityInteract event) {
		return;
//		ItemStack item = event.getItemStack();
//        InteractionHand hand = event.getHand();
//        Player player = event.getEntity();
//        Entity entity = event.getTarget();
//        if(entity == null) return;
//        if(player == null) return;
//        if(hand == InteractionHand.MAIN_HAND) {
//            if (event.getSide() == LogicalSide.CLIENT) return;
//            if (entity instanceof LivingEntity living && item.is(CaerulaArborModItems.PERSONNEL_TRANSPORTER.get())) {
//                //interact(item, player, living, hand);
//            }
//        }
	}

}
