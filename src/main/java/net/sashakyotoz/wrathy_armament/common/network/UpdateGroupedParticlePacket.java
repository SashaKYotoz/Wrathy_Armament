package net.sashakyotoz.wrathy_armament.common.network;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.sashakyotoz.wrathy_armament.WrathyArmament;

public record UpdateGroupedParticlePacket(ParticleType<?> particle, boolean overrideLimiter, double x, double y,
                                          double z, float xDist, float yDist, float zDist,
                                          float xSpeed, float ySpeed, float zSpeed,
                                          int count) implements CustomPacketPayload {
    public static final ResourceLocation ID = WrathyArmament.MOD.makeID("update_grouped_particle_packet");
    public static final Type<UpdateGroupedParticlePacket> TYPE = new Type<>(ID);
    public static final StreamCodec<FriendlyByteBuf, UpdateGroupedParticlePacket> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public UpdateGroupedParticlePacket decode(FriendlyByteBuf buf) {
            ParticleType<?> particle = BuiltInRegistries.PARTICLE_TYPE.get(buf.readResourceLocation());
            boolean overrideLimiter = buf.readBoolean();
            double x = buf.readDouble();
            double y = buf.readDouble();
            double z = buf.readDouble();
            float xDist = buf.readFloat();
            float yDist = buf.readFloat();
            float zDist = buf.readFloat();
            float xSpeed = buf.readFloat();
            float ySpeed = buf.readFloat();
            float zSpeed = buf.readFloat();
            int count = buf.readInt();
            return new UpdateGroupedParticlePacket(particle, overrideLimiter, x, y, z, xDist, yDist, zDist, xSpeed, ySpeed, zSpeed, count);
        }

        @Override
        public void encode(FriendlyByteBuf buf, UpdateGroupedParticlePacket packet) {
            buf.writeResourceLocation(BuiltInRegistries.PARTICLE_TYPE.getKey(packet.particle()));
            buf.writeBoolean(packet.overrideLimiter);
            buf.writeDouble(packet.x);
            buf.writeDouble(packet.y);
            buf.writeDouble(packet.z);
            buf.writeFloat(packet.xDist);
            buf.writeFloat(packet.yDist);
            buf.writeFloat(packet.zDist);
            buf.writeFloat(packet.xSpeed);
            buf.writeFloat(packet.ySpeed);
            buf.writeFloat(packet.zSpeed);
            buf.writeInt(packet.count);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        Minecraft minecraft = Minecraft.getInstance();
        if (count == 0) {
            try {
                minecraft.level.addAlwaysVisibleParticle((ParticleOptions) particle, true, x, y, z, xSpeed, ySpeed, zSpeed);
            } catch (Throwable throwable1) {
                WrathyArmament.log().warn("Could not spawn particle effect {}", particle);
            }
        } else {
            for (int i = 0; i < count; ++i) {
                double xOffset = minecraft.level.random.nextGaussian() * xDist;
                double yOffset = minecraft.level.random.nextGaussian() * yDist;
                double zOffset = minecraft.level.random.nextGaussian() * zDist;
                try {
                    minecraft.level.addAlwaysVisibleParticle((ParticleOptions) particle, true, x + xOffset, y + yOffset, z + zOffset, xSpeed, ySpeed, zSpeed);
                } catch (Throwable throwable) {
                    WrathyArmament.log().warn("Could not spawn particle effect {}", particle);
                }
            }
        }
    }
}