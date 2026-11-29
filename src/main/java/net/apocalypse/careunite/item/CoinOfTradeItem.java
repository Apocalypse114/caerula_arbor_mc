package net.apocalypse.careunite.item;

import net.apocalypse.careunite.world.inventory.CoinOfTradeMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import java.util.List;

public class CoinOfTradeItem extends Item {
    public CoinOfTradeItem() {
        super(new Properties().stacksTo(64).rarity(Rarity.RARE));
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 30;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable(getDescriptionId() + ".description_0"));
        tooltip.add(Component.translatable(getDescriptionId() + ".description_1"));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            SimpleMenuProvider provider = new SimpleMenuProvider((id, inventory, owner) -> new CoinOfTradeMenu(id, inventory),
                    Component.translatable("gui.babel.cannot.gem"));
            boolean opened = player.openMenu(provider).isPresent();
            if (opened && !player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return stack;
    }
}
