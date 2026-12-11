package net.sashakyotoz.wrathy_armament.client.models.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.HumanoidArm;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.entities.animations.JohannesFountainAnimations;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.JohannesKnight;

public class JohannesFountainModel extends JohannesModel {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(WrathyArmament.makeId("johannes_fountain_model"), "main");
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart right_arm;
    private final ModelPart hand;
    private final ModelPart sword;
    private final ModelPart left_arm;
    private final ModelPart hand2;
    private final ModelPart cape;
    private final ModelPart right_leg_upper;
    private final ModelPart right_leg;
    private final ModelPart left_leg_upper;
    private final ModelPart left_leg;

    public JohannesFountainModel(ModelPart root) {
        super(RenderType::entityTranslucent);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.right_arm = this.body.getChild("right_arm");
        this.hand = this.right_arm.getChild("hand");
        this.sword = this.hand.getChild("sword");
        this.left_arm = this.body.getChild("left_arm");
        this.hand2 = this.left_arm.getChild("hand2");
        this.cape = this.body.getChild("cape");
        this.right_leg_upper = root.getChild("right_leg_upper");
        this.right_leg = this.right_leg_upper.getChild("right_leg");
        this.left_leg_upper = root.getChild("left_leg_upper");
        this.left_leg = this.left_leg_upper.getChild("left_leg");
        this.root = root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(52, 59).addBox(-6.0F, 10.0F, -3.5F, 13.0F, 8.0F, 7.0F, new CubeDeformation(0.1F))
                .texOffs(0, 62).addBox(-8.0F, 7.0F, -4.5F, 17.0F, 3.0F, 9.0F, new CubeDeformation(0.0F))
                .texOffs(188, 0).addBox(-11.0F, -8.0F, -5.5F, 23.0F, 15.0F, 11.0F, new CubeDeformation(0.0F))
                .texOffs(188, 26).addBox(-11.0F, -11.0F, -5.5F, 23.0F, 17.0F, 11.0F, new CubeDeformation(0.1F)), PartPose.offset(-0.5F, -6.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-5.75F, -11.0F, -5.5F, 11.0F, 12.0F, 11.0F, new CubeDeformation(0.0F))
                .texOffs(44, 0).addBox(-6.75F, -12.0F, -6.6865F, 13.0F, 13.0F, 13.0F, new CubeDeformation(0.0F))
                .texOffs(0, 23).addBox(-6.75F, -19.0F, -6.75F, 13.0F, 7.0F, 13.0F, new CubeDeformation(0.01F))
                .texOffs(52, 30).addBox(-12.75F, -19.0F, -0.25F, 25.0F, 13.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offset(0.75F, -9.0F, 0.0F));

        PartDefinition right_arm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(96, 0).addBox(-6.5F, 5.0F, -3.5F, 6.0F, 17.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(-11.5F, -6.0F, 0.0F));

        PartDefinition cube_r1 = right_arm.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(138, 0).mirror().addBox(-1.5F, -4.25F, -1.75F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, -4.0F, -3.0F, 0.0F, 0.0F, 0.2618F));

