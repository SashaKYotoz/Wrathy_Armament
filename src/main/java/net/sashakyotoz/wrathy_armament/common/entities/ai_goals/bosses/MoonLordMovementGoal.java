package net.sashakyotoz.wrathy_armament.common.entities.ai_goals.bosses;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.MoonLord;

import java.util.EnumSet;

public class MoonLordMovementGoal extends Goal {
    private final MoonLord moonLord;
    private int teleportCooldown = 0;

    public MoonLordMovementGoal(MoonLord moonLord) {
        this.moonLord = moonLord;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.moonLord.getTarget() != null && this.moonLord.getTarget().isAlive();
    }

    @Override
    public void tick() {
        LivingEntity target = this.moonLord.getTarget();
        if (target == null) {
            return;
        }

        double distanceSq = this.moonLord.distanceToSqr(target);
        if (distanceSq > 2304.0D) {
            if (this.teleportCooldown <= 0) {
                Vec3 teleportPos = target.position().add(
                        (this.moonLord.getRandom().nextDouble() - 0.5D) * 10.0D,
                        15.0D,
                        (this.moonLord.getRandom().nextDouble() - 0.5D) * 10.0D
                );
                this.moonLord.teleportTo(teleportPos.x, teleportPos.y, teleportPos.z);
                this.teleportCooldown = 100;
            }
        }

        if (this.teleportCooldown > 0) {
            this.teleportCooldown--;
        }

        long ticks = this.moonLord.level().getGameTime();
        double angle = (ticks * 0.02D) % (2.0D * Math.PI);
        double offsetX = Math.cos(angle) * 15.0D;
        double offsetZ = Math.sin(angle) * 15.0D;
        double offsetY = 12.0D + Math.sin(ticks * 0.05D) * 2.0D;

        Vec3 targetMovePos = target.position().add(offsetX, offsetY, offsetZ);
        this.moonLord.getMoveControl().setWantedPosition(targetMovePos.x, targetMovePos.y, targetMovePos.z, 1.0D);
        this.moonLord.getLookControl().setLookAt(target, 10.0F, 10.0F);
    }
}