package net.sashakyotoz.wrathy_armament.common.entities.bosses;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import net.sashakyotoz.anitexlib.api.client.particle.options.ColorableParticleOption;
import net.sashakyotoz.wrathy_armament.common.entities.ai_goals.bosses.MoonLordMovementGoal;
import net.sashakyotoz.wrathy_armament.common.entities.alive.TrueEyeOfCthulhu;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.core.MoonLordPart;
import net.sashakyotoz.wrathy_armament.common.entities.technical.EyeOfCthulhuProjectile;
import net.sashakyotoz.wrathy_armament.common.entities.technical.HarmfulProjectileEntity;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentEntities;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegs;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentSounds;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.function.IntFunction;
import java.util.function.Predicate;

public class MoonLord extends BossLikePathfinderMob {
    private static final EntityDataAccessor<Float> ANIMATION_SCALING = SynchedEntityData.defineId(MoonLord.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<MoonLord.LordPose> DATA_LORD_POSE = SynchedEntityData.defineId(MoonLord.class, WrathyArmamentMiscRegs.LORD_POSE.get());

    private final ServerBossEvent bossEvent = new ServerBossEvent(Component.translatable("entity.wrathy_armament.moon_lord"), BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.NOTCHED_20);
    private final MoonLordPart[] subEntities;
    private final MoonLordPart headEye;
    private final MoonLordPart heart;
    private final MoonLordPart rightHandEye;
    private final MoonLordPart leftHandEye;

    public final HashMap<String, Integer> damageTakenByPart = new HashMap<>();
    public final AnimationState death = new AnimationState();
    public final AnimationState eyeShooting = new AnimationState();
    public final AnimationState eyeAttack = new AnimationState();
    public final AnimationState interactive = new AnimationState();

    public int deathTicks = 0;
    private int timeOfAbility = 0;

    private static final Predicate<LivingEntity> LIVING_ENTITY_SELECTOR = (entity) -> !entity.getType().is(EntityTypeTags.UNDEAD) && entity.attackable();
    private final TargetingConditions eyesCountTargeting = TargetingConditions.forNonCombat().range(32.0D).ignoreLineOfSight().ignoreInvisibilityTesting();

    public MoonLord(EntityType<? extends BossLikePathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 500;
        this.moveControl = new LordMoveControl(this);
        this.headEye = new MoonLordPart(this, "headEye", 1.5f, 1.5f);
        this.heart = new MoonLordPart(this, "heart", 2.5f, 2.5f);
        this.rightHandEye = new MoonLordPart(this, "rightHandEye", 1.5f, 1.5f);
        this.leftHandEye = new MoonLordPart(this, "leftHandEye", 1.5f, 1.5f);
        this.subEntities = new MoonLordPart[]{this.headEye, this.heart, this.rightHandEye, this.leftHandEye};
        this.setId(ENTITY_COUNTER.getAndAdd(this.subEntities.length + 1) + 1);
        this.refreshDimensions();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ANIMATION_SCALING, 1f);
        builder.define(DATA_LORD_POSE, LordPose.IDLING);
    }

    public float getAnimationScaling() {
        return this.entityData.get(ANIMATION_SCALING);
    }

    public void setAnimationScaling(float f) {
        this.entityData.set(ANIMATION_SCALING, f);
    }

    public LordPose getLordPose() {
        return this.entityData.get(DATA_LORD_POSE);
    }

    public void setLordPose(LordPose pose) {
        this.entityData.set(DATA_LORD_POSE, pose);
        this.timeOfAbility = pose.getAbilityTime;
    }

    public boolean isInPose(LordPose phase) {
        return this.getLordPose() == phase;
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new FlyingPathNavigation(this, level);
    }

    public void applyBrightnessAround(Level level, Vec3 vec3, @Nullable Entity sourceEntity, int i) {
        if (level instanceof ServerLevel serverLevel) {
            MobEffectInstance mobeffectinstance = new MobEffectInstance(WrathyArmamentMiscRegs.BRIGHTNESS, 40, 1, false, false);
            MobEffectUtil.addEffectToPlayersAround(serverLevel, sourceEntity, vec3, i, mobeffectinstance, 40);
        }
    }

