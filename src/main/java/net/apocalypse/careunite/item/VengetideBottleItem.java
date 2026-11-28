
package net.apocalypse.careunite.item;

import net.apocalypse.careunite.entity.RaidSignEntity;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionHand;
import net.minecraft.network.chat.Component;

import net.apocalypse.careunite.core.CaerulaUtil;

import net.minecraft.world.level.LevelAccessor;

import java.util.List;

public class VengetideBottleItem extends Item {
	public VengetideBottleItem() {
		super(new Item.Properties().stacksTo(4).rarity(CaerulaUtil.RelicRarity.CURSED));
	}

	@Override
	public UseAnim getUseAnimation(ItemStack itemstack) {
		return UseAnim.DRINK;
	}

	@Override
	public int getUseDuration(ItemStack itemstack) {
		return 32;
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Level level, List<Component> list, TooltipFlag flag) {
		super.appendHoverText(itemstack, level, list, flag);
		list.add(Component.translatable("item.caerula_arbor_reunite.vengetide_bottle.description_0"));
		list.add(Component.translatable("item.caerula_arbor_reunite.vengetide_bottle.description_1"));
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player entity, InteractionHand hand) {
		InteractionResultHolder<ItemStack> ar = super.use(world, entity, hand);
		entity.startUsingItem(hand);
		return ar;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack itemstack, Level world, LivingEntity entity) {
		ItemStack retval = super.finishUsingItem(itemstack, world, entity);
		double x = entity.getX();
		double y = entity.getY();
		double z = entity.getZ();
        if (entity != null) {
            if ((LevelAccessor) world instanceof ServerLevel _level) {
                Entity entityToSpawn = CaerulaArborModEntities.RAID_SIGN.get().spawn(_level, entity.blockPosition(), MobSpawnType.MOB_SUMMONED);
                if (entityToSpawn instanceof RaidSignEntity _datEntSetL &&
                        (_level.isVillage(entity.blockPosition()) || itemstack.getDisplayName().getString().contains("hard"))) {
                    _datEntSetL.getEntityData().set(RaidSignEntity.DATA_IS_HARD, true);
                }
                if (entityToSpawn != null) entityToSpawn.setPos(entity.position());
            }
            itemstack.shrink(1);
        }
        return retval;
	}
}
