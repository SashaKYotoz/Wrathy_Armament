package net.sashakyotoz.wrathy_armament.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public class SwingParticleAnchor {
    public static int entityId = -1;
    public static Vec3 origin = Vec3.ZERO;
    public static final Matrix4f INVERSE_ROOT = new Matrix4f();

    public static void begin(LivingEntity entity, float partialTicks, PoseStack poseStack, Vec3 renderOffset) {
        entityId = entity.getId();
        origin = entity.getPosition(partialTicks).add(renderOffset);
        INVERSE_ROOT.set(poseStack.last().pose()).invert();
    }

    public static Vec3 toWorld(LivingEntity entity, PoseStack poseStack, float x, float y, float z) {
        if (entity.getId() != entityId)
            return null;
        Vector4f local = new Matrix4f(INVERSE_ROOT).mul(poseStack.last().pose()).transform(new Vector4f(x, y, z, 1.0F));
        return origin.add(local.x(), local.y(), local.z());
    }
}
