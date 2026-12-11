package net.apocalypse.careunite.events.player;

import com.susen36.babel.util.LifePointUtils;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.configuration.CaerulaConfigsConfiguration;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.procedures.ChangePlayerLPOrShieldProcedure;
import net.apocalypse.careunite.procedures.RevivesPlayerLightsProcedure;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber
public class PlayerEatFuncEvents {
	@SubscribeEvent
	public static void onUseItemFinish(LivingEntityUseItemEvent.Finish event) {
		if (event != null && event.getEntity() != null) {
			ItemStack used = event.getItem();
			execute(event.getEntity(), used);
			if (event.getEntity() instanceof ServerPlayer player && !player.getAbilities().instabuild
					&& (used.is(CaerulaArborModItems.TULIP_MEDCINE.get()) || used.is(CaerulaArborModItems.OIL_AND_CREAM.get()))) {
				ItemStack result = event.getResultStack();
				ItemStack material = new ItemStack(used.is(CaerulaArborModItems.TULIP_MEDCINE.get())
						? CaerulaArborModItems.OCEAN_PHLOEM.get() : CaerulaArborModItems.EMPTY_CAN.get());
				if (result.isEmpty()) {
					event.setResultStack(material);
				} else if (result.is(used.getItem()) && result.getCount() < used.getCount()) {
					player.getInventory().placeItemBackInInventory(material);
				}
			}
		}
	}

    public static double convert(String s) {
		try {
			return Double.parseDouble(s.trim());
		} catch (Exception e) {
		}
		return 0;
	}


	private static void execute(Entity entity, ItemStack itemstack) {
		if (entity == null)
			return;
		String str = "";
		double least = 0;
		double most = 0;
		double index = 0;
		double life = 0;
		double maxLife = 0;
		double curLife = 0;
		if (!entity.level().isClientSide() && itemstack.getItem().isEdible() 
			&& entity instanceof Player _plr 
			&& _plr.getHealth() >= _plr.getMaxHealth() * 0.6f){
			FoodData fooddata = _plr.getFoodData();
			if (fooddata.getFoodLevel() < 20 && fooddata.getSaturationLevel() < 20) {
				FoodProperties foodp = itemstack.getItem().getFoodProperties();
				if (foodp == null) return;
				index = foodp.getNutrition() * 0.01;
				if (fooddata.getFoodLevel() > 16) {
					index = index * 1.5;
				}
				if (foodp.getSaturationModifier() > 0.5) {
					index = index * 1.25;
				}
				if (_plr.getRandom().nextFloat() < index) {
					most = 1;
					str = Component.translatable("gameplay.life_point.revive.2").getString();
					if (foodp.getSaturationModifier() > 0.1 && _plr.getRandom().nextFloat() < 0.33) {
						most = 2;
						str = Component.translatable("gameplay.life_point.revive.1").getString();
					}
					if (fooddata.getFoodLevel() > 16 && _plr.getRandom().nextFloat() < 0.33) {
						str = Component.translatable("gameplay.life_point.revive.0").getString();
					}
					life = Mth.nextInt(_plr.getRandom(), 1, (int) most);
					maxLife = LifePointUtils.getMaxLifePoint(_plr);
					curLife = LifePointUtils.getLifePoint(_plr);
					if (curLife < maxLife) {
						ChangePlayerLPOrShieldProcedure.execute(entity, true, life);
						_plr.displayClientMessage(Component.literal(("§a" + str.replace("{num}", "" + Math.round(life)))), true);
					}
				}
			}
			for (String stringiterator : CaerulaConfigsConfiguration.LIGHTS_FOOD.get()) {
				index = stringiterator.indexOf(", ", 0);
				if (index < 0) {
					index = stringiterator.indexOf(",", 0);
				}
				if (index < 0) {
					index = stringiterator.indexOf("， ", 0);
					if (index >= 0) CaerulaArborMod.LOGGER.warn("Fullwidth Comma found in {}, try the halfwidth one?", stringiterator);
				}
				if (index < 0) {
					index = stringiterator.indexOf("，", 0);
					if (index >= 0) CaerulaArborMod.LOGGER.warn("Fullwidth Comma found in {}, try the halfwidth one?", stringiterator);
				}
				if (index < 0) {
					CaerulaArborMod.LOGGER.warn("Wrong lights food config for item {}: missing comma." , stringiterator);
					return;
				}
				str = stringiterator.substring(0, (int) index);
				if ((ForgeRegistries.ITEMS.getKey(itemstack.getItem()).toString()).equals(str)) {
					str = stringiterator.substring((int) (index + 2));
					index = str.indexOf("/", 0);
					if (index < 0) {
						CaerulaArborMod.LOGGER.warn("Wrong lights food config for item {}: missing '/' to split numbers" , stringiterator);
						return;
					}
					least = convert(str.substring(0, (int) index));
					most = convert(str.substring((int) (index + 1)));
					RevivesPlayerLightsProcedure.execute(entity, Mth.nextInt(_plr.getRandom(), (int) least, (int) most));
				}
			}
		}
	}
}