package net.sashakyotoz.wrathy_armament.common.network.packets;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;
import net.sashakyotoz.wrathy_armament.common.capabilities.ModCapabilities;

import java.util.UUID;
import java.util.function.Supplier;

public class SyncHalfZatoichiCapabilityPacket {
    private final UUID playerId;
    private final boolean isInAdrenalinMode;
    private final int pointsHealed;

    public SyncHalfZatoichiCapabilityPacket(UUID playerId, boolean isInAdrenalinMode, int pointsHealed) {
        this.playerId = playerId;
        this.isInAdrenalinMode = isInAdrenalinMode;
        this.pointsHealed = pointsHealed;
    }

    public SyncHalfZatoichiCapabilityPacket(FriendlyByteBuf buf) {
        this.playerId = buf.readUUID();
        this.isInAdrenalinMode = buf.readBoolean();
        this.pointsHealed = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeUUID(this.playerId);
        buf.writeBoolean(this.isInAdrenalinMode);
        buf.writeInt(this.pointsHealed);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            if (Minecraft.getInstance().level != null) {
                Player player = Minecraft.getInstance().level.getPlayerByUUID(this.playerId);
                if (player != null) {
                    player.getCapability(ModCapabilities.HALF_ZATOICHI_ABILITIES).ifPresent(cap -> {
                        cap.setInAdrenalinMode(this.isInAdrenalinMode);
                        cap.setPointsHealed(this.pointsHealed);
                    });
                }
            }
        });
        context.setPacketHandled(true);
        return true;
    }
}