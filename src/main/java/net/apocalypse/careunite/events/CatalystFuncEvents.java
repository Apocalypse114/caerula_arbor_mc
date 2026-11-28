package net.apocalypse.careunite.events;

import net.apocalypse.careunite.procedures.DeductPlayerSanityProcedure;
import net.apocalypse.careunite.procedures.TransformIndexProcedure;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.tags.TagKey;
import net.minecraft.sounds.SoundSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;

import net.apocalypse.careunite.init.CaerulaArborModItems;

@Mod.EventBusSubscriber
public class CatalystFuncEvents {
	@SubscribeEvent
	public static void onRightClickEntity(PlayerInteractEvent.EntityInteract event) {
        execute(event.getLevel(), event.getPos().getX(), event.getPos().getY(), event.getPos().getZ(), event.getTarget(), event.getEntity(), event.getItemStack(), event.getSide() == LogicalSide.CLIENT);
	}

    private static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity, ItemStack itemstack, boolean clientside) {
		if (entity == null || sourceentity == null)
			return;
		double perc = 0;
		double dama = 0;
		if (clientside) {
			return;
		}
		if (!entity.isAlive()) {
			return;
		}
		if (!(entity instanceof Mob entity1)) {
			return;
		}
		if (entity.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("forge:bosses")))) {
            if (entity1.getHealth() > (sourceentity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) * 4.5) {
                return;
            }
        }
		if (itemstack.getItem() == CaerulaArborModItems.OCEANIZE_CATALYST.get()) {
			perc = 1 - entity1.getHealth() / entity1.getMaxHealth();
			if (entity.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:cannot_transform"))) || entity1.getMobType() == MobType.UNDEAD || entity1.isBaby()) {
				return;
			}
			if (Math.random() < perc + 0.05 && TransformIndexProcedure.execute(world, x, y, z, entity)) {
				if (!entity.level().isClientSide())
					entity.discard();
				itemstack.shrink(1);
			} else {
				dama = Math.min(entity1.getHealth() * 0.33, (sourceentity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) * 1.5);
				if (world instanceof Level _level) {
					if (!_level.isClientSide()) {
						_level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.lava.extinguish")), SoundSource.HOSTILE, 1, 1);
					} else {
						_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.lava.extinguish")), SoundSource.HOSTILE, 1, 1, false);
					}
				}
				entity.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:extractor_damage")))), (float) 0.5);
				DeductPlayerSanityProcedure.execute(entity, 256);
				if (!entity1.level().isClientSide())
					entity1.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 1));
				if (!entity1.level().isClientSide())
					entity1.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 1));
                entity1.setHealth((float) Math.max(entity1.getHealth() - dama, 0.5));
                itemstack.shrink(1);
			}
		}
	}
}