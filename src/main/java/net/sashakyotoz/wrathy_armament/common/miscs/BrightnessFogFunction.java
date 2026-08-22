package net.sashakyotoz.wrathy_armament.common.miscs;

import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegs;

@OnlyIn(Dist.CLIENT)
public class BrightnessFogFunction implements FogRenderer.MobEffectFogFunction {
    @Override
    public DeferredHolder<MobEffect, BrightnessMobEffect> getMobEffect() {
        return WrathyArmamentMiscRegs.BRIGHTNESS;
    }

    @Override
    public void setupFog(FogRenderer.FogData fogData, LivingEntity entity, MobEffectInstance effectInstance, float viewDistance, float partialTicks) {
        fogData.start = 1;
        fogData.end = 1;
    }

    @Override
    public float getModifiedVoidDarkness(LivingEntity entity, MobEffectInstance effectInstance, float darknessFactor, float partialTicks) {
        return 1;
    }
}