package net.sashakyotoz.wrathy_armament.client.renderer.livings;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.client.models.mobs.TrueEyeOfCthulhuModel;
import net.sashakyotoz.wrathy_armament.client.renderer.bosses.FixedDeathAnimationMobRenderer;
import net.sashakyotoz.wrathy_armament.common.entities.alive.TrueEyeOfCthulhu;

public class TrueEyeOfCthulhuRenderer extends FixedDeathAnimationMobRenderer<TrueEyeOfCthulhu, TrueEyeOfCthulhuModel<TrueEyeOfCthulhu>> {
    public TrueEyeOfCthulhuRenderer(EntityRendererProvider.Context context) {
        super(context, new TrueEyeOfCthulhuModel<>(context.bakeLayer(TrueEyeOfCthulhuModel.LAYER_LOCATION)), 0.5f);
    }

    @Override
    protected void setupRotations(TrueEyeOfCthulhu entity, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTicks, float scale) {
        super.setupRotations(entity, poseStack, ageInTicks, rotationYaw, partialTicks, scale);
        float pitch = entity.getViewXRot(partialTicks);
        poseStack.mulPose(Axis.XN.rotationDegrees(pitch));
    }

    @Override
    public ResourceLocation getTextureLocation(TrueEyeOfCthulhu pEntity) {
        return pEntity.isInAngryMode() ? WrathyArmament.MOD.makeID("textures/entity/evil_true_eye_of_cthulhu.png") : WrathyArmament.MOD.makeID("textures/entity/true_eye_of_cthulhu.png");
    }
}