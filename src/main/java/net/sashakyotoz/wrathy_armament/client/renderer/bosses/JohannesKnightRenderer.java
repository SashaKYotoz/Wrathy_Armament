package net.sashakyotoz.wrathy_armament.client.renderer.bosses;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.client.models.mobs.JohannesFountainModel;
import net.sashakyotoz.wrathy_armament.client.models.mobs.JohannesKnightModel;
import net.sashakyotoz.wrathy_armament.client.models.mobs.JohannesModel;
import net.sashakyotoz.wrathy_armament.client.renderer.layers.BossHandItemLayer;
import net.sashakyotoz.wrathy_armament.client.renderer.layers.GlowingPartsLayer;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.JohannesKnight;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;

public class JohannesKnightRenderer extends FixedDeathAnimationMobRenderer<JohannesKnight, JohannesModel> {
    private final ResourceLocation KNIGHT = WrathyArmament.MOD.makeID("textures/entity/bosses/johannes/johannes_knight.png");
    private final ResourceLocation FOUNTAIN = WrathyArmament.MOD.makeID("textures/entity/bosses/johannes/johannes_fountain.png");

    private final JohannesKnightModel knightModel;
    private final JohannesFountainModel fountainModel;

    public JohannesKnightRenderer(EntityRendererProvider.Context context) {
        super(context, new JohannesKnightModel(context.bakeLayer(JohannesKnightModel.LAYER_LOCATION)), 1.0f);
        this.knightModel = new JohannesKnightModel(context.bakeLayer(JohannesKnightModel.LAYER_LOCATION));
        this.fountainModel = new JohannesFountainModel(context.bakeLayer(JohannesFountainModel.LAYER_LOCATION));
        this.addLayer(new GlowingPartsLayer<>(this,
                WrathyArmament.MOD.makeID("textures/entity/bosses/johannes/johannes_fountain_glowing.png"),
                (entity, tickDelta, progress) -> entity.isInSecondPhase() ? 1 : 0));
        this.addLayer(new GlowingPartsLayer<>(this,
                WrathyArmament.MOD.makeID("textures/entity/bosses/johannes/johannes_fountain_charge.png"),
                (entity, tickDelta, progress) -> entity.isInSecondPhase() && entity.attackFountain.isStarted() ? 1 : 0));
        this.addLayer(new BossHandItemLayer<>(this,
                context.getItemInHandRenderer(),
                WrathyArmamentItems.JOHANNES_SWORD.get().getDefaultInstance()) {
            @Override
            public boolean shouldRender(JohannesKnight pLivingEntity) {
                return pLivingEntity.isInSecondPhase();
            }
        });
    }

    @Override
    public void render(JohannesKnight knight, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLightIn) {
        float f7 = this.getBob(knight, partialTicks);
        float f = Mth.rotLerp(partialTicks, knight.yBodyRotO, knight.yBodyRot);
        float f1 = Mth.rotLerp(partialTicks, knight.yHeadRotO, knight.yHeadRot);
        float f2 = f1 - f;
        float f8 = 0;
        float f5 = 0.0F;
        float f6 = Mth.lerp(partialTicks, knight.xRotO, knight.getXRot());
        if (isEntityUpsideDown(knight)) {
            f6 *= -1.0F;
            f2 *= -1.0F;
        }
        if (knight.isAlive()) {
            f8 = knight.walkAnimation.speed(partialTicks);
            f5 = knight.walkAnimation.position(partialTicks);
            if (f8 > 1.0F) {
                f8 = 1.0F;
            }
        }
        VertexConsumer vertexconsumer = bufferSource.getBuffer(this.knightModel.renderType(KNIGHT));
        PoseStack poseStack1 = new PoseStack();
        if (knight.getLastHurtByMob() != null)
            poseStack1.translate(knight.getXVector(3, knight.getLastHurtByMob().getYRot()), knight.deathTime / 10f, knight.getZVector(3, knight.getLastHurtByMob().getYRot()));
        else
            poseStack1.translate(0.25f, knight.deathTime / 10f, 0.25f);
        this.model = knight.isInSecondPhase() ? fountainModel : knightModel;
        if (knight.isInSecondPhase() && knight.isDeadOrDying()) {
            poseStack.pushPose();
            this.knightModel.setupAnim(knight, f5, f8, f7, f2, f6);
            int i = FastColor.ARGB32.color(127, 255, 255, 255);
            this.knightModel.renderToBuffer(poseStack1, vertexconsumer, packedLightIn, OverlayTexture.NO_OVERLAY, i);
            poseStack.popPose();
        }
        super.render(knight, entityYaw, partialTicks, poseStack, bufferSource, packedLightIn);
    }

    @Override
    public ResourceLocation getTextureLocation(JohannesKnight knight) {
        return knight.isInSecondPhase() ? FOUNTAIN : KNIGHT;
    }
}