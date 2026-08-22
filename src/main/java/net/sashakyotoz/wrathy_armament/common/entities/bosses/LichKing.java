package net.sashakyotoz.wrathy_armament.common.entities.bosses;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ByIdMap;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.client.particles.options.CapturedSoulParticleOption;
import net.sashakyotoz.wrathy_armament.common.entities.ai_goals.bosses.LichKingAttackGoal;
import net.sashakyotoz.wrathy_armament.common.entities.alive.LichMyrmidon;
import net.sashakyotoz.wrathy_armament.common.entities.technical.ParticleEntity;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentEntities;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegs;

import java.util.List;
import java.util.function.IntFunction;

public class LichKing extends BossLikePathfinderMob {
    private static final EntityDataAccessor<KingPose> DATA_KING_POSE = SynchedEntityData.defineId(LichKing.class, WrathyArmamentMiscRegs.LICH_KING_POSE.get());

    private final ServerBossEvent bossEvent = new ServerBossEvent(Component.translatable("boss.wrathy_armament.lich_king"), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_10);

    private final TargetingConditions targetCountTargeting = TargetingConditions.forNonCombat().range(48.0D).ignoreLineOfSight().ignoreInvisibilityTesting();

    public final AnimationState idle = new AnimationState();
    public final AnimationState meleeAttack = new AnimationState();
    public final AnimationState defile = new AnimationState();
    public final AnimationState riseTheDead = new AnimationState();
    public final AnimationState winterBreeze = new AnimationState();
    public final AnimationState soulReaper = new AnimationState();
    public final AnimationState frostmourneFury = new AnimationState();
    public final AnimationState death = new AnimationState();

