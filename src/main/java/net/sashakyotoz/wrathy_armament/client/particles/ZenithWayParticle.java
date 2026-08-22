package net.sashakyotoz.wrathy_armament.client.particles;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.particle.render.GlowingParticleRenderType;
import org.jetbrains.annotations.NotNull;

public class ZenithWayParticle extends TextureSheetParticle {

    private final float startQuadSize;
    private final Vec3 startPoint;
    private final Vec3 endPoint;

    public ZenithWayParticle(ClientLevel world, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        super(world, x, y, z);
        this.xd = 0;
        this.yd = 0;
        this.zd = 0;
        this.hasPhysics = false;
        this.quadSize = 0.325F * (this.random.nextFloat() * this.random.nextFloat() * 1.0F + 0.75F);
        this.startQuadSize = 0.35F + (float) this.random.nextGaussian() * 0.25F;
        this.lifetime = 12;

        this.endPoint = new Vec3(x, y, z);
        this.startPoint = new Vec3(x - xSpeed, y - ySpeed, z - zSpeed);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return GlowingParticleRenderType.INSTANCE;
    }

    @Override
    public void tick() {
        super.tick();
        float progress = (float) this.age / this.lifetime;
        this.quadSize = Mth.lerp(progress, startQuadSize, 0);
        this.alpha = Mth.lerp(progress, 1F, 0);
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        Vec3 camPos = camera.getPosition();
        Vec3 viewDir = new Vec3(camera.getLookVector());

        float minU = this.getU0();
        float maxU = this.getU1();
        float minV = this.getV0();
        float maxV = this.getV1();

        Vec3 current = this.endPoint.subtract(camPos);
        Vec3 prev = this.startPoint.subtract(camPos);

        Vec3 dir = current.subtract(prev);
        if (dir.lengthSqr() < 0.0001) return;
        dir = dir.normalize();

        Vec3 offset = dir.cross(viewDir).normalize().scale(this.quadSize);

        Vec3 left1 = prev.add(offset);
        Vec3 right1 = prev.subtract(offset);
        Vec3 left2 = current.add(offset);
        Vec3 right2 = current.subtract(offset);

        int r = (int) (this.rCol * 255.0F);
        int g = (int) (this.gCol * 255.0F);
        int b = (int) (this.bCol * 255.0F);
        int a = (int) (this.alpha * 255.0F);
        int light = this.getLightColor(partialTicks);

        buffer.addVertex((float) left1.x, (float) left1.y, (float) left1.z).setUv(maxU, maxV).setColor(r, g, b, a).setLight(light);
        buffer.addVertex((float) left2.x, (float) left2.y, (float) left2.z).setUv(maxU, minV).setColor(r, g, b, a).setLight(light);
        buffer.addVertex((float) right2.x, (float) right2.y, (float) right2.z).setUv(minU, minV).setColor(r, g, b, a).setLight(light);
        buffer.addVertex((float) right1.x, (float) right1.y, (float) right1.z).setUv(minU, maxV).setColor(r, g, b, a).setLight(light);

        buffer.addVertex((float) right1.x, (float) right1.y, (float) right1.z).setUv(minU, maxV).setColor(r, g, b, a).setLight(light);
        buffer.addVertex((float) right2.x, (float) right2.y, (float) right2.z).setUv(minU, minV).setColor(r, g, b, a).setLight(light);
        buffer.addVertex((float) left2.x, (float) left2.y, (float) left2.z).setUv(maxU, minV).setColor(r, g, b, a).setLight(light);
        buffer.addVertex((float) left1.x, (float) left1.y, (float) left1.z).setUv(maxU, maxV).setColor(r, g, b, a).setLight(light);
    }

    public static @NotNull ZenithWayParticleProvider provider(SpriteSet spriteSet) {
        return new ZenithWayParticleProvider(spriteSet);
    }

    public static class ZenithWayParticleProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet spriteSet;

        public ZenithWayParticleProvider(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        public Particle createParticle(@NotNull SimpleParticleType typeIn, @NotNull ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            ZenithWayParticle particle = new ZenithWayParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed);
            particle.pickSprite(spriteSet);
            return particle;
        }
    }
}