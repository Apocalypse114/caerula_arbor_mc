package net.apocalypse.careunite.events;

import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.procedures.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffectInstance;

import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.init.CaerulaArborModEnchantments;

import java.util.Comparator;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

@Mod.EventBusSubscriber
public class ArmorEnchantFuncEvents {
	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			execute(event.player.level(), event.player.getX(), event.player.getY(), event.player.getZ(), event.player);
		}
	}

    private static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
		ItemStack helm = ItemStack.EMPTY;
		ItemStack chest = ItemStack.EMPTY;
		ItemStack legg = ItemStack.EMPTY;
		ItemStack boot = ItemStack.EMPTY;
		double lvl = 0;
		double gap = 0;
		double maxAmplif = 0;
		double lvl0 = 0;
		double lvl1 = 0;
		double lvl2 = 0;
		double lvl3 = 0;
		helm = (entity instanceof LivingEntity _entGetArmor ? _entGetArmor.getItemBySlot(EquipmentSlot.HEAD) : ItemStack.EMPTY).copy();
		chest = (entity instanceof LivingEntity _entGetArmor ? _entGetArmor.getItemBySlot(EquipmentSlot.CHEST) : ItemStack.EMPTY).copy();
		legg = (entity instanceof LivingEntity _entGetArmor ? _entGetArmor.getItemBySlot(EquipmentSlot.LEGS) : ItemStack.EMPTY).copy();
		boot = (entity instanceof LivingEntity _entGetArmor ? _entGetArmor.getItemBySlot(EquipmentSlot.FEET) : ItemStack.EMPTY).copy();
		if (entity.tickCount % 10 == 0) {
        }
		if (entity.tickCount % 40 == 10) {
			if (IsInquisitionSuitProcedure.execute(entity) > 1.5) {
				vanguardPlayerBuff(world, x, y, z, entity, 6);
			} else if (IsInquisitionSuitProcedure.execute(entity) > 0.5) {
				vanguardPlayerBuff(world, x, y, z, entity, 10);
			} else {
                boolean result = false;
                if (entity != null) {
                    ItemStack chest1 = ItemStack.EMPTY;
                    ItemStack legg1 = ItemStack.EMPTY;
                    ItemStack boot1 = ItemStack.EMPTY;
                    ItemStack helm1 = ItemStack.EMPTY;
                    helm1 = (entity instanceof LivingEntity _entGetArmor ? _entGetArmor.getItemBySlot(EquipmentSlot.HEAD) : ItemStack.EMPTY).copy();
                    chest1 = (entity instanceof LivingEntity _entGetArmor ? _entGetArmor.getItemBySlot(EquipmentSlot.CHEST) : ItemStack.EMPTY).copy();
                    legg1 = (entity instanceof LivingEntity _entGetArmor ? _entGetArmor.getItemBySlot(EquipmentSlot.LEGS) : ItemStack.EMPTY).copy();
                    boot1 = (entity instanceof LivingEntity _entGetArmor ? _entGetArmor.getItemBySlot(EquipmentSlot.FEET) : ItemStack.EMPTY).copy();
                    result = helm1.getItem() == CaerulaArborModItems.BATALION_ARMOR_HELMET.get() && chest1.getItem() == CaerulaArborModItems.BATALION_ARMOR_CHESTPLATE.get() && legg1.getItem() == CaerulaArborModItems.BATALION_ARMOR_LEGGINGS.get()
                            && boot1.getItem() == CaerulaArborModItems.BATALION_ARMOR_BOOTS.get();
                }
                if (result) {
                    if (entity != null) {
                        double less = 0;
                        final Vec3 _center = new Vec3(x, y, z);
                        List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(32 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                        for (Entity entityiterator : _entfound) {
                            if (entityiterator == entity) {
                                continue;
                            }
                            if (IsBatalionSuitProcedure.execute(entityiterator)) {
                                less = less + 1;
                            }
                            if (less >= 6) {
                                break;
                            }
                        }
                        if (less > 0) {
                            if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ADD_MISS_RATE.get(), 40, (int) (less * 8 - 1), false, false));
                            if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
                                _entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.MOVE_FASTER.get(), 40, (int) (less - 1), false, false));
                        }
                    }
                }
            }
		}
		lvl0 = helm.getEnchantmentLevel(CaerulaArborModEnchantments.HAZARD_PROTECTION.get());
		lvl1 = chest.getEnchantmentLevel(CaerulaArborModEnchantments.HAZARD_PROTECTION.get());
		lvl2 = legg.getEnchantmentLevel(CaerulaArborModEnchantments.HAZARD_PROTECTION.get());
		lvl3 = boot.getEnchantmentLevel(CaerulaArborModEnchantments.HAZARD_PROTECTION.get());
		lvl = lvl0 + lvl1 + lvl2 + lvl3;
		if (lvl > 0) {
			gap = Math.max(600 - 25 * lvl, 300);
			maxAmplif = Math.min(Math.max(Math.max(lvl0, lvl1), Math.max(lvl2, lvl3)), 2);
			if (entity.tickCount % gap == 64) {
				if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
					_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.ESSENCE_RESISTANCE.get(), (int) gap, (int) (maxAmplif - 1), false, false));
			}
		}
	}

	private static void vanguardPlayerBuff(LevelAccessor world, double x, double y, double z, Entity entity, double limit) {
		if (entity == null)
			return;
		double less = 0;
		if (!(entity instanceof LivingEntity _livEnt0 && _livEnt0.hasEffect(CaerulaArborModMobEffects.INFANTRY.get()))) {
            final Vec3 _center = new Vec3(x, y, z);
            List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(16 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
            for (Entity entityiterator : _entfound) {
                if (entityiterator == entity) {
                    continue;
                }
                if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:phalax")))) {
                    less = less + 1;
                }
                if (less >= limit) {
                    break;
                }
            }
            if (less > 0) {
				if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
					_entity.addEffect(new MobEffectInstance(CaerulaArborModMobEffects.INFANTRY.get(), 40, (int) (less - 1), false, false));
			}
		}
	}
}
