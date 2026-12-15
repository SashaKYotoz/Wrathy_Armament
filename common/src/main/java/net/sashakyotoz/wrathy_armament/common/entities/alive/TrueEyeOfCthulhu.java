package net.sashakyotoz.wrathy_armament.common.entities.alive;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.common.entities.ai_goals.MobCopyOwnerTargetGoal;
import net.sashakyotoz.wrathy_armament.common.entities.ai_goals.TrueEyeCombatGoal;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.MoonLord;
import net.sashakyotoz.wrathy_armament.common.entities.technical.OwnerableMob;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

public class TrueEyeOfCthulhu extends OwnerableMob {
    public static final byte EVENT_CHARGE = 70;
    public static final byte EVENT_FIRE = 71;
    public static final byte EVENT_DASH_WINDUP = 72;
    public static final int CHARGE_TICKS = 20;
    public static final int AIM_LOCK_TICKS = 10;
    public static final int DASH_WINDUP_TICKS = 14;
    public static final int DASH_LOCK_TICKS = 8;
    public static final int DASH_MAX_TICKS = 16;
    public static final double DASH_SPEED = 1.1D;
    public static final double BEAM_RANGE = 32.0D;
    public static final double BEAM_STEP = 0.5D;
    public static final double BEAM_HALF_WIDTH = 1.0D;
    public static final float BEAM_DAMAGE = 8.0F;
    public static final double OWNER_SEARCH_RADIUS = 48.0D;
    private static final EntityDataAccessor<Boolean> IS_IN_ANGRY_MODE = SynchedEntityData.defineId(TrueEyeOfCthulhu.class, EntityDataSerializers.BOOLEAN);
    public final AnimationState interactive = new AnimationState();
    private boolean aimLocked;
    private int clientChargeTick = -1;
    private int clientFireTick = -1;
    private int clientDashTick = -1;

    public TrueEyeOfCthulhu(EntityType<? extends OwnerableMob> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.xpReward = XP_REWARD_MEDIUM;
        this.navigation = new FlyingPathNavigation(this, this.level());
        this.moveControl = new FlyingMoveControl(this, 20, true);
    }

