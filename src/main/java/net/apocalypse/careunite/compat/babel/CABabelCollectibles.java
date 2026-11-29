package net.apocalypse.careunite.compat.babel;

import com.susen36.babel.collectible.CollectibleBuilder;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.item.collectible.HandOfBarrenItem;
import net.apocalypse.careunite.item.collectible.OilAndCreamItem;
import net.apocalypse.careunite.item.collectible.PathfinderFinsItem;
import net.apocalypse.careunite.item.collectible.TulipMedcineItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegistryObject;

public class CABabelCollectibles {
    private static final CollectibleBuilder BUILDER =
            CollectibleBuilder.create(CaerulaArborMod.MODID, FMLJavaModLoadingContext.get().getModEventBus());

    public static final RegistryObject<Item> PATHFINDER_FINS = BUILDER.registerCollectible(
            "pathfinder_fins", PathfinderFinsItem::new);
    public static final RegistryObject<Item> HAND_OF_BARREN = BUILDER.registerCollectible(
            "hand_of_barren", HandOfBarrenItem::new);
    public static final RegistryObject<Item> TULIP_MEDCINE = BUILDER.registerCollectible(
            "tulip_medcine", TulipMedcineItem::new);
    public static final RegistryObject<Item> OIL_AND_CREAM = BUILDER.registerCollectible(
            "oil_and_cream", OilAndCreamItem::new);
}
