package net.sashakyotoz.wrathy_armament.common.entities.ai_goals.bosses;

import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Path;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.LichKing;

import java.util.EnumSet;

public class LichKingAttackGoal extends Goal {
    private final LichKing king;
    private final double speedModifier;
    private final boolean followingTargetEvenIfNotSeen;
    private Path path;
    private int ticksUntilNextPathRecalculation;
    private int ticksUntilNextAttack;
    private long lastCanUseCheck;

    public LichKingAttackGoal(LichKing king, double speedModifier, boolean followIfInvisible) {
        this.king = king;
        this.speedModifier = speedModifier;
        this.followingTargetEvenIfNotSeen = followIfInvisible;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        long time = this.king.level().getGameTime();
        if (time - this.lastCanUseCheck < 20 || this.king.getKingPose() == LichKing.KingPose.DYING || !this.king.onGround()) {
            return false;
        }

        this.lastCanUseCheck = time;
        LivingEntity target = this.king.getTarget();
        if (target == null || !target.isAlive()) return false;

        this.path = this.king.getNavigation().createPath(target, 0);
        return this.path != null || this.king.isWithinMeleeAttackRange(target);
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.king.getTarget();
        if (target == null || !target.isAlive() || this.king.getKingPose() == LichKing.KingPose.DYING)
            return false;

        if (!this.followingTargetEvenIfNotSeen) {
            return this.king.getNavigation().isInProgress();
        }
        return !(target instanceof Player player) || !target.isSpectator() && !player.isCreative();
    }

    @Override
    public void start() {
        this.king.getNavigation().moveTo(this.path, this.speedModifier);
        this.king.setAggressive(true);
        this.ticksUntilNextPathRecalculation = 0;
        this.ticksUntilNextAttack = 100;
    }

    @Override
    public void stop() {
        LivingEntity target = this.king.getTarget();
        if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(target)) {
            this.king.setTarget(null);
        }
        this.king.setAggressive(false);
        this.king.getNavigation().stop();

        if (this.king.getKingPose() != LichKing.KingPose.DYING) {
            this.king.setKingPose(LichKing.KingPose.IDLING);
        }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.king.getTarget();
        if (target == null) return;

        this.king.getLookControl().setLookAt(target, 30.0F, 30.0F);
        LichKing.KingPose currentPose = this.king.getKingPose();

        boolean isCastingOrTransitioning =
                currentPose == LichKing.KingPose.WINTER_BREEZE ||
                        currentPose == LichKing.KingPose.SOUL_REAPER ||
                        currentPose == LichKing.KingPose.FROSTMOURNE_FURY ||
                        currentPose == LichKing.KingPose.DYING;

        if (isCastingOrTransitioning) {
            this.king.getNavigation().stop();
            this.ticksUntilNextPathRecalculation = 20;
        } else {
            this.ticksUntilNextPathRecalculation = Math.max(this.ticksUntilNextPathRecalculation - 1, 0);
            if ((this.followingTargetEvenIfNotSeen || this.king.getSensing().hasLineOfSight(target)) && this.ticksUntilNextPathRecalculation <= 0) {
                this.king.getNavigation().moveTo(target, this.speedModifier);
                this.ticksUntilNextPathRecalculation = 20;
            }
        }

        this.ticksUntilNextAttack = Math.max(this.ticksUntilNextAttack - 1, 0);

        if (this.ticksUntilNextAttack == 0 && currentPose == LichKing.KingPose.IDLING && this.king.getSensing().hasLineOfSight(target)) {
            this.performRandomAttack();
            this.ticksUntilNextAttack = 100;
        }
    }

    private void performRandomAttack() {
        LichKing.KingPose current = this.king.getKingPose();

        if (current != LichKing.KingPose.MELEE_ATTACK &&
                current != LichKing.KingPose.IDLING) return;

        if (this.king.getTarget() != null && this.king.distanceToSqr(this.king.getTarget()) < 9.0f)
            this.king.doHurtTarget(this.king.getTarget());
        this.king.setKingPose(LichKing.KingPose.DEFILE);
    }
}