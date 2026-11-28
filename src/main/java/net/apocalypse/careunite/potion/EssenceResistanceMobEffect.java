
package net.apocalypse.careunite.potion;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class EssenceResistanceMobEffect extends MobEffect {
	public EssenceResistanceMobEffect() {
		super(MobEffectCategory.BENEFICIAL, -3041537);
	}

	@Override
	public List<ItemStack> getCurativeItems() {
        return new ArrayList<ItemStack>();
	}

	@Override
	public boolean isDurationEffectTick(int duration, int amplifier) {
		return true;
	}
}
