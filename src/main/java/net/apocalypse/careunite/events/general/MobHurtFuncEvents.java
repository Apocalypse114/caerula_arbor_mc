package net.apocalypse.careunite.events.general;

import com.susen36.babel.init.BabelEntityTypeTags;
import net.apocalypse.careunite.core.Echo;
import net.apocalypse.careunite.entity.converted.OceanizedLlamaEntity;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.procedures.DeductPlayerSanityProcedure;
import net.apocalypse.careunite.procedures.GiveLessArmorProcedure;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber
public class MobHurtFuncEvents {
	@SubscribeEvent
	public static void onEntityAttacked(LivingHurtEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event, event.getEntity().level(), event.getSource(), event.getEntity(), event.getAmount());
		}
	}

    private static void execute(@Nullable Event event, LevelAccessor world, DamageSource damagesource, Entity entity, double amount) {
		if (damagesource == null || entity == null)
			return;
		Entity sss = null;
		sss = damagesource.getEntity();
        if (sss != null) {
            if (sss instanceof Player) {
                if (Echo.FIGHT.ratio(sss) != 0) {
                    if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
                        _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ECHO_FIGHT.get(), 100, 0, false, false));
                }
            }
        }
        if (entity instanceof Player livEnt1) {
            double evo = 0;
            double perc = 0;
            Entity entity1 = damagesource.getEntity();
            if (entity1 != null && entity1.getType().is(BabelEntityTypeTags.SEABORN) && Echo.REMOULD.ratio(entity) != 0) {
                evo = CaerulaArborModVariables.MapVariables.get(world).evo_point_subsisting;
                if (evo >= 3) {
                    perc = 0.075;
                } else {
                    perc = 0.05;
                }
                if (Math.random() < perc) {
                    playerDropSmart(entity);
                    if (perc > 0.06) {
                        playerDropSmart(entity);
                    }
                }
            }
            if (!livEnt1.hasEffect(CaerulaArborModMobEffects.COOLDOWN_SINAL.get())) {
                if (Echo.FEED.ratio(entity) != 0) {
                    if (Math.random() < 0.1) {
                        evo = CaerulaArborModVariables.MapVariables.get(world).evo_point_breed;
                        if (evo >= 3) {
                            livEnt1.heal((float) (amount * 0.3));
                        } else {
                            livEnt1.heal((float) (amount * 0.25));
                        }
                        if (!livEnt1.level().isClientSide())
                            livEnt1.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.COOLDOWN_SINAL.get(), 20, 0, false, false));
                    }
                    if (evo >= 3) {
                        if ((damagesource.getEntity()) instanceof LivingEntity _entity && !_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ECHO_FEED.get(), 200, 1, false, false));
                    } else {
                        if ((damagesource.getEntity()) instanceof LivingEntity _entity && !_entity.level().isClientSide())
                            _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ECHO_FEED.get(), 200, 0, false, false));
                    }
                }
            }
        }
		if (sss instanceof OceanizedLlamaEntity) {
			entity.invulnerableTime = 0;
			if (sss instanceof OceanizedLlamaEntity _datEntL4 && _datEntL4.getEntityData().get(OceanizedLlamaEntity.DATA_CHARGED)) {
				GiveLessArmorProcedure.execute(entity, 24);
			}
		}
		if (entity instanceof LivingEntity _livEnt5 && _livEnt5.hasEffect(CaerulaArborModMobEffects.SANITY_COMPENSORY.get())) {
			if (event instanceof LivingHurtEvent _hurt) {
				_hurt.setAmount((float) (amount * 0.5));
			}
			DeductPlayerSanityProcedure.execute(entity, Math.min(entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1, amount) * 0.375);
		}
	}

	private static void playerDropSmart(Entity entity) {
		if (entity instanceof Player player) playerThrow(player);
	}

	private static void playerThrow(Player player){
		//CaerulaArborMod.LOGGER.info("try throw");
        Inventory inventory = player.getInventory();
        int slotToThrow = getSuitableSlot(inventory, inventory.selected, player.getRandom());
        //CaerulaArborMod.LOGGER.info("select slot {}", slotToThrow);
        ItemStack toThrow;
        if(slotToThrow == 40) toThrow = player.getOffhandItem();
        else toThrow = inventory.getItem(slotToThrow);
        if(toThrow.isEmpty()) return;
        ItemStack copyItem = toThrow.copy();
        copyItem.setCount(1);
        //CaerulaArborMod.LOGGER.info("will throw {}", copyItem);
        ItemEntity item = player.drop(copyItem, false, true);
        //CaerulaArborMod.LOGGER.info("create item entity {}", item);
        if(item != null){
        	toThrow.shrink(1);
        	//CaerulaArborMod.LOGGER.info("throwed {}", toThrow);
        }
    }



	public static int getSuitableSlot(Inventory inventory, int selected, RandomSource source) {

		List<Integer> slotWithSingleItem = new ArrayList<>(9);

		List<Integer> slotWithMultiItem = new ArrayList<>(9);

		List<Integer> slotWithExpensiveItem = new ArrayList<>(9);

		ItemStack pItem;

		for (int i = 0; i < 9; i++) {

			if (i == selected)

				continue;

			pItem = inventory.getItem(i);

			if (pItem.isEmpty())

				continue;

			if (pItem.getCount() > 1)

				slotWithMultiItem.add(i);

			else if (pItem.isEnchanted())

				slotWithExpensiveItem.add(i);

			else

				slotWithSingleItem.add(i);

		}

		if (!slotWithMultiItem.isEmpty()) {

			return slotWithMultiItem.get(source.nextIntBetweenInclusive(0, slotWithMultiItem.size() - 1));

		}

		if (!slotWithSingleItem.isEmpty()) {

			return slotWithSingleItem.get(source.nextIntBetweenInclusive(0, slotWithSingleItem.size() - 1));

		}

		if (!slotWithExpensiveItem.isEmpty()) {

			return slotWithExpensiveItem.get(source.nextIntBetweenInclusive(0, slotWithExpensiveItem.size() - 1));

		}

		pItem = inventory.getSelected();

		if (!pItem.isEmpty())

			return selected;

		return 40;

	}
}