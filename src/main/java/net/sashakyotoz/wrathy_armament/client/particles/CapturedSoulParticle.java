package net.sashakyotoz.wrathy_armament.client.particles;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.util.Mth;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.client.particles.options.CapturedSoulParticleOption;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Optional;
import java.util.function.Consumer;

public class CapturedSoulParticle extends TextureSheetParticle {
    private final PositionSource target;
    private float rot;
    private float rotO;
    private float pitch;
    private float pitchO;

    public CapturedSoulParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, PositionSource pTarget, int pLifetime) {
        super(level, x, y, z, vx, vy, vz);
        this.quadSize = 0.75f;
        this.gravity = 0;
        this.target = pTarget;
        this.lifetime = pLifetime;
        Optional<Vec3> optional = pTarget.getPosition(level);
        if (optional.isPresent()) {
            Vec3 vec3 = optional.get();
            double d0 = x - vec3.x();
            double d1 = y - vec3.y();
            double d2 = z - vec3.z();
            this.rotO = this.rot = (float) Mth.atan2(d0, d2);
            this.pitchO = this.pitch = (float) Mth.atan2(d1, Math.sqrt(d0 * d0 + d2 * d2));
        }
    }

    @Override
    public void render(VertexConsumer buffer, Camera renderInfo, float partialTicks) {
        float f = Mth.sin(((float) this.age + partialTicks - ((float) Math.PI * 2F)) * 0.05F) * 2.0F;
        float f1 = Mth.lerp(partialTicks, this.rotO, this.rot);
        float f2 = Mth.lerp(partialTicks, this.pitchO, this.pitch) + ((float) Math.PI / 2F);
        Quaternionf quaternionf = new Quaternionf();
        quaternionf.rotationY(f1).rotateX(-f2).rotateY(f);
        this.renderRotatedQuad(buffer, renderInfo, quaternionf, partialTicks);
        quaternionf.rotationY(-(float) Math.PI + f1).rotateX(f2).rotateY(f);
        this.renderRotatedQuad(buffer, renderInfo, quaternionf, partialTicks);
    }

    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            Optional<Vec3> optional = this.target.getPosition(this.level);
            if (optional.isEmpty()) {
                this.remove();
            } else {
                int i = this.lifetime - this.age;
                double d0 = 1.0D / (double) i;
                Vec3 vec3 = optional.get();
                this.x = Mth.lerp(d0, this.x, vec3.x());
                this.y = Mth.lerp(d0, this.y, vec3.y());
                this.z = Mth.lerp(d0, this.z, vec3.z());
                this.setPos(this.x, this.y, this.z);
                double d1 = this.x - vec3.x();
                double d2 = this.y - vec3.y();
                double d3 = this.z - vec3.z();
                this.rotO = this.rot;
                this.rot = (float) Mth.atan2(d1, d3);
                this.pitchO = this.pitch;
                this.pitch = (float) Mth.atan2(d2, Math.sqrt(d1 * d1 + d3 * d3));
            }
        }
    }

    public int getLightColor(float pPartialTick) {
        return 240;
    }

    public static @NotNull CapturedSoulParticle.CapturedSoulParticleProvider provider(SpriteSet spriteSet) {
        return new CapturedSoulParticleProvider(spriteSet);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class CapturedSoulParticleProvider implements ParticleProvider<CapturedSoulParticleOption> {
        private final SpriteSet spriteSet;

        public CapturedSoulParticleProvider(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        public Particle createParticle(CapturedSoulParticleOption typeIn, @NotNull ClientLevel pLevel, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            CapturedSoulParticle particle = new CapturedSoulParticle(pLevel, x, y, z, xSpeed, ySpeed, zSpeed, typeIn.source(), typeIn.arrivalInTicks());
            particle.pickSprite(spriteSet);
            particle.setColor(typeIn.red(), typeIn.green(), typeIn.blue());
            return particle;
        }
    }
}