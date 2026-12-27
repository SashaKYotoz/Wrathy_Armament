package net.sashakyotoz.wrathy_armament.fabric.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.sashakyotoz.wrathy_armament.common.network.WANetwork;
import net.sashakyotoz.wrathy_armament.common.network.WAPacket;
import net.sashakyotoz.wrathy_armament.fabric.FabricVersionCheck;

public final class FabricClientNetworking {
    private FabricClientNetworking() {
    }

    public static void registerClientReceivers() {
        ClientConfigurationNetworking.registerGlobalReceiver(FabricVersionCheck.TYPE, (packet, context) -> {
            if (!packet.serverVersion().equals(FabricVersionCheck.modVersion()))
                context.responseSender().disconnect(packet.mismatchMessage());
        });
        for (WANetwork.PacketType<?> type : WANetwork.TYPES) {
            if (!type.toServer())
                registerClientReceiver(type);
        }
    }

    private static <T extends WAPacket> void registerClientReceiver(WANetwork.PacketType<T> type) {
        ClientPlayNetworking.registerGlobalReceiver(type.id(), (packet, context) -> type.handler().accept(packet, null));
    }
}