    @Override
    public int getMaxHeadXRot() {
        return 70;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new TrueEyeCombatGoal(this));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomFlyingGoal(this, 0.9f));
        this.targetSelector.addGoal(1, new MobCopyOwnerTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        super.registerGoals();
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

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && this.tickCount % 20 == 0) {
            if (this.getOwner() == null || !this.getOwner().isAlive())
                this.findOwner();
            if (!this.isInAngryMode() && this.getHealth() <= this.getMaxHealth() / 2f)
                this.setIsInAngryMode(true);
        }
        LivingEntity target = this.getTarget();
        if (!this.aimLocked && target != null && target.isAlive()) {
            double dx = target.getX() - this.getX();
            double dy = target.getEyeY() - this.getEyeY();
            double dz = target.getZ() - this.getZ();
            double dHorizontal = Math.sqrt(dx * dx + dz * dz);

            float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            float pitch = (float) -(Mth.atan2(dy, dHorizontal) * (180.0D / Math.PI));

            this.setYRot(yaw);
            this.setYBodyRot(yaw);
            this.setYHeadRot(yaw);
            this.setXRot(pitch);
        }
    }

    private void findOwner() {
        this.level().getEntitiesOfClass(MoonLord.class, this.getBoundingBox().inflate(OWNER_SEARCH_RADIUS), LivingEntity::isAlive).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr))
                .ifPresent(this::setOwner);
    }

    public void setAimLocked(boolean locked) {
        this.aimLocked = locked;
    }

    public boolean isFriendly(Entity entity) {
        return entity == this || entity == this.getOwner() || this.isAlliedTo(entity);
    }

    public void onAttackStarted(boolean beam) {
        if (beam)
            this.playSound(SoundEvents.GUARDIAN_ATTACK, 1.0F, 1.8F);
        else
            this.playSound(SoundEvents.PHANTOM_SWOOP, 1.0F, 0.6F);
    }

    public Vec3 beamEnd(Vec3 start, Vec3 direction) {
        return this.level().clip(new ClipContext(start, start.add(direction.scale(BEAM_RANGE)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, this)).getLocation();
    }

    public void fireBeam() {
        Vec3 start = this.getEyePosition();
        Vec3 direction = this.getViewVector(1.0F);
        double range = start.distanceTo(this.beamEnd(start, direction));
        Set<LivingEntity> victims = new HashSet<>();
        for (double d = 0.0D; d < range; d += BEAM_STEP) {
            Vec3 point = start.add(direction.scale(d));
            AABB damageArea = new AABB(point, point).inflate(BEAM_HALF_WIDTH);
            victims.addAll(this.level().getEntitiesOfClass(LivingEntity.class, damageArea, entity -> entity.isAlive() && !this.isFriendly(entity)));
        }
        for (LivingEntity victim : victims)
            victim.hurt(this.damageSources().mobAttack(this), BEAM_DAMAGE);
        this.level().broadcastEntityEvent(this, EVENT_FIRE);
        this.playSound(SoundEvents.BEACON_DEACTIVATE, 1.2F, 1.6F);
    }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case EVENT_CHARGE -> {
                this.clientChargeTick = this.tickCount;
                this.interactive.start(this.tickCount);
            }
            case EVENT_FIRE -> {
                this.clientFireTick = this.tickCount;
                this.clientChargeTick = -1;
            }
            case EVENT_DASH_WINDUP -> {
                this.clientDashTick = this.tickCount;
                this.interactive.start(this.tickCount);
            }
            default -> super.handleEntityEvent(id);
        }
    }

    public float clientTicksSinceCharge(float partialTick) {
        return this.clientChargeTick < 0 ? -1.0F : this.tickCount - this.clientChargeTick + partialTick;
    }

    public float clientTicksSinceFire(float partialTick) {
        return this.clientFireTick < 0 ? -1.0F : this.tickCount - this.clientFireTick + partialTick;
    }

    public float clientTicksSinceDashWindup(float partialTick) {
        return this.clientDashTick < 0 ? -1.0F : this.tickCount - this.clientDashTick + partialTick;
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(IS_IN_ANGRY_MODE, false);
        super.defineSynchedData();
    }

    public boolean isInAngryMode() {
        return this.entityData.get(IS_IN_ANGRY_MODE);
    }

    public void setIsInAngryMode(boolean b) {
        this.entityData.set(IS_IN_ANGRY_MODE, b);
    }

    protected void checkFallDamage(double pY, boolean pOnGround, BlockState pState, BlockPos pPos) {
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 50.0D)
                .add(Attributes.ATTACK_DAMAGE, 10)
                .add(Attributes.ATTACK_KNOCKBACK, 0)
                .add(Attributes.FOLLOW_RANGE, 32)
                .add(Attributes.ARMOR, 5)
                .add(Attributes.ARMOR_TOUGHNESS, 2)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FLYING_SPEED, 0.3);
    }

    @Override
    public boolean hurt(DamageSource pSource, float pAmount) {
        if (pSource.is(DamageTypes.EXPLOSION) || (pSource.getEntity() != null && this.isFriendly(pSource.getEntity())))
            return false;
        boolean hurt = super.hurt(pSource, pAmount);
        if (!this.level().isClientSide() && !this.isInAngryMode() && this.getHealth() <= this.getMaxHealth() / 2f)
            this.setIsInAngryMode(true);
        return hurt;
    }

    @Override
    public boolean isAlliedTo(Entity pEntity) {
        return pEntity instanceof TrueEyeOfCthulhu || pEntity instanceof MoonLord || super.isAlliedTo(pEntity);
    }
}
