package net.sashakyotoz.wrathy_armament.client.models.mobs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.sashakyotoz.wrathy_armament.common.entities.animations.HabciakAnimations;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.Habciak;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class HierarchicalPlayerModel<E extends Habciak> extends PlayerModel<E> {
    public final ModelPart root;
    private static final Vector3f ANIMATION_VECTOR_CACHE = new Vector3f();
    private static final float MODEL_HEIGHT = 1.501F;
    private static final Vector3f FEET = new Vector3f(0, 24, 0);
    private static final Vector3f HIPS = new Vector3f(0, 12, 0);
    private static final Vector3f LEFT_GRIP = new Vector3f(5.5F, -9, 3);
    private static final Vector3f RIGHT_GRIP = new Vector3f(-5.5F, -9, 3);

    public HierarchicalPlayerModel(ModelPart pRoot, boolean pSlim) {
        super(pRoot, pSlim);
        this.root = pRoot;
    }

    public Optional<ModelPart> getAnyDescendantWithName(String pName) {
        return pName.equals("root") ? Optional.of(this.root) : this.root.getAllParts().filter((part) -> part.hasChild(pName)).findFirst().map((part) -> part.getChild(pName));
    }

    protected void animate(E habciak, AnimationState pAnimationState, AnimationDefinition pAnimationDefinition, float pAgeInTicks) {
        this.animate(habciak, pAnimationState, pAnimationDefinition, pAgeInTicks, 1.0F);
    }

    public static void animate(HierarchicalPlayerModel<?> pModel, AnimationDefinition pAnimationDefinition, long pAccumulatedTime, float pScale, Vector3f pAnimationVecCache, boolean pLeftHanded) {
        float f = getElapsedSeconds(pAnimationDefinition, pAccumulatedTime);
        for (Map.Entry<String, List<AnimationChannel>> entry : pAnimationDefinition.boneAnimations().entrySet()) {
            Optional<ModelPart> optional = pModel.getAnyDescendantWithName(pLeftHanded ? oppositeLimb(entry.getKey()) : entry.getKey());
            List<AnimationChannel> list = entry.getValue();
            Vector3f finalPAnimationVecCache = pAnimationVecCache;
            optional.ifPresent((part) -> list.forEach((channel) -> {
                Keyframe[] akeyframe = channel.keyframes();
                int i = Math.max(0, Mth.binarySearch(0, akeyframe.length, (i1) -> f <= akeyframe[i1].timestamp()) - 1);
                int j = Math.min(akeyframe.length - 1, i + 1);
                Keyframe keyframe = akeyframe[i];
                Keyframe keyframe1 = akeyframe[j];
                float f1 = f - keyframe.timestamp();
                float f2;
                if (j != i)
                    f2 = Mth.clamp(f1 / (keyframe1.timestamp() - keyframe.timestamp()), 0.0F, 1.0F);
                else
                    f2 = 0.0F;
                keyframe1.interpolation().apply(finalPAnimationVecCache, f2, akeyframe, i, j, pScale);
                if (pLeftHanded && channel.target() == AnimationChannel.Targets.POSITION)
                    finalPAnimationVecCache.mul(-1.0F, 1.0F, 1.0F);
                else if (pLeftHanded && channel.target() == AnimationChannel.Targets.ROTATION)
                    finalPAnimationVecCache.mul(1.0F, -1.0F, -1.0F);
                channel.target().apply(part, finalPAnimationVecCache);
            }));
        }
    }

    private static String oppositeLimb(String bone) {
        if (bone.startsWith("right_"))
            return bone.replace("right_", "left_");
        return bone.replace("left_", "right_");
    }

    private static float getElapsedSeconds(AnimationDefinition pAnimationDefinition, long pAccumulatedTime) {
        float f = (float) pAccumulatedTime / 1000.0F;
        return pAnimationDefinition.looping() ? f % pAnimationDefinition.lengthInSeconds() : f;
    }

    protected void animate(E habciak, AnimationState pAnimationState, AnimationDefinition pAnimationDefinition, float pAgeInTicks, float pSpeed) {
        pAnimationState.updateTime(pAgeInTicks, pSpeed);
        pAnimationState.ifStarted((state) -> animate(this, pAnimationDefinition, state.getAccumulatedTime(), 1.0F, ANIMATION_VECTOR_CACHE, habciak.isLeftHanded()));
    }

    @Override
    public void setupAnim(E habciak, float pLimbSwing, float pLimbSwingAmount, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        super.setupAnim(habciak, pLimbSwing, pLimbSwingAmount, pAgeInTicks, pNetHeadYaw, pHeadPitch);
        if (movesWholeBody(habciak))
            this.root.getAllParts().forEach(ModelPart::resetPose);
        else if (habciak.mirrorCasting.isStarted() || habciak.eating.isStarted() || habciak.guard.isStarted() || habciak.combo.isStarted() || habciak.recovery.isStarted() || habciak.charge.isStarted() && !Habciak.isRangedWeapon(habciak.getMainHandItem())) {
            this.rightArm.resetPose();
            this.leftArm.resetPose();
        }
        this.animateActions(habciak, pAgeInTicks);
        if (turnsUpperBody(habciak))
            this.followBody();
        if (habciak.mirrorCasting.isStarted()) {
            this.rightArm.xRot += this.head.xRot;
            this.leftArm.xRot += this.head.xRot;
        }
        this.copyLimbsToOuterLayer();
    }

    private void animateActions(E habciak, float pAgeInTicks) {
        this.animate(habciak, habciak.jump, HabciakAnimations.LEAP, pAgeInTicks);
        this.animate(habciak, habciak.dash, dashClip(habciak), pAgeInTicks);
        this.animate(habciak, habciak.stance, HabciakAnimations.STANCE, pAgeInTicks);
        if (habciak.isSprinting() && habciak.isInPose(Habciak.HabciakPose.IDLING))
            animate(this, HabciakAnimations.SPRINT, 0, 1.0F, ANIMATION_VECTOR_CACHE, habciak.isLeftHanded());
        this.animate(habciak, habciak.combo, comboClip(habciak), pAgeInTicks, habciak.isHeavyWeapon() ? 1 / Habciak.HEAVY_FACTOR : 1.0F);
        this.animate(habciak, habciak.recovery, HabciakAnimations.RECOVERY, pAgeInTicks, habciak.isHeavyWeapon() ? 1.0F : (float) Habciak.HEAVY_RECOVERY_TICKS / Habciak.RECOVERY_TICKS);
        this.animate(habciak, habciak.guard, HabciakAnimations.GUARD, pAgeInTicks);
        this.animate(habciak, habciak.charge, Habciak.isRangedWeapon(habciak.getMainHandItem()) ? HabciakAnimations.CHARGE_SHOT : HabciakAnimations.CHARGE_THRUST, pAgeInTicks);
        this.animate(habciak, habciak.wall, wallClip(habciak), pAgeInTicks);
        this.animate(habciak, habciak.backFlip, HabciakAnimations.BACK_FLIP, pAgeInTicks);
        this.animate(habciak, habciak.mirrorCasting, HabciakAnimations.MIRROR_CASTING, pAgeInTicks);
        this.animate(habciak, habciak.eating, HabciakAnimations.EATING, pAgeInTicks);
        this.animate(habciak, habciak.stagger, HabciakAnimations.STAGGER, pAgeInTicks);
        this.animate(habciak, habciak.death, HabciakAnimations.DEATH, pAgeInTicks);
    }

    public void turnWholeBody(E habciak, PoseStack poseStack, float pAgeInTicks) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        this.animateActions(habciak, pAgeInTicks);
        if (this.root.xRot == 0 && this.root.zRot == 0 && this.root.zScale == 1)
            return;
        Vector3f pivot = bodyPivot(habciak);
        poseStack.translate(pivot.x() / 16, pivot.y() / 16 - MODEL_HEIGHT, pivot.z() / 16);
        poseStack.mulPose(new Quaternionf().rotationZYX(this.root.zRot, this.root.yRot, this.root.xRot));
        poseStack.scale(this.root.xScale, this.root.yScale, this.root.zScale);
        poseStack.translate(-pivot.x() / 16, MODEL_HEIGHT - pivot.y() / 16, -pivot.z() / 16);
    }

    private Vector3f bodyPivot(E habciak) {
        return switch (habciak.getHabciakPose()) {
            case BACKFLIPPING, WALL_LEAPING -> HIPS;
            case WALL_CLINGING -> habciak.isLeftHanded() ? RIGHT_GRIP : LEFT_GRIP;
            default -> FEET;
        };
    }

    private boolean turnsUpperBody(E habciak) {
        return habciak.combo.isStarted() || habciak.recovery.isStarted() || habciak.guard.isStarted() || habciak.charge.isStarted() || habciak.mirrorCasting.isStarted();
    }

    private void followBody() {
        float lean = 6 * Mth.sin(this.body.xRot);
        float shoulder = 5 * Mth.sin(this.body.yRot);
        float narrowing = 5 * (1 - Mth.cos(this.body.yRot));
        for (ModelPart part : new ModelPart[]{this.head, this.rightArm, this.leftArm})
            part.y += this.body.y;
        for (ModelPart part : new ModelPart[]{this.head, this.body, this.rightArm, this.leftArm})
            part.z -= lean;
        this.rightLeg.z += lean;
        this.leftLeg.z += lean;
        this.rightArm.x += narrowing;
        this.rightArm.z += shoulder;
        this.leftArm.x -= narrowing;
        this.leftArm.z -= shoulder;
    }

    private AnimationDefinition dashClip(E habciak) {
        if (habciak.isInPose(Habciak.HabciakPose.DASHING_FORWARD))
            return HabciakAnimations.DASH_FORWARD;
        return habciak.isInPose(Habciak.HabciakPose.DASHING_LEFT) != habciak.isLeftHanded() ? HabciakAnimations.DASH_LEFT : HabciakAnimations.DASH_RIGHT;
    }

    private AnimationDefinition comboClip(E habciak) {
        return switch (habciak.getHabciakPose()) {
            case COUNTERING -> HabciakAnimations.COUNTER;
            case STEPPING_OUT -> HabciakAnimations.STEP_OUT;
            case STEPPING_IN -> HabciakAnimations.STEP_IN;
            case COMBO_SECOND -> HabciakAnimations.COMBO_SECOND;
            case COMBO_THIRD -> HabciakAnimations.COMBO_THIRD;
            default -> HabciakAnimations.COMBO_FIRST;
        };
    }

    private AnimationDefinition wallClip(E habciak) {
        return switch (habciak.getHabciakPose()) {
            case WALL_CLINGING -> HabciakAnimations.WALL_CLING;
            case WALL_LEAPING -> HabciakAnimations.WALL_LEAP;
            default -> HabciakAnimations.WALL_JUMP;
        };
    }

    private boolean movesWholeBody(E habciak) {
        return habciak.backFlip.isStarted() && habciak.backFlip.getAccumulatedTime() < HabciakAnimations.BACK_FLIP.lengthInSeconds() * 1000
                || habciak.jump.isStarted() || habciak.dash.isStarted() || habciak.wall.isStarted() || habciak.stagger.isStarted() || habciak.death.isStarted();
    }

    private void copyLimbsToOuterLayer() {
        this.hat.copyFrom(this.head);
        this.jacket.copyFrom(this.body);
        this.rightSleeve.copyFrom(this.rightArm);
        this.leftSleeve.copyFrom(this.leftArm);
        this.rightPants.copyFrom(this.rightLeg);
        this.leftPants.copyFrom(this.leftLeg);
    }
}