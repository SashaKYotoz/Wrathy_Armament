package net.sashakyotoz.wrathy_armament.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.network.packets.AbilityStartedPacket;
import net.sashakyotoz.wrathy_armament.platform.WAPlatform;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class WANetwork {
    public static final ResourceLocation CHANNEL = WrathyArmament.makeId("messages");
    public static final String PROTOCOL_VERSION = "3";

    public static final PacketType<AbilityStartedPacket> ABILITY_STARTED = new PacketType<>(
            WrathyArmament.makeId("ability_started"), AbilityStartedPacket.class, false,
            AbilityStartedPacket::read, AbilityStartedPacket::handle);

    public static final List<PacketType<?>> TYPES = List.of(ABILITY_STARTED);

    @SuppressWarnings("unchecked")
    public static <T extends WAPacket> PacketType<T> typeOf(T packet) {
        for (PacketType<?> type : TYPES) {
            if (type.type() == packet.getClass())
                return (PacketType<T>) type;
        }
        throw new IllegalArgumentException("Unregistered packet " + packet.getClass().getName());
    }

    public static void sendToServer(WAPacket packet) {
        WAPlatform.INSTANCE.sendToServer(packet);
    }

    public static void sendToPlayer(ServerPlayer player, WAPacket packet) {
        WAPlatform.INSTANCE.sendToPlayer(player, packet);
    }

    public static void sendToPlayersTracking(ServerPlayer player, WAPacket packet) {
        WAPlatform.INSTANCE.sendToPlayersTracking(player, packet);
    }

    public static void sendToPlayersTrackingAndSelf(ServerPlayer player, WAPacket packet) {
        WAPlatform.INSTANCE.sendToPlayersTrackingAndSelf(player, packet);
    }

    public static void sendToAll(MinecraftServer server, WAPacket packet) {
        WAPlatform.INSTANCE.sendToAll(server, packet);
    }

    public record PacketType<T extends WAPacket>(ResourceLocation id, Class<T> type, boolean toServer,
                                                 Function<FriendlyByteBuf, T> decoder,
                                                 BiConsumer<T, ServerPlayer> handler) {
    }
}