    @Override
    public ServerBossEvent bossInfo() {
        return bossEvent;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return this.subEntities;
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        for (int i = 0; i < this.subEntities.length; i++) {
            this.subEntities[i].setId(id + i + 1);
        }
    }

    public List<MoonLordPart> getMainParts() {
        return Arrays.asList(this.subEntities);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.tickCount % 30 == 0) {
            this.setAnimationScaling(this.getRandom().nextFloat() * 2.0F - 1.0F);
        }

        this.updatePartsPosition();

        if (this.tickCount % 10 == 0) {
            for (MoonLordPart part : this.subEntities) {
                this.damageTakenByPart.computeIfPresent(part.name, (key, val) -> val > 0 ? val - 1 : val);
            }
        }

        if (this.timeOfAbility > 0) {
            this.timeOfAbility--;
        }

        LivingEntity target = this.getTarget();

        if (target != null) {
            boolean isPreparingLaser = this.isInPose(LordPose.SHOOTING) && target.distanceToSqr(this) <= 441;
            if ((isPreparingLaser || this.isInPose(LordPose.LASERING)) && (this.getY() - target.getY() > 4)) {
                this.setDeltaMovement(this.getDeltaMovement().add(0, -0.08, 0));
            }
        }

        if (target != null && this.timeOfAbility <= 0) {
            this.setNextLordPose();
        }

