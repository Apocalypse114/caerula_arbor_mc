
package net.apocalypse.careunite.item;

import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;
import net.apocalypse.careunite.procedures.IsAlchemistSuitProcedure;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.DistExecutor;

import java.util.List;

public class AlchemyBaseItemItem extends Item {
	public AlchemyBaseItemItem() {
		super(new Item.Properties().stacksTo(64).rarity(Rarity.COMMON).food((new FoodProperties.Builder()).nutrition(2).saturationMod(0f).alwaysEat().build()));
	}

	@Override
	public int getUseDuration(ItemStack itemstack) {
		return 20;
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Level level, List<Component> list, TooltipFlag flag) {
		super.appendHoverText(itemstack, level, list, flag);
		list.add(Component.translatable("item.caerula_arbor_reunite.alchemy_base_item.description_0"));
		if (shouldEat()) list.add(Component.translatable("item.caerula_arbor_reunite.alchemy_base_item.description_1"));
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

	public static boolean shouldEat() {
		return DistExecutor.unsafeRunForDist(() -> ClientWrapper::shouldEatClient, () -> () -> false);
	}

	@OnlyIn(Dist.CLIENT)
	public static class ClientWrapper {
		public static boolean shouldEatClient() {
			return IsAlchemistSuitProcedure.execute(Minecraft.getInstance().player);
		}
	}

	@Override
	public ItemStack finishUsingItem(ItemStack itemstack, Level world, LivingEntity entity) {
		ItemStack retval = super.finishUsingItem(itemstack, world, entity);
        if (entity != null) {
            double amount = ((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) * 0.25;
            if((Entity) entity instanceof LivingEntity living){
                living.heal((float) amount);
            }
            if ((LevelAccessor) world instanceof ServerLevel _level)
                _level.sendParticles(CaerulaArborModParticleTypes.ALCHEMY_PARTICLE.get(), (entity.getX()), (entity.getY() + 0.75), (entity.getZ()), 16, 0.75, 0.75, 0.75, 0.1);
            if ((Entity) entity instanceof Player _player)
                _player.giveExperiencePoints(4);
        }
        return retval;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		super.useOn(context);
        LevelAccessor world = context.getLevel();
        double x = context.getClickedPos().getX();
        double y = context.getClickedPos().getY();
        double z = context.getClickedPos().getZ();
        Direction direction = context.getClickedFace();
        ItemStack itemstack = context.getItemInHand();
        if (direction != null) {
            if (world instanceof ServerLevel _level) {
                Entity entityToSpawn = CaerulaArborModEntities.ALCHEMY_BASE.get().spawn(_level, BlockPos.containing(x + direction.getStepX(), y + direction.getStepY(), z + direction.getStepZ()), MobSpawnType.MOB_SUMMONED);
                if (entityToSpawn != null) {
                    entityToSpawn.setYRot(world.getRandom().nextFloat() * 360F);
                }
            }
            itemstack.shrink(1);
        }
        return InteractionResult.SUCCESS;
	}
}