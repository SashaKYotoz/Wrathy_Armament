package net.sashakyotoz.wrathy_armament.common.network.packets;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.sashakyotoz.wrathy_armament.client.network.WAClientPacketHandlers;
import net.sashakyotoz.wrathy_armament.common.network.WAPacket;
import org.jetbrains.annotations.Nullable;

public record AbilityStartedPacket(int entityId, String animation) implements WAPacket {
    public static final int MAX_ANIMATION_LENGTH = 64;

    public static AbilityStartedPacket read(FriendlyByteBuf buffer) {
        return new AbilityStartedPacket(buffer.readVarInt(), buffer.readUtf(MAX_ANIMATION_LENGTH));
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entityId);
        buffer.writeUtf(this.animation, MAX_ANIMATION_LENGTH);
    }

    public static void handle(AbilityStartedPacket packet, @Nullable ServerPlayer sender) {
        WAClientPacketHandlers.handleAbilityStarted(packet);
    }
}
