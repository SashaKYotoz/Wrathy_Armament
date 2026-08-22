package net.sashakyotoz.wrathy_armament.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.client.models.technical.BladeOfChaosModel;
import net.sashakyotoz.wrathy_armament.common.entities.technical.BladeOfChaosEntity;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;

public class BladeOfChaosRenderer extends AdvancedEntityRenderer<BladeOfChaosEntity, BladeOfChaosModel<BladeOfChaosEntity>> {
    private final ItemRenderer itemRenderer;
    private static final ResourceLocation bladeTexture = WrathyArmament.MOD.makeID("textures/entity/projectile_like/blade_of_chaos.png");

    public BladeOfChaosRenderer(EntityRendererProvider.Context context) {
        super(context, new BladeOfChaosModel<>(context.bakeLayer(BladeOfChaosModel.LAYER_LOCATION)), 0.5f);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(BladeOfChaosEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLightIn) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-45.0F));

        itemRenderer.renderStatic(WrathyArmamentItems.BLADE_OF_CHAOS.get().getDefaultInstance(), ItemDisplayContext.FIXED,
                packedLightIn, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, entity.level(), entity.getBladeId());
        poseStack.popPose();

        if (entity.getOwner() != null)
            this.renderChain(entity, partialTicks, poseStack, bufferSource, entity.getOwner());

        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLightIn);
    }

    private void renderChain(BladeOfChaosEntity entity, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, Entity pChainHolder) {
        Vec3 bladePos = new Vec3(
                Mth.lerp(pPartialTicks, entity.xo, entity.getX()),
                Mth.lerp(pPartialTicks, entity.yo, entity.getY()),
                Mth.lerp(pPartialTicks, entity.zo, entity.getZ())
        );

        int armOffset = entity.getBladeId() == 0 ? -1 : 1;
        boolean isFirstPerson = pChainHolder == Minecraft.getInstance().player && Minecraft.getInstance().options.getCameraType().isFirstPerson();
        Vec3 handPos;

        if (isFirstPerson) {
            Vec3 vec3 = new Vec3((armOffset * -0.4D), -0.2D, 0.4D);
            vec3 = vec3.xRot(-Mth.lerp(pPartialTicks, pChainHolder.xRotO, pChainHolder.getXRot()) * ((float) Math.PI / 180F));
            vec3 = vec3.yRot(-Mth.lerp(pPartialTicks, pChainHolder.yRotO, pChainHolder.getYRot()) * ((float) Math.PI / 180F));
            handPos = pChainHolder.getEyePosition(pPartialTicks).add(vec3);
        } else {
            double handY = Mth.lerp(pPartialTicks, pChainHolder.yo, pChainHolder.getY()) + (pChainHolder.isCrouching() ? 0.55D : 0.75D);
            double xOffset = 0;
            double zOffset = 0;

            if (pChainHolder instanceof LivingEntity livingHolder) {
                float yBodyRot = Mth.lerp(pPartialTicks, livingHolder.yBodyRotO, livingHolder.yBodyRot) * ((float) Math.PI / 180F);
                xOffset = -Math.cos(yBodyRot) * 0.35D * armOffset - Math.sin(yBodyRot) * 0.4D;
                zOffset = -Math.sin(yBodyRot) * 0.35D * armOffset + Math.cos(yBodyRot) * 0.4D;
            }

            handPos = new Vec3(
                    Mth.lerp(pPartialTicks, pChainHolder.xo, pChainHolder.getX()) + xOffset,
                    handY,
                    Mth.lerp(pPartialTicks, pChainHolder.zo, pChainHolder.getZ()) + zOffset
            );
        }

        Vec3 offset = handPos.subtract(bladePos);
        double length = offset.length();
        Vec3 direction = offset.normalize();

        float xRot = (float) Math.asin(-direction.y);
        float yRotDir = (float) Math.atan2(direction.x, direction.z);

        pPoseStack.pushPose();
        pPoseStack.mulPose(Axis.YP.rotation(yRotDir));
        pPoseStack.mulPose(Axis.XP.rotation(xRot));

        BlockRenderDispatcher blockRenderer = Minecraft.getInstance().getBlockRenderer();
        BlockState chainState = Blocks.CHAIN.defaultBlockState().setValue(ChainBlock.AXIS, Direction.Axis.Z);

        int chainCount = (int) Math.ceil(length);
        for (int i = 0; i < chainCount; i++) {
            pPoseStack.pushPose();
            pPoseStack.translate(-0.5D, -0.5D, i);
            blockRenderer.renderSingleBlock(chainState, pPoseStack, pBuffer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
            pPoseStack.popPose();
        }

        pPoseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(BladeOfChaosEntity entity) {
        return bladeTexture;
    }
}