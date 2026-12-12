package net.sashakyotoz.wrathy_armament.fabric.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.sashakyotoz.wrathy_armament.common.network.WANetwork;
import net.sashakyotoz.wrathy_armament.common.network.WAPacket;

public final class FabricClientNetworking {
    private FabricClientNetworking() {
    }

    public static void sendToServer(ResourceLocation id, FriendlyByteBuf buffer) {
        ClientPlayNetworking.send(id, buffer);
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
