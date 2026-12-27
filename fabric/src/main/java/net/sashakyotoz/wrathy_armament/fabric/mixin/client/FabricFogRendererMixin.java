package net.sashakyotoz.wrathy_armament.fabric.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.sashakyotoz.wrathy_armament.utils.OnClientActionsTrigger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public abstract class FabricFogRendererMixin {
    @Shadow
    private static float fogRed;

    @Shadow
    private static float fogGreen;

    @Shadow
    private static float fogBlue;

    @Inject(method = "setupColor", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;clearColor(FFFF)V", ordinal = 1, shift = At.Shift.AFTER))
    private static void wrathy_armament$whitenFog(Camera camera, float partialTicks, ClientLevel level, int renderDistanceChunks, float bossColorModifier, CallbackInfo ci) {
        if (OnClientActionsTrigger.shouldWhitenFog(camera)) {
            fogRed = 1.0F;
            fogGreen = 1.0F;
            fogBlue = 1.0F;
            RenderSystem.clearColor(1.0F, 1.0F, 1.0F, 0.0F);
        }
    }
}
