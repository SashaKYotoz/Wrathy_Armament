package net.sashakyotoz.wrathy_armament.common.entities.alive;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.common.entities.ai_goals.MobCopyOwnerTargetGoal;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.LichKing;
import net.sashakyotoz.wrathy_armament.common.entities.technical.OwnerableMob;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegistries;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;

import java.util.EnumSet;

public class LichMyrmidon extends OwnerableMob {
    public static final EntityDataAccessor<Integer> TIME_TO_VANISH = SynchedEntityData.defineId(LichMyrmidon.class, EntityDataSerializers.INT);
    public final AnimationState spawn = new AnimationState();
    public final AnimationState despawn = new AnimationState();
    public final AnimationState attack = new AnimationState();

    public LichMyrmidon(EntityType<? extends LichMyrmidon> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 25, false);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(TIME_TO_VANISH, 300);
        super.defineSynchedData(builder);
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        this.spawn.start(this.tickCount);
    }

    private int timeToVanish() {
        return this.entityData.get(TIME_TO_VANISH);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        if (this.timeToVanish() > 0)
            tag.putInt("timeToVanish", this.timeToVanish());
        super.addAdditionalSaveData(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        if (tag.getInt("timeToVanish") > 0)
            this.entityData.set(TIME_TO_VANISH, tag.getInt("timeToVanish"));
        super.readAdditionalSaveData(tag);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new Goal() {
            {
                this.setFlags(EnumSet.of(Goal.Flag.MOVE));
            }

            public boolean canUse() {
                return LichMyrmidon.this.getTarget() != null && !LichMyrmidon.this.getMoveControl().hasWanted();
            }

            @Override
            public boolean canContinueToUse() {
                return LichMyrmidon.this.getMoveControl().hasWanted() && LichMyrmidon.this.getTarget() != null && LichMyrmidon.this.getTarget().isAlive();
            }

            @Override
            public void start() {
                LivingEntity livingentity = LichMyrmidon.this.getTarget();
                Vec3 vec3d = livingentity.getEyePosition(1);
                LichMyrmidon.this.moveControl.setWantedPosition(vec3d.x, vec3d.y, vec3d.z, 2);
            }

            @Override
            public void tick() {
                LivingEntity livingentity = LichMyrmidon.this.getTarget();
                if (LichMyrmidon.this.getBoundingBox().intersects(livingentity.getBoundingBox())) {
                    LichMyrmidon.this.setPose(Pose.ROARING);
                    OnActionsTrigger.queueServerWork(10, () -> {
                        LichMyrmidon.this.doHurtTarget(livingentity);
                        LichMyrmidon.this.setPose(Pose.STANDING);
                    });
                } else {
                    double d0 = LichMyrmidon.this.distanceToSqr(livingentity);
                    if (d0 < 32) {
                        Vec3 vec3d = livingentity.getEyePosition(1);
                        LichMyrmidon.this.moveControl.setWantedPosition(vec3d.x, vec3d.y, vec3d.z, 2);
                    }
                }
            }
        });
        this.goalSelector.addGoal(2, new Goal() {
            {
                this.setFlags(EnumSet.of(Goal.Flag.MOVE));
            }

            public boolean canUse() {
                return LichMyrmidon.this.getTarget() == null && LichMyrmidon.this.getOwner() instanceof Player player && player.isAlive()
                        && player.level() == LichMyrmidon.this.level() && LichMyrmidon.this.distanceToSqr(player) > 16;
            }

            @Override
            public boolean requiresUpdateEveryTick() {
                return true;
            }

            @Override
            public void tick() {
                Vec3 vec3d = LichMyrmidon.this.getOwner().getEyePosition(1);
                LichMyrmidon.this.moveControl.setWantedPosition(vec3d.x, vec3d.y, vec3d.z, 0.6);
            }
        });
        this.targetSelector.addGoal(1, new MobCopyOwnerTargetGoal(this));
    }

    @Override
    protected void checkFallDamage(double pY, boolean pOnGround, BlockState pState, BlockPos pPos) {

    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        return this.getOwner() instanceof Player ? entity instanceof Player : entity instanceof LichKing;
    }

    @Override
    public boolean doHurtTarget(Entity entity) {
        float f = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        DamageSource source = this.damageSources().mobAttack(this);
        if (this.level() instanceof ServerLevel serverLevel)
            f = EnchantmentHelper.modifyDamage(serverLevel, this.getWeaponItem(), entity, source, f);
        if (entity instanceof LivingEntity livingEntity)
            livingEntity.setTicksFrozen(200);
        boolean flag = entity.hurt(source, f);
        if (flag) {
            float f1 = this.getKnockback(entity, source);
            if (f1 > 0.0F && entity instanceof LivingEntity livingEntity) {
                livingEntity.knockback(f1 * 0.5F, Mth.sin(this.getYRot() * ((float) Math.PI / 180F)), -Mth.cos(this.getYRot() * ((float) Math.PI / 180F)));
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.6D, 1.0D, 0.6D));
            }
            if (this.level() instanceof ServerLevel serverLevel)
                EnchantmentHelper.doPostAttackEffects(serverLevel, entity, source);
            this.setLastHurtMob(entity);
        }
        return flag;
    }

    @Override
    public void tick() {
        if (this.isHaveToFindOwner() && this.getOwner() == null)
            this.setOwner(this.getNearestPlayer());
        if (this.timeToVanish() > 0) {
            this.entityData.set(TIME_TO_VANISH, this.timeToVanish() - 1);
            if (this.getTarget() != null && !this.getTarget().isAlive())
                this.setTarget(null);
            if (this.getTarget() == null && this.getOwner() != null) {
                LivingEntity victim = this.getOwner().getLastHurtMob();
                if (victim != null && victim != this && victim.isAlive())
                    this.setTarget(victim);
            }
        } else if (this.timeToVanish() <= 0 || this.isOnFire()) {
            this.despawn.start(this.tickCount);
            if (this.level() instanceof ServerLevel level) {
                level.sendParticles(WrathyArmamentMiscRegistries.FROST_SOUL_RAY.get(), this.getZ(), this.getY(), this.getZ(), 18, 1, -1, 1, 0.5f);
                OnActionsTrigger.queueServerWork(10, this::discard);
            }
        }
        if (this.getPose() == Pose.ROARING)
            this.attack.start(this.tickCount);
        super.tick();
    }

    @Override
    protected void tickDeath() {
        if (!this.despawn.isStarted())
            this.despawn.start(this.tickCount);
        if (deathTime == 19)
            OnActionsTrigger.addParticles(WrathyArmamentMiscRegistries.FROST_SOUL_RAY.get(), this.level(), this.getX(), this.getY(), this.getZ(), 2);
        super.tickDeath();
    }

    @Override
    public void die(DamageSource source) {
        this.deathTime = -10;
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

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return this.getOwner() != null && this.getOwner() instanceof Player;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.ATTACK_KNOCKBACK, 1)
                .add(Attributes.FOLLOW_RANGE, 32)
                .add(Attributes.ARMOR, 6)
                .add(Attributes.ARMOR_TOUGHNESS, 4)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FLYING_SPEED, 0.3);
    }
}