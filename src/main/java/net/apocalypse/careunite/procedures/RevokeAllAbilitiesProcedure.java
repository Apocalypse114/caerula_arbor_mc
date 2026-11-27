package net.apocalypse.careunite.procedures;

import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.LevelAccessor;

public class RevokeAllAbilitiesProcedure {
	public static void execute(LevelAccessor world, CommandContext<CommandSourceStack> arguments) {
        String info = "";
		for (int index0 = 0; index0 < 6; index0++) {
			RevokeAbilityProcedure.execute(world, index0);
		}
		info = Component.translatable("command.endspeaker.revoke.all").getString();
        final String _success = info;
        final boolean _informAdmins = true;
        arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
    }
}
