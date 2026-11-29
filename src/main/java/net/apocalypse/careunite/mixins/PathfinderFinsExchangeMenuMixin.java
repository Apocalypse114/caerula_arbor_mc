package net.apocalypse.careunite.mixins;

import com.susen36.babel.menu.CannotMenu;
import net.apocalypse.careunite.compat.babel.PathfinderFinsPools;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collection;
import java.util.Map;

@Mixin(value = CannotMenu.class, remap = false)
public abstract class PathfinderFinsExchangeMenuMixin {
    @Redirect(method = "lostAndFoundExchange", at = @At(value = "INVOKE", target = "Ljava/util/Map;values()Ljava/util/Collection;"), require = 1)
    private Collection<RegistryObject<Item>> excludeFinsFromExchange(Map<ResourceLocation, RegistryObject<Item>> registry) {
        return PathfinderFinsPools.withoutFins(registry.values());
    }
}
