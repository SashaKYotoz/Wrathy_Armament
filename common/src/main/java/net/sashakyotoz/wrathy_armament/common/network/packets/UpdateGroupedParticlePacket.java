package net.sashakyotoz.wrathy_armament.common.network.packets;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.sashakyotoz.wrathy_armament.client.network.WAClientPacketHandlers;
import net.sashakyotoz.wrathy_armament.common.network.WAPacket;
import org.jetbrains.annotations.Nullable;

public record UpdateGroupedParticlePacket(ParticleType<?> particle, boolean overrideLimiter, double x, double y, double z,
                                          float xDist, float yDist, float zDist,
                                          float xSpeed, float ySpeed, float zSpeed, int count) implements WAPacket {
    public static UpdateGroupedParticlePacket read(FriendlyByteBuf buffer) {
        ParticleType<?> particle = BuiltInRegistries.PARTICLE_TYPE.get(buffer.readResourceLocation());
        return new UpdateGroupedParticlePacket(particle, buffer.readBoolean(),
                buffer.readDouble(), buffer.readDouble(), buffer.readDouble(),
                buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                buffer.readInt());
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(BuiltInRegistries.PARTICLE_TYPE.getKey(particle));
        buffer.writeBoolean(overrideLimiter);
        buffer.writeDouble(x);
        buffer.writeDouble(y);
        buffer.writeDouble(z);
        buffer.writeFloat(xDist);
        buffer.writeFloat(yDist);
        buffer.writeFloat(zDist);
        buffer.writeFloat(xSpeed);
        buffer.writeFloat(ySpeed);
        buffer.writeFloat(zSpeed);
        buffer.writeInt(count);
    }

    public static void handle(UpdateGroupedParticlePacket packet, @Nullable ServerPlayer sender) {
        WAClientPacketHandlers.handleGroupedParticle(packet);
    }
}
