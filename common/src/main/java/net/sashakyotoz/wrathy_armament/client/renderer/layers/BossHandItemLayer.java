package net.sashakyotoz.wrathy_armament.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public abstract class BossHandItemLayer<T extends LivingEntity, M extends HierarchicalModel<T> & ArmedModel> extends ItemInHandLayer<T, M> {
    private final ItemStack stackToRender;

    public BossHandItemLayer(RenderLayerParent<T, M> pRenderer, ItemInHandRenderer pItemInHandRenderer, ItemStack stack) {
        super(pRenderer, pItemInHandRenderer);
        this.stackToRender = stack;
    }

    @Override
    public void render(PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, T pLivingEntity, float pLimbSwing, float pLimbSwingAmount, float pPartialTicks, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
        if (!stackToRender.isEmpty() && shouldRender(pLivingEntity)) {
            pPoseStack.pushPose();
            this.renderArmWithItem(pLivingEntity, stackToRender, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, HumanoidArm.RIGHT, pPoseStack, pBuffer, pPackedLight);
            pPoseStack.popPose();
        }
    }
    public abstract boolean shouldRender(T pLivingEntity);
}