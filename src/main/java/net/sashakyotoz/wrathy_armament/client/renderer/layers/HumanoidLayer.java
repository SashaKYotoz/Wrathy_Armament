package net.sashakyotoz.wrathy_armament.client.renderer.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.sashakyotoz.anitexlib.api.common.AniTexLibRegs;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.client.models.technical.TransparentHumanoidLayerModel;
import net.sashakyotoz.wrathy_armament.common.items.swords.HalfZatoichi;
import net.sashakyotoz.wrathy_armament.common.items.swords.MistsplitterReforged;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import org.joml.Vector3f;

public class HumanoidLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {

    private static final ResourceLocation FIRE_TEXTURE = WrathyArmament.MOD.makeID("textures/entity/layers/fire/transparent_fire_overlay0.png");

    private final TransparentHumanoidLayerModel<T> humanoidLayerModel;
    private final TransparentHumanoidLayerModel<T> shadeHumanoidLayerModel;

    public HumanoidLayer(RenderLayerParent<T, M> pRenderer, EntityModelSet modelSet) {
        super(pRenderer);
        this.humanoidLayerModel = new TransparentHumanoidLayerModel<>(modelSet.bakeLayer(TransparentHumanoidLayerModel.LAYER_LOCATION));
        this.shadeHumanoidLayerModel = new TransparentHumanoidLayerModel<>(modelSet.bakeLayer(TransparentHumanoidLayerModel.LAYER_LOCATION));
    }

    @Override
    public void render(PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, T pLivingEntity, float pLimbSwing, float pLimbSwingAmount, float pPartialTick, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
        if (!(pLivingEntity instanceof Player player))
            return;
        ItemStack stack = pLivingEntity.getMainHandItem();

        boolean hasDefense = stack.getItem() instanceof MistsplitterReforged mistsplitterReforged && mistsplitterReforged.getData(stack).isInAttackMode();
        boolean hasAdrenalin = stack.getItem() instanceof HalfZatoichi zatoichi && zatoichi.getData(stack).isInAttackMode();

        if (!hasDefense && !hasAdrenalin)
            return;


        Vector3f color = new Vector3f(1.0F, 1.0F, 1.0F);

        if (hasDefense && !hasAdrenalin)
            color = getDefenseColor(stack);
        else if (!hasDefense && hasAdrenalin)
            color.set(1.0F, 1.0F, 0.0F);

        ResourceLocation animatedTexture = AniTexLibRegs.TEXTURE_ANIMATOR.get(FIRE_TEXTURE);
        VertexConsumer vertexConsumer = pBuffer.getBuffer(RenderType.entityTranslucent(animatedTexture, true));

        renderModel(this.humanoidLayerModel, pPoseStack, vertexConsumer, pLivingEntity, pPackedLight, pLimbSwing, pLimbSwingAmount, pAgeInTicks, pNetHeadYaw, pHeadPitch, color.x(), color.y(), color.z(), 0.75F);

        if (hasAdrenalin) {
            float yOffset1 = (float) OnActionsTrigger.getYVector(0.125, player.getXRot());
            renderShade(pPoseStack, vertexConsumer, pLivingEntity, pPackedLight, pLimbSwing, pLimbSwingAmount, pAgeInTicks, pNetHeadYaw, pHeadPitch, yOffset1, 0.125F, 0.675F);

            float yOffset2 = (float) OnActionsTrigger.getYVector(0.15, player.getXRot());
            renderShade(pPoseStack, vertexConsumer, pLivingEntity, pPackedLight, pLimbSwing, pLimbSwingAmount, pAgeInTicks, pNetHeadYaw, pHeadPitch, yOffset2, 0.25F, 0.5F);
        }
    }

    private Vector3f getDefenseColor(ItemStack stack) {
        String defenseType = stack.getItem() instanceof MistsplitterReforged mistsplitter ? mistsplitter.getData(stack).modeName() : "air";
        return switch (defenseType) {
            case "air" -> new Vector3f(1.0F, 1.0F, 1.0F);
            case "earth" -> new Vector3f(0.2F, 0.9F, 0.15F);
            case "elemental" -> new Vector3f(1.0F, 0.0F, 1.0F);
            case "water" -> new Vector3f(0.0F, 0.0F, 1.0F);
            default -> new Vector3f(1.0F, 0.25F, 0.0F);
        };
    }

    private void renderShade(PoseStack poseStack, VertexConsumer vertexConsumer, T entity, int packedLight, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float yOffset, float zOffset, float alpha) {
        poseStack.pushPose();
        poseStack.translate(0.0F, yOffset, zOffset);
        renderModel(this.shadeHumanoidLayerModel, poseStack, vertexConsumer, entity, packedLight, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 0.0F, 0.0F, 0.0F, alpha);
        poseStack.popPose();
    }

    @SuppressWarnings("unchecked")
    private void renderModel(TransparentHumanoidLayerModel<T> model, PoseStack poseStack, VertexConsumer vertexConsumer, T entity, int packedLight, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float r, float g, float b, float alpha) {
        poseStack.pushPose();
        ModelFollowingRenderer.followBodyRotations(entity, (HumanoidModel<LivingEntity>) model);
        this.getParentModel().copyPropertiesTo(model);
        model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        int i = FastColor.ARGB32.color(Mth.floor(alpha * 255.0F), Mth.floor(r * 255.0F), Mth.floor(g * 255.0F), Mth.floor(b * 255.0F));
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, i);
        poseStack.popPose();
    }
}