package net.apocalypse.careunite.events.entity_specific;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.init.CaerulaArborModEnchantments;
import net.apocalypse.careunite.init.CaerulaArborModItems;
import net.apocalypse.careunite.item.HighmoreScytheItem;
import net.apocalypse.careunite.procedures.GiveLessArmorProcedure;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(value = {Dist.CLIENT})
public class HighmoreScytheAirAttackEvents {
    @SubscribeEvent
    public static void onLeftClick(PlayerInteractEvent.LeftClickEmpty event) {
        CaerulaArborMod.PACKET_HANDLER.sendToServer(new HighmoreScytheAirAttackMessage());
        execute(event.getLevel(), event.getPos().getX(), event.getPos().getY(), event.getPos().getZ(), event.getEntity());
    }

    @Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class HighmoreScytheAirAttackMessage {
        public HighmoreScytheAirAttackMessage() {
        }

        public static void buffer() {
        }

        public static void handler(Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                if (!context.getSender().level().hasChunkAt(context.getSender().blockPosition()))
                    return;
                execute(context.getSender().level(), context.getSender().getX(), context.getSender().getY(), context.getSender().getZ(), context.getSender());
            });
            context.setPacketHandled(true);
        }

        @SubscribeEvent
        public static void registerMessage(FMLCommonSetupEvent event) {
            CaerulaArborMod.addNetworkMessage(HighmoreScytheAirAttackMessage.class, (message1, buffer1) -> buffer(), buffer -> new HighmoreScytheAirAttackMessage(), (message, contextSupplier) -> handler(contextSupplier));
        }
    }


    private static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (entity == null)
            return;
        if ((entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == CaerulaArborModItems.HIGHMORE_SCYTHE.get()) {
            if ((entity instanceof Player _plr ? _plr.getAttackStrengthScale(0) : 0) >= 0.95) {
                LivingEntity _livEnt = (LivingEntity) entity;
                if (_livEnt.getMainHandItem().getItem() instanceof HighmoreScytheItem) {
                    _livEnt.getMainHandItem().getOrCreateTag().putString("geckoAnim", "animation.highmore_scythe.attack");
                }
                CaerulaArborMod.queueServerWork(10, () -> {
                    if (_livEnt.getMainHandItem().getItem() == CaerulaArborModItems.HIGHMORE_SCYTHE.get()) {
                        if (world instanceof Level _level) {
                            if (!_level.isClientSide()) {
                                _level.playSound(null, BlockPos.containing(x, y, z), ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:scythe_highmore")), SoundSource.PLAYERS, (float) 1.5, 1);
                            } else {
                                _level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("caerula_arbor_reunite:scythe_highmore")), SoundSource.PLAYERS, (float) 1.5, 1, false);
                            }
                        }
                        final Vec3 _center = new Vec3(x, (y + 0.5), z);
                        List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate(8 / 2d), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
                        for (Entity entityiterator : _entfound) {
                            if (entityiterator.distanceTo(entity) <= 4) {
                                if (entityiterator instanceof LivingEntity && !(entityiterator == entity)) {
                                    if (!(entityiterator instanceof TamableAnimal _tamIsTamedBy && entity instanceof LivingEntity _srcEnt ? _tamIsTamedBy.isOwnedBy(_srcEnt) : false)) {
                                        LivingEntity _livingEntity10 = (LivingEntity) entity;
                                        entityiterator.hurt(
                                                new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("caerula_arbor_reunite:highmore_attack"))),
                                                        entity),
                                                (float) ((_livingEntity10.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE)
                                                        ? _livingEntity10.getAttribute(Attributes.ATTACK_DAMAGE).getValue()
                                                        : 0) * (1.5 + 0.2 * _livEnt.getMainHandItem().getEnchantmentLevel(CaerulaArborModEnchantments.SYNESTHESIA.get()))));
                                        GiveLessArmorProcedure.execute(entityiterator, 15);
                                    }
                                }
                            }
                        }
                        if (!(new Object() {
                            public boolean checkGamemode(Entity _ent) {
                                if (_ent instanceof ServerPlayer _serverPlayer) {
                                    return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.CREATIVE;
                                } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                                    return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null
                                            && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.CREATIVE;
                                }
                                return false;
                            }
                        }.checkGamemode(entity))) {
                            ItemStack _ist = _livEnt.getMainHandItem();
                            if (_ist.hurt(1, RandomSource.create(), null)) {
                                _ist.shrink(1);
                                _ist.setDamageValue(0);
                            }
                        }
                    }
                });
            }
        }
    }
}