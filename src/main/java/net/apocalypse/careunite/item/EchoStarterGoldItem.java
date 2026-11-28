
package net.apocalypse.careunite.item;

import net.apocalypse.careunite.core.Echo;
import net.apocalypse.careunite.core.EchoRewards;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.init.CaerulaArborModParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionHand;
import net.minecraft.network.chat.Component;

import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

public class EchoStarterGoldItem extends Item {
	public EchoStarterGoldItem() {
		super(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.UNCOMMON));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Level level, List<Component> list, TooltipFlag flag) {
		super.appendHoverText(itemstack, level, list, flag);
		Entity entity = itemstack.getEntityRepresentation();
        String hoverText;
        if (itemstack.getOrCreateTag().getBoolean("used")) {
            hoverText = Component.translatable("item.caerula_arbor_reunite.echo_starter_gold.description_0").getString();
        } else {
            hoverText = Component.translatable("item.caerula_arbor_reunite.echo_starter.description_0").getString();
        }
        if (hoverText != null) {
			for (String line : hoverText.split("\n")) {
				list.add(Component.literal(line));
			}
		}
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player entity, InteractionHand hand) {
		InteractionResultHolder<ItemStack> ar = super.use(world, entity, hand);
        double x = entity.getX();
        double y = entity.getY();
        double z = entity.getZ();
        ItemStack itemstack = ar.getObject();
        if (entity != null) {
            double rejection = 0;
            if (itemstack.getOrCreateTag().getBoolean("used")) {
                if (((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY).getItem() == CaerulaArborModItems.MOIST_ECHO_SHARD.get()) {
                    ((Entity) entity instanceof LivingEntity _livEnt ? _livEnt.getOffhandItem() : ItemStack.EMPTY).shrink(1);
                    itemstack.getOrCreateTag().putBoolean("used", false);
                    if ((LevelAccessor) world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                            _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.sculk_sensor.clicking")), SoundSource.PLAYERS, (float) 1.5, 1);
                        } else {
                            _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.sculk_sensor.clicking")), SoundSource.PLAYERS, (float) 1.5, 1, false);
                        }
                    }
                }
            } else {
                for (int index0 = 0; index0 < 2; index0++) {
                    rejection = Echo.chooseAvailableId(entity);
                    if (rejection >= 0) {
                        Echo.setDuration(entity, rejection, 2400);
                        if ((LevelAccessor) world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.sculk_sensor.clicking_stop")), SoundSource.PLAYERS, 2, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.sculk_sensor.clicking_stop")), SoundSource.PLAYERS, 2, 1, false);
                            }
                        }
                        if ((LevelAccessor) world instanceof ServerLevel _level)
                            _level.sendParticles(CaerulaArborModParticleTypes.MOIST_BOOM.get(), x, (y + 0.5), z, 8, 0.5, 0.5, 0.5, 0.1);
                        EchoRewards.resetLimit(entity, rejection, 4800);
                        itemstack.getOrCreateTag().putBoolean("used", true);
                    }
                }
            }
        }
        return ar;
	}
}