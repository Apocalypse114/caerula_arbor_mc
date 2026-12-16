package net.apocalypse.careunite.compat.babel;

import com.susen36.babel.api.collectible.CollectibleRegistration;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.item.collectible.HandOfBarrenItem;
import net.apocalypse.careunite.item.collectible.OilAndCreamItem;
import net.apocalypse.careunite.item.collectible.PathfinderFinsItem;
import net.apocalypse.careunite.item.collectible.TulipMedcineItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class CABabelCollectibles {
    public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, CaerulaArborMod.MODID);



    public static RegistryObject<Item> PATHFINDER_FINS;
    public static RegistryObject<Item> HAND_OF_BARREN;
    public static RegistryObject<Item> TULIP_MEDCINE;
    public static RegistryObject<Item> OIL_AND_CREAM;

//    public static RegistryObject<Item> PATHFINDER_FINS = REGISTRY.register("pathfinder_fins", PathfinderFinsItem::new);
//    public static RegistryObject<Item> HAND_OF_BARREN = REGISTRY.register("hand_of_barren", HandOfBarrenItem::new);
//    public static RegistryObject<Item> TULIP_MEDCINE = REGISTRY.register("tulip_medcine", TulipMedcineItem::new);
//    public static RegistryObject<Item> OIL_AND_CREAM = REGISTRY.register("oil_and_cream", OilAndCreamItem::new);

    //TODO也许是需要优化的藏品注册方式
    public static void register(IEventBus modBus) {
        CollectibleRegistration.register(CaerulaArborMod.MODID, modBus, registrar -> {
            PATHFINDER_FINS = registrar.registerCollectible("pathfinder_fins", PathfinderFinsItem::new);
            HAND_OF_BARREN = registrar.registerCollectible("hand_of_barren", HandOfBarrenItem::new);
            TULIP_MEDCINE = registrar.registerCollectible("tulip_medcine", TulipMedcineItem::new);
            OIL_AND_CREAM = registrar.registerCollectible("oil_and_cream", OilAndCreamItem::new);
        });
    }
}