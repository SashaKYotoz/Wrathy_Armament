package net.sashakyotoz.wrathy_armament.common.entities.bosses;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.common.entities.ai_goals.bosses.JohannesKnightAttackGoal;
import net.sashakyotoz.wrathy_armament.common.entities.technical.HarmfulProjectileEntity;
import net.sashakyotoz.wrathy_armament.common.entities.technical.JohannesSpearEntity;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentEntities;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegs;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentSounds;
import org.jetbrains.annotations.NotNull;

import java.util.function.IntFunction;

public class JohannesKnight extends BossLikePathfinderMob {
    private static final EntityDataAccessor<Boolean> IS_IN_SECOND_PHASE = SynchedEntityData.defineId(JohannesKnight.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<KnightPose> DATA_KNIGHT_POSE = SynchedEntityData.defineId(JohannesKnight.class, WrathyArmamentMiscRegs.KNIGHT_POSE.get());

    private final ServerBossEvent bossEvent = new ServerBossEvent(Component.translatable("boss.wrathy_armament.johannes_knight"), BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.NOTCHED_10);

    public static final EntityDimensions KNIGHT_DIMENSIONS = EntityDimensions.fixed(0.8F, 1.9F);
    public static final EntityDimensions FOUNTAIN_DIMENSIONS = EntityDimensions.fixed(1.5F, 3.2F);

    public final AnimationState jumpKnight = new AnimationState();
    public final AnimationState attackKnight = new AnimationState();
    public final AnimationState deathKnight = new AnimationState();

    public final AnimationState idleFountain = new AnimationState();
    public final AnimationState idleTransitionFountain = new AnimationState();
    public final AnimationState attackFountain = new AnimationState();
    public final AnimationState daggerAttackFountain = new AnimationState();
    public final AnimationState knivesAttackFountain = new AnimationState();
    public final AnimationState deathFountain = new AnimationState();


    public JohannesKnight(EntityType<? extends JohannesKnight> type, Level level) {
        super(type, level);
        this.xpReward = 50;
        this.setItemSlotAndDropWhenKilled(EquipmentSlot.MAINHAND, new ItemStack(WrathyArmamentItems.JOHANNES_SWORD.get()));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(IS_IN_SECOND_PHASE, false);
        builder.define(DATA_KNIGHT_POSE, KnightPose.IDLING);
        super.defineSynchedData(builder);
    }

    public void setIsInSecondPhase(boolean b) {
        this.entityData.set(IS_IN_SECOND_PHASE, b);
        this.refreshDimensions();
    }

    public boolean isInSecondPhase() {
        return this.entityData.get(IS_IN_SECOND_PHASE);
    }

    public void setKnightPose(KnightPose knightPose) {
        this.entityData.set(DATA_KNIGHT_POSE, knightPose);
        this.stateTicks = 0;
    }

    public KnightPose getKnightPose() {
        return this.entityData.get(DATA_KNIGHT_POSE);
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return this.isInSecondPhase() ? FOUNTAIN_DIMENSIONS : KNIGHT_DIMENSIONS;
    }

    @Override
    public void onSyncedDataUpdated(@NotNull EntityDataAccessor<?> pKey) {
        if (IS_IN_SECOND_PHASE.equals(pKey)) this.refreshDimensions();

        if (DATA_KNIGHT_POSE.equals(pKey)) this.updateAnimationStates();

        if (ATTACKING.equals(pKey)) {
            if (this.isAttacking()) {
                if (this.isInSecondPhase()) this.attackFountain.start(this.tickCount);
                else this.attackKnight.start(this.tickCount);

            } else {
                this.attackFountain.stop();
                this.attackKnight.stop();
            }
        }
        super.onSyncedDataUpdated(pKey);
    }

    private void stopAllAnimations() {
        this.jumpKnight.stop();
        this.attackKnight.stop();
        this.deathKnight.stop();

        this.idleFountain.stop();
        this.idleTransitionFountain.stop();
        this.attackFountain.stop();
        this.daggerAttackFountain.stop();
        this.knivesAttackFountain.stop();
        this.deathFountain.stop();
    }

    private void updateAnimationStates() {
        if (!this.level().isClientSide()) return;

        this.stopAllAnimations();

        KnightPose pose = this.getKnightPose();
        boolean phase2 = this.isInSecondPhase();

        switch (pose) {
            case IDLE_TRANSITION -> {
                if (phase2) this.idleTransitionFountain.start(this.tickCount);
            }
            case DYING -> {
                if (phase2) this.deathFountain.start(this.tickCount);
                else this.deathKnight.start(this.tickCount);
            }
            case MELEE_ATTACK -> {
                if (phase2) this.attackFountain.start(this.tickCount);
                else this.attackKnight.start(this.tickCount);
                this.playSound(WrathyArmamentSounds.LIGHT_SWING.get(), 1f, 0.75f);
            }
            case PHASE1_JUMP_AXES -> this.jumpKnight.start(this.tickCount);
            case PHASE1_THROW_DAGGERS -> this.attackKnight.start(this.tickCount);
            case PHASE2_KNIVES_ATTACK -> this.knivesAttackFountain.start(this.tickCount);
            case PHASE2_DAGGERS_ATTACK -> this.daggerAttackFountain.start(this.tickCount);
        }
    }

    @Override
    public void baseTick() {
        super.baseTick();

        if (this.level().isClientSide()) {
            if (this.getKnightPose() == KnightPose.IDLING) {
                if (this.isMoving()) {
                    this.idleFountain.stop();
                } else if (this.isInSecondPhase()) {
                    this.idleFountain.startIfStopped(this.tickCount);
                }
            } else {
                this.idleFountain.stop();
            }
            return;
        }

        this.bossEvent.setName(this.isInSecondPhase() ? Component.translatable("boss.wrathy_armament.johannes_fountain") : Component.translatable("boss.wrathy_armament.johannes_knight"));
        this.bossEvent.setColor(this.isInSecondPhase() ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.WHITE);
        this.bossEvent.setDarkenScreen(this.getKnightPose() == KnightPose.DYING);

        this.handleStateTicks();
    }

    private void handleStateTicks() {
        this.stateTicks++;
        KnightPose pose = this.getKnightPose();

        if (pose == KnightPose.DYING && !this.isInSecondPhase()) {
            if (this.stateTicks >= 40) {
                this.setIsInSecondPhase(true);
                this.setKnightPose(KnightPose.IDLE_TRANSITION);
            }
        } else if (pose == KnightPose.IDLE_TRANSITION) {
            if (this.stateTicks >= 10) this.setKnightPose(KnightPose.IDLING);

        } else if (pose == KnightPose.MELEE_ATTACK) {
            LivingEntity target = this.getTarget();
            if (this.stateTicks == 10 && target != null && distanceToSqr(target) >= 9) {
                this.setDeltaMovement(getXVector(2, this.getYRot()), 0.2f, getZVector(2, this.getYRot()));
                this.hasImpulse = true;
            }
            if (this.stateTicks == 15) {
                if (target != null && this.distanceToSqr(target) <= 25.0D)
                    this.doHurtTarget(target);
            }
            if (this.stateTicks >= 25) this.setKnightPose(KnightPose.IDLING);

        } else if (pose == KnightPose.PHASE1_JUMP_AXES) {
            if (this.stateTicks == 1) {
                this.setDeltaMovement(0, 0.3f, 0);
                this.hasImpulse = true;
            }

            if (this.stateTicks == 10) this.knightJumpAxeAttack();

            if (this.stateTicks >= 30) this.setKnightPose(KnightPose.IDLING);

        } else if (pose == KnightPose.PHASE1_THROW_DAGGERS) {
            if (this.stateTicks == 10) this.knightDaggerThrow();

            if (this.stateTicks >= 30) this.setKnightPose(KnightPose.IDLING);

        } else if (pose == KnightPose.PHASE2_KNIVES_ATTACK) {
            if (this.stateTicks == 10) this.fountainHugeSwordKnivesAttack();

            if (this.stateTicks >= 30) this.setKnightPose(KnightPose.IDLING);

        } else if (pose == KnightPose.PHASE2_DAGGERS_ATTACK) {
            if (this.stateTicks == 12) this.fountainSpearsAttack();
            if (this.stateTicks >= 30) this.setKnightPose(KnightPose.IDLING);

        } else if (pose != KnightPose.IDLING && pose != KnightPose.DYING) {
            if (this.stateTicks >= 30) this.setKnightPose(KnightPose.IDLING);

        }
    }

    public void fountainSpearsAttack() {
        if (!(this.level() instanceof ServerLevel level) || this.getTarget() == null) return;

        LivingEntity target = this.getTarget();
        float f = (float) Mth.atan2(target.getZ() - this.getZ(), target.getX() - this.getX());

        for (int i = 0; i < 8; ++i) {
            double d2 = 1.25D * (double) (i + 1);
            level.addFreshEntity(new JohannesSpearEntity(
                    level,
                    this.getX() + (double) Mth.cos(f) * d2,
                    this.getY(),
                    this.getZ() + (double) Mth.sin(f) * d2,
                    f, i, this
            ));
        }
    }

    public void fountainHugeSwordKnivesAttack() {
        if (!(this.level() instanceof ServerLevel level) || this.getTarget() == null) return;

        LivingEntity target = this.getTarget();
        float baseAngle = (float) Mth.atan2(target.getZ() - this.getZ(), target.getX() - this.getX());
        int[] offsets = {-20, 0, 20};

        for (int offset : offsets) {
            float f = baseAngle + (float) Math.toRadians(offset);

            for (int i = 1; i <= 3; ++i) {
                HarmfulProjectileEntity projectile = new HarmfulProjectileEntity(WrathyArmamentEntities.HARMFUL_PROJECTILE_ENTITY.get(), level, 10, "huge_sword");
                projectile.setOwner(this);
                projectile.setProjectileType("huge_sword");

                double distance = i * 3D;
                double spawnX = this.getX() + (double) Mth.cos(f) * distance;
                double spawnZ = this.getZ() + (double) Mth.sin(f) * distance;

                projectile.moveTo(spawnX, this.getY(), spawnZ);
                projectile.setDeltaMovement(new Vec3(0, 0.125, 0));
                level.addFreshEntity(projectile);
            }
        }
    }

    public void knightJumpAxeAttack() {
        if (!(this.level() instanceof ServerLevel level)) return;

        double yaw = this.getYRot();

        for (int i = 0; i < 4; i++) {
            HarmfulProjectileEntity projectile = new HarmfulProjectileEntity(WrathyArmamentEntities.HARMFUL_PROJECTILE_ENTITY.get(), level, 12, "knight_axe");
            projectile.setOwner(this);
            projectile.setProjectileType("knight_axe");
            projectile.moveTo(
                    this.getX() + getXVector(1.5, yaw) + this.random.nextIntBetweenInclusive(-2, 2),
                    this.getY() + 1 + i,
                    this.getZ() + getZVector(1.5, yaw) + this.random.nextIntBetweenInclusive(-2, 2));
            level.addFreshEntity(projectile);
        }
    }

    public void knightDaggerThrow() {
        if (!(this.level() instanceof ServerLevel level)) return;

        double yaw = this.getYRot();
        for (int i = 0; i < 4; i++) {
            HarmfulProjectileEntity projectile = new HarmfulProjectileEntity(WrathyArmamentEntities.HARMFUL_PROJECTILE_ENTITY.get(), level, 10, "knight_dagger");
            projectile.setOwner(this);
            projectile.setProjectileType("knight_dagger");
            projectile.moveTo(
                    this.getX() + getXVector(1 + i, yaw),
                    this.getY(),
                    this.getZ() + getZVector(1 + i, yaw));
            level.addFreshEntity(projectile);
        }
        this.setDeltaMovement(new Vec3(-getXVector(1, yaw), 0.25, -getZVector(1, yaw)));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.getHealth() > 25 && source.getEntity() instanceof LivingEntity livingEntity) {
            this.setTarget(livingEntity);
        }

        if (this.getKnightPose() != KnightPose.DYING && !this.isInSecondPhase() && this.getHealth() - amount <= this.getMaxHealth() / 2f) {
            this.setKnightPose(KnightPose.DYING);
            this.setHealth(this.getMaxHealth() / 2f);

            if (this.level() instanceof ServerLevel level) {
                MobEffectInstance darkness = new MobEffectInstance(MobEffects.DARKNESS, 200, 0, false, false);
                MobEffectUtil.addEffectToPlayersAround(level, this, Vec3.atCenterOf(this.getOnPos()), 20, darkness, 200);
            }
            return false;
        }

        if (this.getKnightPose() == KnightPose.DYING) return false;

        return super.hurt(source, amount);
    }