        PartDefinition cube_r2 = right_arm.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(122, 0).addBox(-4.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.0873F));

        PartDefinition cube_r3 = right_arm.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(138, 0).addBox(-1.5F, -4.25F, -1.75F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.0F, -3.0F, 2.0F, 0.0F, 0.0F, -0.2618F));

        PartDefinition cube_r4 = right_arm.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(136, 0).addBox(-9.0F, -5.0F, -7.0F, 12.0F, 10.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0873F));

        PartDefinition hand = right_arm.addOrReplaceChild("hand", CubeListBuilder.create().texOffs(154, 24).addBox(-4.0F, 0.0F, -4.5F, 8.0F, 9.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.5F, 15.0F, 0.0F));

        PartDefinition sword = hand.addOrReplaceChild("sword", CubeListBuilder.create(), PartPose.offset(0.0F, 5.0F, 0.5F));

        PartDefinition left_arm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(96, 0).mirror().addBox(0.5F, 5.0F, -3.5F, 6.0F, 17.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(12.5F, -6.0F, 0.0F));

        PartDefinition cube_r5 = left_arm.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(138, 0).addBox(-1.5F, -4.25F, -1.75F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -4.0F, -3.0F, 0.0F, 0.0F, -0.2618F));

        PartDefinition cube_r6 = left_arm.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(122, 0).mirror().addBox(0.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(1.0F, -10.0F, 0.0F, 0.0F, 0.0F, -0.0873F));

        PartDefinition cube_r7 = left_arm.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(138, 0).mirror().addBox(-1.5F, -4.25F, -1.75F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(6.0F, -3.0F, 2.0F, 0.0F, 0.0F, 0.2618F));

        PartDefinition cube_r8 = left_arm.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(136, 0).mirror().addBox(-3.0F, -5.0F, -7.0F, 12.0F, 10.0F, 14.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(-1.0F, 1.0F, 0.0F, 0.0F, 0.0F, -0.0873F));

        PartDefinition hand2 = left_arm.addOrReplaceChild("hand2", CubeListBuilder.create().texOffs(154, 24).mirror().addBox(-3.0F, -1.0F, -5.0F, 8.0F, 9.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(95, 24).mirror().addBox(-4.0F, 4.0F, -6.0F, 11.0F, 0.0F, 11.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(115, 24).mirror().addBox(-5.0F, -1.0F, -7.0F, 13.0F, 0.0F, 13.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(2.5F, 16.0F, 0.5F));

        PartDefinition cape = body.addOrReplaceChild("cape", CubeListBuilder.create(), PartPose.offset(0.5F, -9.0F, 5.0F));

        PartDefinition cube_r9 = cape.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(214, 54).addBox(-10.0F, 0.0F, 0.0F, 20.0F, 30.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.0873F, 0.0F, 0.0F));

        PartDefinition right_leg_upper = partdefinition.addOrReplaceChild("right_leg_upper", CubeListBuilder.create().texOffs(194, 54).addBox(-1.5F, -1.0F, -3.0F, 5.0F, 7.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(-6.5F, 6.0F, 0.5F));

        PartDefinition cube_r10 = right_leg_upper.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(40, 43).addBox(-4.0F, -9.0F, -4.0F, 5.0F, 9.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.3054F));

        PartDefinition right_leg = right_leg_upper.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(16, 43).mirror().addBox(-3.0F, 0.0F, -3.0F, 6.0F, 13.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false)
                .texOffs(0, 46).addBox(-3.5F, -2.0F, -5.0F, 6.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.5F, 5.0F, -0.5F));

        PartDefinition left_leg_upper = partdefinition.addOrReplaceChild("left_leg_upper", CubeListBuilder.create().texOffs(194, 54).mirror().addBox(-3.5F, -1.0F, -3.0F, 5.0F, 7.0F, 5.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(6.5F, 6.0F, 0.5F));

        PartDefinition cube_r11 = left_leg_upper.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(40, 43).mirror().addBox(-1.0F, -9.0F, -4.0F, 5.0F, 9.0F, 7.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(1.0F, 9.0F, 0.0F, 0.0F, 0.0F, -0.3054F));

        PartDefinition left_leg = left_leg_upper.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 43).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 13.0F, 6.0F, new CubeDeformation(0.0F))
                .texOffs(0, 46).addBox(-2.5F, -2.0F, -5.0F, 6.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.5F, 5.0F, -0.5F));

        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    @Override
    public void setupAnim(JohannesKnight entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.head.yRot = netHeadYaw / (180F / (float) Math.PI);
        this.head.xRot = headPitch / (180F / (float) Math.PI);
        this.animateWalk(JohannesFountainAnimations.WALK, limbSwing, limbSwingAmount, 2.0F, 2.5F);

        this.animate(entity.idleFountain, JohannesFountainAnimations.IDLE, ageInTicks);
        this.animate(entity.idleTransitionFountain, JohannesFountainAnimations.IDLE_TRANSITION, ageInTicks);
        this.animate(entity.attackFountain, JohannesFountainAnimations.MELEE_ATTACK, ageInTicks);
        this.animate(entity.daggerAttackFountain, JohannesFountainAnimations.DAGGERS_ATTACK, ageInTicks);
        this.animate(entity.knivesAttackFountain, JohannesFountainAnimations.KNIVES_ATTACK, ageInTicks);
        this.animate(entity.deathFountain, JohannesFountainAnimations.DEATH, ageInTicks, 0.5f);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        body.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        right_leg_upper.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        left_leg_upper.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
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
            this.right_arm.translateAndRotate(pPoseStack);
            this.hand.translateAndRotate(pPoseStack);
        } else {
            this.left_arm.translateAndRotate(pPoseStack);
            this.hand2.translateAndRotate(pPoseStack);
        }
        pPoseStack.translate(0, -0.1f, 0);
    }
}