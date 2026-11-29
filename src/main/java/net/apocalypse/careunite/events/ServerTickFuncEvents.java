package net.apocalypse.careunite.events;

import net.apocalypse.careunite.core.Echo;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.apocalypse.careunite.procedures.DoSpawnTraderProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;

@Mod.EventBusSubscriber
public class ServerTickFuncEvents {
	@SubscribeEvent
	public static void onWorldTick(TickEvent.LevelTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			execute(event.level);
		}
	}

    private static void execute(LevelAccessor world) {
		if (world.dayTime() > 3333 && world.dayTime() % 24000 == 3333) {
			CaerulaArborModVariables.MapVariables.get(world).traderSpawnGapCheck = true;
			CaerulaArborModVariables.MapVariables.get(world).syncData(world);
			for (Entity entityiterator : new ArrayList<>(world.players())) {
                boolean result = false;
                if (entityiterator != null) {
                    boolean hasEcho = false;
                    double echoCount = 0;
                    echoCount = 0.5;
                    for (Echo echo : Echo.BY_ID) {
                        if (echo.duration(entityiterator) > 0) {
                            hasEcho = true;
                            echoCount = echoCount + 0.5;
                        }
                    }
                    result = hasEcho && Math.random() < CaerulaArborModVariables.MapVariables.get(world).traderSpawnRate * echoCount;
                }
                if (result) {
					DoSpawnTraderProcedure.execute(world, entityiterator.getX(), entityiterator.getZ());
					CaerulaArborModVariables.MapVariables.get(world).traderSpawnGapCheck = false;
					CaerulaArborModVariables.MapVariables.get(world).syncData(world);
					break;
				} else {
					CaerulaArborModVariables.MapVariables.get(world).traderSpawnRate = CaerulaArborModVariables.MapVariables.get(world).traderSpawnRate + 0.015;
					CaerulaArborModVariables.MapVariables.get(world).syncData(world);
				}
			}
		}
	}
}
