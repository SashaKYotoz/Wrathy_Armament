package net.sashakyotoz.wrathy_armament.common.entities.ai_goals.bosses;

import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Path;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.JohannesKnight;

import java.util.EnumSet;

public class JohannesKnightAttackGoal extends Goal {
    private final JohannesKnight knight;
    private final double speedModifier;
    private final boolean followingTargetEvenIfNotSeen;
    private Path path;
    private int ticksUntilNextPathRecalculation;
    private int ticksUntilNextAttack;
    private long lastCanUseCheck;

    public JohannesKnightAttackGoal(JohannesKnight knight, double speedModifier, boolean followIfInvisible) {
        this.knight = knight;
        this.speedModifier = speedModifier;
        this.followingTargetEvenIfNotSeen = followIfInvisible;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        long time = this.knight.level().getGameTime();
        if (time - this.lastCanUseCheck < 20 || this.knight.getKnightPose() == JohannesKnight.KnightPose.DYING || !this.knight.onGround()) {
            return false;
        }

        this.lastCanUseCheck = time;
        LivingEntity target = this.knight.getTarget();
        if (target == null || !target.isAlive()) return false;

        this.path = this.knight.getNavigation().createPath(target, 0);
        return this.path != null || this.knight.isWithinMeleeAttackRange(target);
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.knight.getTarget();
        if (target == null || !target.isAlive() || this.knight.getKnightPose() == JohannesKnight.KnightPose.DYING)
            return false;

        if (!this.followingTargetEvenIfNotSeen) {
            return this.knight.getNavigation().isInProgress();
        }
        return !(target instanceof Player player) || !target.isSpectator() && !player.isCreative();
    }

    @Override
    public void start() {
        this.knight.getNavigation().moveTo(this.path, this.speedModifier);
        this.knight.setAggressive(true);
        this.ticksUntilNextPathRecalculation = 0;
        this.ticksUntilNextAttack = 20;
    }

    @Override
    public void stop() {
        LivingEntity target = this.knight.getTarget();
        if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(target)) {
            this.knight.setTarget(null);
        }
        this.knight.setAggressive(false);
        this.knight.getNavigation().stop();

        if (this.knight.getKnightPose() != JohannesKnight.KnightPose.DYING) {
            this.knight.setKnightPose(JohannesKnight.KnightPose.IDLING);
        }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.knight.getTarget();
        if (target == null) return;

        this.knight.getLookControl().setLookAt(target, 30.0F, 30.0F);
        JohannesKnight.KnightPose currentPose = this.knight.getKnightPose();

        boolean isCastingOrTransitioning =
                currentPose == JohannesKnight.KnightPose.PHASE2_KNIVES_ATTACK ||
                        currentPose == JohannesKnight.KnightPose.PHASE2_DAGGERS_ATTACK ||
                        currentPose == JohannesKnight.KnightPose.IDLE_TRANSITION ||
                        currentPose == JohannesKnight.KnightPose.DYING;

        if (isCastingOrTransitioning) {
            this.knight.getNavigation().stop();
            this.ticksUntilNextPathRecalculation = 15;
        } else {
            this.ticksUntilNextPathRecalculation = Math.max(this.ticksUntilNextPathRecalculation - 1, 0);
            if ((this.followingTargetEvenIfNotSeen || this.knight.getSensing().hasLineOfSight(target)) && this.ticksUntilNextPathRecalculation <= 0) {
                this.knight.getNavigation().moveTo(target, this.speedModifier);
                this.ticksUntilNextPathRecalculation = 15;
            }
        }

        this.ticksUntilNextAttack = Math.max(this.ticksUntilNextAttack - 1, 0);

        if (this.ticksUntilNextAttack == 0 && currentPose == JohannesKnight.KnightPose.IDLING && this.knight.getSensing().hasLineOfSight(target)) {
            this.performRandomAttack();
            this.ticksUntilNextAttack = 60;
        }
    }

    private void performRandomAttack() {
        JohannesKnight.KnightPose current = this.knight.getKnightPose();

        if (current != JohannesKnight.KnightPose.MELEE_ATTACK &&
                current != JohannesKnight.KnightPose.IDLING &&
                current != JohannesKnight.KnightPose.IDLE_TRANSITION) return;

        int attackType = this.knight.getRandom().nextInt(3);

        if (this.knight.isInSecondPhase()) {
            switch (attackType) {
                case 0 -> {
                    this.knight.setKnightPose(JohannesKnight.KnightPose.PHASE2_KNIVES_ATTACK);
                    this.knight.fountainHugeSwordKnivesAttack();
                }
                case 1 -> {
                    this.knight.setKnightPose(JohannesKnight.KnightPose.PHASE2_DAGGERS_ATTACK);
                    this.knight.fountainSpearsAttack();
                }
                default -> this.knight.setKnightPose(JohannesKnight.KnightPose.MELEE_ATTACK);
            }
        } else {
            switch (attackType) {
                case 0 -> {
                    this.knight.setKnightPose(JohannesKnight.KnightPose.PHASE1_JUMP_AXES);
                    this.knight.knightJumpAxeAttack();
                }
                case 1 -> {
                    this.knight.setKnightPose(JohannesKnight.KnightPose.PHASE1_THROW_DAGGERS);
                    this.knight.knightDaggerThrow();
                }
                default -> this.knight.setKnightPose(JohannesKnight.KnightPose.MELEE_ATTACK);
            }
        }
    }
}