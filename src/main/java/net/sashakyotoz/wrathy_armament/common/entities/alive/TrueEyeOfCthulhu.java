package net.sashakyotoz.wrathy_armament.common.entities.alive;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.common.entities.ai_goals.CthulhuRangedAttackGoal;
import net.sashakyotoz.wrathy_armament.common.entities.ai_goals.MobCopyOwnerTargetGoal;
import net.sashakyotoz.wrathy_armament.common.entities.ai_goals.TrueEyeMeleeGoal;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.MoonLord;
import net.sashakyotoz.wrathy_armament.common.entities.technical.OwnerableMob;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegs;

import java.util.List;

public class TrueEyeOfCthulhu extends OwnerableMob implements RangedAttackMob {
    private final CthulhuRangedAttackGoal rangedAttackGoal = new CthulhuRangedAttackGoal(this);
    private final TrueEyeMeleeGoal meleeGoal = new TrueEyeMeleeGoal(this);
    private static final EntityDataAccessor<Boolean> IS_IN_ANGRY_MODE = SynchedEntityData.defineId(TrueEyeOfCthulhu.class, EntityDataSerializers.BOOLEAN);
    public final AnimationState interactive = new AnimationState();

    public TrueEyeOfCthulhu(EntityType<? extends OwnerableMob> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.xpReward = XP_REWARD_MEDIUM;
        this.navigation = new FlyingPathNavigation(this, this.level());
        this.moveControl = new FlyingMoveControl(this, 20, true);

        this.changeGoal();
    }

    @Override
    public int getMaxHeadXRot() {
        return 70;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new MobCopyOwnerTargetGoal(this));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomFlyingGoal(this, 0.9f));
        this.goalSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, true));
        super.registerGoals();
    }

    private void changeGoal() {
        if (this.getHealth() <= this.getMaxHealth() / 2f) {
            this.goalSelector.removeGoal(rangedAttackGoal);
            this.goalSelector.addGoal(1, meleeGoal);
            this.setIsInAngryMode(true);
        } else {
            this.goalSelector.removeGoal(meleeGoal);
            this.goalSelector.addGoal(1, rangedAttackGoal);
        }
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
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive()) {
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

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(IS_IN_ANGRY_MODE, false);
        super.defineSynchedData(builder);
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
        if (pSource.is(DamageTypes.EXPLOSION))
            return false;
        this.changeGoal();
        return super.hurt(pSource, pAmount);
    }

    @Override
    public boolean isAlliedTo(Entity pEntity) {
        return pEntity instanceof TrueEyeOfCthulhu || pEntity instanceof MoonLord;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        Vec3 start = this.position().add(0.0, this.getEyeHeight(), 0.0);
        Vec3 direction = target.getEyePosition().subtract(start).normalize();
        double range = 32.0D;

        for (double d = 0.0D; d < range; d += 0.5D) {
            Vec3 point = start.add(direction.scale(d));
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                        WrathyArmamentMiscRegs.BEAM_SPARKLES.get(),
                        point.x, point.y, point.z,
                        3, 0.1, 0.1, 0.1, 0.05
                );

                AABB damageArea = new AABB(point.x - 1.0D, point.y - 1.0D, point.z - 1.0D, point.x + 1.0D, point.y + 1.0D, point.z + 1.0D);
                List<LivingEntity> victims = this.level().getEntitiesOfClass(LivingEntity.class, damageArea,
                        entity -> entity != this && entity != this.getOwner());
                for (LivingEntity victim : victims) {
                    victim.hurt(this.damageSources().mobAttack(this), 8.0F);
                }
            }
        }
        this.playSound(SoundEvents.FIREWORK_ROCKET_TWINKLE, 1.0F, 0.5F);
    }
}