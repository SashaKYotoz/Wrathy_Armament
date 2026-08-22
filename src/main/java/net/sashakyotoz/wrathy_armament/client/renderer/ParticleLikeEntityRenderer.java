package net.sashakyotoz.wrathy_armament.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.client.models.technical.ParticleLikeEntityModel;
import net.sashakyotoz.wrathy_armament.common.entities.technical.ParticleEntity;

public class ParticleLikeEntityRenderer extends EntityRenderer<ParticleEntity> {
    private static final ResourceLocation FIRE_CIRCLE = WrathyArmament.MOD.makeID("textures/entity/particle_like/fire_circle.png");
    private static final ResourceLocation FIRE_SEMICIRCLE = WrathyArmament.MOD.makeID("textures/entity/particle_like/fire_semicircle.png");
    public static final ResourceLocation LIGHT_CIRCLE = WrathyArmament.MOD.makeID("textures/entity/particle_like/light_circle.png");
    private static final ResourceLocation PURPLE_CIRCLE = WrathyArmament.MOD.makeID("textures/entity/particle_like/purple_circle.png");
    private static final ResourceLocation SOUL_CIRCLE = WrathyArmament.MOD.makeID("textures/entity/particle_like/soul_circle.png");
    private final ParticleLikeEntityModel<ParticleEntity> model;

    public ParticleLikeEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new ParticleLikeEntityModel<>(context.bakeLayer(ParticleLikeEntityModel.LAYER_LOCATION));
    }

    @Override
    public void render(ParticleEntity entity, float entityYaw, float partialTicks, PoseStack stack, MultiBufferSource source, int packedLightIn) {
        stack.pushPose();
        if (entity.toTurnParticle() && entity.rotationRelativelyToY() != 0) {
            stack.mulPose(Axis.ZP.rotationDegrees(entity.rotationRelativelyToY()));
            stack.mulPose(Axis.YP.rotationDegrees(180 - entity.rotationRelativelyToY()));
        }
        float f7 = this.getBob(entity, partialTicks);
        this.scale(entity, stack);
        if (entity.getParticleType().equals("lich_rain") || entity.getParticleType().equals("rain"))
            stack.mulPose(Axis.YP.rotationDegrees((entity.tickCount % 360) * 2.5f));
        this.model.setupAnim(entity, 0, 0.0F, f7, entity.getYRot(), entity.getXRot());
        VertexConsumer vertexconsumer = source.getBuffer(this.model.renderType(getTextureLocation(entity)));
        int i = FastColor.ARGB32.color(Mth.floor((1.0F - entity.timeToVanish / 20f) * 255.0F), 255, 255, 255);
        if (entity.timeToVanish > 10)
            this.model.renderToBuffer(stack, vertexconsumer, packedLightIn, OverlayTexture.NO_OVERLAY, i);
        stack.popPose();
        super.render(entity, entityYaw, partialTicks, stack, source, packedLightIn);
    }

    public void scale(ParticleEntity entity, PoseStack stack) {
        stack.scale(entity.getSize(), 0.1f, entity.getSize());
    }

    private float getBob(ParticleEntity entity, float partialTicks) {
        return (float) entity.tickCount + partialTicks;
    }

    @Override
    public ResourceLocation getTextureLocation(ParticleEntity entity) {
        switch (entity.getIdOfColor()) {
            case 1 -> {
                return FIRE_SEMICIRCLE;
            }
            case 2 -> {
                return LIGHT_CIRCLE;
            }
            case 3 -> {
                return PURPLE_CIRCLE;
            }
            case 4 -> {
                return SOUL_CIRCLE;
            }
            default -> {
                return FIRE_CIRCLE;
            }
        }
    }
}