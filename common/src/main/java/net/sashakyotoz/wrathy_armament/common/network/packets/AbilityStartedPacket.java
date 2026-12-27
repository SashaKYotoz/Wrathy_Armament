package net.sashakyotoz.wrathy_armament.common.network.packets;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.client.network.WAClientPacketHandlers;
import net.sashakyotoz.wrathy_armament.common.network.WAPacket;
import org.jetbrains.annotations.Nullable;

public record AbilityStartedPacket(int entityId, String animation) implements WAPacket {
    public static final Type<AbilityStartedPacket> TYPE = new Type<>(WrathyArmament.makeId("ability_started"));
    public static final StreamCodec<ByteBuf, AbilityStartedPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, AbilityStartedPacket::entityId,
            ByteBufCodecs.stringUtf8(64), AbilityStartedPacket::animation, AbilityStartedPacket::new);

    @Override
    public Type<AbilityStartedPacket> type() {
        return TYPE;
    }

    public static void handle(AbilityStartedPacket packet, @Nullable ServerPlayer sender) {
        WAClientPacketHandlers.handleAbilityStarted(packet);
    }
}
