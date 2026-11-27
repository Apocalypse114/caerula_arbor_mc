package net.apocalypse.careunite.procedures;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.apocalypse.careunite.network.CaerulaArborModVariables;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

public class RandomRemoveRejCommandProcedure {
	public static void execute(CommandContext<CommandSourceStack> arguments) {
		String info = "";
		try {
			for (Entity entityiterator : EntityArgument.getEntities(arguments, "name")) {
				if ((entityiterator.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).disoclusion > 0) {
					RemoveRandomOnRejectionProcedure.execute(entityiterator);
					info = Component.translatable("command.rejection.clear.random.remove").getString();
					info = info.replace("<player>", entityiterator.getDisplayName().getString());
                    final String _success = info;
                    final boolean _informAdmins = true;
                    arguments.getSource().sendSuccess(() -> Component.literal(_success), _informAdmins);
                } else {
					info = Component.translatable("command.rejection.nope").getString();
					info = info.replace("<player>", entityiterator.getDisplayName().getString());
					arguments.getSource().sendFailure(Component.literal(info));
				}
			}
		} catch (CommandSyntaxException e) {
			e.printStackTrace();
		}
	}
}
