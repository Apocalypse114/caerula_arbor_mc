package net.apocalypse.careunite.events.player;

import com.susen36.babel.util.LifePointUtils;
import net.apocalypse.careunite.core.Echo;
import net.apocalypse.careunite.init.CaerulaArborModGameRules;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerXpEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemHandlerHelper;

@Mod.EventBusSubscriber
public class OnPlayerLevelChangeEvents {

	public static final String LAST_BONUS_LEVEL_ID = "caerulaLastBonusLevel";

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void levelUpBonus(PlayerXpEvent.LevelChange event){
        if (event == null || event.isCanceled()) return;
        Player player = event.getEntity();

    	double lp = LifePointUtils.getLifePoint(player), lpm = LifePointUtils.getMaxLifePoint(player);

		if(lp >= lpm) return; 

		if(!player.level().getLevelData().getGameRules().getBoolean(CaerulaArborModGameRules.TARGET_LIFE_FUNCTION)) return;
		
        int lvl = event.getLevels(), lastBonusLvl = player.getPersistentData().getInt(LAST_BONUS_LEVEL_ID), currentLevel = player.experienceLevel;
        if (shouldBonus(player, lastBonusLvl, currentLevel, lvl)) {
            ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(CaerulaArborModItems.LIFE_POINT_FOOD.get()));
            player.getPersistentData().putInt(LAST_BONUS_LEVEL_ID, currentLevel + lvl);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onXpGet(PlayerXpEvent.XpChange event){
        if (event.getAmount() > 0){
        	Player player = event.getEntity();
        	Level level = player.level();
            double bonus = 1;
            double evo = 0;
            if (Echo.REMOULD.ratio(player) != 0) {
                evo = CaerulaArborModVariables.MapVariables.get(level).strategy_breed;
                if (evo >= 3) {
                    bonus = 1.65;
                } else {
                    bonus = 1.5;
                }
            }
            if (bonus > 1)
            	event.setAmount((int) (event.getAmount() * 1.5));
        }
    }

    private static float getBonusProbability(int current){
        return current > 5 ? 1f / (current * 0.2f) : 1;
    }

    private static boolean shouldBonus(Player player, int former, int current, int addition){
        return addition > 0 && current + addition > former + 5
                && player.getRandom().nextFloat() < getBonusProbability(current);
    }
}