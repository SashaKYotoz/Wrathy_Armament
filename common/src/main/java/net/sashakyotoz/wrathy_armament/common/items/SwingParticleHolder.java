package net.sashakyotoz.wrathy_armament.common.items;

import net.minecraft.core.particles.ParticleType;
import org.jetbrains.annotations.Nullable;

public record SwingParticleHolder(@Nullable ParticleType<?> particleType, int ribbonColor, boolean ribbonGlow,
                                  float ribbonLength, int accentInterval, boolean accentStreak) {
    public static SwingParticleHolder ribbon(int color, boolean glow, float length) {
        return new SwingParticleHolder(null, color, glow, length, 0, false);
    }

    public static SwingParticleHolder ribbon(int color, boolean glow, float length, ParticleType<?> accent, int accentInterval) {
        return new SwingParticleHolder(accent, color, glow, length, accentInterval, false);
    }

    public SwingParticleHolder streaked() {
        return new SwingParticleHolder(particleType, ribbonColor, ribbonGlow, ribbonLength, accentInterval, true);
    }
}
