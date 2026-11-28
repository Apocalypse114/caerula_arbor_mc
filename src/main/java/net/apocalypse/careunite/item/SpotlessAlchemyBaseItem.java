
package net.apocalypse.careunite.item;

import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;
import net.apocalypse.careunite.procedures.IsAlchemistSuitProcedure;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

import java.util.List;

public class SpotlessAlchemyBaseItem extends Item {
	public SpotlessAlchemyBaseItem() {
		super(new Item.Properties().stacksTo(64).rarity(Rarity.UNCOMMON).food((new FoodProperties.Builder()).nutrition(4).saturationMod(0f).alwaysEat().build()));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Level level, List<Component> list, TooltipFlag flag) {
		super.appendHoverText(itemstack, level, list, flag);
		list.add(Component.translatable("item.caerula_arbor_reunite.spotless_alchemy_base.description_0"));
		if (AlchemyBaseItemItem.shouldEat()) list.add(Component.translatable("item.caerula_arbor_reunite.spotless_alchemy_base.description_1"));
		else {
			if (Screen.hasShiftDown()) list.add(Component.translatable("item.caerula_arbor_reunite.alchemy_base_item.note"));
			else list.add(Component.translatable("item.caerula_arbor_reunite.alchemy_base_item.description_2"));
		}
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player entity, InteractionHand hand) {
		if (IsAlchemistSuitProcedure.execute(entity)) return super.use(world, entity, hand);
		return InteractionResultHolder.pass(entity.getItemInHand(hand));
	}

	@Override
	public ItemStack finishUsingItem(ItemStack itemstack, Level world, LivingEntity entity) {
		ItemStack retval = super.finishUsingItem(itemstack, world, entity);
        if (entity != null) {
            if ((Entity) entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_HEALTH_PERCLY.get(), 900, 3, false, false));
            if ((Entity) entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_ATTACK_PERCLY.get(), 900, 3, false, false));
            if ((Entity) entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
                _entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 1200, 7, false, false));
            double amount = ((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) * 0.5;
            if((Entity) entity instanceof LivingEntity living){
                living.heal((float) amount);
            }
            if ((Entity) entity instanceof Player _player)
                _player.giveExperiencePoints(16);
            if ((LevelAccessor) world instanceof ServerLevel _level)
                _level.sendParticles(CaerulaArborModParticleTypes.ALCHEMY_PARTICLE.get(), (entity.getX()), (entity.getY() + 0.9), (entity.getZ()), 32, 0.85, 0.85, 0.85, 0.1);
        }
        return retval;
	}
}
