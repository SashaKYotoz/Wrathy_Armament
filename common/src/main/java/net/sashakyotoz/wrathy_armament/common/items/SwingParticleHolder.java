package net.sashakyotoz.wrathy_armament.common.items;

import net.minecraft.core.particles.ParticleType;
import org.jetbrains.annotations.Nullable;

public record SwingParticleHolder(@Nullable ParticleType<?> particleType, float sizeMult, int ribbonColor, boolean ribbonGlow,
                                  float ribbonLength, int accentInterval, boolean accentStreak) {
    public static final int NO_RIBBON = -1;

    public SwingParticleHolder(ParticleType<?> particleType, float sizeMult) {
        this(particleType, sizeMult, NO_RIBBON, false, 0.0F, 0, false);
    }

    public static SwingParticleHolder ribbon(int color, boolean glow, float length) {
        return new SwingParticleHolder(null, 1.0F, color, glow, length, 0, false);
    }

    public static SwingParticleHolder ribbon(int color, boolean glow, float length, ParticleType<?> accent, float accentSize, int accentInterval) {
        return new SwingParticleHolder(accent, accentSize, color, glow, length, accentInterval, false);
    }

    public SwingParticleHolder streaked() {
        return new SwingParticleHolder(particleType, sizeMult, ribbonColor, ribbonGlow, ribbonLength, accentInterval, true);
    }

    public boolean hasRibbon() {
        return ribbonColor != NO_RIBBON;
    }
}
