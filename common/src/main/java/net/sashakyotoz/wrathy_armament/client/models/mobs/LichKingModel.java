package net.sashakyotoz.wrathy_armament.client.models.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.entities.animations.LichKingAnimations;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.LichKing;

public class LichKingModel<T extends LichKing> extends HierarchicalModel<T> implements ArmedModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(WrathyArmament.makeId("lich_king_model"), "main");
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart right_fingers;
    private final ModelPart leftArm;
    private final ModelPart left_fingers;
    private final ModelPart cape;
    private final ModelPart right_leg;
    private final ModelPart right_foot;
    private final ModelPart left_leg;
    private final ModelPart left_foot;
    private final ModelPart root;

    public LichKingModel(ModelPart root) {
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.rightArm = this.body.getChild("rightArm");
        this.right_fingers = this.rightArm.getChild("right_fingers");
        this.leftArm = this.body.getChild("leftArm");
        this.left_fingers = this.leftArm.getChild("left_fingers");
        this.cape = this.body.getChild("cape");
        this.right_leg = root.getChild("right_leg");
        this.right_foot = this.right_leg.getChild("right_foot");
        this.left_leg = root.getChild("left_leg");
        this.left_foot = this.left_leg.getChild("left_foot");
        this.root = root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-10.5F, -7.0F, -6.0F, 21.0F, 15.0F, 11.0F, new CubeDeformation(0.25F))
                .texOffs(92, 19).addBox(-6.5F, 8.0F, -4.0F, 13.0F, 9.0F, 7.0F, new CubeDeformation(1.02F)), PartPose.offset(0.0F, -10.0F, 0.0F));

        PartDefinition cube_r1 = body.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(164, 0).mirror().addBox(-1.0F, -9.0F, -5.0F, 4.0F, 9.0F, 8.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(7.5F, 18.0F, 1.0F, 0.0F, 0.0F, -0.3054F));

        PartDefinition cube_r2 = body.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(164, 0).addBox(-3.0F, -9.0F, -5.0F, 4.0F, 9.0F, 8.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-7.5F, 18.0F, 1.0F, 0.0F, 0.0F, 0.3054F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, -1.0F, -1.0F));

        PartDefinition cube_r3 = head.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(92, 35).addBox(-3.5F, -10.0F, -4.5F, 8.0F, 11.0F, 8.0F, new CubeDeformation(0.5F))
                .texOffs(64, 0).addBox(-3.5F, -10.0F, -4.5F, 8.0F, 11.0F, 8.0F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0.0F, -7.0F, 1.0F, 0.0F, 0.7854F, 0.0F));

        PartDefinition cube_r4 = head.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(64, 19).addBox(-4.0F, -10.0F, -4.0F, 7.0F, 10.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.0F, 1.0F, 0.0F, -0.7854F, 0.0F));

        PartDefinition spikes = head.addOrReplaceChild("spikes", CubeListBuilder.create().texOffs(4, 5).addBox(-0.5F, -3.0F, -1.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.51F)), PartPose.offset(0.0F, -17.0F, -2.0F));

        PartDefinition head_r1 = spikes.addOrReplaceChild("head_r1", CubeListBuilder.create().texOffs(53, 0).addBox(-1.5F, -5.0F, 0.0F, 3.0F, 8.0F, 0.0F, new CubeDeformation(0.0F))
                .texOffs(0, 5).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -4.0F, -1.0F, -0.2618F, 0.0F, 0.0F));

        PartDefinition head_r2 = spikes.addOrReplaceChild("head_r2", CubeListBuilder.create().texOffs(59, 0).addBox(-2.75F, -9.0F, -1.0F, 1.0F, 8.0F, 0.0F, new CubeDeformation(0.0F))
                .texOffs(64, 0).addBox(-3.75F, -6.0F, -1.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(64, 0).addBox(-1.75F, -9.0F, -1.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(7.0F, 0.0F, 3.0F, 0.0F, 0.4363F, -0.4363F));

        PartDefinition head_r3 = spikes.addOrReplaceChild("head_r3", CubeListBuilder.create().texOffs(59, 0).addBox(1.75F, -9.0F, -1.0F, 1.0F, 8.0F, 0.0F, new CubeDeformation(0.0F))
                .texOffs(64, 0).addBox(2.75F, -6.0F, -1.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(64, 0).addBox(0.75F, -9.0F, -1.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-7.0F, 0.0F, 3.0F, 0.0F, -0.4363F, 0.4363F));

        PartDefinition head_r4 = spikes.addOrReplaceChild("head_r4", CubeListBuilder.create().texOffs(4, 5).addBox(-1.25F, -4.0F, -1.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.51F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4363F, -0.4363F));

        PartDefinition head_r5 = spikes.addOrReplaceChild("head_r5", CubeListBuilder.create().texOffs(4, 5).addBox(0.25F, -4.0F, -1.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.51F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4363F, 0.4363F));

        PartDefinition rightArm = body.addOrReplaceChild("rightArm", CubeListBuilder.create().texOffs(232, 0).addBox(-7.0F, -3.5F, -3.0F, 6.0F, 20.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0873F));

        PartDefinition arm0_r1 = rightArm.addOrReplaceChild("arm0_r1", CubeListBuilder.create().texOffs(218, 47).addBox(-7.5F, -6.25F, -6.0F, 8.0F, 10.0F, 11.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-2.75F, -0.25F, 0.5F, 0.0F, 0.0F, 0.6981F));

        PartDefinition arm0_r2 = rightArm.addOrReplaceChild("arm0_r2", CubeListBuilder.create().texOffs(178, 24).addBox(-6.5F, -1.25F, -6.0F, 9.0F, 3.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, -0.5F, 0.5F, 0.0F, 0.0F, -0.1745F));

        PartDefinition shoulder = rightArm.addOrReplaceChild("shoulder", CubeListBuilder.create(), PartPose.offset(-6.1176F, -3.6934F, 0.0F));

        PartDefinition cube_r5 = shoulder.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(192, 12).mirror().addBox(-0.5F, -6.0F, -3.5F, 2.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(4.1176F, -3.0566F, 2.25F, 0.7854F, 0.0F, -0.2182F));

        PartDefinition cube_r6 = shoulder.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(127, 8).mirror().addBox(-0.5F, -6.0F, -5.5F, 2.0F, 6.0F, 11.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(5.1176F, 0.9434F, 0.0F, 0.0F, 0.0F, -0.2182F));

        PartDefinition right_fingers = rightArm.addOrReplaceChild("right_fingers", CubeListBuilder.create(), PartPose.offset(-3.5F, 15.5F, 0.0F));

        PartDefinition arm0_r3 = right_fingers.addOrReplaceChild("arm0_r3", CubeListBuilder.create().texOffs(148, 1).addBox(1.0F, -5.0F, -5.0F, 1.0F, 9.0F, 7.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(-2.0F, 1.0F, 0.5F, 1.5708F, 0.0F, -1.5708F));

        PartDefinition arm0_r4 = right_fingers.addOrReplaceChild("arm0_r4", CubeListBuilder.create().texOffs(64, 36).addBox(-6.0F, -4.015F, -5.0F, 8.0F, 8.0F, 6.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(-2.5F, 1.0F, 0.0F, 1.5708F, 0.0F, -1.5708F));

        PartDefinition leftArm = body.addOrReplaceChild("leftArm", CubeListBuilder.create().texOffs(232, 0).mirror().addBox(1.0F, -3.5F, -3.0F, 6.0F, 20.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(9.5F, 0.0F, 0.0F, 0.0F, 0.0F, -0.0873F));

        PartDefinition arm0_r5 = leftArm.addOrReplaceChild("arm0_r5", CubeListBuilder.create().texOffs(218, 26).mirror().addBox(-0.5F, -6.25F, -6.0F, 8.0F, 10.0F, 11.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(2.75F, -0.25F, 0.5F, 0.0F, 0.0F, -0.6981F));

        PartDefinition arm0_r6 = leftArm.addOrReplaceChild("arm0_r6", CubeListBuilder.create().texOffs(178, 24).mirror().addBox(-2.5F, -1.25F, -6.0F, 9.0F, 3.0F, 11.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(3.0F, -0.5F, 0.5F, 0.0F, 0.0F, 0.1745F));

        PartDefinition shoulder2 = leftArm.addOrReplaceChild("shoulder2", CubeListBuilder.create(), PartPose.offset(6.1176F, -3.6934F, 0.0F));

        PartDefinition cube_r7 = shoulder2.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(138, 0).addBox(-4.139F, -5.9924F, -6.75F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.6176F, -1.3066F, 5.0F, 0.0F, 0.0F, 0.5236F));

        PartDefinition cube_r8 = shoulder2.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(138, 0).mirror().addBox(1.3978F, -5.0265F, -1.75F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.3824F, -1.3066F, 0.0F, 0.0F, 0.0F, 1.0472F));

        PartDefinition cube_r9 = shoulder2.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(122, 0).mirror().addBox(-1.4F, -7.0F, -4.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-0.6176F, -1.3066F, 2.0F, 0.0F, 0.0F, 0.6981F));

        PartDefinition cube_r10 = shoulder2.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(192, 12).addBox(-1.5F, -6.0F, -3.5F, 2.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.1176F, -3.0566F, 2.25F, 0.7854F, 0.0F, 0.2182F));

        PartDefinition cube_r11 = shoulder2.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(127, 8).addBox(-1.5F, -6.0F, -5.5F, 2.0F, 6.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.1176F, 0.9434F, 0.0F, 0.0F, 0.0F, 0.2182F));

        PartDefinition left_fingers = leftArm.addOrReplaceChild("left_fingers", CubeListBuilder.create(), PartPose.offset(3.5F, 14.5F, 0.0F));

        PartDefinition arm0_r7 = left_fingers.addOrReplaceChild("arm0_r7", CubeListBuilder.create().texOffs(148, 1).mirror().addBox(-2.0F, -5.0F, -5.0F, 1.0F, 9.0F, 7.0F, new CubeDeformation(0.1F)).mirror(false), PartPose.offsetAndRotation(2.0F, 2.0F, 0.5F, 1.5708F, 0.0F, 1.5708F));

        PartDefinition arm0_r8 = left_fingers.addOrReplaceChild("arm0_r8", CubeListBuilder.create().texOffs(64, 36).mirror().addBox(-2.0F, -4.0F, -5.0F, 8.0F, 8.0F, 6.0F, new CubeDeformation(0.05F)).mirror(false), PartPose.offsetAndRotation(2.5F, 2.0F, 0.0F, 1.5708F, 0.0F, 1.5708F));

        PartDefinition cape = body.addOrReplaceChild("cape", CubeListBuilder.create(), PartPose.offset(0.0F, -8.0F, 5.0F));

        PartDefinition cube_r12 = cape.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(176, 38).addBox(-10.0F, 0.0F, 0.0F, 20.0F, 32.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.0873F, 0.0F, 0.0F));

        PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(188, 0).addBox(-1.5F, 0.0F, -3.0F, 5.0F, 7.0F, 5.0F, new CubeDeformation(0.01F)), PartPose.offset(-6.5F, 5.0F, 0.5F));

        PartDefinition cube_r13 = right_leg.addOrReplaceChild("cube_r13", CubeListBuilder.create().texOffs(164, 0).addBox(-3.0F, -9.0F, -5.0F, 4.0F, 9.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 10.0F, 0.5F, 0.0F, 0.0F, 0.3054F));

        PartDefinition right_foot = right_leg.addOrReplaceChild("right_foot", CubeListBuilder.create().texOffs(208, 0).mirror().addBox(-3.0F, 0.0F, -3.0F, 6.0F, 13.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.5F, 6.0F, -0.5F));

        PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(188, 0).mirror().addBox(-3.5F, 0.0F, -3.0F, 5.0F, 7.0F, 5.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offset(6.5F, 5.0F, 0.5F));

        PartDefinition cube_r14 = left_leg.addOrReplaceChild("cube_r14", CubeListBuilder.create().texOffs(164, 0).mirror().addBox(-1.0F, -9.0F, -5.0F, 4.0F, 9.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(1.0F, 10.0F, 0.5F, 0.0F, 0.0F, -0.3054F));

        PartDefinition left_foot = left_leg.addOrReplaceChild("left_foot", CubeListBuilder.create().texOffs(208, 0).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 13.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.5F, 6.0F, -0.5F));

        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.head.yRot = netHeadYaw / (180F / (float) Math.PI);
        this.head.xRot = headPitch / (180F / (float) Math.PI);
        if (entity.idle.isStarted())
            animateIdlePose(ageInTicks, entity);

        this.animate(entity.idle, LichKingAnimations.IDLE, ageInTicks);
        this.animate(entity.meleeAttack, LichKingAnimations.MELEE_ATTACK, ageInTicks);
        this.animate(entity.defile, LichKingAnimations.DEFILE, ageInTicks);
        this.animate(entity.riseTheDead, LichKingAnimations.RISE_THE_DEAD, ageInTicks);
        this.animate(entity.winterBreeze, LichKingAnimations.WINTER_BREEZE, ageInTicks, 0.5f);
        this.animate(entity.soulReaper, LichKingAnimations.SOUL_REAPER, ageInTicks);
        this.animate(entity.frostmourneFury, LichKingAnimations.FROSTMOURNE_FURY, ageInTicks, 0.5f);
        this.animate(entity.death, LichKingAnimations.DEATH, ageInTicks, 0.5f);
        this.animateWalk(LichKingAnimations.WALK, limbSwing, limbSwingAmount, 2.0F, 2.5F);
    }

    private void animateIdlePose(float ageInTicks, T entity) {
        float f = ageInTicks * 0.1F;
        float f1 = Mth.cos(f);
        float f2 = Mth.sin(f);
        float modifier = (float) entity.getDeltaMovement().horizontalDistanceSqr();
        this.head.zRot += 0.06F * f1;
        this.head.xRot += 0.06F * f2;
        this.cape.xRot += 0.05F * f1 * modifier * 10;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        body.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        right_leg.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        left_leg.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void translateToHand(HumanoidArm pSide, PoseStack pPoseStack) {
        this.root.translateAndRotate(pPoseStack);
        this.body.translateAndRotate(pPoseStack);

        if (pSide == HumanoidArm.RIGHT) {
            this.rightArm.translateAndRotate(pPoseStack);
            this.right_fingers.translateAndRotate(pPoseStack);
        } else {
            this.leftArm.translateAndRotate(pPoseStack);
            this.left_fingers.translateAndRotate(pPoseStack);
        }
        pPoseStack.translate(0, -0.2f, 0);
    }
}