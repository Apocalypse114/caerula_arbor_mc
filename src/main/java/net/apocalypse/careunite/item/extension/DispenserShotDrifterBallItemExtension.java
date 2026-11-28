
package net.apocalypse.careunite.item.extension;

import net.apocalypse.careunite.entity.FleefishBulletEntity;
import net.apocalypse.careunite.init.CaerulaArborModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockSource;

import net.apocalypse.careunite.init.CaerulaArborModItems;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class DispenserShotDrifterBallItemExtension {
	@SubscribeEvent
	public static void init(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> DispenserBlock.registerBehavior(CaerulaArborModItems.DRIFTER_BALL.get(), new OptionalDispenseItemBehavior() {
			public ItemStack execute(BlockSource blockSource, ItemStack stack) {
				ItemStack itemstack = stack.copy();
				Level world = blockSource.getLevel();
				Direction direction = blockSource.getBlockState().getValue(DispenserBlock.FACING);
				int x = blockSource.getPos().getX();
				int y = blockSource.getPos().getY();
				int z = blockSource.getPos().getZ();
				boolean success = this.isSuccess();
                if (direction != null) {
                    double xx = 0;
                    double yy = 0;
                    double zz = 0;
                    xx = (double) x + 0.5 + direction.getStepX() * 0.625;
                    yy = (double) y + 0.5 + direction.getStepY() * 0.625;
                    zz = (double) z + 0.5 + direction.getStepZ() * 0.625;
                    if (!(direction == Direction.DOWN || direction == Direction.UP)) {
                        yy = yy - 0.125;
                    }
                    if ((LevelAccessor) world instanceof ServerLevel projectileLevel) {
                        Projectile _entityToSpawn = new Object() {
                            public Projectile getArrow(Level level, float damage, int knockback) {
                                AbstractArrow entityToSpawn = new FleefishBulletEntity(CaerulaArborModEntities.FLEEFISH_BULLET.get(), level);
                                entityToSpawn.setBaseDamage(damage);
                                entityToSpawn.setKnockback(knockback);
                                entityToSpawn.setSilent(true);
                                return entityToSpawn;
                            }
                        }.getArrow(projectileLevel, 5, 0);
                        _entityToSpawn.setPos(xx, yy, zz);
                        _entityToSpawn.shoot((direction.getStepX()), (direction.getStepY()), (direction.getStepZ()), (float) 1.5, 1);
                        projectileLevel.addFreshEntity(_entityToSpawn);
                    }
                }
                itemstack.shrink(1);
				return itemstack;
			}
		}));
	}
}
