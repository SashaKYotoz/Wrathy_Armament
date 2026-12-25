package net.sashakyotoz.wrathy_armament.client.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.sashakyotoz.anitexlib.api.client.particle.render.GlowingParticleRenderType;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;

public class BeamSparklesParticle extends TextureSheetParticle {

    public BeamSparklesParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
        super(level, x, y, z);
        this.quadSize = Mth.randomBetween(level.getRandom(), 0.15f, 0.5f) + 0.1f;
        this.hasPhysics = true;
        this.gravity = 0.2F;
        this.xd = vx + (Math.random() * 2.0D - 1.0D) * (double) 0.2F;
        this.yd = vy + (Math.random() * 2.0D - 1.0D) * (double) 0.2F;
        this.zd = vz + (Math.random() * 2.0D - 1.0D) * (double) 0.2F;
        this.lifetime = 30;
    }

    public static ParticleProvider<SimpleParticleType> provider(SpriteSet spriteSet) {
        return (option, level, x, y, z, xSpeed, ySpeed, zSpeed) -> {
            BeamSparklesParticle particle = new BeamSparklesParticle(level, x, y, z, xSpeed, ySpeed, zSpeed);
            particle.pickSprite(spriteSet);
            return particle;
        };
    }

    public void tick() {
        super.tick();
        this.xd *= 0.95F;
        this.yd *= 0.95F;
        this.zd *= 0.95F;
        float progress = (float) this.age / this.lifetime;
        this.alpha = Mth.lerp(progress, 1F, 0);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return OnActionsTrigger.isOculusIn() ? ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT : GlowingParticleRenderType.INSTANCE;
    }
}
