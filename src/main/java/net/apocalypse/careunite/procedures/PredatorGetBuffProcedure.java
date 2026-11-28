package net.apocalypse.careunite.procedures;

import com.susen36.babel.init.BabelAttributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;


public class PredatorGetBuffProcedure {

	public static void setDuelMissrate(LivingEntity living, double num){
		AttributeInstance miss_phy = living.getAttribute(BabelAttributes.PHYSICAL_MISS_RATE.get());
		AttributeInstance miss_mgc = living.getAttribute(BabelAttributes.MAGIC_MISS_RATE.get());
		if (miss_phy != null){
			miss_phy.setBaseValue(num);
		}
		if (miss_mgc != null){
			miss_mgc.setBaseValue(num);
		}
	}
}
