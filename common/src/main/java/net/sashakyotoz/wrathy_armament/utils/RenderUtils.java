package net.sashakyotoz.wrathy_armament.utils;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class RenderUtils {

    public static void renderBeam(Mob entity, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, RenderType type) {
        boolean hasTarget = entity.getTarget() != null;
        float gameTime = entity.level().getGameTime() + pPartialTicks;
        float timeMod = gameTime * 0.5F % 1.0F;
        float eyeHeightOffset = entity.getEyeHeight() - (hasTarget ? 0.1F : 0.15F);

        pPoseStack.pushPose();
        pPoseStack.translate(0.0F, eyeHeightOffset, 0.0F);

        Vec3 startPos = getPosition(entity, eyeHeightOffset, pPartialTicks);
        Vec3 endPos;
        if (hasTarget) {
            endPos = getPosition(entity.getTarget(), entity.getTarget().getBbHeight() * 0.5D, pPartialTicks).add(0, 1, 0);
        } else {
            endPos = getPosition(posOfViewing(entity), 1.0D);
        }

        Vec3 delta = endPos.subtract(startPos);
        float length = (float) (delta.length() + 1.0D);
        delta = delta.normalize();

        float pitch = (float) Math.acos(delta.y);
        float yaw = (float) Math.atan2(delta.z, delta.x);

        if (hasTarget) {
            float modifier = Math.max(getOscillatingValue(entity.tickCount, 3), 0.25F);
            pPoseStack.scale(modifier, modifier, modifier);
        }

        float radToDeg = 180.0F / (float) Math.PI;
        pPoseStack.mulPose(Axis.YP.rotationDegrees(90.0F - yaw * radToDeg));
        pPoseStack.mulPose(Axis.XP.rotationDegrees(pitch * radToDeg));

        float animationTime = gameTime * 0.05F * -1.5F;
        int greenColor = hasTarget ? 175 : 125;
        float pi = (float) Math.PI;

        float cos1 = Mth.cos(animationTime + pi * 0.75F) * 0.6F;
        float sin1 = Mth.sin(animationTime + pi * 0.75F) * 0.6F;
        float cos2 = Mth.cos(animationTime + pi * 0.25F) * 0.6F;
        float sin2 = Mth.sin(animationTime + pi * 0.25F) * 0.6F;
        float cos3 = Mth.cos(animationTime + pi * 1.25F) * 0.6F;
        float sin3 = Mth.sin(animationTime + pi * 1.25F) * 0.6F;
        float cos4 = Mth.cos(animationTime + pi * 1.75F) * 0.6F;
        float sin4 = Mth.sin(animationTime + pi * 1.75F) * 0.6F;

        float cos5 = Mth.cos(animationTime + pi) * 0.4F;
        float sin5 = Mth.sin(animationTime + pi) * 0.4F;
        float cos6 = Mth.cos(animationTime) * 0.4F;
        float sin6 = Mth.sin(animationTime) * 0.4F;
        float cos7 = Mth.cos(animationTime + pi * 0.5F) * 0.4F;
        float sin7 = Mth.sin(animationTime + pi * 0.5F) * 0.4F;
        float cos8 = Mth.cos(animationTime + pi * 1.5F) * 0.4F;
        float sin8 = Mth.sin(animationTime + pi * 1.5F) * 0.4F;

        float vOffset = -1.0F + timeMod;
        float vLength = length * 2.5F + vOffset;

        VertexConsumer consumer = pBuffer.getBuffer(type);
        PoseStack.Pose lastPose = pPoseStack.last();
        Matrix4f poseMatrix = lastPose.pose();
        Matrix3f normalMatrix = lastPose.normal();

        vertex(consumer, poseMatrix, normalMatrix, cos5, length, sin5, 25, greenColor, 255, 0.4999F, vLength);
        vertex(consumer, poseMatrix, normalMatrix, cos5, 0.0F, sin5, 25, greenColor, 255, 0.4999F, vOffset);
        vertex(consumer, poseMatrix, normalMatrix, cos6, 0.0F, sin6, 25, greenColor, 255, 0.0F, vOffset);
        vertex(consumer, poseMatrix, normalMatrix, cos6, length, sin6, 25, greenColor, 255, 0.0F, vLength);

        vertex(consumer, poseMatrix, normalMatrix, cos7, length, sin7, 25, greenColor, 255, 0.4999F, vLength);
        vertex(consumer, poseMatrix, normalMatrix, cos7, 0.0F, sin7, 25, greenColor, 255, 0.4999F, vOffset);
        vertex(consumer, poseMatrix, normalMatrix, cos8, 0.0F, sin8, 25, greenColor, 255, 0.0F, vOffset);
        vertex(consumer, poseMatrix, normalMatrix, cos8, length, sin8, 25, greenColor, 255, 0.0F, vLength);

        float uvTickOffset = (entity.tickCount % 2 == 0) ? 0.5F : 0.0F;

        vertex(consumer, poseMatrix, normalMatrix, cos1, length, sin1, 25, greenColor, 255, 0.5F, uvTickOffset + 0.5F);
        vertex(consumer, poseMatrix, normalMatrix, cos2, length, sin2, 25, greenColor, 255, 1.0F, uvTickOffset + 0.5F);
        vertex(consumer, poseMatrix, normalMatrix, cos4, length, sin4, 25, greenColor, 255, 1.0F, uvTickOffset);
        vertex(consumer, poseMatrix, normalMatrix, cos3, length, sin3, 25, greenColor, 255, 0.5F, uvTickOffset);

        pPoseStack.popPose();
    }

    private static BlockPos posOfViewing(LivingEntity entity) {
        Vec3 start = entity.getEyePosition(1.0F);
        Vec3 end = start.add(entity.getViewVector(1.0F).scale(32.0D));
        ClipContext context = new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, entity);
        return entity.level().clip(context).getBlockPos();
    }

    private static Vec3 getPosition(LivingEntity entity, double yOffset, float partialTick) {
        double x = Mth.lerp(partialTick, entity.xOld, entity.getX());
        double y = Mth.lerp(partialTick, entity.yOld, entity.getY()) + yOffset;
        double z = Mth.lerp(partialTick, entity.zOld, entity.getZ());
        return new Vec3(x, y, z);
    }

    private static Vec3 getPosition(BlockPos pos, double yOffset) {
        return new Vec3(pos.getX() + 0.5D, pos.getY() + yOffset, pos.getZ() + 0.5D);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f pose, Matrix3f normal, float x, float y, float z, int r, int g, int b, float u, float v) {
        consumer.vertex(pose, x, y, z)
                .color(r, g, b, 200)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(15728880)
                .normal(normal, 0.0F, 1.0F, 0.0F)
                .endVertex();
    }

    public static void renderTongue(Mob entity, Player target, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, RenderType type) {
        float gameTime = entity.level().getGameTime() + pPartialTicks;
        float timeMod = gameTime * 0.2F % 1.0F;
        float eyeHeightOffset = entity.getEyeHeight() - 0.2F;

        pPoseStack.pushPose();
        pPoseStack.translate(0.0F, eyeHeightOffset, 0.0F);

        Vec3 startPos = getPosition(entity, eyeHeightOffset, pPartialTicks);
        Vec3 endPos = getPosition(target, target.getBbHeight() * 0.5D, pPartialTicks);

        Vec3 delta = endPos.subtract(startPos);
        float length = (float) delta.length();
        delta = delta.normalize();

        float pitch = (float) Math.acos(delta.y);
        float yaw = (float) Math.atan2(delta.z, delta.x);

        float radToDeg = 180.0F / (float) Math.PI;
        pPoseStack.mulPose(Axis.YP.rotationDegrees(90.0F - yaw * radToDeg));
        pPoseStack.mulPose(Axis.XP.rotationDegrees(pitch * radToDeg));

        float vOffset = -1.0F + timeMod;
        float vLength = length * 0.5F + vOffset;

        VertexConsumer consumer = pBuffer.getBuffer(type);
        PoseStack.Pose lastPose = pPoseStack.last();
        Matrix4f poseMatrix = lastPose.pose();
        Matrix3f normalMatrix = lastPose.normal();

        float w = 0.1F;

        vertex(consumer, poseMatrix, normalMatrix, -w, length, -w, 255, 255, 255, 0.499F, vLength);
        vertex(consumer, poseMatrix, normalMatrix, -w, 0.0F, -w, 255, 255, 255, 0.499F, vOffset);
        vertex(consumer, poseMatrix, normalMatrix, w, 0.0F, w, 255, 255, 255, 0.0F, vOffset);
        vertex(consumer, poseMatrix, normalMatrix, w, length, w, 255, 255, 255, 0.0F, vLength);

        vertex(consumer, poseMatrix, normalMatrix, -w, length, w, 255, 255, 255, 0.499F, vLength);
        vertex(consumer, poseMatrix, normalMatrix, -w, 0.0F, w, 255, 255, 255, 0.499F, vOffset);
        vertex(consumer, poseMatrix, normalMatrix, w, 0.0F, -w, 255, 255, 255, 0.0F, vOffset);
        vertex(consumer, poseMatrix, normalMatrix, w, length, -w, 255, 255, 255, 0.0F, vLength);

        pPoseStack.popPose();
    }

    public static float getOscillatingValue(int tickCount, int periodInSeconds) {
        int periodInTicks = periodInSeconds * 20;
        double phase = (2 * Math.PI * (tickCount % periodInTicks)) / periodInTicks;
        return (float) (0.5f * (1 + Math.sin(phase)));
    }

    public static float getOscillatingWithNegativeValue(int tickCount, int periodInSeconds) {
        int periodInTicks = periodInSeconds * 20;
        double phase = (2 * Math.PI * (tickCount % periodInTicks)) / periodInTicks;
        return (float) (0.5f * Math.sin(phase));
    }
}