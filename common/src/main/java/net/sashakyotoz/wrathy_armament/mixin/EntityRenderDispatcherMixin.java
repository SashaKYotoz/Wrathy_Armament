package net.sashakyotoz.wrathy_armament.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.MoonLord;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.core.MoonLordPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Inject(method = "renderHitbox", at = @At("HEAD"))
    private static void wrathy_armament$renderMoonLordPartHitboxes(PoseStack poseStack, VertexConsumer buffer, Entity entity, float partialTicks, float red, float green, float blue, CallbackInfo ci) {
        if (!(entity instanceof MoonLord moonLord))
            return;
        double offsetX = -Mth.lerp(partialTicks, entity.xOld, entity.getX());
        double offsetY = -Mth.lerp(partialTicks, entity.yOld, entity.getY());
        double offsetZ = -Mth.lerp(partialTicks, entity.zOld, entity.getZ());
        for (MoonLordPart part : moonLord.getMainParts()) {
            poseStack.pushPose();
            poseStack.translate(
                    offsetX + Mth.lerp(partialTicks, part.xOld, part.getX()),
                    offsetY + Mth.lerp(partialTicks, part.yOld, part.getY()),
                    offsetZ + Mth.lerp(partialTicks, part.zOld, part.getZ()));
            LevelRenderer.renderLineBox(poseStack, buffer, part.getBoundingBox().move(-part.getX(), -part.getY(), -part.getZ()), 0.25F, 1.0F, 0.0F, 1.0F);
            poseStack.popPose();
        }
    }
}
