package net.apocalypse.careunite.compat.babel;

//import com.susen36.babel.api.collectible.CollectibleRegistration;
import net.apocalypse.careunite.CaerulaArborMod;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class CABabelCollectibles {

    public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, CaerulaArborMod.MODID);


    static {
//        PATHFINDER_FINS = REGISTRY.register("pathfinder_fins", PathfinderFinsItem::new);
//        HAND_OF_BARREN = REGISTRY.register("hand_of_barren", HandOfBarrenItem::new);
//        TULIP_MEDCINE = REGISTRY.register("tulip_medcine", TulipMedicineItem::new);
//        OIL_AND_CREAM = REGISTRY.register("oil_and_cream", OilAndCreamItem::new);
    }

    public static void register(IEventBus modBus) {
//        CollectibleRegistration.register(CaerulaArborMod.MODID, modBus, registrar -> {
//            PATHFINDER_FINS = registrar.registerCollectible("pathfinder_fins", PathfinderFinsItem::new);
//            HAND_OF_BARREN = registrar.registerCollectible("hand_of_barren", HandOfBarrenItem::new);
//            TULIP_MEDCINE = registrar.registerCollectible("tulip_medcine", TulipMedicineItem::new);
//            OIL_AND_CREAM = registrar.registerCollectible("oil_and_cream", OilAndCreamItem::new);
//        });
    }
}