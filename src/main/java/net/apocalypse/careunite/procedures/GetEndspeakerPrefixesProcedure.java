package net.apocalypse.careunite.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.Component;

public class GetEndspeakerPrefixesProcedure {
	public static void execute(LevelAccessor world, Entity entity) {
		if (entity == null)
			return;
		StringBuilder prefixes = new StringBuilder();
		double index = 0;
		double count = 0;
        String[] _array = (Component.translatable("entity.caerula_arbor_reunite.endspeaker.prefix").getString()).split((","));
        for (String stringiterator : _array) {
            if (InquirybilityProcedure.execute(world, index)) {
                prefixes.append(stringiterator);
                count = count + 1;
            }
            index = index + 1;
        }
        if (count > 5) {
			prefixes = new StringBuilder(Component.translatable("entity.caerula_arbor_reunite.endspeaker.prefix.all").getString());
		}
		if (count >= 4) {
			prefixes.insert(0, "§b");
		} else if (count >= 2) {
			prefixes.insert(0, "§e");
		}
		if (!prefixes.isEmpty()) {
			entity.setCustomName(Component.literal((prefixes + entity.getDisplayName().getString())));
		}
	}
}
