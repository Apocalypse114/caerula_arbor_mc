package net.apocalypse.careunite.compat.babel;

import com.susen36.babel.collectible.CollectibleBuilder;
import com.susen36.babel.init.BabelCollectible;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.item.collectible.HandOfBarrenItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegistryObject;

public class CABabelCollectibles {
    private static final CollectibleBuilder BUILDER =
            CollectibleBuilder.create(CaerulaArborMod.MODID, FMLJavaModLoadingContext.get().getModEventBus());

    public static final RegistryObject<Item> HAND_OF_BARREN = BUILDER.registerCollectible(
            "hand_of_barren", HandOfBarrenItem::new);
}
