
package net.apocalypse.careunite.item;

import net.apocalypse.careunite.core.CaerulaTiers;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.procedures.DeductPlayerSanityProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

public class TrailriteSwordItem extends SwordItem {
	public TrailriteSwordItem() {
		super(CaerulaTiers.TRAILRITE, 10, -2.4f, new Item.Properties().fireResistant().rarity(Rarity.RARE));
	}

	@Override
	public boolean hurtEnemy(ItemStack itemstack, LivingEntity entity, LivingEntity sourceentity) {
		boolean retval = super.hurtEnemy(itemstack, entity, sourceentity);
        LevelAccessor world = entity.level();
        double x = entity.getX();
        double y = entity.getY();
        double z = entity.getZ();
        if (entity != null && sourceentity != null) {
            double absorp = 0;
            double rate = 0;
            DeductPlayerSanityProcedure.execute(entity, 330);
            if (!(entity instanceof Player)) {
                if (Math.random() < 0.2 + itemstack.getEnchantmentLevel(Enchantments.MOB_LOOTING) * 0.02) {
                    rate = 0.025 + itemstack.getEnchantmentLevel(Enchantments.SHARPNESS) * 0.005;
                    if (((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) > ((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * rate) {
                        absorp = ((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1) * rate;
                        if (absorp > ((Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1)) {
                            absorp = (Entity) sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMaxHealth() : -1;
                        }
                        if (!(((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) - absorp < 1)) {
                            if ((Entity) entity instanceof LivingEntity _entity)
                                _entity.setHealth((float) (((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) - absorp));
                            if((Entity) sourceentity instanceof LivingEntity living){
                                living.heal((float) absorp);
                            }
                            if (world instanceof Level _level) {
                                if (!_level.isClientSide()) {
                                    _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:sword_skill")), SoundSource.PLAYERS, (float) 1.75,
                                            (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1));
                                } else {
                                    _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:sword_skill")), SoundSource.PLAYERS, (float) 1.75, (float) Mth.nextDouble(RandomSource.create(), 0.9, 1.1), false);
                                }
                            }
                            if (world instanceof ServerLevel _level)
                                _level.sendParticles(ParticleTypes.ENCHANTED_HIT, x, (y + 1), z, 32, 2, 2, 2, 0.25);
                        }
                    }
                }
            }
        }
        return retval;
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Level level, List<Component> list, TooltipFlag flag) {
		super.appendHoverText(itemstack, level, list, flag);
		list.add(Component.translatable("item.caerula_arbor_reunite.trailrite_sword.description_0"));
		list.add(Component.translatable("item.caerula_arbor_reunite.trailrite_sword.description_1"));
	}

	@Override
	public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
		super.inventoryTick(itemstack, world, entity, slot, selected);
		if (selected) {
            if (entity == null)
                return;
            if (!(entity instanceof LivingEntity _livEnt0 && _livEnt0.hasEffect(CaerulaArborModMobEffects.ADD_REACH.get()))) {
                if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
                    _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_REACH.get(), 20, 2, false, false));
            }
        }
	}

	@Override
    public boolean canBeHurtBy(DamageSource pDamageSource) {
        return pDamageSource.is(DamageTypeTags.BYPASSES_EFFECTS);
    }
}
