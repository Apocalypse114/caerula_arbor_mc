package net.apocalypse.careunite.compat.babel;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class PathfinderFinsPools {
    // Suppresses default constructor, ensuring non-instantiability.
    private PathfinderFinsPools() {
    }

    public static List<RegistryObject<Item>> withoutFins(Collection<RegistryObject<Item>> entries) {
        List<RegistryObject<Item>> eligible = new ArrayList<>(entries);
        //eligible.removeIf(entry -> entry.get() == CABabelCollectibles.PATHFINDER_FINS.get());
        return eligible;
    }
}