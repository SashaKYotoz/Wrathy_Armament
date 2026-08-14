package net.sashakyotoz.wrathy_armament.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.client.compat.BetterCombatCompat;
import net.sashakyotoz.wrathy_armament.client.compat.PlayerAnimationCompat;
import net.sashakyotoz.wrathy_armament.common.items.SwingParticleHolder;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;
import net.sashakyotoz.wrathy_armament.common.network.WANetworkingManager;
import net.sashakyotoz.wrathy_armament.common.network.packets.UpdateParticlePacket;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegistries;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mixin(ItemInHandLayer.class)
public class ItemInHandLayerMixin {

    @Unique
    private static final Map<UUID, Vector3d> wrathy_lastSwingPositions = new HashMap<>();

    @Inject(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", shift = At.Shift.AFTER))
    public void renderArmWithItem(LivingEntity pLivingEntity, ItemStack pItemStack, ItemDisplayContext pDisplayContext, HumanoidArm pArm, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, CallbackInfo ci) {
        if (!Minecraft.getInstance().isPaused() && pLivingEntity instanceof Player player && player.getUUID().equals(Minecraft.getInstance().player.getUUID()) && pItemStack.getItem() instanceof SwordLikeItem item) {
            boolean isBcSwinging = OnActionsTrigger.isBetterCombatIn() && BetterCombatCompat.isWeaponSwingInProgress();
            boolean isPaAnimating = OnActionsTrigger.isPlayerAnimatorIn() && PlayerAnimationCompat.isAnimationActive(player.getUUID());

            if (item.getSwingHolder(pLivingEntity, pItemStack) != null && (isBcSwinging || isPaAnimating)) {
                SwingParticleHolder swingContainer = item.getSwingHolder(pLivingEntity, pItemStack);
                CameraType cameraType = Minecraft.getInstance().options.getCameraType();
                Matrix4f localMatrix = new Matrix4f(pPoseStack.last().pose());
                double xR = cameraType == CameraType.THIRD_PERSON_FRONT ? Math.toRadians(pLivingEntity.getXRot()) : -Math.toRadians(pLivingEntity.getXRot());
                double yR = cameraType == CameraType.THIRD_PERSON_FRONT ? -Math.toRadians(pLivingEntity.getYRot()) : -Math.toRadians(pLivingEntity.getYRot() - 180);
                Vector4f relativePosition = new Vector4f().mulProject(localMatrix).rotateX((float) xR).rotateY((float) yR).mul(swingContainer.sizeMult());
                double x = pLivingEntity.getX() + relativePosition.x();
                double y = pLivingEntity.getY() + relativePosition.y() + 2 + ((swingContainer.sizeMult() - 1.5) * 0.3333);
                double z = pLivingEntity.getZ() + relativePosition.z();
                Vec3 lookAngle;
                if (cameraType == CameraType.THIRD_PERSON_BACK) {
                    lookAngle = pLivingEntity.getLookAngle().scale(swingContainer.sizeMult() * 4);
                    x -= lookAngle.x();
                    y -= lookAngle.y();
                    z -= lookAngle.z();
                } else if (cameraType == CameraType.THIRD_PERSON_FRONT) {
                    lookAngle = pLivingEntity.getLookAngle().scale((swingContainer.sizeMult() * 4.3333) - (swingContainer.sizeMult() - 3));
                    x += lookAngle.x();
                    y += lookAngle.y();
                    z += lookAngle.z();
                }
                Vector3d positions = new Vector3d(x, y, z);
                float xS = 0, yS = 0, zS = 0;

                if (swingContainer.particleType().equals(WrathyArmamentMiscRegistries.ZENITH_WAY.get())) {
                    Vector3d lastPos = wrathy_lastSwingPositions.get(player.getUUID());
                    if (lastPos != null && positions.distanceSquared(lastPos) < 16.0) {
                        xS = (float) (positions.x() - lastPos.x());
                        yS = (float) (positions.y() - lastPos.y());
                        zS = (float) (positions.z() - lastPos.z());
                    }
                    wrathy_lastSwingPositions.put(player.getUUID(), new Vector3d(positions.x(), positions.y(), positions.z()));
                }

                WANetworkingManager.sendToServer(new UpdateParticlePacket(swingContainer.particleType(), positions.x(), positions.y(), positions.z(), xS, yS, zS));
            }
        }
    }
}