package net.apocalypse.careunite.events;

import net.apocalypse.careunite.CaerulaArborMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;
import org.jetbrains.annotations.NotNull;

@Mod.EventBusSubscriber(modid = CaerulaArborMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class RedirectMappings {
    public static final String CA = "caerula_arbor_reunite";
    @SubscribeEvent
    public static void onMappingMiss(MissingMappingsEvent event){
        event.getMappings(Registries.BLOCK, CA).forEach(
                mapping -> mapping.remap(ForgeRegistries.BLOCKS.getValue(newMap(mapping.getKey())))
        );
        event.getMappings(Registries.ENTITY_TYPE, CA).forEach(
                mapping -> mapping.remap(ForgeRegistries.ENTITY_TYPES.getValue(newMap(mapping.getKey())))
        );
        event.getMappings(Registries.ITEM, CA).forEach(
                mapping -> mapping.remap(ForgeRegistries.ITEMS.getValue(newMap(mapping.getKey())))
        );
    }

    private static ResourceLocation newMap(@NotNull ResourceLocation oldMap){
        return new ResourceLocation(CaerulaArborMod.MODID, oldMap.getPath());
    }
}
