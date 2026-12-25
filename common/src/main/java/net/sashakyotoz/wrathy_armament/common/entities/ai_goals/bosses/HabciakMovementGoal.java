package net.sashakyotoz.wrathy_armament.common.entities.ai_goals.bosses;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.Habciak;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.Habciak.HabciakPose;

import java.util.EnumSet;

public class HabciakMovementGoal extends Goal {
    private static final double CIRCLE_DISTANCE = 3.6;
    private static final double PURSUIT_START = 6;
    private static final double PURSUIT_SPEED = 0.33;
    private static final double MIRROR_SPEED = 0.2;
    private static final int SAMPLE_INTERVAL = 3;
    private static final double PROJECTILE_MISS = 1.3;
    private static final double DASH_CLEARANCE = 6;
    public static final double LEAP_MAX_HEIGHT = 6;

    private final Habciak habciak;
    private LivingEntity sampledTarget;
    private Vec3 sampledPosition = Vec3.ZERO;
    private Vec3 targetVelocity = Vec3.ZERO;
    private int driftDirection = 1;
    private int driftTicks;
    private int dodgeCooldown;
    private int leapCooldown;
    private int lastSwingTime = -1;
    private int judgedProjectile = -1;

    public HabciakMovementGoal(Habciak habciak) {
        this.habciak = habciak;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    public boolean canUse() {
        return habciak.getTarget() != null;
    }

    @Override
    public boolean canContinueToUse() {
        return habciak.getTarget() != null && habciak.getTarget().isAlive();
    }

    private HabciakMoveControl control() {
        return (HabciakMoveControl) this.habciak.getMoveControl();
    }

    @Override
    public void stop() {
        this.habciak.setSprinting(false);
        this.habciak.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity target = this.habciak.getTarget();
        if (target == null)
            return;
        this.sampleTarget(target);
        this.dodgeCooldown--;
        this.leapCooldown--;
        if (!this.habciak.isAimLocked())
            this.habciak.lookAt(target, 15, 15);
        boolean swung = this.hasSwung(target);
        double distance = target.position().subtract(this.habciak.position()).horizontalDistance();
        switch (this.habciak.getHabciakPose()) {
            case IDLING -> {
                Vec3 takeoff = this.habciak.getWallTakeoff();
                if (takeoff != null) {
                    this.runToWall(takeoff);
                    return;
                }
                if (this.habciak.wantsApple() && distance < Habciak.APPLE_DISTANCE && this.dodgeCooldown <= 0 && this.backFlip(target))
                    return;
                if (!this.tryLeap(target, distance) && !this.tryDodge(target, distance, swung))
                    this.approach(target, distance);
            }
            case ATTACKING, COMBO_SECOND, COMBO_THIRD, COUNTERING, STEPPING_IN -> {
                this.habciak.setSprinting(false);
                if (!this.habciak.isAimLocked() && distance > 2)
                    this.runTo(target, target.position(), 0.304);
                else
                    this.habciak.getNavigation().stop();
            }
            case BYPASSING -> this.retreat(target);
            default -> {
                this.habciak.setSprinting(false);
                this.habciak.getNavigation().stop();
            }
        }
    }

    private void sampleTarget(LivingEntity target) {
        if (target != this.sampledTarget) {
            this.sampledTarget = target;
            this.sampledPosition = target.position();
            this.targetVelocity = Vec3.ZERO;
            this.lastSwingTime = -1;
        } else if (this.habciak.tickCount % SAMPLE_INTERVAL == 0) {
            Vec3 moved = target.position().subtract(this.sampledPosition).scale(1.0 / SAMPLE_INTERVAL);
            this.targetVelocity = moved.lengthSqr() > 1 ? Vec3.ZERO : new Vec3(moved.x, 0, moved.z);
            this.sampledPosition = target.position();
        }
    }

    private void approach(LivingEntity target, double distance) {
        boolean aboveReach = target.getY() - this.habciak.getY() > LEAP_MAX_HEIGHT;
        double margin = this.circleDistance(target) - CIRCLE_DISTANCE;
        boolean pursuing = distance > margin + (this.habciak.isSprinting() ? 4.5 : PURSUIT_START) || !aboveReach && !this.habciak.hasLineOfSight(target);
        this.habciak.setSprinting(pursuing);
        if (pursuing) {
            if (this.habciak.isInWater()) {
                this.swimTo(target);
                return;
            }
            Vec3 ahead = target.position().add(this.targetVelocity.scale(Math.min(distance * 3, 20)));
            if (this.canDodge() && distance > PURSUIT_START && distance < 16 && this.dashForward(target, ahead))
                return;
            this.runTo(target, ahead, PURSUIT_SPEED);
            return;
        }
        this.habciak.getNavigation().stop();
        this.circle(target, distance);
    }

    private double circleDistance(LivingEntity target) {
        double height = target.getY() - this.habciak.getY();
        return height > LEAP_MAX_HEIGHT ? Math.max(CIRCLE_DISTANCE, height * 0.6) : CIRCLE_DISTANCE;
    }

    private void runTo(LivingEntity target, Vec3 goal, double speed) {
        Vec3 offset = goal.subtract(this.habciak.position()).multiply(1, 0, 1);
        double distance = offset.length();
        if (distance > 0.1 && Math.abs(target.getY() - this.habciak.getY()) < 1 && this.habciak.hasLineOfSight(target)
                && this.control().isPathFree(offset.scale(1 / distance), Math.min(3, distance))) {
            this.habciak.getNavigation().stop();
            this.control().glide(offset.scale(speed / distance));
        } else if (this.habciak.getNavigation().isDone() || this.habciak.tickCount % 10 == 0) {
            this.habciak.getNavigation().moveTo(target, 1);
            Path path = this.habciak.getNavigation().getPath();
            if (path != null && path.getNextNodeIndex() == 0 && path.getNodeCount() > 1)
                path.advance();
        }
    }

    private void runToWall(Vec3 takeoff) {
        Vec3 offset = takeoff.subtract(this.habciak.position()).multiply(1, 0, 1);
        double distance = offset.length();
        this.habciak.setSprinting(true);
        this.habciak.getNavigation().stop();
        if (distance < 0.1)
            return;
        this.habciak.setYRot((float) (Mth.atan2(offset.z, offset.x) * Mth.RAD_TO_DEG) - 90);
        this.control().glide(offset.scale(Math.min(PURSUIT_SPEED, distance) / distance));
    }

    private void swimTo(LivingEntity target) {
        this.habciak.getNavigation().stop();
        this.control().glide(this.directionTo(target).scale(0.2));
        if (target.getY() > this.habciak.getY() + 0.3 || this.habciak.horizontalCollision)
            this.habciak.getJumpControl().jump();
    }

    private void circle(LivingEntity target, double distance) {
        Vec3 forward = this.directionTo(target);
        Vec3 side = new Vec3(-forward.z, 0, forward.x);
        double mirrored = this.targetVelocity.dot(side);
        if (--this.driftTicks <= 0) {
            this.driftDirection = -this.driftDirection;
            this.driftTicks = 40 + this.habciak.getRandom().nextInt(30);
        }
        double sideways = Math.abs(mirrored) > 0.03 ? Mth.clamp(mirrored, -MIRROR_SPEED, MIRROR_SPEED) : 0.09 * this.driftDirection;
        double closing = Mth.clamp((distance - this.circleDistance(target)) * 0.1, -0.15, 0.2);
        Vec3 lateral = side.scale(sideways);
        if (!this.control().canMoveBy(lateral.scale(5))) {
            lateral = Vec3.ZERO;
            this.driftTicks = 0;
        }
        Vec3 radial = forward.scale(closing);
        if (!this.control().canMoveBy(radial.scale(5)))
            radial = Vec3.ZERO;
        this.control().glide(lateral.add(radial));
    }

    private void retreat(LivingEntity target) {
        this.habciak.setSprinting(false);
        this.habciak.getNavigation().stop();
        Vec3 away = this.directionTo(target).scale(-0.2);
        if (this.control().canMoveBy(away.scale(5)))
            this.control().glide(away);
    }

    private Vec3 directionTo(LivingEntity target) {
        Vec3 offset = target.position().subtract(this.habciak.position()).multiply(1, 0, 1);
        return offset.lengthSqr() < 1.0E-4 ? Vec3.directionFromRotation(0, this.habciak.getYRot()) : offset.normalize();
    }

    private boolean hasSwung(LivingEntity target) {
        int swingTime = target.swinging ? target.swingTime : -1;
        boolean started = target.swinging && (this.lastSwingTime < 0 || swingTime < this.lastSwingTime);
        this.lastSwingTime = target.swinging ? Math.max(0, swingTime) : -1;
        return started;
    }

    private boolean canDodge() {
        return this.dodgeCooldown <= 0 && this.habciak.onGround() && !this.habciak.isInWater() && !this.habciak.isInLava();
    }

    private boolean tryDodge(LivingEntity target, double distance, boolean swung) {
        if (!this.canDodge())
            return false;
        if (swung && distance < 4.5 && isFacing(target, this.habciak) && this.habciak.getRandom().nextFloat() < 0.35f)
            return this.habciak.getRandom().nextInt(5) < 2 && this.backFlip(target) || this.dashSideways(target, this.directionTo(target)) || this.backFlip(target);
        if (this.habciak.tickCount % 2 != 0)
            return false;
        for (Projectile projectile : this.habciak.level().getEntitiesOfClass(Projectile.class, this.habciak.getBoundingBox().inflate(24), this::isThreat)) {
            this.judgedProjectile = projectile.getId();
            if (this.habciak.getRandom().nextFloat() < 0.6f)
                return this.dashSideways(target, projectile.getDeltaMovement().multiply(1, 0, 1).normalize());
        }
        return false;
    }

    private static boolean isFacing(LivingEntity viewer, LivingEntity seen) {
        Vec3 toSeen = seen.getBoundingBox().getCenter().subtract(viewer.getEyePosition()).normalize();
        return !(viewer instanceof Player) || viewer.getViewVector(1).dot(toSeen) > 0.8;
    }

    private boolean isThreat(Projectile projectile) {
        if (projectile.getOwner() == this.habciak || projectile.getId() == this.judgedProjectile || projectile.getDeltaMovement().lengthSqr() < 0.1)
            return false;
        Vec3 center = this.habciak.getBoundingBox().getCenter();
        Vec3 position = projectile.position();
        Vec3 velocity = projectile.getDeltaMovement();
        for (int i = 0; i < 10; i++) {
            Vec3 next = position.add(velocity);
            double along = Mth.clamp(center.subtract(position).dot(velocity) / velocity.lengthSqr(), 0, 1);
            if (position.lerp(next, along).distanceToSqr(center) < PROJECTILE_MISS * PROJECTILE_MISS)
                return true;
            position = next;
            velocity = velocity.scale(0.99).add(0, projectile.isNoGravity() ? 0 : -0.05, 0);
        }
        return false;
    }

    private boolean dashSideways(LivingEntity target, Vec3 threat) {
        int first = this.habciak.getRandom().nextBoolean() ? 1 : -1;
        for (int sign : new int[]{first, -first}) {
            Vec3 direction = new Vec3(-threat.z * sign, 0, threat.x * sign);
            if (!this.control().isPathFree(direction, DASH_CLEARANCE))
                continue;
            Vec3 forward = this.directionTo(target);
            boolean left = direction.dot(new Vec3(forward.z, 0, -forward.x)) > 0;
            this.startDodge(left ? HabciakPose.DASHING_LEFT : HabciakPose.DASHING_RIGHT, direction.scale(Habciak.DASH_SPEED));
            return true;
        }
        return false;
    }

    private boolean dashForward(LivingEntity target, Vec3 ahead) {
        Vec3 offset = ahead.subtract(this.habciak.position()).multiply(1, 0, 1);
        double distance = offset.length();
        if (distance < CIRCLE_DISTANCE)
            return false;
        Vec3 direction = offset.scale(1 / distance);
        if (Math.abs(target.getY() - this.habciak.getY()) > 1.5 || !this.habciak.hasLineOfSight(target) || !this.control().isPathFree(direction, DASH_CLEARANCE))
            return false;
        this.startDodge(HabciakPose.DASHING_FORWARD, direction.scale(Math.min(1, (distance - 2.5) / 4) * Habciak.DASH_SPEED));
        return true;
    }

    private boolean backFlip(LivingEntity target) {
        Vec3 direction = this.directionTo(target).scale(-1);
        if (!this.control().isPathFree(direction, DASH_CLEARANCE))
            return false;
        this.startDodge(HabciakPose.BACKFLIPPING, direction.scale(0.8));
        return true;
    }

    private void startDodge(HabciakPose pose, Vec3 velocity) {
        this.dodgeCooldown = 40;
        this.habciak.setSprinting(false);
        this.habciak.getNavigation().stop();
        this.habciak.startMove(pose, velocity);
    }

    private boolean tryLeap(LivingEntity target, double distance) {
        double height = target.getY() - this.habciak.getY();
        if (this.leapCooldown > 0 || height < 1.6 || height > LEAP_MAX_HEIGHT || distance > 6 || !isStanding(target) || !this.habciak.onGround() || this.habciak.isInWater())
            return false;
        if (!this.habciak.level().noCollision(this.habciak, this.habciak.getBoundingBox().expandTowards(0, height + 1, 0)))
            return false;
        this.leapCooldown = 60;
        this.habciak.setSprinting(false);
        this.habciak.getNavigation().stop();
        this.habciak.startMove(HabciakPose.JUMPING, new Vec3(0, leapSpeed(height + 0.8), 0));
        return true;
    }

    private static boolean isStanding(LivingEntity target) {
        return target.onGround() || !target.level().noCollision(target, target.getBoundingBox().expandTowards(0, -0.1, 0));
    }

    private static double leapSpeed(double height) {
        double speed = 0.42;
        while (speed < 1.4 && peakOf(speed) < height)
            speed += 0.02;
        return speed;
    }

    private static double peakOf(double speed) {
        double height = 0;
        while (speed > 0) {
            height += speed;
            speed = (speed - 0.08) * 0.98;
        }
        return height;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
