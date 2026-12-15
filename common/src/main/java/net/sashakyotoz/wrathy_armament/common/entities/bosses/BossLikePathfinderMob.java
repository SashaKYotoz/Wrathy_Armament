package net.sashakyotoz.wrathy_armament.common.entities.bosses;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.common.entities.ai_goals.ResetAngerTargetGoal;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.core.PersistentAngerMob;
import net.sashakyotoz.wrathy_armament.common.entities.technical.OwnerableMob;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegistries;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

public abstract class BossLikePathfinderMob extends PathfinderMob implements Enemy, PersistentAngerMob {
    public static final EntityDataAccessor<Boolean> ATTACKING = SynchedEntityData.defineId(BossLikePathfinderMob.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_REMAINING_ANGER_TIME = SynchedEntityData.defineId(BossLikePathfinderMob.class, EntityDataSerializers.INT);

    @Nullable
    public UUID persistentAngerTarget;
    public final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(36000, 1080000);

    public int stateTicks = 0;
    private int clientPoseStartTick = -1;

    private record ScheduledTask(int executeAtTick, Runnable action) implements Comparable<ScheduledTask> {
        @Override
        public int compareTo(@NotNull ScheduledTask o) {
            return Integer.compare(this.executeAtTick, o.executeAtTick);
        }
    }

    private final Queue<ScheduledTask> incomingQueue = new ConcurrentLinkedQueue<>();
    private final PriorityQueue<ScheduledTask> mainThreadTaskQueue = new PriorityQueue<>();

    public BossLikePathfinderMob(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public void queueServerWork(int tickDelay, Runnable action) {
        if (!this.level().isClientSide())
            this.incomingQueue.add(new ScheduledTask(this.tickCount + tickDelay, action));
    }

    public void queueClientWork(int tickDelay, Runnable action) {
        if (this.level().isClientSide())
            this.incomingQueue.add(new ScheduledTask(this.tickCount + tickDelay, action));
    }

    public void markClientPoseStart() {
        if (this.level().isClientSide())
            this.clientPoseStartTick = this.tickCount == 0 ? -1 : this.tickCount;
    }

    public float clientPoseTicks(float partialTick) {
        return this.clientPoseStartTick < 0 ? -1.0F : this.tickCount - this.clientPoseStartTick + partialTick;
    }

    @Override
    public void tick() {
        ScheduledTask incomingTask;
        while ((incomingTask = this.incomingQueue.poll()) != null) {
            this.mainThreadTaskQueue.add(incomingTask);
        }

        while (!this.mainThreadTaskQueue.isEmpty() && this.mainThreadTaskQueue.peek().executeAtTick() <= this.tickCount) {
            ScheduledTask readyTask = this.mainThreadTaskQueue.poll();
            if (readyTask != null && readyTask.action() != null) {
                readyTask.action().run();
            }
        }

        super.tick();
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(ATTACKING, false);
        this.entityData.define(DATA_REMAINING_ANGER_TIME, 0);
        super.defineSynchedData();
    }

    @Override
    public int getRemainingPersistentAngerTime() {
        return this.entityData.get(DATA_REMAINING_ANGER_TIME);
    }

    public void setRemainingPersistentAngerTime(int i) {
        this.entityData.set(DATA_REMAINING_ANGER_TIME, i);
    }

    public void startPersistentAngerTimer() {
        this.setRemainingPersistentAngerTime(PERSISTENT_ANGER_TIME.sample(this.random));
    }

    @Nullable
    public UUID getPersistentAngerTarget() {
        return this.persistentAngerTarget;
    }

    public void setPersistentAngerTarget(@Nullable UUID uuid) {
        this.persistentAngerTarget = uuid;
    }

    public void setAttacking(boolean tmp) {
        this.entityData.set(ATTACKING, tmp);
    }

    public boolean isAttacking() {
        return this.entityData.get(ATTACKING);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    public void spawnFrostParticle(Level level, double x, double y, double z, float modifier) {
        spawnParticle(WrathyArmamentMiscRegistries.FROST_SOUL_RAY.get(), level, x, y, z, modifier);
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new ResetAngerTargetGoal<>(this, true));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false, false));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
        super.registerGoals();
    }

    public void aiStep() {
        this.updateSwingTime();
        this.updateNoActionTime();
        super.aiStep();
    }

    protected void updateNoActionTime() {
        float f = this.getLightLevelDependentMagicValue();
        if (f > 0.5F) {
            this.noActionTime += 2;
        }
    }

    protected boolean canRide(Entity pEntity) {
        return false;
    }

    public boolean shouldDropExperience() {
        return true;
    }

    public void spawnParticle(ParticleOptions type, Level level, double x, double y, double z, float modifier) {
        for (int i = 0; i < 360; i++) {
            if (i % 20 == 0)
                level.addParticle(type, x + 0.25, y, z + 0.25, Math.cos(i) * 0.25d * modifier, 0.2d, Math.sin(i) * 0.25d * modifier);
        }
    }

    public void hitNearbyMobs(Component customDeathName, float damage, int radius) {
        LivingEntity victim = this.findAreaVictim(radius);
        if (victim != null) {
            victim.hurt(new DamageSource(victim.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC)) {
                @Override
                public Component getLocalizedDeathMessage(@NotNull LivingEntity _msgEntity) {
                    return customDeathName;
                }
            }, damage);
        }
    }

    public void hitNearbyMobs(float damage, int radius) {
        LivingEntity victim = this.findAreaVictim(radius);
        if (victim != null)
            victim.hurt(getDefaultAreaDamageSource(), damage);
    }

    @Nullable
    public LivingEntity findAreaVictim(double radius) {
        Vec3 center = centerOfMob();
        double radiusSqr = radius * radius;
        LivingEntity nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius), this::canBeHitByArea)) {
            double dx = entity.getX() - center.x;
            double dz = entity.getZ() - center.z;
            if (dx * dx + dz * dz > radiusSqr)
                continue;
            double distance = entity.distanceToSqr(center);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = entity;
            }
        }
        return nearest;
    }

    public boolean canBeHitByArea(LivingEntity entity) {
        if (entity == this || !entity.isAlive() || entity.isSpectator())
            return false;
        if (entity instanceof Player player && player.isCreative())
            return false;
        return !(entity instanceof OwnerableMob minion && minion.getOwner() == this);
    }

    public DamageSource getDefaultAreaDamageSource() {
        return this.damageSources().magic();
    }

    private Vec3 centerOfMob() {
        return new Vec3(this.getX(), this.getY(), this.getZ());
    }

    public abstract ServerBossEvent bossInfo();

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossInfo().addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossInfo().removePlayer(player);
    }

    @Override
    public void customServerAiStep() {
        super.customServerAiStep();
        this.bossInfo().setProgress(this.getHealth() / this.getMaxHealth());
    }

    public double getXVector(double speed, double yaw) {
        return speed * Math.cos((yaw + 90) * (Math.PI / 180));
    }

    public double getZVector(double speed, double yaw) {
        return speed * Math.sin((yaw + 90) * (Math.PI / 180));
    }

    public boolean isMoving() {
        return this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-6D;
    }
}