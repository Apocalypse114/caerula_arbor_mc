
/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.apocalypse.careunite.init;

import net.minecraftforge.fml.common.Mod;

import net.minecraft.world.level.GameRules;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class CaerulaArborModGameRules {
	public static final GameRules.Key<GameRules.BooleanValue> TARGET_LIFE_FUNCTION = GameRules.register("ca_reunite_targetLifeFunction", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true));
	public static final GameRules.Key<GameRules.BooleanValue> NATURAL_EVOLUTION = GameRules.register("ca_reunite_naturalEvolution", GameRules.Category.MOBS, GameRules.BooleanValue.create(true));
	public static final GameRules.Key<GameRules.IntegerValue> CLONE_NUMBER_LIMIT = GameRules.register("ca_reunite_cloneNumberLimit", GameRules.Category.MOBS, GameRules.IntegerValue.create(24));
	public static final GameRules.Key<GameRules.IntegerValue> SPREAD_RATE = GameRules.register("ca_reunite_spreadRate", GameRules.Category.PLAYER, GameRules.IntegerValue.create(100));
	public static final GameRules.Key<GameRules.BooleanValue> AGGRESIVE_MODE = GameRules.register("ca_reunite_aggresiveMode", GameRules.Category.MOBS, GameRules.BooleanValue.create(false));
	public static final GameRules.Key<GameRules.BooleanValue> OCEANIZATION_MODE = GameRules.register("ca_reunite_oceanizationMode", GameRules.Category.MOBS, GameRules.BooleanValue.create(true));
	//public static final GameRules.Key<GameRules.IntegerValue> SURGING_WAVES = GameRules.register("ca_reunite_surgingWaves", GameRules.Category.MISC, GameRules.IntegerValue.create(0));
	public static final GameRules.Key<GameRules.IntegerValue> SEABORN_SPAWN_RATE = GameRules.register("ca_reunite_seabornSpawnRate", GameRules.Category.PLAYER, GameRules.IntegerValue.create(40));
	public static final GameRules.Key<GameRules.BooleanValue> DEFENSIVE_MODE = GameRules.register("ca_reunite_defensiveMode", GameRules.Category.MOBS, GameRules.BooleanValue.create(false));
	public static final GameRules.Key<GameRules.BooleanValue> NATURAL_GAIN_CALL_OF_WE_MANY = GameRules.register("ca_reunite_naturalGainCallOfWeMany", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true));
	public static final GameRules.Key<GameRules.BooleanValue> EXTERNAL_OCEANIZATION = GameRules.register("ca_reunite_externalOceanization", GameRules.Category.MOBS, GameRules.BooleanValue.create(true));
}