package net.sashakyotoz.wrathy_armament.common.entities.bosses;

import net.minecraft.core.Holder;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.entities.ai_goals.bosses.HabciakMirrorStep;
import net.sashakyotoz.wrathy_armament.common.entities.ai_goals.bosses.HabciakMoveControl;
import net.sashakyotoz.wrathy_armament.common.entities.ai_goals.bosses.HabciakMovementGoal;
import net.sashakyotoz.wrathy_armament.common.entities.ai_goals.bosses.HabciakWallGrip;
import net.sashakyotoz.wrathy_armament.common.items.swords.MirrorSword;
import net.sashakyotoz.wrathy_armament.common.items.swords.PhantomLancer;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegistries;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentTags;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.*;

public class Habciak extends BossLikePathfinderMob {
    public static final double DASH_SPEED = 0.75;
    public static final int FLIP_TICKS = 14;
    public static final int FLIP_TAKEOFF = 2;
    public static final int LEAP_TAKEOFF = 6;
    public static final int COMBO_FIRST_STRIKE = 12;
    public static final int COMBO_SECOND_STRIKE = 6;
    public static final int COMBO_THIRD_STRIKE = 10;
    public static final float HEAVY_FACTOR = 1.5f;
    public static final int RECOVERY_TICKS = 20;
    public static final int HEAVY_RECOVERY_TICKS = 30;
    public static final int WALL_JUMP_TICKS = 12;
    public static final int WALL_JUMP_TAKEOFF = 3;
    public static final int WALL_CLING_TICKS = 24;
    public static final int WALL_CLING_LOCK = 16;
    public static final int WALL_LEAP_LANDING = 14;
    public static final double WALL_LEAP_RADIUS = 4;
    public static final double LIGHT_REACH = 3;
    public static final double HEAVY_REACH = 3.6;
    private static final int AIM_LOCK_TICKS = 4;
    private static final double WALL_LEAP_RANGE = 18;
    private static final double GRIP_HEIGHT = 1.9;
    private static final ResourceLocation STRIKE_MODIFIER = WrathyArmament.makeId("combo_strike");
    private static final int CIRCLE_TICKS = 10;
    private static final double ATTACK_RANGE = 5;
    public static final double APPLE_DISTANCE = 5.5;
    public static final int BEAM_LOCK = 22;
    public static final int BEAM_FIRE = 30;
    public static final double BEAM_WIDTH = 1;
    public static final double BEAM_RANGE = 32;
    public static final double BEAM_HEIGHT = 1.4;
    public static final float FULL_STORED_DAMAGE = 32;
    public static final int GUARD_UP = 6;
    public static final int GUARD_DOWN = 38;
    public static final int GUARD_TICKS = 44;
    public static final int COUNTER_STRIKE = 12;
    public static final int CHARGE_LOCK = 18;
    public static final int CHARGE_RELEASE = 30;
    public static final int CHARGE_TICKS = 44;
    public static final double LUNGE_LANE = 5;
    private static final int LUNGE_TICKS = 4;
    public static final int STEP_LOCK = 8;
    public static final int STEP_OUT_TICKS = 12;
    public static final int STEP_STRIKE = 10;
    private static final int STEP_AIM_LOCK = 4;
    private static final int COUNTER_LOCK = 6;
    private static final double COUNTER_ARC = 0.8;
    private static final int GUARD_COOLDOWN = 140;
    private static final double GUARD_RANGE = 5;
    private static final float GUARD_SHARE = 0.5f;
    private static final HabciakPose[] ATTACK_ORDER = {HabciakPose.ATTACKING, HabciakPose.WALL_JUMPING, HabciakPose.USING_WEAPON, HabciakPose.ATTACKING, HabciakPose.MIRROR_CASTING, HabciakPose.STEPPING_OUT};
    private static final double MIRROR_RANGE = 48;
    private static final String MIRRORED_PLAYER_KEY = "MirroredPlayer";
    private static final String STORED_DAMAGE_KEY = "StoredDamage";

    private final ServerBossEvent bossEvent = new ServerBossEvent(Component.translatable("boss.wrathy_armament.habciak"), BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.NOTCHED_6);
    private static final EntityDataAccessor<HabciakPose> DATA_HABCIAK_POSE = SynchedEntityData.defineId(Habciak.class, WrathyArmamentMiscRegistries.HABCIAK_POSE.get());
    private static final EntityDataAccessor<Optional<UUID>> DATA_MIRRORED_PLAYER = SynchedEntityData.defineId(Habciak.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Boolean> DATA_HEAVY_WEAPON = SynchedEntityData.defineId(Habciak.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Vector3f> DATA_ACTION_POINT = SynchedEntityData.defineId(Habciak.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Float> DATA_STORED_DAMAGE = SynchedEntityData.defineId(Habciak.class, EntityDataSerializers.FLOAT);
    public final AnimationState death = new AnimationState();
    public final AnimationState jump = new AnimationState();
    public final AnimationState combo = new AnimationState();
    public final AnimationState recovery = new AnimationState();
    public final AnimationState wall = new AnimationState();
    public final AnimationState guard = new AnimationState();
    public final AnimationState charge = new AnimationState();
    public final AnimationState backFlip = new AnimationState();
    public final AnimationState mirrorCasting = new AnimationState();
    public final AnimationState eating = new AnimationState();
    public final AnimationState stagger = new AnimationState();
    public final AnimationState dash = new AnimationState();
    public final AnimationState stance = new AnimationState();
    private final Map<UUID, Float> damageByPlayer = new HashMap<>();
    private int actionTicks;
    private int ticksSinceRivalCheck;
    private int ticksToAttack = CIRCLE_TICKS;
    private int attackIndex;
    private Vec3 moveVelocity = Vec3.ZERO;
    private Vec3 flightStart = Vec3.ZERO;
    private Vec3 flightEnd = Vec3.ZERO;
    private Vec3 wallNormal = Vec3.ZERO;
    private Vec3 beamDirection = Vec3.ZERO;
    private int guardCooldown;
    private int stepCooldown;
    private int chargeCooldown;
    private int appleCooldown;
    private double lungePerTick;
    private int ticksApart;
    private Vec3 stepTarget = Vec3.ZERO;
    private int lastMeleeHit = -GUARD_COOLDOWN;
    private int previousMeleeHit = -GUARD_COOLDOWN;
    private boolean wallLeapPending;
    @Nullable
    private Vec3 wallTakeoff;
    private int wallRunTicks;

    public Habciak(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.navigation = new AmphibiousPathNavigation(this, this.level());
        this.moveControl = new HabciakMoveControl(this);
        this.xpReward = 50;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new HabciakMovementGoal(this));
        super.registerGoals();
    }

    @Override
    protected void updateWalkAnimation(float pPartialTick) {
        float f = Math.min(pPartialTick * 4.0F, 1.0F);
        this.walkAnimation.update(this.onGround() ? f : 0, 0.4F);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_HABCIAK_POSE, HabciakPose.IDLING);
        builder.define(DATA_MIRRORED_PLAYER, Optional.empty());
        builder.define(DATA_HEAVY_WEAPON, false);
        builder.define(DATA_ACTION_POINT, new Vector3f());
        builder.define(DATA_STORED_DAMAGE, 0f);
        super.defineSynchedData(builder);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.getMirroredPlayer().ifPresent(uuid -> tag.putUUID(MIRRORED_PLAYER_KEY, uuid));
        tag.putFloat(STORED_DAMAGE_KEY, this.getStoredDamage());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID(MIRRORED_PLAYER_KEY))
            this.entityData.set(DATA_MIRRORED_PLAYER, Optional.of(tag.getUUID(MIRRORED_PLAYER_KEY)));
        this.entityData.set(DATA_STORED_DAMAGE, Mth.clamp(tag.getFloat(STORED_DAMAGE_KEY), 0, FULL_STORED_DAMAGE));
    }

