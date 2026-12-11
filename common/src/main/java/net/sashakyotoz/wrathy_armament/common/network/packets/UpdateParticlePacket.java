package net.sashakyotoz.wrathy_armament.common.network.packets;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.sashakyotoz.wrathy_armament.common.network.WANetwork;
import net.sashakyotoz.wrathy_armament.common.network.WAPacket;
import org.jetbrains.annotations.Nullable;

public record UpdateParticlePacket(ParticleType<?> particle, double x, double y, double z,
                                   float xSpeed, float ySpeed, float zSpeed) implements WAPacket {
    public static UpdateParticlePacket read(FriendlyByteBuf buffer) {
        ParticleType<?> particle = BuiltInRegistries.PARTICLE_TYPE.get(buffer.readResourceLocation());
        return new UpdateParticlePacket(particle, buffer.readDouble(), buffer.readDouble(), buffer.readDouble(),
                buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(BuiltInRegistries.PARTICLE_TYPE.getKey(particle));
        buffer.writeDouble(x);
        buffer.writeDouble(y);
        buffer.writeDouble(z);
        buffer.writeFloat(xSpeed);
        buffer.writeFloat(ySpeed);
        buffer.writeFloat(zSpeed);
    }

    public static void handle(UpdateParticlePacket packet, @Nullable ServerPlayer sender) {
        if (sender == null)
            return;
        WANetwork.sendToAll(sender.server, new UpdateGroupedParticlePacket(packet.particle, false, packet.x, packet.y, packet.z,
                0, 0, 0, packet.xSpeed, packet.ySpeed, packet.zSpeed, 1));
    }
}
