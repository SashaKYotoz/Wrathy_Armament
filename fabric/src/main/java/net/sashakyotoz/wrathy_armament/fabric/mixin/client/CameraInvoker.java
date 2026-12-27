package net.sashakyotoz.wrathy_armament.fabric.mixin.client;

import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Camera.class)
public interface CameraInvoker {
    @Invoker("setRotation")
    void wrathy_armament$setRotation(float yRot, float xRot);
}
