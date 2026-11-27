package net.apocalypse.careunite.command;

import net.apocalypse.careunite.CaerulaArborMod;
import net.minecraft.commands.Commands;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class CAUCommand {
    @SubscribeEvent
    public static void registerCommand(RegisterCommandsEvent event){
        event.getDispatcher().register(Commands.literal(CaerulaArborMod.MODID)
                .then(CaerulaArborEndspeakerCommand.registerCommand())
                .then(EvolutionCommand.registerCommand())
                .then(SetPlayerLifeCommand.registerCommand()));
    }
}
