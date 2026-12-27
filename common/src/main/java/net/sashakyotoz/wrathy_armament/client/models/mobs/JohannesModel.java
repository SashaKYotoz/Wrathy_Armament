package net.sashakyotoz.wrathy_armament.client.models.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.JohannesKnight;

import java.util.function.Function;

public class JohannesModel extends HierarchicalModel<JohannesKnight> implements ArmedModel {
    public JohannesModel() {
        this(RenderType::entityCutoutNoCull);
    }

    public JohannesModel(Function<ResourceLocation, RenderType> pRenderType) {
        super(pRenderType);
    }

    @Override
    public ModelPart root() {
        return null;
    }

    @Override
    public void setupAnim(JohannesKnight pEntity, float pLimbSwing, float pLimbSwingAmount, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {

    }

    @Override
    public void translateToHand(HumanoidArm pSide, PoseStack pPoseStack) {

    }
}