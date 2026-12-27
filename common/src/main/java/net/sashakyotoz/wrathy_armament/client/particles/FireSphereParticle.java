package net.sashakyotoz.wrathy_armament.client.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.sashakyotoz.anitexlib.api.client.particle.custom.CircleLikeParticle;
import net.sashakyotoz.wrathy_armament.client.particles.options.FireSphereParticleOption;
import org.joml.Vector3f;

public class FireSphereParticle extends CircleLikeParticle {
    private final float maxScale;
    private final boolean isReversed;
    private final boolean toScale;

    public FireSphereParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, float maxScale, boolean isReversed, boolean toScale) {
        super(level, x, y, z, vx, vy, vz);
        this.quadSize = 1;
        this.hasPhysics = false;
        this.lifetime = 60;
        this.isReversed = isReversed;
        this.toScale = toScale;
        this.gravity = 0;
        this.maxScale = maxScale;
        this.setParticleSpeed(0, 0, 0);
        this.setAlpha(0.75f);
    }

    public static ParticleProvider<FireSphereParticleOption> fireSphereProvider(SpriteSet spriteSet) {
        return (option, level, x, y, z, xSpeed, ySpeed, zSpeed) -> {
            FireSphereParticle particle = new FireSphereParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, option.maxScale(), option.isReversed(), option.toScale());
            particle.endColor = new Vector3f(option.redColor(), option.greenColor(), option.blueColor());
            particle.setColor(option.redColor(), option.greenColor(), option.blueColor());
            return particle;
        };
    }

    @Override
    public void tick() {
        super.tick();
        if (this.toScale) {
            if (this.isReversed)
                this.quadSize += this.quadSize > maxScale / 10f ? -0.05f : 0;
            else
                this.quadSize += this.quadSize < maxScale ? 0.05f : 0;
        } else
            this.quadSize = this.maxScale;
        this.rCol += this.rCol > 0.025f ? -0.025f : 0;
        this.gCol += this.gCol > 0.025f ? -0.025f : 0;
        this.bCol += this.bCol > 0.025f ? -0.025f : 0;
        this.alpha += this.alpha > 0.05f ? -0.025f : 0;
    }
}
