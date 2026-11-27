
/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.apocalypse.careunite.init;

import net.apocalypse.careunite.client.model.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.api.distmarker.Dist;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = {Dist.CLIENT})
public class CaerulaArborModModels {
	@SubscribeEvent
	public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(BatalionModel.LAYER_LOCATION, BatalionModel::createBodyLayer);
		event.registerLayerDefinition(TombstoneVariantDisplayModel.LAYER_LOCATION, TombstoneVariantDisplayModel::createBodyLayer);
		event.registerLayerDefinition(AnchorFlyModel.LAYER_LOCATION, AnchorFlyModel::createBodyLayer);
		event.registerLayerDefinition(SealeatherChitinArmorModel.LAYER_LOCATION, SealeatherChitinArmorModel::createBodyLayer);
		event.registerLayerDefinition(ChitinTridentThrownModel.LAYER_LOCATION, ChitinTridentThrownModel::createBodyLayer);
		event.registerLayerDefinition(TypheousSignModel.LAYER_LOCATION, TypheousSignModel::createBodyLayer);
		event.registerLayerDefinition(BeaconSignModel.LAYER_LOCATION, BeaconSignModel::createBodyLayer);
		event.registerLayerDefinition(FakebulletModel.LAYER_LOCATION, FakebulletModel::createBodyLayer);
		event.registerLayerDefinition(MonstrosityRocketModel.LAYER_LOCATION, MonstrosityRocketModel::createBodyLayer);
		event.registerLayerDefinition(OceanarrowModel.LAYER_LOCATION, OceanarrowModel::createBodyLayer);
		event.registerLayerDefinition(WitherSlashModel.LAYER_LOCATION, WitherSlashModel::createBodyLayer);
		event.registerLayerDefinition(TrailriteTridentModel.LAYER_LOCATION, TrailriteTridentModel::createBodyLayer);
		event.registerLayerDefinition(BeeStingerModel.LAYER_LOCATION, BeeStingerModel::createBodyLayer);
		event.registerLayerDefinition(InquisitionArmorModel.LAYER_LOCATION, InquisitionArmorModel::createBodyLayer);
		event.registerLayerDefinition(FishbulletModel.LAYER_LOCATION, FishbulletModel::createBodyLayer);
		event.registerLayerDefinition(TombstoneUndertidesModel.LAYER_LOCATION, TombstoneUndertidesModel::createBodyLayer);
		event.registerLayerDefinition(InquisitionSuitModel.LAYER_LOCATION, InquisitionSuitModel::createBodyLayer);
		event.registerLayerDefinition(LargeArrowModel.LAYER_LOCATION, LargeArrowModel::createBodyLayer);
		event.registerLayerDefinition(TombstoneUndertidesSmallModel.LAYER_LOCATION, TombstoneUndertidesSmallModel::createBodyLayer);
		event.registerLayerDefinition(RaidSignModel.LAYER_LOCATION, RaidSignModel::createBodyLayer);
		event.registerLayerDefinition(HighmoreShootModel.LAYER_LOCATION, HighmoreShootModel::createBodyLayer);
		event.registerLayerDefinition(FleeFishModel.LAYER_LOCATION, FleeFishModel::createBodyLayer);
		event.registerLayerDefinition(OceanizedSnifferEggModel.LAYER_LOCATION, OceanizedSnifferEggModel::createBodyLayer);
		event.registerLayerDefinition(MasterAlchemistModel.LAYER_LOCATION, MasterAlchemistModel::createBodyLayer);
		event.registerLayerDefinition(TombstoneStultiferaModel.LAYER_LOCATION, TombstoneStultiferaModel::createBodyLayer);
		event.registerLayerDefinition(TombstoneStultiferaSmallModel.LAYER_LOCATION, TombstoneStultiferaSmallModel::createBodyLayer);
	}
}
