
package net.apocalypse.careunite.potion;

import com.susen36.babel.init.BabelEntityTypeTags;
import net.apocalypse.careunite.entity.*;
import net.apocalypse.careunite.entity.converted.OceanizedEndermanEntity;
import net.apocalypse.careunite.entity.seaborn.MartusEntity;
import net.apocalypse.careunite.init.CaerulaArborModMobEffects;
import net.apocalypse.careunite.procedures.IsSameTeamProcedure;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;

import java.util.ArrayList;
import java.util.List;

public class AngerOfTideMobEffect extends MobEffect {
	public AngerOfTideMobEffect() {
		super(MobEffectCategory.BENEFICIAL, -10092544);
	}

	@Override
	public List<ItemStack> getCurativeItems() {
		ArrayList<ItemStack> cures = new ArrayList<ItemStack>();
		return cures;
	}

	@Override
	public void applyEffectTick(LivingEntity entity, int amplifier) {
        LevelAccessor world = entity.level();
        double x = entity.getX();
        double y = entity.getY();
        double z = entity.getZ();
        if (entity == null)
            return;
        double minDist = 0;
        Entity enemy = null;
        Entity curEnemy = null;
        minDist = 999;
        if (entity instanceof IzumikOffspringEntity) {
            return;
        }
        if ((Entity) entity instanceof LivingEntity _livEnt1 && _livEnt1.hasEffect(CaerulaArborModMobEffects.SEABORN_DECREASE.get())) {
            return;
        }
        curEnemy = (Entity) entity instanceof Mob _mobEnt ? _mobEnt.getTarget() : null;
        if (!(curEnemy == null) && curEnemy.isAlive()) {
            return;
        }
        if (!(entity instanceof MartusEntity)) {
            for (Entity entityiterator : world.getEntities(entity, new AABB((x + 32), (y + 12), (z + 32), (x - 32), (y - 9), (z - 32)))) {
                if (entity.isInWater() ^ entityiterator.isInWater()) {
                    continue;
                }
                if (!(entityiterator instanceof Mob livEnt20)) {
                    continue;
                }
                if (entityiterator instanceof RaidSignEntity) {
                    continue;
                }
                if (entityiterator instanceof RunvolutionWaveEntity) {
                    continue;
                }
                if (entityiterator instanceof SkeletonSlashEntity) {
                    continue;
                }
                if ((entity.level().dimension()) == Level.END && entityiterator instanceof OceanizedEndermanEntity) {
                    continue;
                }
                if (entityiterator != null && entityiterator.getType().is(BabelEntityTypeTags.SEABORN)) {
                    continue;
                }
                if (entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("caerula_arbor_reunite:sea_friend")))) {
                    continue;
                }
if (livEnt20.isBaby()) {
                    continue;
                }
                if ((Entity) entity instanceof LivingEntity _livEnt19 && _livEnt19.getMobType() == MobType.UNDEAD && livEnt20.getMobType() == MobType.UNDEAD) {
                    continue;
                }
                if (entityiterator.getPersistentData().getBoolean("seabornForgive")) {
                    continue;
                }
                if (IsSameTeamProcedure.execute(entity, entityiterator)) {
                    continue;
                }
                if (entity.distanceTo(entityiterator) < minDist) {
                    minDist = entity.distanceTo(entityiterator);
                    enemy = entityiterator;
                }
            }
            if (!(enemy == null)) {
                if ((Entity) entity instanceof Mob _entity) {
LivingEntity _ent = (LivingEntity) enemy;
_entity.setTarget(_ent);
}
            }
        }
    }

	@Override
	public boolean isDurationEffectTick(int duration, int amplifier) {
		return (duration % 10 == 0);
	}

	@Override
	public void initializeClient(java.util.function.Consumer<IClientMobEffectExtensions> consumer) {
		consumer.accept(new IClientMobEffectExtensions() {
			@Override
			public boolean isVisibleInInventory(MobEffectInstance effect) {
				return false;
			}

			@Override
			public boolean renderInventoryText(MobEffectInstance instance, EffectRenderingInventoryScreen<?> screen, GuiGraphics guiGraphics, int x, int y, int blitOffset) {
				return false;
			}

			@Override
			public boolean isVisibleInGui(MobEffectInstance effect) {
				return false;
			}
		});
	}
}