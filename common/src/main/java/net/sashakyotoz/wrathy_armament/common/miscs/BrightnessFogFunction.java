package net.sashakyotoz.wrathy_armament.common.miscs;

import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegistries;

public class BrightnessFogFunction implements FogRenderer.MobEffectFogFunction {
    @Override
    public Holder<MobEffect> getMobEffect() {
        return WrathyArmamentMiscRegistries.BRIGHTNESS.getAsHolder();
    }

    @Override
    public void setupFog(FogRenderer.FogData fogData, LivingEntity entity, MobEffectInstance effectInstance, float viewDistance, float partialTicks) {
        float f = Mth.lerp(effectInstance.getBlendFactor(entity, partialTicks), viewDistance, 20F);
        fogData.start = fogData.mode == FogRenderer.FogMode.FOG_SKY ? 0.25F : f * 0.95F;
        fogData.end = f;
    }

    @Override
    public float getModifiedVoidDarkness(LivingEntity entity, MobEffectInstance effectInstance, float darknessFactor, float partialTicks) {
        return 1.0F - effectInstance.getBlendFactor(entity, partialTicks);
    }
}