    private void setHabciakPose(HabciakPose knightPose) {
        this.entityData.set(DATA_HABCIAK_POSE, knightPose);
    }

    public HabciakPose getHabciakPose() {
        return this.entityData.get(DATA_HABCIAK_POSE);
    }

    public boolean isInPose(HabciakPose phase) {
        return this.getHabciakPose() == phase;
    }

    public Optional<UUID> getMirroredPlayer() {
        return this.entityData.get(DATA_MIRRORED_PLAYER);
    }

    private void mirrorPlayer(Player player) {
        this.entityData.set(DATA_MIRRORED_PLAYER, Optional.of(player.getUUID()));
        this.setLeftHanded(player.getMainArm() == HumanoidArm.LEFT);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide())
            this.stance.animateWhen(this.isInPose(HabciakPose.IDLING) && this.isAggressive() && !this.isSprinting(), this.tickCount);
        if (this.isInPose(HabciakPose.WALL_CLINGING))
            this.yBodyRot = this.getYRot();
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        if (this.isInPose(HabciakPose.STEPPING_OUT) && this.distanceToSqr(x, y, z) > 1) {
            this.absMoveTo(x, y, z, yRot, xRot);
            this.yBodyRot = this.yBodyRotO = this.yHeadRot = this.yHeadRotO = yRot;
        }
        super.lerpTo(x, y, z, yRot, xRot, steps);
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isInPose(HabciakPose.WALL_CLINGING))
            this.setDeltaMovement(Vec3.ZERO);
        else
            super.travel(travelVector);
    }

    @Override
    public void customServerAiStep() {
        super.customServerAiStep();
        this.ticksSinceRivalCheck++;
        this.guardCooldown--;
        this.stepCooldown--;
        this.chargeCooldown--;
        this.appleCooldown--;
        if (this.tickCount % 5 == 0 || this.getMirroredPlayer().isEmpty())
            this.reflect();
        this.tickAction();
    }

    private void reflect() {
        if (this.getTarget() instanceof Player player) {
            this.mirrorPlayer(player);
            this.mirrorEquipment(player, EquipmentSlot.HEAD);
            this.mirrorEquipment(player, EquipmentSlot.CHEST);
            this.mirrorEquipment(player, EquipmentSlot.LEGS);
            this.mirrorEquipment(player, EquipmentSlot.FEET);
            this.mirrorEquipment(player, EquipmentSlot.OFFHAND);
            if (!this.isInPose(HabciakPose.MIRROR_CASTING) && !this.isInPose(HabciakPose.USING_WEAPON) && !this.isEating())
                this.mirrorEquipment(player, EquipmentSlot.MAINHAND);
        } else if (this.getMirroredPlayer().isEmpty()) {
            Player nearest = this.level().getNearestPlayer(this, MIRROR_RANGE);
            if (nearest != null)
                this.mirrorPlayer(nearest);
        }
    }

    private void mirrorEquipment(Player player, EquipmentSlot slot) {
        ItemStack source = player.getItemBySlot(slot);
        if (source.is(Items.TOTEM_OF_UNDYING))
            source = ItemStack.EMPTY;
        ItemStack worn = this.getItemBySlot(slot);
        if (ItemStack.matches(worn, source))
            return;
        if (!source.isEmpty() && ItemStack.isSameItem(worn, source)) {
            worn.setCount(source.getCount());
            ((PatchedDataComponentMap) worn.getComponents()).restorePatch(source.getComponentsPatch());
        } else
            this.setItemSlot(slot, source.copy());
    }

    @Override
    protected float getEquipmentDropChance(EquipmentSlot slot) {
        return 0;
    }

    private boolean canFight(@Nullable LivingEntity target) {
        return target != null && target.isAlive() && target.level() == this.level() && this.canAttack(target);
    }

    private void tickAction() {
        LivingEntity target = this.getTarget();
        boolean fighting = this.canFight(target);
        this.setAggressive(fighting);
        if (!fighting) {
            this.wallTakeoff = null;
            if (!this.isInPose(HabciakPose.IDLING))
                this.startAction(HabciakPose.IDLING);
            return;
        }
        this.actionTicks++;
        boolean apart = this.distanceTo(target) > 10 || !this.hasLineOfSight(target);
        this.ticksApart = apart ? this.ticksApart + 1 : 0;
        switch (this.getHabciakPose()) {
            case IDLING -> this.tickCircling(target);
            case ATTACKING -> {
                this.tickStrike(target, COMBO_FIRST_STRIKE, this.isHeavyWeapon() ? 1.1f : 0.6f);
                if (this.actionTicks >= this.comboTicks(16))
                    this.startAction(this.isHeavyWeapon() ? HabciakPose.COMBO_THIRD : HabciakPose.COMBO_SECOND);
            }
            case COMBO_SECOND -> {
                this.tickStrike(target, COMBO_SECOND_STRIKE, 0.6f);
                if (this.actionTicks >= 12)
                    this.startAction(HabciakPose.COMBO_THIRD);
            }
            case COMBO_THIRD -> {
                this.tickStrike(target, COMBO_THIRD_STRIKE, this.isHeavyWeapon() ? 1.3f : 0.9f);
                if (this.actionTicks >= this.comboTicks(20))
                    this.startAction(HabciakPose.RECOVERING);
            }
            case RECOVERING -> {
                if (this.actionTicks >= this.recoveryTicks())
                    this.finishAttack();
            }
            case BACKFLIPPING -> {
                if (this.actionTicks == FLIP_TAKEOFF)
                    this.launch(new Vec3(this.moveVelocity.x, 0.42, this.moveVelocity.z));
                if (this.actionTicks >= FLIP_TICKS && (this.onGround() || this.actionTicks >= FLIP_TICKS + 10))
                    this.startAction(this.wantsApple() ? HabciakPose.BYPASSING : HabciakPose.IDLING);
            }
            case DASHING_LEFT, DASHING_RIGHT, DASHING_FORWARD -> {
                if (this.actionTicks <= 5)
                    this.launch(new Vec3(this.moveVelocity.x, this.getDeltaMovement().y, this.moveVelocity.z));
                if (this.actionTicks >= 10)
                    this.startAction(HabciakPose.IDLING);
            }
            case JUMPING -> this.tickLeap(target);
            case MIRROR_CASTING -> this.tickBeam(target);
            case GUARDING -> {
                if (this.actionTicks >= GUARD_TICKS)
                    this.startAction(HabciakPose.RECOVERING);
            }
            case COUNTERING -> this.tickCounter(target);
            case USING_WEAPON -> this.tickCharge(target);
            case STEPPING_OUT -> this.tickStepOut(target);
            case STEPPING_IN -> this.tickStepIn(target);
            case WALL_JUMPING -> this.tickWallJump();
            case WALL_CLINGING -> this.tickWallCling(target);
            case WALL_LEAPING -> this.tickWallLeap();
            case BYPASSING -> {
                if (this.isEating() && this.actionTicks % 5 == 0)
                    this.heal(1);
                if (this.actionTicks >= 44)
                    this.finishAttack();
            }
            case STAGGERED -> {
                if (this.actionTicks >= 30)
                    this.finishAttack();
            }
        }
    }

    private void tickCircling(LivingEntity target) {
        if (this.wallTakeoff != null) {
            this.tickWallRun(this.wallTakeoff);
            return;
        }
        if (this.shouldGuard(target)) {
            this.startAction(HabciakPose.GUARDING);
            return;
        }
        if (this.wantsApple() && this.distanceTo(target) >= APPLE_DISTANCE) {
            this.startAction(HabciakPose.BYPASSING);
            return;
        }
        if (this.ticksApart >= 40 && this.canStep(target)) {
            this.startAction(HabciakPose.STEPPING_OUT);
            return;
        }
        if (this.chargeCooldown <= 0 && this.onGround() && this.distanceTo(target) > ATTACK_RANGE && isRangedWeapon(this.getMainHandItem()) && this.canCharge(target)) {
            this.startAction(HabciakPose.USING_WEAPON);
            return;
        }
        this.ticksToAttack--;
        if (this.ticksToAttack > 0 || !this.onGround())
            return;
        HabciakPose next = ATTACK_ORDER[this.attackIndex];
        if (next == HabciakPose.WALL_JUMPING) {
            this.wallLeapPending = true;
            this.attackIndex = (this.attackIndex + 1) % ATTACK_ORDER.length;
            next = ATTACK_ORDER[this.attackIndex];
        }
        if (this.wallLeapPending && this.ticksToAttack % 10 == 0 && this.findWall(target)) {
            this.wallLeapPending = false;
            this.wallRunTicks = 0;
            return;
        }
        boolean inRange = switch (next) {
            case STEPPING_OUT -> this.canStep(target);
            case USING_WEAPON -> this.canCharge(target);
            case MIRROR_CASTING -> this.distanceTo(target) <= 28 && this.hasLineOfSight(target);
            default -> this.distanceTo(target) <= ATTACK_RANGE;
        };
        boolean outOfReach = next == HabciakPose.STEPPING_OUT || next == HabciakPose.USING_WEAPON && !canChargeWith(this.getMainHandItem()) || next == HabciakPose.ATTACKING && target.getY() - this.getY() > HabciakMovementGoal.LEAP_MAX_HEIGHT;
        if (!inRange && !outOfReach && this.ticksToAttack > -60)
            return;
        this.attackIndex = (this.attackIndex + 1) % ATTACK_ORDER.length;
        if (inRange)
            this.startAction(next);
        else
            this.ticksToAttack = 0;
    }

    private void tickLeap(LivingEntity target) {
        if (this.actionTicks == LEAP_TAKEOFF)
            this.launch(this.moveVelocity);
        if (this.actionTicks > LEAP_TAKEOFF) {
            Vec3 offset = target.position().subtract(this.position());
            double distance = offset.horizontalDistance();
            boolean blocked = offset.y > 0.1 && distance < 1.5;
            Vec3 steer = blocked || distance < 0.4 ? Vec3.ZERO : new Vec3(offset.x, 0, offset.z).scale(Math.min(0.45, distance / 3) / distance);
            this.setDeltaMovement(steer.x, this.getDeltaMovement().y, steer.z);
        }
        if (this.actionTicks > LEAP_TAKEOFF + 2 && this.onGround() || this.actionTicks >= 40)
            this.startAction(HabciakPose.IDLING);
    }

    private boolean shouldGuard(LivingEntity target) {
        return this.guardCooldown <= 0 && this.onGround() && this.tickCount - this.previousMeleeHit <= 40 && this.distanceTo(target) <= GUARD_RANGE;
    }

    private boolean isGuardUp() {
        return this.isInPose(HabciakPose.GUARDING) && this.actionTicks >= GUARD_UP && this.actionTicks < GUARD_DOWN;
    }

    private boolean isMeleeHit(DamageSource source) {
        return source.getEntity() instanceof LivingEntity attacker && attacker != this && source.getDirectEntity() == attacker
                && !source.is(DamageTypes.THORNS) && this.distanceTo(attacker) <= GUARD_RANGE;
    }

    private void reflectHit(LivingEntity attacker, float amount) {
        this.playSound(SoundEvents.SHIELD_BLOCK, 1.5f, 0.6f);
        this.playSound(SoundEvents.AMETHYST_CLUSTER_HIT, 2f, 0.7f);
        attacker.hurt(this.damageSources().thorns(this), Math.min(8, amount * GUARD_SHARE));
        if (attacker != this.getTarget() && this.canFight(attacker))
            this.setTarget(attacker);
        this.startAction(HabciakPose.COUNTERING);
    }

    public static boolean isRangedWeapon(ItemStack stack) {
        return !stack.is(WrathyArmamentTags.Items.HABCIAK_CAN_USE) && (stack.getItem() instanceof ProjectileWeaponItem || stack.getItem() instanceof TridentItem);
    }

    private boolean canChargeWith(ItemStack stack) {
        if (stack.isEmpty() || stack.getUseDuration(this) <= 100)
            return false;
        return stack.is(WrathyArmamentTags.Items.HABCIAK_CAN_USE) || isRangedWeapon(stack) || addedAttribute(stack, Attributes.ATTACK_DAMAGE) != 0;
    }

    public static double chargeLane(ItemStack stack) {
        if (isRangedWeapon(stack))
            return 24;
        if (stack.is(WrathyArmamentTags.Items.HABCIAK_CAN_USE)) {
            if (stack.getItem() instanceof PhantomLancer item)
                return item.getRayLength(stack);
            if (stack.getItem() instanceof MirrorSword)
                return 11;
        }
        return LUNGE_LANE;
    }

    public static double chargeWidth(ItemStack stack) {
        if (stack.is(WrathyArmamentTags.Items.HABCIAK_CAN_USE)) {
            if (stack.getItem() instanceof PhantomLancer item)
                return item.getRayWidth(stack) + BEAM_WIDTH;
            if (stack.getItem() instanceof MirrorSword)
                return 5;
        }
        return BEAM_WIDTH;
    }

    private boolean canCharge(LivingEntity target) {
        ItemStack weapon = this.getMainHandItem();
        return canChargeWith(weapon) && this.distanceTo(target) <= chargeLane(weapon) && this.hasLineOfSight(target);
    }

    private void tickCharge(LivingEntity target) {
        ItemStack weapon = this.getMainHandItem();
        this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
        Vec3 source = this.position().add(0, BEAM_HEIGHT, 0);
        if (this.actionTicks <= CHARGE_LOCK) {
            Vec3 aim = target.position().add(0, target.getBbHeight() * 0.7, 0);
            this.getLookControl().setLookAt(aim.x, aim.y, aim.z, 40, 90);
            this.beamDirection = aim.subtract(source).normalize();
        } else {
            Vec3 aim = this.getEyePosition().add(this.beamDirection.scale(BEAM_RANGE));
            this.getLookControl().setLookAt(aim.x, aim.y, aim.z, 40, 90);
        }
        if (this.actionTicks == CHARGE_LOCK) {
            this.turnTo(this.beamDirection);
            this.entityData.set(DATA_ACTION_POINT, this.laneEnd(source, chargeLane(weapon)).toVector3f());
            this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 2f, 0.9f);
        }
        if (this.actionTicks == CHARGE_RELEASE)
            this.releaseWeapon(target, weapon, source);
        if (this.actionTicks > CHARGE_RELEASE && this.actionTicks <= CHARGE_RELEASE + LUNGE_TICKS && this.lungePerTick > 0) {
            Vec3 step = this.beamDirection.multiply(1, 0, 1).normalize().scale(this.lungePerTick);
            this.launch(step.add(0, this.getDeltaMovement().y, 0));
        }
        if (this.actionTicks >= CHARGE_TICKS)
            this.startAction(HabciakPose.RECOVERING);
    }

    private void releaseWeapon(LivingEntity target, ItemStack weapon, Vec3 source) {
        if (isRangedWeapon(weapon)) {
            this.stopUsingItem();
            this.shoot(target, weapon);
            return;
        }
        if (weapon.is(WrathyArmamentTags.Items.HABCIAK_CAN_USE))
            this.releaseUsingItem();
        this.stopUsingItem();
        this.playSound(SoundEvents.PLAYER_ATTACK_STRONG, 1.5f, 0.8f);
        Vec3 end = this.laneEnd(source, LUNGE_LANE);
        for (LivingEntity victim : this.victimsInLane(source, end))
            this.doHurtTarget(victim);
        Vec3 flat = this.beamDirection.multiply(1, 0, 1);
        double distance = Mth.clamp(target.position().subtract(this.position()).horizontalDistance() - 1.6, 0, 3.6);
        boolean free = this.onGround() && flat.length() > 0.1 && ((HabciakMoveControl) this.moveControl).isPathFree(flat.normalize(), distance);
        this.lungePerTick = free ? distance / LUNGE_TICKS : 0;
    }

    private void shoot(LivingEntity target, ItemStack weapon) {
        boolean trident = weapon.getItem() instanceof TridentItem;
        float speed = trident ? 2.5f : 3;
        AbstractArrow projectile = trident ? new ThrownTrident(this.level(), this, weapon.copy()) : ProjectileUtil.getMobArrow(this, Items.ARROW.getDefaultInstance(), 1, weapon);
        projectile.pickup = AbstractArrow.Pickup.DISALLOWED;
        double flight = this.distanceTo(target) / speed;
        Vec3 aim = this.beamDirection.scale(this.distanceTo(target)).add(0, 0.025 * flight * flight, 0);
        projectile.shoot(aim.x, aim.y, aim.z, speed, 0);
        this.playSound(trident ? SoundEvents.TRIDENT_THROW.value() : SoundEvents.ARROW_SHOOT, 1.5f, 0.9f);
        this.level().addFreshEntity(projectile);
    }

    private boolean canStep(LivingEntity target) {
        return this.stepCooldown <= 0 && this.onGround() && this.distanceTo(target) <= 32 && HabciakMirrorStep.find(this, target) != null;
    }

    private void tickStepOut(LivingEntity target) {
        this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
        if (this.actionTicks <= STEP_LOCK)
            this.placeStep(HabciakMirrorStep.find(this, target));
        if (this.actionTicks == 1 || this.actionTicks == STEP_LOCK)
            this.playStepSound(SoundEvents.AMETHYST_BLOCK_CHIME, this.actionTicks == 1 ? 1.2f : 0.7f);
        if (this.actionTicks < STEP_OUT_TICKS)
            return;
        if (!HabciakMirrorStep.isFree(this, target, this.stepTarget)) {
            Vec3 other = HabciakMirrorStep.find(this, target);
            if (other == null) {
                this.playSound(SoundEvents.GLASS_BREAK, 2f, 0.6f);
                this.startAction(HabciakPose.STAGGERED);
                return;
            }
            this.placeStep(other);
        }
        this.playSound(SoundEvents.GLASS_BREAK, 1.5f, 1.2f);
        this.teleportTo(this.stepTarget.x, this.stepTarget.y, this.stepTarget.z);
        this.turnTo(target.position().subtract(this.position()));
        this.setYHeadRot(this.getYRot());
        this.ticksApart = 0;
        this.startAction(HabciakPose.STEPPING_IN);
    }

    private void placeStep(@Nullable Vec3 spot) {
        if (spot == null)
            return;
        this.stepTarget = spot;
        this.entityData.set(DATA_ACTION_POINT, spot.toVector3f());
    }

    private void playStepSound(SoundEvent sound, float pitch) {
        this.level().playSound(null, this.stepTarget.x, this.stepTarget.y + 1, this.stepTarget.z, sound, this.getSoundSource(), 2f, pitch);
    }

    private void tickStepIn(LivingEntity target) {
        if (this.actionTicks == STEP_AIM_LOCK + 1)
            this.lunge(target);
        if (this.actionTicks == STEP_STRIKE)
            this.strike(0.9f, COUNTER_ARC);
        if (this.actionTicks >= 20)
            this.startAction(HabciakPose.RECOVERING);
    }

    private void tickCounter(LivingEntity target) {
        if (this.actionTicks == 3) {
            Vec3 offset = target.position().subtract(this.position()).multiply(1, 0, 1);
            double distance = offset.length();
            double speed = Mth.clamp((distance - 2) / 3, 0, DASH_SPEED);
            if (speed > 0 && this.onGround() && ((HabciakMoveControl) this.moveControl).isPathFree(offset.scale(1 / distance), distance - 1))
                this.launch(offset.scale(speed / distance).add(0, this.getDeltaMovement().y, 0));
        }
        if (this.actionTicks == COUNTER_LOCK + 1)
            this.lunge(target);
        if (this.actionTicks == COUNTER_STRIKE)
            this.strike(1, COUNTER_ARC);
        if (this.actionTicks >= 20)
            this.startAction(HabciakPose.RECOVERING);
    }

    public float getStoredDamage() {
        return this.entityData.get(DATA_STORED_DAMAGE);
    }

    private void tickBeam(LivingEntity target) {
        this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
        Vec3 source = this.position().add(0, BEAM_HEIGHT, 0);
        if (this.actionTicks <= BEAM_LOCK) {
            Vec3 aim = target.position().add(0, target.getBbHeight() * 0.7, 0);
            this.getLookControl().setLookAt(aim.x, aim.y, aim.z, 40, 90);
            this.beamDirection = aim.subtract(source).normalize();
        } else {
            Vec3 aim = this.getEyePosition().add(this.beamDirection.scale(BEAM_RANGE));
            this.getLookControl().setLookAt(aim.x, aim.y, aim.z, 40, 90);
        }
        if (this.actionTicks == BEAM_LOCK) {
            this.turnTo(this.beamDirection);
            this.entityData.set(DATA_ACTION_POINT, this.beamEnd(source).toVector3f());
            this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 3f, 0.6f);
        }
        if (this.actionTicks == BEAM_FIRE)
            this.fireBeam(source);
        if (this.actionTicks >= 44)
            this.startAction(HabciakPose.RECOVERING);
    }

    private Vec3 beamEnd(Vec3 source) {
        return this.laneEnd(source, BEAM_RANGE);
    }

    private Vec3 laneEnd(Vec3 source, double length) {
        return this.level().clip(new ClipContext(source, source.add(this.beamDirection.scale(length)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getLocation();
    }

    private void fireBeam(Vec3 source) {
        Vec3 end = this.beamEnd(source);
        float damage = 8 + this.getStoredDamage() * 0.25f;
        this.entityData.set(DATA_ACTION_POINT, end.toVector3f());
        this.entityData.set(DATA_STORED_DAMAGE, 0f);
        this.playSound(SoundEvents.GLASS_BREAK, 3f, 0.6f);
        this.playSound(SoundEvents.WARDEN_SONIC_BOOM, 1.5f, 1.7f);
        for (LivingEntity victim : this.victimsInLane(source, end))
            victim.hurt(this.damageSources().indirectMagic(this, this), damage);
    }

    private List<LivingEntity> victimsInLane(Vec3 source, Vec3 end) {
        return this.level().getEntitiesOfClass(LivingEntity.class, new AABB(source, end).inflate(BEAM_WIDTH), victim -> {
            AABB lane = victim.getBoundingBox().inflate(BEAM_WIDTH / 2);
            return this.canBeHitByArea(victim) && (lane.contains(source) || lane.clip(source, end).isPresent()) && this.hasLineOfSight(victim);
        });
    }

    public boolean isHeavyWeapon() {
        return this.entityData.get(DATA_HEAVY_WEAPON);
    }

    public Vec3 getActionPoint() {
        return new Vec3(this.entityData.get(DATA_ACTION_POINT));
    }

    private int comboTicks(int ticks) {
        return this.isHeavyWeapon() ? Math.round(ticks * HEAVY_FACTOR) : ticks;
    }

    private int recoveryTicks() {
        return this.isHeavyWeapon() ? HEAVY_RECOVERY_TICKS : RECOVERY_TICKS;
    }

    public boolean isAimLocked() {
        return switch (this.getHabciakPose()) {
            case ATTACKING -> this.actionTicks >= this.comboTicks(COMBO_FIRST_STRIKE) - AIM_LOCK_TICKS;
            case COMBO_SECOND -> this.actionTicks >= COMBO_SECOND_STRIKE - AIM_LOCK_TICKS;
            case COMBO_THIRD -> this.actionTicks >= this.comboTicks(COMBO_THIRD_STRIKE) - AIM_LOCK_TICKS;
            case COUNTERING -> this.actionTicks >= COUNTER_LOCK;
            case STEPPING_IN -> this.actionTicks >= STEP_AIM_LOCK;
            case MIRROR_CASTING -> this.actionTicks >= BEAM_LOCK;
            case USING_WEAPON -> this.actionTicks >= CHARGE_LOCK;
            case RECOVERING, WALL_JUMPING, WALL_CLINGING, WALL_LEAPING, DYING -> true;
            default -> false;
        };
    }

    private void tickStrike(LivingEntity target, int strike, float damage) {
        int strikeTick = this.comboTicks(strike);
        if (this.actionTicks == strikeTick - AIM_LOCK_TICKS + 1)
            this.lunge(target);
        if (this.actionTicks == strikeTick)
            this.strike(damage, 0.64);
    }

    private void lunge(LivingEntity target) {
        Vec3 forward = Vec3.directionFromRotation(0, this.getYRot());
        double speed = Mth.clamp((this.distanceTo(target) - 2) * 0.4, 0, 0.5);
        if (this.onGround() && ((HabciakMoveControl) this.moveControl).canMoveBy(forward.scale(speed * 2.5)))
            this.launch(forward.scale(speed).add(0, this.getDeltaMovement().y, 0));
    }

    private void strike(float damage, double arc) {
        this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1f, this.isHeavyWeapon() ? 0.7f : 1.1f);
        AttributeInstance attack = this.getAttribute(Attributes.ATTACK_DAMAGE);
        attack.addTransientModifier(new AttributeModifier(STRIKE_MODIFIER, damage - 1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        double reach = this.isHeavyWeapon() ? HEAVY_REACH : LIGHT_REACH;
        Vec3 forward = Vec3.directionFromRotation(0, this.getYRot());
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(reach, 1, reach), this::canBeHitByArea)) {
            Vec3 offset = victim.position().subtract(this.position()).multiply(1, 0, 1);
            double distance = offset.length();
            boolean inFront = distance < 0.8 || offset.dot(forward) >= distance * arc;
            if (distance <= reach && inFront && this.hasLineOfSight(victim))
                this.doHurtTarget(victim);
        }
        attack.removeModifier(STRIKE_MODIFIER);
    }

    @Override
    public boolean canBeHitByArea(LivingEntity entity) {
        return !(entity instanceof ArmorStand) && super.canBeHitByArea(entity);
    }

    private boolean findWall(LivingEntity target) {
        if (this.isInWater() || this.distanceTo(target) > WALL_LEAP_RANGE)
            return false;
        HabciakWallGrip grip = HabciakWallGrip.find(this, target, WALL_LEAP_RANGE, GRIP_HEIGHT);
        if (grip == null)
            return false;
        this.wallTakeoff = grip.takeoff();
        this.flightEnd = grip.position();
        this.wallNormal = grip.normal();
        return true;
    }

    private void tickWallRun(Vec3 takeoff) {
        if (this.position().subtract(takeoff).horizontalDistance() < 0.7 && this.onGround())
            this.startAction(HabciakPose.WALL_JUMPING);
        else if (++this.wallRunTicks > 70)
            this.wallTakeoff = null;
    }

    @Nullable
    public Vec3 getWallTakeoff() {
        return this.wallTakeoff;
    }

    private void tickWallJump() {
        boolean turning = this.actionTicks > WALL_JUMP_TICKS - 5;
        Vec3 toWall = this.flightEnd.subtract(this.flightStart);
        this.turnTo(turning ? this.wallNormal : toWall.horizontalDistanceSqr() < 0.25 ? this.wallNormal.scale(-1) : toWall);
        if (this.actionTicks >= WALL_JUMP_TAKEOFF && this.actionTicks < WALL_JUMP_TICKS)
            this.fly((this.actionTicks - WALL_JUMP_TAKEOFF + 1) / (double) (WALL_JUMP_TICKS - WALL_JUMP_TAKEOFF), 0.6);
        if (this.actionTicks >= WALL_JUMP_TICKS) {
            boolean gripped = this.position().distanceToSqr(this.flightEnd) < 0.25 && HabciakWallGrip.isSolid(this, this.position(), this.wallNormal, GRIP_HEIGHT);
            this.setDeltaMovement(Vec3.ZERO);
            if (gripped)
                this.startAction(HabciakPose.WALL_CLINGING);
            else
                this.finishAttack();
        }
    }

    private void tickWallCling(LivingEntity target) {
        this.turnTo(this.wallNormal);
        this.getLookControl().setLookAt(target, 40, 40);
        if (!HabciakWallGrip.isSolid(this, this.position(), this.wallNormal, GRIP_HEIGHT)) {
            this.startAction(HabciakPose.STAGGERED);
            return;
        }
        if (this.actionTicks == WALL_CLING_LOCK) {
            Vec3 landing = HabciakWallGrip.landing(this, target, WALL_LEAP_RANGE, 1.2);
            if (landing == null) {
                this.finishAttack();
                return;
            }
            this.flightEnd = landing;
            this.entityData.set(DATA_ACTION_POINT, landing.toVector3f());
            this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 2f, 0.6f);
        }
        if (this.actionTicks >= WALL_CLING_TICKS)
            this.startAction(HabciakPose.WALL_LEAPING);
    }

    private void tickWallLeap() {
        this.turnTo(this.flightEnd.subtract(this.flightStart));
        if (this.actionTicks < WALL_LEAP_LANDING)
            this.fly((this.actionTicks + 1) / (double) WALL_LEAP_LANDING, 1);
        else if (this.actionTicks == WALL_LEAP_LANDING) {
            this.setDeltaMovement(Vec3.ZERO);
            if (this.position().distanceToSqr(this.flightEnd) < 2.25)
                this.slam();
        } else if (this.actionTicks >= 16)
            this.startAction(HabciakPose.RECOVERING);
    }

    private void slam() {
        this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1f, 1.4f);
        this.playSound(SoundEvents.GLASS_BREAK, 1f, 0.8f);
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(WALL_LEAP_RADIUS, 3, WALL_LEAP_RADIUS), this::canBeHitByArea)) {
            if (victim.position().subtract(this.flightEnd).horizontalDistance() <= WALL_LEAP_RADIUS && this.hasLineOfSight(victim))
                victim.hurt(this.damageSources().indirectMagic(this, this), 12);
        }
    }

    private void fly(double progress, double arc) {
        double along = Math.min(1, progress);
        Vec3 next = this.flightStart.lerp(this.flightEnd, along).add(0, 4 * arc * along * (1 - along), 0);
        this.launch(next.subtract(this.position()));
    }

    private void turnTo(Vec3 direction) {
        if (direction.horizontalDistanceSqr() < 1.0E-4)
            return;
        this.setYRot((float) (Mth.atan2(direction.z, direction.x) * Mth.RAD_TO_DEG) - 90);
        this.setYBodyRot(this.getYRot());
    }

    private boolean holdsHeavyWeapon() {
        return 4 + addedAttribute(this.getMainHandItem(), Attributes.ATTACK_SPEED) <= 1.4;
    }

    private static double addedAttribute(ItemStack stack, Holder<Attribute> attribute) {
        double[] amount = {0};
        stack.forEachModifier(EquipmentSlot.MAINHAND, (holder, modifier) -> {
            if (holder.is(attribute) && modifier.operation() == AttributeModifier.Operation.ADD_VALUE)
                amount[0] += modifier.amount();
        });
        return amount[0];
    }

    private void launch(Vec3 velocity) {
        this.setDeltaMovement(velocity);
        this.hasImpulse = true;
    }

    public void startMove(HabciakPose pose, Vec3 velocity) {
        this.moveVelocity = velocity;
        this.startAction(pose);
        this.actionTicks = -1;
    }

    private void finishAttack() {
        if (this.ticksSinceRivalCheck >= 200)
            this.faceStrongestRival();
        this.ticksToAttack = CIRCLE_TICKS + this.random.nextInt(CIRCLE_TICKS);
        this.startAction(HabciakPose.IDLING);
    }

    private void startAction(HabciakPose pose) {
        this.actionTicks = 0;
        this.wallTakeoff = null;
        if (this.isUsingItem())
            this.stopUsingItem();
        this.setHabciakPose(pose);
        switch (pose) {
            case MIRROR_CASTING -> {
                this.entityData.set(DATA_HEAVY_WEAPON, false);
                this.entityData.set(DATA_ACTION_POINT, new Vector3f());
                this.playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 2f, 0.8f);
                this.setItemInHand(InteractionHand.MAIN_HAND, WrathyArmamentItems.MIRROR_SWORD.get().getDefaultInstance());
            }
            case WALL_JUMPING -> {
                this.flightStart = this.position();
                this.entityData.set(DATA_HEAVY_WEAPON, false);
                this.entityData.set(DATA_ACTION_POINT, new Vector3f());
                this.playSound(SoundEvents.FROG_LONG_JUMP, 1.5f, 1.4f);
            }
            case USING_WEAPON -> {
                this.chargeCooldown = 120 + CHARGE_TICKS;
                this.lungePerTick = 0;
                this.entityData.set(DATA_HEAVY_WEAPON, false);
                this.entityData.set(DATA_ACTION_POINT, new Vector3f());
                this.startUsingItem(InteractionHand.MAIN_HAND);
                this.playSound(SoundEvents.CROSSBOW_LOADING_START.value(), 1.5f, 0.6f);
            }
            case STEPPING_OUT -> {
                this.reflect();
                this.stepCooldown = 100;
                this.stepTarget = this.position();
                this.entityData.set(DATA_HEAVY_WEAPON, false);
                this.entityData.set(DATA_ACTION_POINT, new Vector3f());
            }
            case GUARDING -> {
                this.reflect();
                this.guardCooldown = GUARD_COOLDOWN + GUARD_TICKS;
                this.entityData.set(DATA_HEAVY_WEAPON, false);
                this.playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 2f, 1.4f);
            }
            case WALL_CLINGING -> this.playSound(SoundEvents.STONE_HIT, 1.5f, 0.6f);
            case WALL_LEAPING -> {
                this.flightStart = this.position();
                this.playSound(SoundEvents.FROG_LONG_JUMP, 1.5f, 2f);
            }
            case ATTACKING -> {
                this.reflect();
                this.entityData.set(DATA_HEAVY_WEAPON, this.holdsHeavyWeapon());
            }
            case BACKFLIPPING, DASHING_LEFT, DASHING_RIGHT, DASHING_FORWARD ->
                    this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8f, 1.6f);
            case BYPASSING -> {
                this.appleCooldown = 600;
                this.setItemInHand(InteractionHand.MAIN_HAND, Items.ENCHANTED_GOLDEN_APPLE.getDefaultInstance());
                this.startUsingItem(InteractionHand.MAIN_HAND);
            }
            default -> this.reflect();
        }
    }

    public boolean wantsApple() {
        return this.appleCooldown <= 0 && this.onGround() && this.getHealth() < this.getMaxHealth() * 0.7f;
    }

    public boolean isEating() {
        return this.isInPose(HabciakPose.BYPASSING) && this.isUsingItem();
    }

    private void faceStrongestRival() {
        Player strongest = null;
        float mostDamage = 0;
        for (Map.Entry<UUID, Float> entry : this.damageByPlayer.entrySet()) {
            Player player = this.level().getPlayerByUUID(entry.getKey());
            if (entry.getValue() > mostDamage && this.canFight(player) && this.distanceToSqr(player) <= MIRROR_RANGE * MIRROR_RANGE) {
                strongest = player;
                mostDamage = entry.getValue();
            }
        }
        this.damageByPlayer.clear();
        this.ticksSinceRivalCheck = 0;
        if (strongest != null && strongest != this.getTarget())
            this.setTarget(strongest);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float before = this.getHealth() + this.getAbsorptionAmount();
        boolean guarded = !this.level().isClientSide() && this.isGuardUp() && source.getEntity() instanceof LivingEntity && !source.is(DamageTypes.THORNS);
        boolean melee = this.isMeleeHit(source);
        boolean wasHurt = super.hurt(source, guarded && melee ? amount * GUARD_SHARE : amount);
        if (!this.level().isClientSide() && wasHurt && this.isAlive() && source.getEntity() instanceof LivingEntity attacker) {
            float taken = before - this.getHealth() - this.getAbsorptionAmount();
            this.entityData.set(DATA_STORED_DAMAGE, Mth.clamp(this.getStoredDamage() + taken, 0, FULL_STORED_DAMAGE));
            if (attacker instanceof Player player)
                this.damageByPlayer.merge(player.getUUID(), taken, Float::sum);
            if (melee) {
                this.previousMeleeHit = this.lastMeleeHit;
                this.lastMeleeHit = this.tickCount;
            }
            if (guarded && melee)
                this.reflectHit(attacker, amount);
            else if (guarded || this.isEating() || this.isInPose(HabciakPose.WALL_CLINGING)) {
                this.playSound(SoundEvents.SHIELD_BREAK, 1f, 1.5f);
                this.startAction(HabciakPose.STAGGERED);
            }
        }
        return wasHurt;
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> dataAccessor) {
        if (DATA_HABCIAK_POSE.equals(dataAccessor) && this.level().isClientSide()) {
            this.markClientPoseStart();
            this.jump.stop();
            this.combo.stop();
            this.recovery.stop();
            this.wall.stop();
            this.guard.stop();
            this.charge.stop();
            this.backFlip.stop();
            this.mirrorCasting.stop();
            this.eating.stop();
            this.stagger.stop();
            this.dash.stop();
            switch (this.getHabciakPose()) {
                case JUMPING -> this.jump.start(this.tickCount);
                case DASHING_LEFT, DASHING_RIGHT, DASHING_FORWARD -> this.dash.start(this.tickCount);
                case BACKFLIPPING -> this.backFlip.start(this.tickCount);
                case GUARDING -> this.guard.start(this.tickCount);
                case USING_WEAPON -> this.charge.start(this.tickCount);
                case ATTACKING, COMBO_SECOND, COMBO_THIRD, COUNTERING, STEPPING_OUT, STEPPING_IN -> this.combo.start(this.tickCount);
                case RECOVERING -> this.recovery.start(this.tickCount);
                case WALL_JUMPING, WALL_CLINGING, WALL_LEAPING -> this.wall.start(this.tickCount);
                case MIRROR_CASTING -> this.mirrorCasting.start(this.tickCount);
                case BYPASSING -> this.eating.start(this.tickCount);
                case STAGGERED -> this.stagger.start(this.tickCount);
            }
        }
        super.onSyncedDataUpdated(dataAccessor);
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void dropEquipment() {
        if (this.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))
            this.spawnAtLocation(WrathyArmamentItems.MIRROR_SWORD.get());
    }

    @Override
    protected void tickDeath() {
        float sin = (float) Math.sin(deathTime * Math.PI / 10);
        float cos = (float) Math.cos(deathTime * Math.PI / 10);
        float tan = (float) Math.tan(deathTime * Math.PI / 10);
        if (this.level().isClientSide) {
            this.level().addParticle(ParticleTypes.END_ROD,
                    this.getX() + sin, this.getY() + 0.5 + tan * cos * sin, this.getZ() + cos, 0, 0, 0);
            this.death.startIfStopped(this.tickCount);
        }
        super.tickDeath();
    }

    @Override
    public void die(DamageSource source) {
        this.stopUsingItem();
        this.setHabciakPose(HabciakPose.DYING);
        this.deathTime = 20 - 100;
        super.die(source);
    }

    @Override
    public ServerBossEvent bossInfo() {
        return bossEvent;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 500.0D)
                .add(Attributes.ATTACK_DAMAGE, 14)
                .add(Attributes.FOLLOW_RANGE, 48)
                .add(Attributes.ARMOR, 8)
                .add(Attributes.ARMOR_TOUGHNESS, 8)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
    }

    public enum HabciakPose {
        DYING,
        ATTACKING,
        MIRROR_CASTING,
        BACKFLIPPING,
        BYPASSING,
        JUMPING,
        IDLING,
        STAGGERED,
        DASHING_LEFT,
        DASHING_RIGHT,
        DASHING_FORWARD,
        COMBO_SECOND,
        COMBO_THIRD,
        RECOVERING,
        WALL_JUMPING,
        WALL_CLINGING,
        WALL_LEAPING,
        GUARDING,
        COUNTERING,
        STEPPING_OUT,
        STEPPING_IN,
        USING_WEAPON
    }
}