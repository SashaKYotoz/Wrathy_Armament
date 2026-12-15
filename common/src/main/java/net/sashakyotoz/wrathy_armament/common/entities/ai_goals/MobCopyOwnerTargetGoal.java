package net.sashakyotoz.wrathy_armament.common.entities.ai_goals;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.sashakyotoz.wrathy_armament.common.entities.technical.OwnerableMob;

public class MobCopyOwnerTargetGoal extends TargetGoal {
    private final OwnerableMob mob;
    private final TargetingConditions copyOwnerTargeting = TargetingConditions.forNonCombat().ignoreLineOfSight().ignoreInvisibilityTesting();

    public MobCopyOwnerTargetGoal(OwnerableMob mob) {
        super(mob, false);
        this.mob = mob;
    }
    public boolean canUse() {
        LivingEntity owner = this.mob.getOwner();
        if (owner == null)
            return false;
        LivingEntity attacker = owner.getLastHurtByMob();
        return attacker != null && attacker != owner && attacker != this.mob && !this.mob.isAlliedTo(attacker) && !owner.isAlliedTo(attacker) && this.canAttack(attacker, this.copyOwnerTargeting);
    }

    public void start() {
        this.mob.setTarget(this.mob.getOwner().getLastHurtByMob());
        super.start();
    }
}