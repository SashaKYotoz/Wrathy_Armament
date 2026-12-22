package net.sashakyotoz.wrathy_armament.fabric.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.sashakyotoz.wrathy_armament.common.network.WANetwork;
import net.sashakyotoz.wrathy_armament.common.network.WAPacket;

public final class FabricClientNetworking {
    private FabricClientNetworking() {
    }

    public static void registerClientReceivers() {
        for (WANetwork.PacketType<?> type : WANetwork.TYPES) {
            if (!type.toServer())
                registerClientReceiver(type);
        }
    }

    private static <T extends WAPacket> void registerClientReceiver(WANetwork.PacketType<T> type) {
        ClientPlayNetworking.registerGlobalReceiver(type.id(), (client, handler, buffer, sender) -> {
            T packet = type.decoder().apply(buffer);
            client.execute(() -> type.handler().accept(packet, null));
        });
    }
}
