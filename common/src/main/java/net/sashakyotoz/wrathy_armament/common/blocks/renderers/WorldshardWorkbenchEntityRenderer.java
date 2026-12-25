package net.sashakyotoz.wrathy_armament.common.blocks.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.sashakyotoz.anitexlib.api.common.utils.MathUtils;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.client.models.technical.ForgeModel;
import net.sashakyotoz.wrathy_armament.common.blocks.entities.WorldshardWorkbenchBlockEntity;
import net.sashakyotoz.wrathy_armament.common.items.SwordLikeItem;

public class WorldshardWorkbenchEntityRenderer implements BlockEntityRenderer<WorldshardWorkbenchBlockEntity> {
    public static ResourceLocation CHAOS_FORGE = new ResourceLocation(WrathyArmament.MOD_ID, "textures/block/chaos_forge.png");
    public static ResourceLocation TECHNOLOGISTIC_FORGE = new ResourceLocation(WrathyArmament.MOD_ID, "textures/block/technologistic_forge.png");
    public static ResourceLocation ELEMENTAL_ANVIL = new ResourceLocation(WrathyArmament.MOD_ID, "textures/block/elemental_anvil.png");
    public static ResourceLocation MYTHRIL_ANVIL = new ResourceLocation(WrathyArmament.MOD_ID, "textures/block/mythril_anvil.png");
    public static final ResourceLocation SPARKLE_OVERLAY = WrathyArmament.makeId("textures/item/materials/sparkle_blinking.png");
    private final ForgeModel forgeModel;
    private final ItemRenderer itemRenderer;

    public WorldshardWorkbenchEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.forgeModel = new ForgeModel(context.getModelSet().bakeLayer(ForgeModel.LAYER_LOCATION));
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(WorldshardWorkbenchBlockEntity entity, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        long gameTime = 0;
        ResourceLocation location;
        if (entity.getLevel() != null) gameTime = entity.getLevel().getGameTime();
        if (entity.hasRecipe()) {
            switch (entity.getModelVariantForRecipe()) {
                case 1 -> location = CHAOS_FORGE;
                case 2 -> location = ELEMENTAL_ANVIL;
                case 3 -> location = TECHNOLOGISTIC_FORGE;
                default -> location = MYTHRIL_ANVIL;
            }
            poseStack.pushPose();
            poseStack.translate(0.5f, 1.6f, 0.5f);
            poseStack.mulPose(Axis.YP.rotation((gameTime % 360) * 0.05f));
            poseStack.scale(0.5f, -0.5f, 0.5f);
            this.forgeModel.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityTranslucent(location)), packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 0.5f);
            poseStack.popPose();
        } else {
            ItemStack upgrade = entity.upgradePreview();
            ItemStack display = upgrade.isEmpty() ? entity.stackToRender() : upgrade;
            if (display.isEmpty())
                return;
            poseStack.pushPose();
            poseStack.translate(0.5f, 1.5f, 0.5f);
            poseStack.mulPose(Axis.YP.rotation((gameTime % 360) * 0.05f));
            float scaleFactor = display.getItem() instanceof SwordLikeItem ? 1 : 0.5f;
            poseStack.scale(scaleFactor, scaleFactor, scaleFactor);
            BakedModel model = this.itemRenderer.getModel(display, entity.getLevel(), null, packedOverlay);
            this.itemRenderer.render(display, ItemDisplayContext.GUI, false, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY, model);
            if (!upgrade.isEmpty()) {
                poseStack.scale(1.0015f, 1.0015f, 1.0015f);
                VertexConsumer swirl = buffer.getBuffer(RenderType.energySwirl(SPARKLE_OVERLAY, MathUtils.oscillate(entity.progress, 10), 0));
                this.itemRenderer.render(display, ItemDisplayContext.GUI, false, poseStack, renderType -> swirl, packedLight, OverlayTexture.NO_OVERLAY, model);
            }
            poseStack.popPose();
        }

    }
}