        if (this.isInPose(LordPose.LASERING)) {
            this.tickLaserSweep();
        }
    }

    private void updatePartsPosition() {
        for (MoonLordPart part : this.subEntities) {
            part.xo = part.getX();
            part.yo = part.getY();
            part.zo = part.getZ();
            part.xOld = part.getX();
            part.yOld = part.getY();
            part.zOld = part.getZ();
        }

        float yawRad = this.getYHeadRot() * ((float) Math.PI / 180F);
        float sinYaw = Mth.sin(yawRad);
        float cosYaw = Mth.cos(yawRad);

        this.tickPart(this.headEye, -sinYaw * 0.75f, 5.75D, cosYaw * 0.75f);
        this.tickPart(this.heart, 0, 2D, 0);
        this.tickPart(this.rightHandEye, cosYaw * -3.5F, 2D, sinYaw * -3.5F);
        this.tickPart(this.leftHandEye, cosYaw * 3.5F, 2D, sinYaw * 3.5F);
    }

    private void tickLaserSweep() {
        LivingEntity target = this.getTarget();
        if (target != null) {
            double dX = target.getX() - this.getX();
            double dY = target.getEyeY() - (this.getEyeY() + 2.9f);
            double dZ = target.getZ() - this.getZ();
            double distanceHorizontal = Math.sqrt(dX * dX + dZ * dZ);

            float targetYaw = (float) (Mth.atan2(dZ, dX) * (180F / Math.PI)) - 90.0F;
            float targetPitch = (float) (-(Mth.atan2(dY, distanceHorizontal) * (180F / Math.PI)));

            this.setXRot(this.rotLerp(this.getXRot(), targetPitch, 25.0F));

            float sweepProgress = 1.0F - ((float) this.timeOfAbility / LordPose.LASERING.getAbilityTime);
            float currentSweepAngle = Mth.lerp(sweepProgress, -60.0F, 60.0F);

            this.setYRot(this.rotLerp(this.getYRot(), targetYaw + currentSweepAngle, 40.0F));
        }

        if (this.tickCount % 5 == 0) {
            if (this.tickCount % 20 == 0) {
                this.playSound(WrathyArmamentSounds.BEAM_SHOOTING.get(), 1.5f, 0.9f);
            }
            this.performLaserDamage();
        }
    }

    private void performLaserDamage() {
        Vec3 startPos = this.getEyePosition(1.0F).add(0, 1F, 0);
        Vec3 lookVec = this.getViewVector(1.0F);
        double maxRange = 32.0D;

        HitResult blockHit = this.level().clip(new ClipContext(
                startPos,
                startPos.add(lookVec.scale(maxRange)),
                ClipContext.Block.OUTLINE,
                ClipContext.Fluid.NONE,
                this
        ));

        Vec3 endPos = blockHit.getLocation();
        double actualLength = startPos.distanceTo(endPos);

        if (this.tickCount % 4 == 0) {
            for (double i = 0; i < actualLength; i += 1.0) {
                Vec3 particlePos = startPos.add(lookVec.scale(i));
                this.level().addParticle(
                        WrathyArmamentMiscRegs.BEAM_SPARKLES.get(),
                        particlePos.x, particlePos.y + 0.1f, particlePos.z,
                        0, 0.125f, 0
                );
            }
        }

        AABB damageBox = new AABB(startPos, endPos).inflate(1.5D);
        List<LivingEntity> potentialTargets = this.level().getEntitiesOfClass(LivingEntity.class, damageBox,
                e -> e != this && !(e instanceof TrueEyeOfCthulhu) && e.isAlive()
        );

        float damageAmount = this.level().getDifficulty() == Difficulty.HARD ? 8.0F : 5.0F;
        DamageSource magicSource = this.damageSources().magic();

        for (LivingEntity entity : potentialTargets) {
            AABB targetBox = entity.getBoundingBox().inflate(0.3D);
            Optional<Vec3> intersection = targetBox.clip(startPos, endPos);

            if (intersection.isPresent() || targetBox.contains(startPos)) {
                entity.hurt(magicSource, damageAmount);
            }
        }
    }

    private float rotLerp(float currentAngle, float targetAngle, float maxIncrease) {
        float f = Mth.wrapDegrees(targetAngle - currentAngle);
        if (f > maxIncrease) f = maxIncrease;
        if (f < -maxIncrease) f = -maxIncrease;
        return currentAngle + f;
    }

    @Override
    public int getMaxHeadXRot() {
        return 55;
    }

    private void tickPart(MoonLordPart part, double offsetX, double offsetY, double offsetZ) {
        part.setPos(this.getX() + offsetX, this.getY() + offsetY, this.getZ() + offsetZ);
    }

    public void setNextLordPose() {
        switch (this.getLordPose()) {
            case IDLING, TELEPORTING, EYE_BLADES -> this.setLordPose(LordPose.ATTACKING);
            case ATTACKING -> this.setLordPose(LordPose.SHOOTING);
            case SHOOTING -> {
                if (this.getTarget() != null && this.getTarget().distanceToSqr(this) > 441) {
                    this.setLordPose(LordPose.TELEPORTING);
                } else {
                    this.setLordPose(LordPose.LASERING);
                }
            }
            case LASERING -> this.setLordPose(LordPose.EYE_BLADES);
        }
    }

    @Override
    public void onSyncedDataUpdated(@NotNull EntityDataAccessor<?> dataAccessor) {
        if (DATA_LORD_POSE.equals(dataAccessor)) {
            if (!(getLordPose() == LordPose.IDLING || getLordPose() == LordPose.LASERING)) {
                this.interactive.stop();
            }

            switch (this.getLordPose()) {
                case DYING -> this.death.start(this.tickCount);
                case ATTACKING -> {
                    this.eyeAttack.start(this.tickCount);
                    LivingEntity target = this.getTarget();
                    if (target != null && !target.hasEffect(MobEffects.WEAKNESS)) {
                        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));
                        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 0));
                    }
                    int eyeCount = this.level().getNearbyEntities(TrueEyeOfCthulhu.class, this.eyesCountTargeting, this, this.getBoundingBox().inflate(32.0D)).size();
                    queueServerWork(20, () -> {
                        if (eyeCount < 3) {
                            TrueEyeOfCthulhu eye = new TrueEyeOfCthulhu(WrathyArmamentEntities.TRUE_EYE_OF_CTHULHU.get(), this.level());
                            eye.setOwner(this);
                            eye.moveTo(this.getOnPos().getCenter());
                            eye.setDeltaMovement(
                                    getXVector(2, this.getYRot()),
                                    OnActionsTrigger.getYVector(1, this.getXRot()),
                                    getZVector(2, this.getYRot())
                            );
                            this.level().addFreshEntity(eye);
                        } else {
                            this.applyBrightnessAround(this.level(), this.getEyePosition(), this, 32);
                        }
                    });
                }
                case IDLING -> this.interactive.startIfStopped(this.tickCount);
                case LASERING -> {
                    this.navigation.stop();
                    this.interactive.startIfStopped(this.tickCount);
                }
                case EYE_BLADES -> {
                    LivingEntity target = this.getTarget();
                    if (target != null) {
                        this.lookAt(target, 15, 15);
                    }
                    this.eyeAttack.start(this.tickCount);
                    if (target != null && this.level() instanceof ServerLevel serverLevel) {
                        for (int i = 0; i < 4; i++) {
                            int randomOffset = this.getRandom().nextIntBetweenInclusive(-2, 2);
                            HarmfulProjectileEntity projectile = new HarmfulProjectileEntity(WrathyArmamentEntities.HARMFUL_PROJECTILE_ENTITY.get(), serverLevel, 10, "vertical_circle");
                            projectile.setOwner(MoonLord.this);
                            projectile.setProjectileType("vertical_circle");
                            projectile.moveTo(
                                    target.getX() + randomOffset,
                                    target.getY() + 2.5f + i,
                                    target.getZ() + randomOffset
                            );
                            serverLevel.addFreshEntity(projectile);
                        }
                    }
                }
                case SHOOTING -> {
                    this.eyeShooting.start(this.tickCount);
                    queueServerWork(14, () -> {
                        for (int i = -1; i < 2; i++) {
                            EyeOfCthulhuProjectile projectile = new EyeOfCthulhuProjectile(WrathyArmamentEntities.EYE_OF_CTHULHU_PROJECTILE.get(), this, this.level());
                            projectile.setOwner(this);
                            projectile.shootFromRotation(this.leftHandEye, this.getXRot() - 10, this.getYRot(), 0, 3F, 0);
                            this.level().addFreshEntity(projectile);
                        }
                    });
                    queueServerWork(28, () -> {
                        for (int i = -1; i < 2; i++) {
                            EyeOfCthulhuProjectile projectile = new EyeOfCthulhuProjectile(WrathyArmamentEntities.EYE_OF_CTHULHU_PROJECTILE.get(), this, this.level());
                            projectile.setOwner(this);
                            projectile.shootFromRotation(this.rightHandEye, this.getXRot() - 10, this.getYRot(), 0, 3F, 0);
                            this.level().addFreshEntity(projectile);
                        }
                    });
                }
                case TELEPORTING -> {
                    this.applyBrightnessAround(this.level(), this.getEyePosition(), this, 48);
                    this.playSound(SoundEvents.CONDUIT_AMBIENT_SHORT, 1.5f, 2f);
                    LivingEntity target = this.getTarget();
                    if (target != null) {
                        this.teleportTo(target.getRandomX(2), target.getY() + 1, target.getRandomZ(2));
                    }
                }
            }
        }
        super.onSyncedDataUpdated(dataAccessor);
    }

    @Override
    public boolean isDeadOrDying() {
        return super.isDeadOrDying() || this.getLordPose() == LordPose.DYING;
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }


    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        EntityDimensions defaultDims = super.getDefaultDimensions(pose);
        return defaultDims.withEyeHeight((defaultDims.height() * 0.85F) + 3.0F);
    }

    @Override
    public void push(double pX, double pY, double pZ) {
    }

    @Override
    public void registerGoals() {
        this.goalSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 0, false, false, LIVING_ENTITY_SELECTOR));
        this.goalSelector.addGoal(2, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(3, new MoonLordMovementGoal(this));
    }

    public boolean isEyesActive() {
        return this.headEye.getHealthPoints() > 0 &&
                this.rightHandEye.getHealthPoints() > 0 &&
                this.leftHandEye.getHealthPoints() > 0;
    }

    @Override
    public boolean hurt(DamageSource pSource, float pAmount) {
        return !isEyesActive() && super.hurt(pSource, pAmount);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource pDamageSource) {
        return WrathyArmamentSounds.MOON_LORD_HURT.get();
    }

    @Override
    protected void tickDeath() {
        this.deathTicks--;
        if (deathTime == 10) {
            this.spawnParticle(new ColorableParticleOption("sparkle", 0.25f, 0.35f, 1f), this.level(), this.getX(), this.getY(), this.getZ(), 5);
            this.playSound(SoundEvents.CONDUIT_DEACTIVATE, 2f, 1.5f);
            this.applyBrightnessAround(this.level(), this.getOnPos().getCenter(), this, 16);
        }
        if (deathTime == 19 && this.level() instanceof ServerLevel level) {
            level.setDayTime(3000);
        }
        super.tickDeath();
    }

    @Override
    public void die(DamageSource source) {
        this.deathTime = -100;
        this.deathTicks = 200;
        this.setLordPose(LordPose.DYING);
        super.die(source);
    }

    public void travel(Vec3 pTravelVector) {
        if (this.isControlledByLocalInstance()) {
            if (this.isInWater()) {
                this.moveRelative(0.02F, pTravelVector);
                this.move(MoverType.SELF, this.getDeltaMovement());
                this.setDeltaMovement(this.getDeltaMovement().scale(0.8F));
            } else if (this.isInLava()) {
                this.moveRelative(0.02F, pTravelVector);
                this.move(MoverType.SELF, this.getDeltaMovement());
                this.setDeltaMovement(this.getDeltaMovement().scale(0.5D));
            } else {
                this.moveRelative(this.getSpeed(), pTravelVector);
                this.move(MoverType.SELF, this.getDeltaMovement());
                this.setDeltaMovement(this.getDeltaMovement().scale(0.91F));
            }
        }
        this.calculateEntityAnimation(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 750.0D)
                .add(Attributes.ATTACK_DAMAGE, 15)
                .add(Attributes.FOLLOW_RANGE, 48)
                .add(Attributes.ARMOR, 12)
                .add(Attributes.ARMOR_TOUGHNESS, 12)
                .add(Attributes.MOVEMENT_SPEED, 0.15)
                .add(Attributes.FLYING_SPEED, 0.15)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override
    public void checkFallDamage(double pY, boolean pOnGround, BlockState pState, BlockPos pPos) {
    }

    public enum LordPose {
        DYING(120, 0),
        ATTACKING(100, 1),
        LASERING(160, 2),
        SHOOTING(50, 3),
        EYE_BLADES(50, 4),
        TELEPORTING(50, 5),
        IDLING(80, 6);

        public final int getAbilityTime;
        public static final IntFunction<LordPose> BY_ID = ByIdMap.continuous(LordPose::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        public static final StreamCodec<ByteBuf, LordPose> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, LordPose::id);
        private final int id;

        LordPose(int actionTime, int id) {
            this.id = id;
            this.getAbilityTime = actionTime;
        }

        public int id() {
            return this.id;
        }
    }

    static class LordMoveControl extends MoveControl {
        private final MoonLord moonLord;
        private int floatDuration;

        public LordMoveControl(MoonLord moonLord) {
            super(moonLord);
            this.moonLord = moonLord;
        }

        @Override
        public void tick() {
            if (this.operation == MoveControl.Operation.MOVE_TO) {
                if (this.floatDuration-- <= 0) {
                    this.floatDuration = this.floatDuration + this.moonLord.getRandom().nextInt(6) + 2;
                    Vec3 vec3 = new Vec3(this.wantedX - this.moonLord.getX(), this.wantedY - this.moonLord.getY(), this.wantedZ - this.moonLord.getZ());
                    double d0 = vec3.length();
                    vec3 = vec3.normalize();
                    if (this.canReach(vec3, Mth.ceil(d0))) {
                        this.moonLord.setDeltaMovement(this.moonLord.getDeltaMovement().add(vec3.scale(0.15)));
                    } else {
                        this.operation = MoveControl.Operation.WAIT;
                    }
                }
            }
        }

        private boolean canReach(Vec3 pos, int length) {
            AABB aabb = this.moonLord.getBoundingBox();

            for (int i = 1; i < length; i++) {
                aabb = aabb.move(pos);
                if (!this.moonLord.level().noCollision(this.moonLord, aabb)) {
                    return false;
                }
            }
            return true;
        }
    }
}