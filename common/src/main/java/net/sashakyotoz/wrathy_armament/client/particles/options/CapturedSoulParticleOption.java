package net.sashakyotoz.wrathy_armament.client.particles.options;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.gameevent.PositionSource;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegistries;

public record CapturedSoulParticleOption(PositionSource source, int arrivalInTicks, float red, float green,
                                         float blue) implements ParticleOptions {
    public static final MapCodec<CapturedSoulParticleOption> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            PositionSource.CODEC.fieldOf("source").forGetter(CapturedSoulParticleOption::source),
            Codec.INT.fieldOf("arrivalInTicks").forGetter(CapturedSoulParticleOption::arrivalInTicks),
            Codec.FLOAT.fieldOf("red").forGetter(CapturedSoulParticleOption::red),
            Codec.FLOAT.fieldOf("green").forGetter(CapturedSoulParticleOption::green),
            Codec.FLOAT.fieldOf("blue").forGetter(CapturedSoulParticleOption::blue)
    ).apply(instance, CapturedSoulParticleOption::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, CapturedSoulParticleOption> STREAM_CODEC =
            StreamCodec.composite(PositionSource.STREAM_CODEC, CapturedSoulParticleOption::source,
                    ByteBufCodecs.VAR_INT, CapturedSoulParticleOption::arrivalInTicks,
                    ByteBufCodecs.FLOAT, CapturedSoulParticleOption::red,
                    ByteBufCodecs.FLOAT, CapturedSoulParticleOption::green,
                    ByteBufCodecs.FLOAT, CapturedSoulParticleOption::blue, CapturedSoulParticleOption::new);

    @Override
    public ParticleType<?> getType() {
        return WrathyArmamentMiscRegistries.CAPTURED_SOUL.get();
    }
}