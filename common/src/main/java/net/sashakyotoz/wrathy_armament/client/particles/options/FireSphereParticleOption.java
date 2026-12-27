package net.sashakyotoz.wrathy_armament.client.particles.options;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegistries;

public record FireSphereParticleOption(float maxScale, boolean toScale, boolean isReversed, float redColor,
                                       float greenColor, float blueColor) implements ParticleOptions {
    public static final MapCodec<FireSphereParticleOption> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.FLOAT.fieldOf("maxScale").forGetter(FireSphereParticleOption::maxScale),
            Codec.BOOL.fieldOf("toScale").forGetter(FireSphereParticleOption::toScale),
            Codec.BOOL.fieldOf("isReversed").forGetter(FireSphereParticleOption::isReversed),
            Codec.FLOAT.fieldOf("redColor").forGetter(FireSphereParticleOption::redColor),
            Codec.FLOAT.fieldOf("greenColor").forGetter(FireSphereParticleOption::greenColor),
            Codec.FLOAT.fieldOf("blueColor").forGetter(FireSphereParticleOption::blueColor)
    ).apply(instance, FireSphereParticleOption::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FireSphereParticleOption> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.FLOAT, FireSphereParticleOption::maxScale,
                    ByteBufCodecs.BOOL, FireSphereParticleOption::toScale,
                    ByteBufCodecs.BOOL, FireSphereParticleOption::isReversed,
                    ByteBufCodecs.FLOAT, FireSphereParticleOption::redColor,
                    ByteBufCodecs.FLOAT, FireSphereParticleOption::greenColor,
                    ByteBufCodecs.FLOAT, FireSphereParticleOption::blueColor, FireSphereParticleOption::new);

    @Override
    public ParticleType<?> getType() {
        return WrathyArmamentMiscRegistries.FIRE_SPHERE.get();
    }
}