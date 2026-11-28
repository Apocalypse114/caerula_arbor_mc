
package net.apocalypse.careunite.item;

import net.apocalypse.careunite.init.CaerulaArborModAttributes;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.procedures.RevivesPlayerLightsProcedure;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.network.chat.Component;

import java.util.List;

public class MizukiBiscuitItem extends Item {
	public MizukiBiscuitItem() {
		super(new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON).food((new FoodProperties.Builder()).nutrition(6).saturationMod(0.3f).alwaysEat().build()));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Level level, List<Component> list, TooltipFlag flag) {
		super.appendHoverText(itemstack, level, list, flag);
		list.add(Component.translatable("item.caerula_arbor_reunite.mizuki_biscuit.description_0"));
		list.add(Component.translatable("item.caerula_arbor_reunite.mizuki_biscuit.description_1"));
	}

	@Override
	public ItemStack finishUsingItem(ItemStack itemstack, Level world, LivingEntity entity) {
		ItemStack retval = super.finishUsingItem(itemstack, world, entity);
		double x = entity.getX();
		double y = entity.getY();
		double z = entity.getZ();
        if (entity != null) {
            if ((Entity) entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_DEF_TINY.get(), 640, 15, false, false));
            RevivesPlayerLightsProcedure.execute(entity, 10);
            if (Math.random() < 0.5) {
                if ((Entity) entity instanceof LivingEntity _livingEntity2 && _livingEntity2.getAttributes().hasAttribute(CaerulaArborModAttributes.LAYERED_BARRIER.get()))
                    _livingEntity2.getAttribute(CaerulaArborModAttributes.LAYERED_BARRIER.get())
                            .setBaseValue(Math.max(1,
                                    (Entity) entity instanceof LivingEntity _livingEntity1 && _livingEntity1.getAttributes().hasAttribute(CaerulaArborModAttributes.LAYERED_BARRIER.get())
                                            ? _livingEntity1.getAttribute(CaerulaArborModAttributes.LAYERED_BARRIER.get()).getBaseValue()
                                            : 0));
            }
        }
        return retval;
	}
}
