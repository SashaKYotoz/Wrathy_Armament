package net.sashakyotoz.wrathy_armament.common.entities.ai_goals;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.common.entities.alive.TrueEyeOfCthulhu;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

public class TrueEyeCombatGoal extends Goal {
    public static final int BEAM_COOLDOWN = 60;

    private final TrueEyeOfCthulhu eye;
    private final Set<Integer> dashVictims = new HashSet<>();
    private Phase phase = Phase.ORBIT;
    private int phaseTicks;
    private int cooldown;
    private int dodgeCooldown;
    private float orbitAngle;
    private Vec3 dashDirection = Vec3.ZERO;

    public TrueEyeCombatGoal(TrueEyeOfCthulhu eye) {
        this.eye = eye;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.eye.getTarget();
        return target != null && target.isAlive();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.phase = Phase.ORBIT;
        this.phaseTicks = 0;
        this.cooldown = BEAM_COOLDOWN / 2 + this.eye.getRandom().nextInt(20);
        this.orbitAngle = (this.eye.getId() * 137.5F) % 360.0F;
        this.eye.setAggressive(true);
    }

    @Override
    public void stop() {
        this.phase = Phase.ORBIT;
        this.eye.setAimLocked(false);
        this.eye.setAggressive(false);
    }

    @Override
    public void tick() {
        LivingEntity target = this.eye.getTarget();
        if (target == null)
            return;
        this.phaseTicks++;
        if (this.cooldown > 0)
            this.cooldown--;
        if (this.dodgeCooldown > 0)
            this.dodgeCooldown--;
        switch (this.phase) {
            case ORBIT -> {
                this.orbit(target, 1.0F);
                this.tryDodge();
                if (this.cooldown <= 0 && this.eye.hasLineOfSight(target) && this.eye.distanceToSqr(target) > 16.0D) {
                    if (this.eye.isInAngryMode()) {
                        if (this.eye.distanceTo(target) < 18.0D)
                            this.enter(Phase.DASH_WINDUP, TrueEyeOfCthulhu.EVENT_DASH_WINDUP);
                    } else {
                        this.enter(Phase.CHARGE, TrueEyeOfCthulhu.EVENT_CHARGE);
                    }
                }
            }
            case CHARGE -> {
                this.orbit(target, 0.25F);
                this.tryDodge();
                if (this.phaseTicks == TrueEyeOfCthulhu.AIM_LOCK_TICKS)
                    this.eye.setAimLocked(true);
                if (this.phaseTicks >= TrueEyeOfCthulhu.CHARGE_TICKS) {
                    this.eye.fireBeam();
                    this.eye.setAimLocked(false);
                    this.phase = Phase.ORBIT;
                    this.cooldown = BEAM_COOLDOWN;
                }
            }
            case DASH_WINDUP -> {
                this.steerVelocity(this.eye.getViewVector(1.0F).scale(-0.08D));
                if (this.phaseTicks == TrueEyeOfCthulhu.DASH_LOCK_TICKS)
                    this.eye.setAimLocked(true);
                if (this.phaseTicks >= TrueEyeOfCthulhu.DASH_WINDUP_TICKS) {
                    this.dashDirection = this.eye.getViewVector(1.0F);
                    this.dashVictims.clear();
                    this.phase = Phase.DASH;
                    this.phaseTicks = 0;
                }
            }
            case DASH -> {
                this.eye.setDeltaMovement(this.dashDirection.scale(TrueEyeOfCthulhu.DASH_SPEED));
                for (LivingEntity victim : this.eye.level().getEntitiesOfClass(LivingEntity.class, this.eye.getBoundingBox().inflate(0.2D), entity -> entity.isAlive() && !this.eye.isFriendly(entity))) {
                    if (this.dashVictims.add(victim.getId()))
                        this.eye.doHurtTarget(victim);
                }
                if (this.phaseTicks >= TrueEyeOfCthulhu.DASH_MAX_TICKS || this.eye.horizontalCollision || this.eye.verticalCollision) {
                    this.eye.setAimLocked(false);
                    this.eye.setDeltaMovement(this.dashDirection.scale(0.2D));
                    this.phase = Phase.ORBIT;
                    this.cooldown = 40;
                }
            }
        }
    }

    private void enter(Phase next, byte event) {
        this.phase = next;
        this.phaseTicks = 0;
        this.eye.level().broadcastEntityEvent(this.eye, event);
        this.eye.onAttackStarted(next == Phase.CHARGE);
    }

    private void orbit(LivingEntity target, float speedFactor) {
        LivingEntity owner = this.eye.getOwner();
        boolean aroundOwner = !this.eye.isInAngryMode() && owner != null && owner.isAlive() && owner.distanceTo(target) < 24.0D;
        Vec3 center = aroundOwner
                ? owner.position().add(0.0D, 7.0D, 0.0D)
                : target.position().add(0.0D, 4.0D, 0.0D);
        double radius = aroundOwner ? 9.0D : 7.0D;
        this.orbitAngle = (this.orbitAngle + 2.2F * speedFactor) % 360.0F;
        double angle = this.orbitAngle * Mth.DEG_TO_RAD;
        double bob = Mth.sin((this.eye.tickCount + this.eye.getId()) * 0.08F);
        Vec3 goal = center.add(Math.cos(angle) * radius, bob, Math.sin(angle) * radius);
        Vec3 desired = goal.subtract(this.eye.position()).scale(0.15D);
        double maxSpeed = 0.45D * Math.max(0.35F, speedFactor);
        if (desired.lengthSqr() > maxSpeed * maxSpeed)
            desired = desired.normalize().scale(maxSpeed);
        this.steerVelocity(desired);
    }

    private void steerVelocity(Vec3 desired) {
        Vec3 current = this.eye.getDeltaMovement();
        this.eye.setDeltaMovement(current.add(desired.subtract(current).scale(0.2D)));
    }

    private void tryDodge() {
        if (this.dodgeCooldown > 0)
            return;
        Vec3 center = this.eye.getBoundingBox().getCenter();
        for (Projectile projectile : this.eye.level().getEntitiesOfClass(Projectile.class, this.eye.getBoundingBox().inflate(8.0D),
                projectile -> projectile.isAlive() && (projectile.getOwner() == null || !this.eye.isFriendly(projectile.getOwner())))) {
            Vec3 velocity = projectile.getDeltaMovement();
            double speedSqr = velocity.lengthSqr();
            if (speedSqr < 0.04D)
                continue;
            Vec3 relative = center.subtract(projectile.position());
            double ticksToClosest = relative.dot(velocity) / speedSqr;
            if (ticksToClosest < 0.0D || ticksToClosest > 10.0D)
                continue;
            Vec3 miss = relative.subtract(velocity.scale(ticksToClosest));
            if (miss.length() > 1.6D)
                continue;
            Vec3 side = velocity.cross(new Vec3(0.0D, 1.0D, 0.0D));
            if (side.lengthSqr() < 1.0E-4D)
                side = new Vec3(1.0D, 0.0D, 0.0D);
            side = side.normalize();
            if (side.dot(miss) < 0.0D || (miss.lengthSqr() < 1.0E-4D && this.eye.getRandom().nextBoolean()))
                side = side.scale(-1.0D);
            this.eye.setDeltaMovement(this.eye.getDeltaMovement().add(side.scale(0.8D)).add(0.0D, 0.15D, 0.0D));
            this.dodgeCooldown = 30;
            return;
        }
    }

    public enum Phase {
        ORBIT,
        CHARGE,
        DASH_WINDUP,
        DASH
    }
}