    @Override
    protected void tickDeath() {
        if (this.getKnightPose() != KnightPose.DYING)
            this.setKnightPose(KnightPose.DYING);
        super.tickDeath();
    }

    @Override
    public void die(DamageSource source) {
        this.deathTime = -120;
        if (source.getEntity() instanceof Player player)
            player.displayClientMessage(Component.translatable("boss.wrathy_armament.johannes_fountain.dying"), true);
        super.die(source);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new JohannesKnightAttackGoal(this, 1.2f, true));
        this.goalSelector.addGoal(2, new RandomLookAroundGoal(this) {
            @Override
            public boolean canUse() {
                return super.canUse() && JohannesKnight.this.getKnightPose() != KnightPose.DYING;
            }
        });
        super.registerGoals();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("isInSecondPhase", this.isInSecondPhase());
        super.addAdditionalSaveData(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        if (tag.getBoolean("isInSecondPhase"))
            this.setIsInSecondPhase(true);
        super.readAdditionalSaveData(tag);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 500.0D)
                .add(Attributes.ATTACK_DAMAGE, 15)
                .add(Attributes.FOLLOW_RANGE, 48)
                .add(Attributes.ARMOR, 16)
                .add(Attributes.ARMOR_TOUGHNESS, 10)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.KNOCKBACK_RESISTANCE, 5);
    }

    @Override
    public ServerBossEvent bossInfo() {
        return this.bossEvent;
    }

    public enum KnightPose {
        IDLING(0),
        IDLE_TRANSITION(1),
        DYING(2),
        MELEE_ATTACK(3),
        PHASE1_JUMP_AXES(4),
        PHASE1_THROW_DAGGERS(5),
        PHASE2_KNIVES_ATTACK(6),
        PHASE2_DAGGERS_ATTACK(7);
        public static final IntFunction<KnightPose> BY_ID = ByIdMap.continuous(JohannesKnight.KnightPose::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        public static final StreamCodec<ByteBuf, KnightPose> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, JohannesKnight.KnightPose::id);
        private final int id;

        KnightPose(int id) {
            this.id = id;
        }

        public int id() {
            return this.id;
        }
    }
}