    public LichKing(EntityType<? extends BossLikePathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 50;
        this.setItemSlotAndDropWhenKilled(EquipmentSlot.MAINHAND, new ItemStack(WrathyArmamentItems.FROSTMOURNE.get()));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_KING_POSE, KingPose.IDLING);
        super.defineSynchedData(builder);
    }

    public void setKingPose(KingPose knightPose) {
        this.entityData.set(DATA_KING_POSE, knightPose);
        this.stateTicks = 0;
    }

    public KingPose getKingPose() {
        return this.entityData.get(DATA_KING_POSE);
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> dataAccessor) {
        if (DATA_KING_POSE.equals(dataAccessor)) this.updateAnimationStates();

        if (ATTACKING.equals(dataAccessor)) {
            if (this.isAttacking())
                this.meleeAttack.start(this.tickCount);
            else
                this.meleeAttack.stop();
        }
        super.onSyncedDataUpdated(dataAccessor);
    }

    private void stopAllAnimations() {
        this.idle.stop();
        this.meleeAttack.stop();
        this.defile.stop();
        this.winterBreeze.stop();
        this.riseTheDead.stop();
        this.soulReaper.stop();
        this.frostmourneFury.stop();
    }

    private void updateAnimationStates() {
        if (!this.level().isClientSide()) return;

        this.stopAllAnimations();

        KingPose pose = this.getKingPose();

        switch (pose) {
            case DYING -> this.death.start(this.tickCount);
            case MELEE_ATTACK -> this.meleeAttack.start(this.tickCount);
            case DEFILE -> this.defile.start(this.tickCount);
            case WINTER_BREEZE -> this.winterBreeze.start(this.tickCount);
            case RISE_THE_DEAD -> this.riseTheDead.start(this.tickCount);
            case SOUL_REAPER -> this.soulReaper.start(this.tickCount);
            case FROSTMOURNE_FURY -> this.frostmourneFury.start(this.tickCount);
        }
    }

    @Override
    public void baseTick() {
        super.baseTick();

        if (this.level().isClientSide()) {
            KingPose pose = this.getKingPose();

            if (pose == KingPose.IDLING) {
                if (this.isMoving()) this.idle.stop();
                else this.idle.startIfStopped(this.tickCount);
            } else {
                this.idle.stop();
            }

            if (pose == KingPose.WINTER_BREEZE) {
                this.winterBreezeParticles();
            } else if (pose == KingPose.FROSTMOURNE_FURY) {
                this.winterBreezeParticles();
                this.frostmourneFuryParticles();
            }
            return;
        }

        this.handleStateTicks();
    }

    private void winterBreezeParticles() {
        float radius = 2.5f;

        float angle = (float) (this.tickCount * Math.PI / 10);

        float xOffset = (float) Math.sin(angle) * radius;
        float zOffset = (float) Math.cos(angle) * radius;
        float yOffset = ((this.tickCount % 40) / 40.0f) * 3.0f;

        this.level().addParticle(
                WrathyArmamentMiscRegs.FROST_SOUL_RAY.get(),
                this.getX() + xOffset,
                this.getY() + yOffset,
                this.getZ() + zOffset,
                0, 0, 0
        );

        if (this.tickCount % 20 == 0) {
            this.spawnParticle(ParticleTypes.SNOWFLAKE, this.level(), this.getX(), this.getY() + 1, this.getZ(), 2);
            this.playSound(SoundEvents.SNOWBALL_THROW, 1f, 0.5f);
        }
    }

    private void frostmourneFuryParticles() {
        if (this.tickCount % 20 == 0) {
            getAllPlayersInArea(32f).forEach(player -> this.level().addParticle(new CapturedSoulParticleOption(
                            new EntityPositionSource(this, 0.5f),
                            20,
                            0.25f,
                            0.25f,
                            0.25f
                    ), player.getX(), player.getY(), player.getZ(), 0, 0, 0
            ));
        }
    }

    private void handleStateTicks() {
        this.stateTicks++;
        KingPose pose = this.getKingPose();
        LivingEntity target = this.getTarget();

        switch (pose) {
            case IDLING -> {
                if (target != null)
                    this.setKingPose(KingPose.MELEE_ATTACK);
            }
            case MELEE_ATTACK -> {
                if (this.stateTicks >= 30)
                    this.setKingPose(KingPose.DEFILE);
            }
            case DEFILE -> {
                if (this.stateTicks == 20) defile();
                if (this.stateTicks >= 40)
                    this.setKingPose(this.getRandom().nextBoolean() ? KingPose.WINTER_BREEZE : KingPose.RISE_THE_DEAD);
            }
            case WINTER_BREEZE -> {
                if (this.stateTicks % 20 == 0) {
                    this.hitNearbyMobs(6, 5);
                    if (target != null && !target.isFreezing()) target.setTicksFrozen(60);
                    getAllPlayersInArea(16f).forEach(player -> player.setTicksFrozen(20));
                }
                if (this.stateTicks >= 100)
                    this.setKingPose(this.isOrNotMyrmidonsAround() ? KingPose.RISE_THE_DEAD : KingPose.SOUL_REAPER);
            }
            case RISE_THE_DEAD -> {
                if (this.stateTicks == 30) spawnMyrmidons();
                if (this.stateTicks >= 50)
                    this.setKingPose(KingPose.SOUL_REAPER);
            }
            case SOUL_REAPER -> {
                if (this.stateTicks == 40) rainCast();
                if (this.stateTicks >= 60)
                    this.setKingPose(KingPose.FROSTMOURNE_FURY);
            }
            case FROSTMOURNE_FURY -> {
                if (this.stateTicks % 20 == 0) {
                    getAllPlayersInArea(32f).forEach(player -> {
                        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, false, false));
                        Vec3 gravity = new Vec3(player.getX() - this.getX(), player.getY() - this.getY(), player.getZ() - this.getZ()).normalize().scale(1.5);
                        player.setDeltaMovement(player.getDeltaMovement().subtract(gravity));
                        player.hurtMarked = true;
                    });
                }
                if (this.stateTicks >= 160)
                    this.setKingPose(KingPose.MELEE_ATTACK);
            }
        }
    }

    public void defile() {
        hitNearbyMobs(8, 5);
        if (this.getTarget() != null) {
            LivingEntity target = this.getTarget();
            this.getMoveControl().strafe(-1f, 0);
            target.setTicksFrozen(40);
            AreaEffectCloud area = EntityType.AREA_EFFECT_CLOUD.create(this.level());
            if (area != null) {
                area.moveTo(target.getX(), target.getY() + 0.5f, target.getZ());
                area.setRadius(4f);
                area.setDuration(100);
                area.setWaitTime(10);
                area.setOwner(this);
                area.setParticle(WrathyArmamentMiscRegs.FROST_SOUL_RAY.get());
                area.setPotionContents(new PotionContents(Potions.SLOWNESS));
                this.level().addFreshEntity(area);
            }
        }
    }

    public void spawnMyrmidons() {
        if (this.level() instanceof ServerLevel serverLevel) {
            for (int i = 1; i < 4; i++) {
                LichMyrmidon lichMyrmidon = new LichMyrmidon(WrathyArmamentEntities.LICH_MYRMIDON.get(), serverLevel);
                lichMyrmidon.moveTo(this.getX() + this.getZVector(i, this.getYRot()),
                        this.getY() + 1,
                        this.getZ() + this.getZVector(i, this.getYRot()));
                lichMyrmidon.setOwner(LichKing.this);
                lichMyrmidon.setTarget(this.getTarget());
                serverLevel.addFreshEntity(lichMyrmidon);
            }
        }
    }

    private boolean isOrNotMyrmidonsAround() {
        int i = this.level().getNearbyEntities(LichMyrmidon.class, this.targetCountTargeting, this, this.getBoundingBox().inflate(48.0D)).size();
        return this.getRandom().nextInt(4) + 1 > i;
    }

    private void rainCast() {
        if (this.level() instanceof ServerLevel level) {
            queueServerWork(20, () -> {
                ParticleEntity particleEntity = new ParticleEntity(WrathyArmamentEntities.PARTICLE_ENTITY.get(), level, 1f, true, true, 4,
                        ParticleTypes.SOUL, "lich_rain");
                particleEntity.moveTo(new Vec3(this.getX(), this.getY() + 1f, this.getZ()));
                level.addFreshEntity(particleEntity);
            });
        }
    }

    private List<Player> getAllPlayersInArea(float radius) {
        return this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(radius));
    }

    @Override
    public DamageSource getDefaultAreaDamageSource() {
        return this.damageSources().freeze();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof LivingEntity livingEntity) {
            this.setTarget(livingEntity);
            if (this.getKingPose() == KingPose.FROSTMOURNE_FURY) {
                this.heal(amount / 2f);
                livingEntity.hurt(this.damageSources().indirectMagic(livingEntity, this), amount / 2f);
                return true;
            }
        }

        if (this.getKingPose() == KingPose.DYING) return false;

        return super.hurt(source, amount);
    }

    @Override
    protected void tickDeath() {
        if (deathTime == 19) {
            this.spawnFrostParticle(this.level(), this.getX(), this.getY(), this.getZ(), 3);
            this.playSound(SoundEvents.PLAYER_HURT_FREEZE, 1, 1.5f);
        }
        super.tickDeath();
    }

    @Override
    public void die(DamageSource source) {
        this.deathTime = -60;
        this.setKingPose(KingPose.DYING);
        super.die(source);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new LichKingAttackGoal(this, 1.25f, true));
        this.goalSelector.addGoal(2, new RandomLookAroundGoal(this) {
            @Override
            public boolean canUse() {
                return super.canUse() && LichKing.this.getKingPose() == KingPose.IDLING;
            }
        });
        super.registerGoals();
    }

    @Override
    public ServerBossEvent bossInfo() {
        return bossEvent;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 600.0D)
                .add(Attributes.ATTACK_DAMAGE, 15)
                .add(Attributes.FOLLOW_RANGE, 48)
                .add(Attributes.ARMOR, 12)
                .add(Attributes.ARMOR_TOUGHNESS, 8)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.KNOCKBACK_RESISTANCE, 5);
    }

    public enum KingPose {
        IDLING(0),
        DYING(1),
        MELEE_ATTACK(2),
        DEFILE(3),
        RISE_THE_DEAD(4),
        WINTER_BREEZE(5),
        SOUL_REAPER(6),
        FROSTMOURNE_FURY(7);
        public static final IntFunction<KingPose> BY_ID = ByIdMap.continuous(KingPose::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        public static final StreamCodec<ByteBuf, KingPose> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, KingPose::id);
        private final int id;

        KingPose(int id) {
            this.id = id;
        }

        public int id() {
            return this.id;
        }
    }
}