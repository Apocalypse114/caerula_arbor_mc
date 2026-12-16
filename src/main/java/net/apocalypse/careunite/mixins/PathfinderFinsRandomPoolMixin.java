package net.apocalypse.careunite.mixins;

import com.susen36.babel.collectible.Collectibles;
import com.susen36.babel.entity.CannotEntity;
import com.susen36.babel.item.AncientTreeFruitItem;
import com.susen36.babel.loot.CollectibleLootModifier;
import net.apocalypse.careunite.compat.babel.PathfinderFinsPools;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(value = {CannotEntity.class, AncientTreeFruitItem.class, CollectibleLootModifier.class}, remap = false)
public abstract class PathfinderFinsRandomPoolMixin {
    // 只过滤抽取候选，不改 Babel 的藏品目录、存档和创造栏。
//    @Redirect(method = "*", at = @At(value = "INVOKE", target = "Lcom/susen36/babel/collectible/Collectibles;getCollectibleItems()Ljava/util/List;"), require = 1)
//    private List<RegistryObject<Item>> excludeFinsFromRandomOffers() {
//        return PathfinderFinsPools.withoutFins(Collectibles.getCollectibleItems());
//    }
}