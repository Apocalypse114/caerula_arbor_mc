
package net.apocalypse.careunite.item;

import com.susen36.babel.util.EPUtils;
import net.apocalypse.careunite.entity.SaintValerioEntity;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.init.CaerulaArborModSounds;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import java.util.List;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import java.util.function.Consumer;

import net.minecraft.world.InteractionResult;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import java.util.UUID;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ValerioSwordItem extends SwordItem {
	public ValerioSwordItem() {
		super(new Tier() {
			public int getUses() {
				return 972;
			}

			public float getSpeed() {
				return 3f;
			}

			public float getAttackDamageBonus() {
				return 7f;
			}

			public int getLevel() {
				return 2;
			}

			public int getEnchantmentValue() {
				return 17;
			}

			public Ingredient getRepairIngredient() {
				return Ingredient.of(new ItemStack(Items.IRON_INGOT));
			}
		}, 3, -1.8f, new Properties().rarity(Rarity.UNCOMMON));
	}

	public static final String TAG_CHARGE = "charge_type";
	public static final String TAG_AMOUNT = "charge_amount";

	@Override
	public boolean hurtEnemy(ItemStack itemstack, LivingEntity entity, LivingEntity sourceentity) {
		int t = getChargeType(itemstack);
		if (t > 0 && sourceentity instanceof Player player){
			boolean incold = player.getCooldowns().isOnCooldown(this);
			int a = getChargeAmount(itemstack);
			if (t == 1){
				EPUtils.causeBurnInjury(entity, 2);
				
			}else if (t == 2){
				EPUtils.causeBurnInjury(entity, 3);
				if (entity.isDeadOrDying() && !incold){
					SaintValerioEntity.deployInquisitionFire(sourceentity.level(), sourceentity, entity, 3);
					player.getCooldowns().addCooldown(this, 50);
					player.heal(Math.min(entity.getMaxHealth() * 0.15f, player.getHealth() * 0.5f));
				}
			}else if (t == 3){
				EPUtils.causeBurnInjury(entity, 5);
				if (entity.isDeadOrDying() && !incold){
					SaintValerioEntity.deployInquisitionFire(sourceentity.level(), sourceentity, entity, 5);
					player.getCooldowns().addCooldown(this, 30);
					player.heal(Math.min(entity.getMaxHealth() * 0.2f, player.getHealth() * 0.64f));
				}
			}
			setChargeAmount(itemstack, a - 1);
			if (entity.invulnerableTime > 5) entity.invulnerableTime = 5;
		}
		return super.hurtEnemy(itemstack, entity, sourceentity);
	}

	@Override
    public @NotNull InteractionResult interactLivingEntity(
            @NotNull ItemStack pStack, @NotNull Player pPlayer, @NotNull LivingEntity pTarget, @NotNull InteractionHand pHand
    ) {
        ItemStack stack = pPlayer.getItemInHand(pHand);
        int t = getChargeType(stack);
        int a = getChargeAmount(stack);
        boolean incold = pPlayer.getCooldowns().isOnCooldown(this);
        if (t >= 3 && a >= 2 && !incold){
			SaintValerioEntity.deployUnquenchableFire(pPlayer.level(), pPlayer, pTarget);
        	SaintValerioEntity.valerioDoShootSkill(pPlayer.level(), 2, pPlayer.position(), pPlayer);
    		pPlayer.level().playSound(pPlayer, pPlayer.blockPosition(), CaerulaArborModSounds.VALERIO_SHOOT_PRE.get(),
            	SoundSource.PLAYERS, 1, Mth.nextFloat(pPlayer.getRandom(), 0.8f, 1.2f));
        	pPlayer.getCooldowns().addCooldown(this, 40);
        	setChargeAmount(stack, a - 2);
        	return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

	@Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, T entity, Consumer<T> onBroken) {
    	if (getChargeType(stack) > 0) return 0;
        return super.damageItem(stack, amount, entity, onBroken);
    }

	@Override
	public void appendHoverText(ItemStack itemstack, Level level, List<Component> list, TooltipFlag flag) {
		super.appendHoverText(itemstack, level, list, flag);
		list.add(Component.translatable("item.caerula_arbor_reunite.valerio_sword.saying")
			.withStyle(ChatFormatting.GRAY).withStyle(ChatFormatting.ITALIC));
		int t = getChargeType(itemstack);
		if (t <= 0) list.add(Component.translatable("item.caerula_arbor_reunite.valerio_sword.des").withStyle(ChatFormatting.GRAY));
		else if (t == 1) list.add(Component.translatable("item.caerula_arbor_reunite.valerio_sword.skill1").withStyle(ChatFormatting.GRAY));
		else if (t == 2) list.add(Component.translatable("item.caerula_arbor_reunite.valerio_sword.skill2").withStyle(ChatFormatting.GRAY));
		else if (t == 3){
			int a = getChargeAmount(itemstack);
			list.add(Component.translatable("item.caerula_arbor_reunite.valerio_sword.skill2").withStyle(ChatFormatting.GRAY));
			if (a >= 2) list.add(Component.translatable("item.caerula_arbor_reunite.valerio_sword.skill3").withStyle(ChatFormatting.GRAY));
		}
	}


	@Override
    public int getBarColor(ItemStack stack){
    	int t = getChargeType(stack);
		if (t == 1) return 0x81B8BA;
		if (t == 2) return 0xA88ED7;
		if (t == 3) return 0xE8D76F;
		return super.getBarColor(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack){
    	int t = getChargeType(stack);
    	int a = getChargeAmount(stack);
    	if (t == 1) return a * 4 +1;
    	if (t == 2) return a * 2 + 1;
    	if (t == 3) return a;
    	return super.getBarWidth(stack);
    }

    @Override
    public boolean isBarVisible(ItemStack pStack) {
    	return getChargeType(pStack) > 0 || super.isBarVisible(pStack);
    }

	public int getMaxAmount(ItemStack stack){
		int t = getChargeType(stack);
		if (t == 1) return 3;
		if (t == 2) return 6;
		if (t == 3) return 13;
		return 0;
	}

	@Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand){
        if (pUsedHand == InteractionHand.MAIN_HAND){
            ItemStack curItem = pPlayer.getItemInHand(pUsedHand);
            ItemStack offhandItem = pPlayer.getItemInHand(InteractionHand.OFF_HAND);
            int type = getBaseType(offhandItem);
            int t1 = getChargeType(curItem);
            int a = getChargeAmount(curItem);
            if (type > 0 && (t1 <= 0 || a <= 0)){
                offhandItem.shrink(1);
                pPlayer.level().playSound(pPlayer, pPlayer.blockPosition(), CaerulaArborModSounds.ALCHEMIST_TRIGGER.get(), 
                	SoundSource.PLAYERS, 1, Mth.nextFloat(pPlayer.getRandom(), 0.8f, 1.2f));
				setChargeType(curItem, type);
				setChargeAmount(curItem, getMaxAmount(curItem));
                return InteractionResultHolder.sidedSuccess(curItem, pLevel.isClientSide());
            } else if (t1 >= 3 && a >= 2){
            	if (SaintValerioEntity.valerioDoShootSkill(pPlayer.level(), 3, pPlayer.position(), pPlayer) > 0){
        			pPlayer.level().playSound(pPlayer, pPlayer.blockPosition(), CaerulaArborModSounds.VALERIO_SHOOT_PRE.get(), 
                		SoundSource.PLAYERS, 1, Mth.nextFloat(pPlayer.getRandom(), 0.8f, 1.2f));
	    			pPlayer.getCooldowns().addCooldown(this, 40);
	        		setChargeAmount(curItem, a - 2);
	        		return InteractionResultHolder.sidedSuccess(curItem, pLevel.isClientSide());
        		}
            }
        }
        return super.use(pLevel, pPlayer, pUsedHand);
    }

    private int getBaseType(ItemStack stack){
        if (stack.isEmpty()) return 0;
        if (stack.is(CaerulaArborModItems.ALCHEMY_BASE_ITEM.get())) return 1;
        if (stack.is(CaerulaArborModItems.HYPER_ALCHEMY_BASE.get())) return 2;
        if (stack.is(CaerulaArborModItems.SPOTLESS_ALCHEMY_BASE.get())) return 3;
        return 0;
    }

	public int getChargeType(ItemStack stack){
		return stack.getOrCreateTag().getInt(TAG_CHARGE);
	}
	public void setChargeType(ItemStack stack, int t){
		stack.getOrCreateTag().putInt(TAG_CHARGE, t);
	}
	public int getChargeAmount(ItemStack stack){
		return stack.getOrCreateTag().getInt(TAG_AMOUNT);
	}
	public void setChargeAmount(ItemStack stack, int t){
		stack.getOrCreateTag().putInt(TAG_AMOUNT, t);
		if (t <= 0) setChargeType(stack, 0);
	}

	@Override
	public boolean hasCraftingRemainingItem() {
		return true;
	}

	@Override
	public ItemStack getCraftingRemainingItem(ItemStack itemstack) {
		ItemStack retval = new ItemStack(this);
		retval.setDamageValue(itemstack.getDamageValue() + 1);
		if (retval.getDamageValue() >= retval.getMaxDamage()) {
			return ItemStack.EMPTY;
		}
		return retval;
	}

	@Mod.EventBusSubscriber
    public static class Modi{
        public static final UUID BASE_ATTACK_DAMAGE_UUID = UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF");
        @SubscribeEvent
        public static void modifyAttackDamage(ItemAttributeModifierEvent event){
            if (event.getSlotType() == EquipmentSlot.MAINHAND
            	&& event.getItemStack().getItem() instanceof ValerioSwordItem v){
                int t = v.getChargeType(event.getItemStack());
                if (t > 0){
					event.removeAttribute(Attributes.ATTACK_DAMAGE);
	                if (t == 1 ) event.addModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", 11, AttributeModifier.Operation.ADDITION));
	                else if (t == 2 ) event.addModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", 13, AttributeModifier.Operation.ADDITION));
	                else if (t >= 3 ) event.addModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", 16, AttributeModifier.Operation.ADDITION));
                }
            }
        }
    }
}
