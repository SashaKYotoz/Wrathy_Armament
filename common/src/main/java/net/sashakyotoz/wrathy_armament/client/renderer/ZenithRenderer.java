package net.sashakyotoz.wrathy_armament.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.client.models.technical.CopperSwordModel;
import net.sashakyotoz.wrathy_armament.client.models.technical.MeowmereModel;
import net.sashakyotoz.wrathy_armament.client.models.technical.TerrabladeModel;
import net.sashakyotoz.wrathy_armament.client.models.technical.ZenithModel;
import net.sashakyotoz.wrathy_armament.common.entities.technical.ZenithEntity;

public class ZenithRenderer extends AdvancedEntityRenderer<ZenithEntity, EntityModel<ZenithEntity>> {
    private static final ResourceLocation zenithTexture = WrathyArmament.makeId("textures/item/zenith.png");
    private static final ResourceLocation terrabladeTexture = WrathyArmament.makeId("textures/entity/projectile_like/terrablade.png");
    private static final ResourceLocation meowmereTexture = WrathyArmament.makeId("textures/entity/projectile_like/meowmere.png");
    private static final ResourceLocation copperSwordTexture = WrathyArmament.makeId("textures/entity/projectile_like/copper_sword.png");

    private final ZenithModel<ZenithEntity> zenith;
    private final TerrabladeModel<ZenithEntity> terrablade;
    private final MeowmereModel<ZenithEntity> meowmere;
    private final CopperSwordModel<ZenithEntity> copperSword;

    public ZenithRenderer(EntityRendererProvider.Context context) {
        super(context, new CopperSwordModel<>(context.bakeLayer(CopperSwordModel.LAYER_LOCATION)), 0.5f);
        zenith = new ZenithModel<>(context.bakeLayer(ZenithModel.LAYER_LOCATION));
        terrablade = new TerrabladeModel<>(context.bakeLayer(TerrabladeModel.LAYER_LOCATION));
        meowmere = new MeowmereModel<>(context.bakeLayer(MeowmereModel.LAYER_LOCATION));
        copperSword = new CopperSwordModel<>(context.bakeLayer(CopperSwordModel.LAYER_LOCATION));
    }

    @Override
    public void render(ZenithEntity zenithEntity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferIn, int packedLightIn) {
        this.model = this.modelFor(zenithEntity.getIndex());
        VertexConsumer vb = bufferIn.getBuffer(RenderType.entityTranslucent(this.getTextureLocation(zenithEntity)));
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(zenithEntity.getYRot()));
        poseStack.mulPose(Axis.XP.rotationDegrees(zenithEntity.tickCount % 360));
        this.model.renderToBuffer(poseStack, vb, packedLightIn, OverlayTexture.NO_OVERLAY, FastColor.ARGB32.colorFromFloat(0.5f, 1.0F, 1.0F, 1.0F));
        poseStack.popPose();
        super.render(zenithEntity, entityYaw, partialTicks, poseStack, bufferIn, packedLightIn);
    }

    private EntityModel<ZenithEntity> modelFor(int index) {
        return switch (index) {
            case 1 -> this.terrablade;
            case 2 -> this.meowmere;
            case 3 -> this.zenith;
            default -> this.copperSword;
        };
    }

    @Override
    public ResourceLocation getTextureLocation(ZenithEntity entity) {
        return switch (entity.getIndex()) {
            case 1 -> terrabladeTexture;
            case 2 -> meowmereTexture;
            case 3 -> zenithTexture;
            default -> copperSwordTexture;
        };
    }
}