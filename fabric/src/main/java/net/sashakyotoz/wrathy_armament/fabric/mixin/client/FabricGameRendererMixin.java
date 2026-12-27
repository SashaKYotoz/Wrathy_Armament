package net.sashakyotoz.wrathy_armament.fabric.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.sashakyotoz.wrathy_armament.utils.OnClientActionsTrigger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class FabricGameRendererMixin {
    @Shadow
    @Final
    private Camera mainCamera;

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V", shift = At.Shift.AFTER))
    private void wrathy_armament$computeCameraAngles(DeltaTracker deltaTracker, CallbackInfo ci) {
        OnClientActionsTrigger.CameraAngles angles = OnClientActionsTrigger.computeCameraAngles(this.mainCamera.getYRot(), this.mainCamera.getXRot(), 0.0F);
        ((CameraInvoker) this.mainCamera).wrathy_armament$setRotation(angles.yaw(), angles.pitch());
        if (angles.roll() != 0.0F)
            this.mainCamera.rotation().rotateZ(-angles.roll() * Mth.DEG_TO_RAD);
    }
}
