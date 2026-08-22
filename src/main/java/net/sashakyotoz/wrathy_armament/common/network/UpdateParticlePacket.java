package net.sashakyotoz.wrathy_armament.common.network;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.sashakyotoz.wrathy_armament.WrathyArmament;

public record UpdateParticlePacket<T extends ParticleType<?>>(double x, double y, double z, float xSpeed, float ySpeed, float zSpeed, T particle) implements CustomPacketPayload {
    public static final StreamCodec<FriendlyByteBuf, UpdateParticlePacket> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public UpdateParticlePacket decode(FriendlyByteBuf buf) {
            double x = buf.readDouble();
            double y = buf.readDouble();
            double z = buf.readDouble();
            float xSpeed = buf.readFloat();
            float ySpeed = buf.readFloat();
            float zSpeed = buf.readFloat();
            ParticleType<?> particle = BuiltInRegistries.PARTICLE_TYPE.get(buf.readResourceLocation());
            return new UpdateParticlePacket<>(x, y, z, xSpeed, ySpeed, zSpeed, particle);
        }

        @Override
        public void encode(FriendlyByteBuf buf, UpdateParticlePacket packet) {
            buf.writeDouble(packet.x());
            buf.writeDouble(packet.y());
            buf.writeDouble(packet.z());
            buf.writeFloat(packet.xSpeed());
            buf.writeFloat(packet.ySpeed());
            buf.writeFloat(packet.zSpeed());
            buf.writeResourceLocation(BuiltInRegistries.PARTICLE_TYPE.getKey(packet.particle()));
        }
    };
    public static final ResourceLocation ID = WrathyArmament.MOD.makeID("update_particle_packet");
    public static final Type<UpdateParticlePacket> TYPE = new Type<>(ID);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> PacketDistributor.sendToAllPlayers(new UpdateGroupedParticlePacket(particle, particle.getOverrideLimiter(), x, y, z, 0, 0, 0, xSpeed, ySpeed, zSpeed, 1)));
    }
}