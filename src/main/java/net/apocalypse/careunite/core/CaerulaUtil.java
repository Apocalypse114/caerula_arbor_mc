package net.apocalypse.careunite.core;

import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.procedures.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;

import java.util.function.Predicate;

public class CaerulaUtil {
	
	public static class PlayerData{
		public static double getLights(Player player){
			return player.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null)
			.orElse(new CaerulaArborModVariables.PlayerVariables()).player_light;
		}
		public static void setLights(Player player, double value){
			player.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null)
			.ifPresent(c -> {
				c.player_light = Mth.clamp(value, 0, 100);
				c.syncPlayerVariables(player);
			});
		}
		public static void reviveLights(Player player, double value){
			RevivesPlayerLightsProcedure.execute(player, value);
		}
		public static void reduceLights(Player player, double value){
			ReducePlayerLightsProcedure.execute(player.level(), player, value);
		}
	}
	public static void dealSanityInjury(LivingEntity living, double amount){
		DeductPlayerSanityProcedure.execute(living, amount * 0.05);
	}
	public static void healSanityInjury(LivingEntity living, double amount){
		net.apocalypse.careunite.procedures.RevivesPlayerSanityProcedure.execute(living, amount);
	}
	public static void armorErrosion(Entity entity, int amount, int limit){
		for (int i=0;i<amount;i++){
			GiveLessArmorProcedure.execute(entity, limit);
		}
	}

	public static boolean hasRejection(Player player, Rejections rejection){
		return PlayerRejections.has(player, rejection);
	}

	public static void setRejection(Player player, Rejections rejection, boolean on){
		PlayerRejections.set(player, rejection, on);
	}

	public static void giveRejectionWithoutRepetition(Player player){
		PlayerRejections.setRandom(player, true);
	}

	public static void removeRejectionWithoutRepetition(Player player){
		PlayerRejections.setRandom(player, false);
	}

	public static void addCustomOceanizationEntry(Predicate<LivingEntity> predicate, EntityType<?> result, float percentage){
		TransformIndexProcedure.addTransformIndex(predicate, result, percentage);
	}

	public static class Tags{
		public static final TagKey<EntityType<?>> SEABORNS = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:oceanoffspring"));
		public static final TagKey<Block> NETHERSEA_BRAND = BlockTags.create(new ResourceLocation("caerula_arbor_reunite:trail"));
	}

	public enum Rejections{
        DISCONCENTRATION(0),
        HAEMOPHILIA(1),
        NEURODEGRESSION(2),
        FLESHDEFORMITY(3);

        public final int index;
        private Rejections(int i){
            this.index = i;
        }
        public int index(){
            return this.index;
        }
    }

	public static class RelicRarity{
    	public static final Rarity CURSED = Rarity.create("CURSED", ChatFormatting.DARK_RED);
	}
}
