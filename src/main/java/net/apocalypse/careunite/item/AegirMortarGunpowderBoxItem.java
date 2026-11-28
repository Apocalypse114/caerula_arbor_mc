
package net.apocalypse.careunite.item;

import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

import java.util.List;

public class AegirMortarGunpowderBoxItem extends Item {
	public AegirMortarGunpowderBoxItem() {
		super(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.UNCOMMON));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Level level, List<Component> list, TooltipFlag flag) {
		super.appendHoverText(itemstack, level, list, flag);
		Entity entity = itemstack.getEntityRepresentation();
        double ggg = 0;
        double ccc = 0;
        String gunpoeder = "";
        String core = "";
        String rev = "";
        ggg = itemstack.getOrCreateTag().getDouble("gunpowder");
        ccc = itemstack.getOrCreateTag().getDouble("core");
        rev = Component.translatable("item.caerula_arbor_reunite.aegir_mortar_gunpowder_box.desc0").getString() + "\n" + Component.translatable("item.caerula_arbor_reunite.aegir_mortar_gunpowder_box.desc1").getString();
        if (ggg > 0) {
            gunpoeder = new ItemStack(Items.GUNPOWDER).getDisplayName().getString() + "+" + (int) ggg;
            rev = rev + "\n" + gunpoeder;
        }
        if (ccc > 0) {
            core = new ItemStack(CaerulaArborModItems.TRAIL_POWDER_CORE.get()).getDisplayName().getString() + "+" + (int) ccc;
            rev = rev + "\n" + core;
        }
        String hoverText = rev;
		if (hoverText != null) {
			for (String line : hoverText.split("\n")) {
				list.add(Component.literal(line));
			}
		}
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player entity, InteractionHand hand) {
		InteractionResultHolder<ItemStack> ar = super.use(world, entity, hand);
        double x = entity.getX();
        double y = entity.getY();
        double z = entity.getZ();
        ItemStack itemstack = ar.getObject();
        double core = 0;
        double gunpowder = 0;
        gunpowder = Math.min(itemstack.getOrCreateTag().getDouble("gunpowder"), 512);
        core = Math.min(itemstack.getOrCreateTag().getDouble("core"), 64);
        for (int index0 = 0; index0 < (int) gunpowder; index0++) {
            if ((LevelAccessor) world instanceof ServerLevel _level) {
                ItemEntity entityToSpawn = new ItemEntity(_level, (x + Mth.nextInt(RandomSource.create(), -2, 2)), y, (z + Mth.nextInt(RandomSource.create(), -2, 2)), new ItemStack(Items.GUNPOWDER));
                entityToSpawn.setPickUpDelay(10);
                _level.addFreshEntity(entityToSpawn);
            }
        }
        for (int index1 = 0; index1 < (int) core; index1++) {
            if ((LevelAccessor) world instanceof ServerLevel _level) {
                ItemEntity entityToSpawn = new ItemEntity(_level, (x + Mth.nextInt(RandomSource.create(), -2, 2)), y, (z + Mth.nextInt(RandomSource.create(), -2, 2)), new ItemStack(CaerulaArborModItems.TRAIL_POWDER_CORE.get()));
                entityToSpawn.setPickUpDelay(10);
                entityToSpawn.setUnlimitedLifetime();
                _level.addFreshEntity(entityToSpawn);
            }
        }
        itemstack.shrink(1);
        return ar;
	}
}
