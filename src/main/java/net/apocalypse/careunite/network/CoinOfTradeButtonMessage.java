package net.apocalypse.careunite.network;

import net.apocalypse.careunite.CaerulaArborMod;
import net.apocalypse.careunite.world.inventory.CoinOfTradeMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = CaerulaArborMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public record CoinOfTradeButtonMessage(int containerId, int buttonId) {
    @SubscribeEvent
    public static void registerMessage(FMLCommonSetupEvent event) {
        // 旧消息在 common setup 回调内直接分配 ID；延后注册，保留它们的编号。
        event.enqueueWork(() -> CaerulaArborMod.addNetworkMessage(CoinOfTradeButtonMessage.class,
                CoinOfTradeButtonMessage::encode, CoinOfTradeButtonMessage::new, CoinOfTradeButtonMessage::handle));
    }

    public CoinOfTradeButtonMessage(FriendlyByteBuf buffer) {
        this(buffer.readVarInt(), buffer.readVarInt());
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(containerId);
        buffer.writeVarInt(buttonId);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        ServerPlayer player = context.getSender();
        if (player != null) {
            context.enqueueWork(() -> {
                if (player.containerMenu instanceof CoinOfTradeMenu menu && menu.containerId == containerId) {
                    menu.clickMenuButton(player, buttonId);
                }
            });
        }
        context.setPacketHandled(true);
    }
}
