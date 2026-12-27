package net.sashakyotoz.wrathy_armament.common.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.sashakyotoz.wrathy_armament.common.network.packets.AbilityStartedPacket;
import net.sashakyotoz.wrathy_armament.platform.WAPlatform;

import java.util.List;
import java.util.function.BiConsumer;

public class WANetwork {
    public static final PacketType<AbilityStartedPacket> ABILITY_STARTED = new PacketType<>(
            AbilityStartedPacket.TYPE, false, AbilityStartedPacket.STREAM_CODEC, AbilityStartedPacket::handle);

    public static final List<PacketType<?>> TYPES = List.of(ABILITY_STARTED);

    public static void sendToPlayersTracking(ServerPlayer player, WAPacket packet) {
        WAPlatform.INSTANCE.sendToPlayersTracking(player, packet);
    }

    public record PacketType<T extends WAPacket>(CustomPacketPayload.Type<T> id, boolean toServer,
                                                 StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                 BiConsumer<T, ServerPlayer> handler) {
    }
}
