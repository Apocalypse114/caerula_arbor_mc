
package net.apocalypse.careunite.network;

import io.netty.buffer.Unpooled;
import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.core.PlayerEvolution.Nexus;
import net.apocalypse.careunite.core.PlayerEvolution.Node;
import net.apocalypse.careunite.world.inventory.PlayerEvoMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class PlayerEvoButtonMessage {
	private final int buttonID, x, y, z;

	public PlayerEvoButtonMessage(FriendlyByteBuf buffer) {
		this.buttonID = buffer.readInt();
		this.x = buffer.readInt();
		this.y = buffer.readInt();
		this.z = buffer.readInt();
	}

	public PlayerEvoButtonMessage(int buttonID, int x, int y, int z) {
		this.buttonID = buttonID;
		this.x = x;
		this.y = y;
		this.z = z;
	}

	public static void buffer(PlayerEvoButtonMessage message, FriendlyByteBuf buffer) {
		buffer.writeInt(message.buttonID);
		buffer.writeInt(message.x);
		buffer.writeInt(message.y);
		buffer.writeInt(message.z);
	}

	public static void handler(PlayerEvoButtonMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
		NetworkEvent.Context context = contextSupplier.get();
		context.enqueueWork(() -> {
			Player entity = context.getSender();
			int buttonID = message.buttonID;
			int x = message.x;
			int y = message.y;
			int z = message.z;
			handleButtonAction(entity, buttonID, x, y, z);
		});
		context.setPacketHandled(true);
	}

	public static void handleButtonAction(Player entity, int buttonID, int x, int y, int z) {
		Level world = entity.level();
		HashMap guistate = PlayerEvoMenu.guistate;
		// security measure to prevent arbitrary chunk generation
		if (!world.hasChunkAt(new BlockPos(x, y, z)))
			return;
		if (buttonID == 0) {

            entity.getPersistentData().putString("showcasingEvoNode", "nexus.no_rejection");
        }
		if (buttonID == 1) {

            String title = "";
            double quantity = 0;
            double quality = 0;
            double quantity_cost = 0;
            double quality_cost = 0;
            double add_def = 0;
            quantity = (entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).reserve_quantity;
            quality = (entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElseGet(CaerulaArborModVariables.PlayerVariables::new)).reserve_quality;
            title = entity.getPersistentData().getString("showcasingEvoNode");
            if (!Nexus.NO_REJECTION.isSelected(entity) && (title).equals("nexus.no_rejection") && quality >= 1) {
                boolean _setval = true;
                entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                    capability.PEVO_NEXUS_no_rejection = _setval;
                    capability.syncPlayerVariables(entity);
                });
                quality_cost = 1;
            } else if (!Nexus.REG_SANITY.isSelected(entity) && (title).equals("nexus.reg_sanity") && quantity >= 2) {
                boolean _setval = true;
                entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                    capability.PEVO_NEXUS_reg_sanity = _setval;
                    capability.syncPlayerVariables(entity);
                });
                quantity_cost = 2;
            } else if (!Nexus.REG_LIGHTS.isSelected(entity) && (title).equals("nexus.reg_lights") && quality >= 2) {
                boolean _setval = true;
                entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                    capability.PEVO_NEXUS_reg_lights = _setval;
                    capability.syncPlayerVariables(entity);
                });
                quality_cost = 2;
            } else if (!Nexus.PERC_DAMAGE.isSelected(entity) && (title).equals("nexus.perc_damage") && quality >= 3) {
                boolean _setval = true;
                entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                    capability.PEVO_NEXUS_perc_damage = _setval;
                    capability.syncPlayerVariables(entity);
                });
                quality_cost = 3;
            } else if (!Nexus.EXPO_SHIELD.isSelected(entity) && (title).equals("nexus.expo_shield") && quality >= 4) {
                boolean _setval = true;
                entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                    capability.PEVO_NEXUS_expo_shield = _setval;
                    capability.syncPlayerVariables(entity);
                });
                quality_cost = 4;
            } else if (title.contains("node.add_def")) {
                add_def = Node.DEFENSE.level(entity);
                for (int index0 = 0; index0 < 4; index0++) {
                    if (add_def < index0 + 1) {
                        if (quantity >= index0 + 1) {
                            double _setval = index0 + 1;
                            entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                capability.PEVO_NODE_add_def = _setval;
                                capability.syncPlayerVariables(entity);
                            });
                            quantity_cost = index0 + 1;
                            break;
                        }
                    }
                }
            } else if (title.contains("node.add_resis")) {
                add_def = Node.RESISTANCE.level(entity);
                for (int index1 = 0; index1 < 4; index1++) {
                    if (add_def < index1 + 1) {
                        if (quantity >= index1 + 1) {
                            double _setval = index1 + 1;
                            entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                capability.PEVO_NODE_add_resis = _setval;
                                capability.syncPlayerVariables(entity);
                            });
                            quantity_cost = index1 + 1;
                            break;
                        }
                    }
                }
            } else if (title.contains("node.add_speed")) {
                add_def = Node.SPEED.level(entity);
                for (int index2 = 0; index2 < 4; index2++) {
                    if (add_def < index2 + 1) {
                        if (quantity >= index2 + 1) {
                            double _setval = index2 + 1;
                            entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                capability.PEVO_NODE_add_speed = _setval;
                                capability.syncPlayerVariables(entity);
                            });
                            quantity_cost = index2 + 1;
                            break;
                        }
                    }
                }
            } else if (title.contains("node.add_sanity")) {
                add_def = Node.SANITY.level(entity);
                for (int index3 = 0; index3 < 4; index3++) {
                    if (add_def < index3 + 1) {
                        if (quantity >= index3 + 1) {
                            double _setval = index3 + 1;
                            entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                capability.PEVO_NODE_add_sanity = _setval;
                                capability.syncPlayerVariables(entity);
                            });
                            quantity_cost = index3 + 1;
                            break;
                        }
                    }
                }
            } else if (title.contains("node.add_damage")) {
                add_def = Node.DAMAGE.level(entity);
                for (int index4 = 0; index4 < 4; index4++) {
                    if (add_def < index4 + 1) {
                        if (index4 + 1 <= 2) {
                            quantity_cost = 2;
                        } else {
                            quantity_cost = 4;
                        }
                        if (quantity >= quantity_cost) {
                            double _setval = index4 + 1;
                            entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                capability.PEVO_NODE_add_damage = _setval;
                                capability.syncPlayerVariables(entity);
                            });
                            break;
                        }
                        quantity_cost = 0;
                    }
                }
            } else if (title.contains("node.less_damage")) {
                add_def = Node.LESS_DAMAGE.level(entity);
                for (int index5 = 0; index5 < 4; index5++) {
                    if (add_def < index5 + 1) {
                        if (index5 + 1 <= 2) {
                            quantity_cost = 2;
                        } else {
                            quantity_cost = 4;
                        }
                        if (quantity >= quantity_cost) {
                            double _setval = index5 + 1;
                            entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                capability.PEVO_NODE_less_damage = _setval;
                                capability.syncPlayerVariables(entity);
                            });
                            break;
                        }
                        quantity_cost = 0;
                    }
                }
            } else if (title.contains("node.living_barrier")) {
                add_def = Node.BARRIER.level(entity);
                for (int index6 = 0; index6 < 4; index6++) {
                    if (add_def < index6 + 1) {
                        quantity_cost = index6 + 2;
                        if (quantity >= quantity_cost) {
                            double _setval = index6 + 1;
                            entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                capability.PEVO_NODE_living_barrier = _setval;
                                capability.syncPlayerVariables(entity);
                            });
                            break;
                        }
                        quantity_cost = 0;
                    }
                }
            } else if (title.contains("node.add_miss")) {
                add_def = Node.DODGE.level(entity);
                for (int index7 = 0; index7 < 4; index7++) {
                    if (add_def < index7 + 1) {
                        quantity_cost = index7 + 2;
                        if (quantity >= quantity_cost) {
                            double _setval = index7 + 1;
                            entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                capability.PEVO_NODE_add_miss = _setval;
                                capability.syncPlayerVariables(entity);
                            });
                            break;
                        }
                        quantity_cost = 0;
                    }
                }
            } else if (title.contains("node.real_damage")) {
                add_def = Node.REAL_DAMAGE.level(entity);
                for (int index8 = 0; index8 < 4; index8++) {
                    if (add_def < index8 + 1) {
                        quantity_cost = 2 * index8 + 2;
                        if (quantity >= quantity_cost) {
                            double _setval = index8 + 1;
                            entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                capability.PEVO_NODE_real_damage = _setval;
                                capability.syncPlayerVariables(entity);
                            });
                            break;
                        }
                        quantity_cost = 0;
                    }
                }
            } else if (title.contains("node.heal_damage")) {
                add_def = Node.HEAL_DAMAGE.level(entity);
                for (int index9 = 0; index9 < 4; index9++) {
                    if (add_def < index9 + 1) {
                        quantity_cost = 2 * index9 + 2;
                        if (quantity >= quantity_cost) {
                            double _setval = index9 + 1;
                            entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                capability.PEVO_NODE_heal_damage = _setval;
                                capability.syncPlayerVariables(entity);
                            });
                            break;
                        }
                        quantity_cost = 0;
                    }
                }
            } else if (title.contains("node.worse_break")) {
                add_def = Node.WORSE_BREAK.level(entity);
                for (int index10 = 0; index10 < 4; index10++) {
                    if (add_def < index10 + 1) {
                        quantity_cost = 2 * index10 + 2;
                        if (quantity >= quantity_cost) {
                            double _setval = index10 + 1;
                            entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                capability.PEVO_NODE_worse_break = _setval;
                                capability.syncPlayerVariables(entity);
                            });
                            break;
                        }
                        quantity_cost = 0;
                    }
                }
            } else if (title.contains("node.eunectes")) {
                add_def = Node.EUNECTES.level(entity);
                for (int index11 = 0; index11 < 4; index11++) {
                    if (add_def < index11 + 1) {
                        quantity_cost = 2 * index11 + 3;
                        if (quantity >= quantity_cost) {
                            double _setval = index11 + 1;
                            entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                capability.PEVO_NODE_eunectes = _setval;
                                capability.syncPlayerVariables(entity);
                            });
                            break;
                        }
                        quantity_cost = 0;
                    }
                }
            } else if (title.contains("node.less_armor")) {
                add_def = Node.LESS_ARMOR.level(entity);
                for (int index12 = 0; index12 < 4; index12++) {
                    if (add_def < index12 + 1) {
                        quantity_cost = 2 * index12 + 3;
                        if (quantity >= quantity_cost) {
                            double _setval = index12 + 1;
                            entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                                capability.PEVO_NODE_less_armor = _setval;
                                capability.syncPlayerVariables(entity);
                            });
                            break;
                        }
                        quantity_cost = 0;
                    }
                }
            }
            if (quantity_cost > 0) {
                if ((LevelAccessor) world instanceof Level _level) {
                    if (!_level.isClientSide()) {
                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:tap")), SoundSource.PLAYERS, 2, 1);
                    } else {
                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:tap")), SoundSource.PLAYERS, 2, 1, false);
                    }
                }
                double _setval = quantity - quantity_cost;
                entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                    capability.reserve_quantity = _setval;
                    capability.syncPlayerVariables(entity);
                });
                if ((Entity) entity instanceof ServerPlayer _ent) {
                    BlockPos _bpos = BlockPos.containing(x, y, z);
                    NetworkHooks.openScreen(_ent, new MenuProvider() {
                        @Override
                        public Component getDisplayName() {
                            return Component.literal("PlayerEvo");
                        }

                        @Override
                        public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
                            return new PlayerEvoMenu(id, inventory, new FriendlyByteBuf(Unpooled.buffer()).writeBlockPos(_bpos));
                        }
                    }, _bpos);
                }
            }
            if (quality_cost > 0) {
                if ((LevelAccessor) world instanceof Level _level) {
                    if (!_level.isClientSide()) {
                        _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:alert")), SoundSource.PLAYERS, 2, 1);
                    } else {
                        _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:alert")), SoundSource.PLAYERS, 2, 1, false);
                    }
                }
                double _setval = quality - quality_cost;
                entity.getCapability(CaerulaArborModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
                    capability.reserve_quality = _setval;
                    capability.syncPlayerVariables(entity);
                });
                if ((Entity) entity instanceof ServerPlayer _ent) {
                    BlockPos _bpos = BlockPos.containing(x, y, z);
                    NetworkHooks.openScreen(_ent, new MenuProvider() {
                        @Override
                        public Component getDisplayName() {
                            return Component.literal("PlayerEvo");
                        }

                        @Override
                        public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
                            return new PlayerEvoMenu(id, inventory, new FriendlyByteBuf(Unpooled.buffer()).writeBlockPos(_bpos));
                        }
                    }, _bpos);
                }
            }
        }
		if (buttonID == 2) {

            entity.getPersistentData().putString("showcasingEvoNode", "nexus.reg_sanity");
        }
		if (buttonID == 3) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_def.1");
            }
        }
		if (buttonID == 4) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_def.2");
            }
        }
		if (buttonID == 5) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_def.3");
            }
        }
		if (buttonID == 6) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_def.4");
            }
        }
		if (buttonID == 7) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_resis.1");
            }
        }
		if (buttonID == 8) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_resis.2");
            }
        }
		if (buttonID == 9) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_resis.3");
            }
        }
		if (buttonID == 10) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_resis.4");
            }
        }
		if (buttonID == 11) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_speed.1");
            }
        }
		if (buttonID == 12) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_speed.2");
            }
        }
		if (buttonID == 13) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_speed.3");
            }
        }
		if (buttonID == 14) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_speed.4");
            }
        }
		if (buttonID == 15) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_sanity.1");
            }
        }
		if (buttonID == 16) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_sanity.2");
            }
        }
		if (buttonID == 17) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_sanity.3");
            }
        }
		if (buttonID == 18) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_sanity.4");
            }
        }
		if (buttonID == 19) {

            entity.getPersistentData().putString("showcasingEvoNode", "nexus.reg_lights");
        }
		if (buttonID == 20) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_damage.1");
            }
        }
		if (buttonID == 21) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_damage.2");
            }
        }
		if (buttonID == 22) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_damage.3");
            }
        }
		if (buttonID == 23) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_damage.4");
            }
        }
		if (buttonID == 24) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.less_damage.1");
            }
        }
		if (buttonID == 25) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.less_damage.2");
            }
        }
		if (buttonID == 26) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.less_damage.3");
            }
        }
		if (buttonID == 27) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.less_damage.4");
            }
        }
		if (buttonID == 28) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.living_barrier.1");
            }
        }
		if (buttonID == 29) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.living_barrier.2");
            }
        }
		if (buttonID == 30) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.living_barrier.3");
            }
        }
		if (buttonID == 31) {

            entity.getPersistentData().putString("showcasingEvoNode", "node.living_barrier.4");
        }
		if (buttonID == 32) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_miss.1");
            }
        }
		if (buttonID == 33) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_miss.2");
            }
        }
		if (buttonID == 34) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_miss.3");
            }
        }
		if (buttonID == 35) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.add_miss.4");
            }
        }
		if (buttonID == 36) {

            entity.getPersistentData().putString("showcasingEvoNode", "nexus.perc_damage");
        }
		if (buttonID == 37) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.real_damage.1");
            }
        }
		if (buttonID == 38) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.real_damage.2");
            }
        }
		if (buttonID == 39) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.real_damage.3");
            }
        }
		if (buttonID == 40) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.real_damage.4");
            }
        }
		if (buttonID == 41) {

            entity.getPersistentData().putString("showcasingEvoNode", "node.heal_damage.1");
        }
		if (buttonID == 42) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.heal_damage.2");
            }
        }
		if (buttonID == 43) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.heal_damage.3");
            }
        }
		if (buttonID == 44) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.heal_damage.4");
            }
        }
		if (buttonID == 45) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.worse_break.1");
            }
        }
		if (buttonID == 46) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.worse_break.2");
            }
        }
		if (buttonID == 47) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.worse_break.3");
            }
        }
		if (buttonID == 48) {

            entity.getPersistentData().putString("showcasingEvoNode", "node.worse_break.4");
        }
		if (buttonID == 49) {

            entity.getPersistentData().putString("showcasingEvoNode", "nexus.expo_shield");
        }
		if (buttonID == 50) {

            entity.getPersistentData().putString("showcasingEvoNode", "node.eunectes.1");
        }
		if (buttonID == 51) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.eunectes.2");
            }
        }
		if (buttonID == 52) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.eunectes.3");
            }
        }
		if (buttonID == 53) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.eunectes.4");
            }
        }
		if (buttonID == 54) {

            entity.getPersistentData().putString("showcasingEvoNode", "node.less_armor.1");
        }
		if (buttonID == 55) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.less_armor.2");
            }
        }
		if (buttonID == 56) {

            if (entity != null) {
                entity.getPersistentData().putString("showcasingEvoNode", "node.less_armor.3");
            }
        }
		if (buttonID == 57) {

            if (entity == null)
                return;
            entity.getPersistentData().putString("showcasingEvoNode", "node.less_armor.4");
        }
	}

	@SubscribeEvent
	public static void registerMessage(FMLCommonSetupEvent event) {
		CaerulaArborMod.addNetworkMessage(PlayerEvoButtonMessage.class, PlayerEvoButtonMessage::buffer, PlayerEvoButtonMessage::new, PlayerEvoButtonMessage::handler);
	}
}
