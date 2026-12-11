package net.sashakyotoz.wrathy_armament.common.network;

import net.minecraft.network.FriendlyByteBuf;

public interface WAPacket {
    void write(FriendlyByteBuf buffer);
}
