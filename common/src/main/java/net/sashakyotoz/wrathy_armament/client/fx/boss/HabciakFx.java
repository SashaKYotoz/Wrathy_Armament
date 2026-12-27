package net.sashakyotoz.wrathy_armament.client.fx.boss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.fx.FxColor;
import net.sashakyotoz.anitexlib.api.client.fx.FxContext;
import net.sashakyotoz.anitexlib.api.client.fx.FxDraw;
import net.sashakyotoz.anitexlib.api.client.fx.FxEffects;
import net.sashakyotoz.anitexlib.api.client.fx.trail.EntityTrails;
import net.sashakyotoz.anitexlib.api.client.fx.trail.SwingArc;
import net.sashakyotoz.anitexlib.api.client.fx.trail.SwingArcs;
import net.sashakyotoz.anitexlib.api.client.fx.trail.TrailStyle;
import net.sashakyotoz.anitexlib.api.common.particle.ParticleShapes;
import net.sashakyotoz.wrathy_armament.Config;
import net.sashakyotoz.wrathy_armament.client.fx.WAFxShapes;
import net.sashakyotoz.wrathy_armament.client.fx.WAFxTriggers;
import net.sashakyotoz.wrathy_armament.client.fx.WeaponTrailHooks;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.Habciak;
import net.sashakyotoz.wrathy_armament.common.entities.technical.ParticleEntity;
import net.sashakyotoz.wrathy_armament.common.items.swords.Frostmourne;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentTags;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;

import java.util.Map;
import java.util.WeakHashMap;

public class HabciakFx {
    public static final int HB_PRIMARY = 0xF0F0F0;
    public static final int HB_ACCENT = 0x993333;

    private static final float LANDING_WARNING_TICKS = Habciak.WALL_CLING_TICKS - Habciak.WALL_CLING_LOCK + Habciak.WALL_LEAP_LANDING;
    private static final float LANDING_RADIUS = (float) Habciak.WALL_LEAP_RADIUS;
    private static final FxEffects.TelegraphStyle LANDING = FxEffects.TelegraphStyle.of(HB_PRIMARY, HB_ACCENT, LANDING_RADIUS);
    private static final FxEffects.ShockwaveStyle LANDING_IMPACT = FxEffects.ShockwaveStyle.of(LANDING_RADIUS, HB_PRIMARY);
    private static final FxEffects.ChargeOrbStyle MIRROR_ORB = FxEffects.ChargeOrbStyle.orb(HB_PRIMARY, 0.08F, 0.3F, 0.4F, 0.5F, 0.6F).withRays(HB_ACCENT, 3, 8.0F, 0.3F, 0.7F, 0.4F, 0.4F, 0.05F);
    private static final SwingArc CHARGE_TRAIL = SwingArcs.THRUST.withRadii(0.6F, (float) Habciak.LUNGE_LANE);
    private static final float RAIN_HALF_SIDE = 5.3F;
    private static final double RAIN_STEP = 4.0D;
    private static final int STEP_SHARDS = 9;
    private static final float STEP_CLOSING_TICKS = Habciak.STEP_OUT_TICKS + 4.0F;
    private static final float GUARD_RADIUS = 2.1F;
    private static final FxEffects.ShieldStyle GUARD_DOME = new FxEffects.ShieldStyle(HB_PRIMARY, HB_ACCENT);
    private static final FxEffects.ShockwaveStyle GUARD_IMPACT = FxEffects.ShockwaveStyle.of(GUARD_RADIUS * 1.5F, HB_ACCENT);
    private static final int REFLECTED_SHARDS = 14;
    private static final int BROKEN_SHARDS = 40;
    private static final float BEAM_FLASH_TICKS = 7.0F;
    private static final float BEAM_START = 0.75F;
    private static final double LANE_STEP = 1.0D;
    private static final SwingArc FLIP_TRAIL = WeaponTrailHooks.SOMERSAULT_FACING.withSweep(0.0F, 360.0F, 160.0F).withTilt(90.0F, 55.0F).withTiming(10, 5, SwingArc.Easing.EASE_IN_OUT_QUAD);
    private static final SwingArc FIRST_TRAIL = SwingArcs.BACKHAND.withTilt(0.0F, 20.0F).withTiming(4, 5, SwingArc.Easing.EASE_OUT_QUAD);
    private static final SwingArc SECOND_TRAIL = SwingArcs.HORIZONTAL.withTilt(0.0F, -20.0F).withTiming(4, 5, SwingArc.Easing.EASE_OUT_QUAD);
    private static final SwingArc THIRD_TRAIL = WeaponTrailHooks.OVERHEAD_FACING.withTiming(4, 6, SwingArc.Easing.EASE_OUT_QUAD);
    private static final TrailStyle MOVE_TRAIL = TrailStyle.tint(HB_PRIMARY);
    private static final TrailStyle STRIKE_TRAIL = TrailStyle.tint(HB_PRIMARY).withAlpha(0.85F).withEdge(HB_ACCENT, 0.12F, 0.95F);
    private static final Map<Habciak, AttackState> STATES = new WeakHashMap<>();

    public static void render(FxContext context, Habciak habciak) {
        boolean telegraphs = Config.fxBossTelegraphs.get();
        boolean decoration = Config.fxBossDecoration.get();
        if (!telegraphs && !decoration)
            return;
        AttackState state = STATES.computeIfAbsent(habciak, key -> new AttackState());
        float poseTicks = habciak.clientPoseTicks(context.partialTick());
        Habciak.HabciakPose pose = habciak.getHabciakPose();
        if (pose == Habciak.HabciakPose.MIRROR_CASTING && poseTicks >= 0.0F)
            renderBeam(context, habciak, poseTicks, telegraphs, decoration);
        if (pose == Habciak.HabciakPose.USING_WEAPON && poseTicks >= 0.0F)
            renderCharge(context, habciak, state, poseTicks, telegraphs, decoration);
        if (state.rain != null && state.rain.isRemoved())
            state.rain = null;
        if (state.rain != null && telegraphs)
            renderRain(context, state.rain.position().subtract(0.0D, 1.5D, 0.0D), 1.0F);
        renderStep(context, habciak, state, pose, poseTicks, telegraphs, decoration);
        renderGuard(context, habciak, state, pose, poseTicks, telegraphs, decoration);
        renderLanding(context, habciak, state, pose, poseTicks, telegraphs, decoration);
        if (state.impactCenter != null) {
            float age = context.time() - state.impactTime;
            if (age >= 0.0F && age < 12.0F) {
                if (telegraphs)
                    FxEffects.shockwave(context.consumer(), context.pose(), context.local(state.impactCenter).add(0.0D, 0.02D, 0.0D), age, state.impactStyle);
            } else {
                state.impactCenter = null;
            }
        }
        if (decoration)
            renderDecoration(context, habciak, pose, poseTicks);
    }

    private static void renderStep(FxContext context, Habciak habciak, AttackState state, Habciak.HabciakPose pose, float poseTicks, boolean telegraphs, boolean decoration) {
        boolean steppingIn = pose == Habciak.HabciakPose.STEPPING_IN;
        if (steppingIn && state.stepStart != null && decoration) {
            burstGlass(habciak, state.stepStart, BROKEN_SHARDS);
            burstGlass(habciak, habciak.getActionPoint(), REFLECTED_SHARDS);
        }
        state.stepStart = pose == Habciak.HabciakPose.STEPPING_OUT ? habciak.position() : null;
        Vec3 spot = habciak.getActionPoint();
        float ticks = steppingIn ? poseTicks + Habciak.STEP_OUT_TICKS : poseTicks;
        if (!telegraphs || !steppingIn && state.stepStart == null || poseTicks < 0.0F || ticks >= STEP_CLOSING_TICKS || spot.equals(Vec3.ZERO))
            return;
        float grown = Math.min(1.0F, ticks / 4.0F);
        float closing = ticks / STEP_CLOSING_TICKS;
        boolean locked = ticks >= Habciak.STEP_LOCK;
        Vec3 center = context.local(spot).add(0.0D, 0.04D, 0.0D);
        int edge = FxColor.argb(locked ? HB_ACCENT : HB_PRIMARY, 0.9F);
        FxDraw.flatRing(context.consumer(), context.pose(), center, 0.55F, locked ? 0.75F : 0.62F, 32, edge, edge, 0.0F);
        for (int i = 0; i < STEP_SHARDS; i++) {
            float angle = Mth.TWO_PI * i / STEP_SHARDS + closing * 1.5F;
            float distance = 1.4F * (1.0F - closing) + 0.25F;
            Vec3 outward = new Vec3(Mth.cos(angle), 0.0D, Mth.sin(angle));
            Vec3 side = new Vec3(-outward.z, 0.0D, outward.x).scale(0.14D + 0.05D * (i % 3));
            Vec3 base = center.add(outward.scale(distance)).add(0.0D, 0.1D + 0.25D * (i % 2), 0.0D);
            Vec3 tip = base.add(outward.scale(-0.2D)).add(0.0D, grown * (1.1D + 0.35D * (i % 3)), 0.0D);
            int low = FxColor.argb(locked ? HB_ACCENT : HB_PRIMARY, 0.45F);
            int high = FxColor.argb(HB_PRIMARY, 0.95F);
            FxDraw.quad(context.consumer(), context.pose(), base.subtract(side), base.add(side), tip, tip, low, low, high, high);
        }
    }

    private static void burstGlass(Habciak habciak, Vec3 feet, int count) {
        ParticleShapes.burst(habciak.level(), habciak.getRandom(), new ItemParticleOption(ParticleTypes.ITEM, Items.GLASS.getDefaultInstance()), feet.add(0.0D, 1.1D, 0.0D), count, 0.25D);
    }

    private static void renderGuard(FxContext context, Habciak habciak, AttackState state, Habciak.HabciakPose pose, float poseTicks, boolean telegraphs, boolean decoration) {
        Vec3 feet = context.local(habciak);
        if (pose == Habciak.HabciakPose.GUARDING && poseTicks >= 0.0F && telegraphs) {
            float closing = Mth.clamp(poseTicks / Habciak.GUARD_UP, 0.0F, 1.0F);
            float opening = Mth.clamp((Habciak.GUARD_TICKS - poseTicks) / (Habciak.GUARD_TICKS - Habciak.GUARD_DOWN), 0.0F, 1.0F);
            float shown = Math.min(closing, opening);
            FxEffects.shieldDome(context.consumer(), context.pose(), feet, GUARD_RADIUS, shown, context.time(), context.eye(), GUARD_DOME);
            float grown = GUARD_RADIUS * (2.0F - shown);
            int rim = FxColor.argb(HB_ACCENT, 0.9F);
            FxDraw.flatRing(context.consumer(), context.pose(), feet.add(0.0D, 0.05D, 0.0D), grown - 0.08F, grown, 48, rim, rim, 0.0F);
        }
        if (state.guarding && pose != Habciak.HabciakPose.GUARDING && (pose == Habciak.HabciakPose.COUNTERING || pose == Habciak.HabciakPose.STAGGERED)) {
            state.startImpact(GUARD_IMPACT, habciak.position(), context.time());
            if (decoration)
                burstGlass(habciak, habciak.position(), pose == Habciak.HabciakPose.STAGGERED ? BROKEN_SHARDS : REFLECTED_SHARDS);
        }
        state.guarding = pose == Habciak.HabciakPose.GUARDING;
    }

    private static void renderBeam(FxContext context, Habciak habciak, float poseTicks, boolean telegraphs, boolean decoration) {
        Vec3 source = habciak.getPosition(context.partialTick()).add(0.0D, Habciak.BEAM_HEIGHT, 0.0D);
        Vec3 locked = habciak.getActionPoint();
        boolean aimLocked = poseTicks >= Habciak.BEAM_LOCK && !locked.equals(Vec3.ZERO);
        Vec3 end = aimLocked ? locked : aimedEnd(context, habciak, source, Habciak.BEAM_RANGE);
        Vec3 direction = end.subtract(source).normalize();
        Vec3 from = context.local(source.add(direction.scale(BEAM_START)));
        Vec3 to = context.local(end);
        float sinceShot = poseTicks - Habciak.BEAM_FIRE;
        if (decoration && sinceShot < 0.0F) {
            float grown = Math.min(1.0F, poseTicks / Habciak.BEAM_LOCK);
            FxEffects.chargeOrb(context.consumer(), context.pose(), from, grown * (0.3F + 0.7F * habciak.getStoredDamage() / Habciak.FULL_STORED_DAMAGE), context.time(), habciak.getId(), MIRROR_ORB);
        }
        if (!telegraphs)
            return;
        if (sinceShot < 0.0F)
            renderLane(context, habciak, source, end, direction, Habciak.BEAM_WIDTH, aimLocked, aimLocked ? (poseTicks - Habciak.BEAM_LOCK) / (Habciak.BEAM_FIRE - Habciak.BEAM_LOCK) : 0.0F);
        else if (sinceShot < BEAM_FLASH_TICKS && aimLocked)
            FxEffects.layeredBeam(context.consumer(), context.pose(), from, to, null, context.time(), habciak.getId(), new FxEffects.LayeredBeamStyle(FxEffects.WHITE, HB_PRIMARY, HB_ACCENT, 1.0F - sinceShot / BEAM_FLASH_TICKS));
    }

    private static void renderCharge(FxContext context, Habciak habciak, AttackState state, float poseTicks, boolean telegraphs, boolean decoration) {
        ItemStack weapon = habciak.getMainHandItem();
        if (poseTicks < Habciak.CHARGE_RELEASE) {
            if (!telegraphs)
                return;
            Vec3 source = habciak.getPosition(context.partialTick()).add(0.0D, Habciak.BEAM_HEIGHT, 0.0D);
            boolean aimLocked = poseTicks >= Habciak.CHARGE_LOCK && !habciak.getActionPoint().equals(Vec3.ZERO);
            Vec3 end = aimLocked ? habciak.getActionPoint() : aimedEnd(context, habciak, source, Habciak.chargeLane(weapon));
            float progress = aimLocked ? (poseTicks - Habciak.CHARGE_LOCK) / (Habciak.CHARGE_RELEASE - Habciak.CHARGE_LOCK) : 0.0F;
            renderLane(context, habciak, source, end, end.subtract(source).normalize(), Habciak.chargeWidth(weapon), aimLocked, progress);
            if (aimLocked && rains(weapon)) {
                Vec3 forward = Vec3.directionFromRotation(0.0F, habciak.getYRot());
                renderRain(context, habciak.position().add(forward.scale(RAIN_STEP)), progress);
            }
        } else if (WAFxTriggers.once(habciak, "charge", WAFxTriggers.poseStamp(context, poseTicks))) {
            if (weapon.is(WrathyArmamentTags.Items.HABCIAK_CAN_USE))
                weapon.copy().releaseUsing(habciak.level(), habciak, weapon.getUseDuration(habciak) - Habciak.CHARGE_RELEASE);
            if (decoration && !Habciak.isRangedWeapon(weapon))
                EntityTrails.play(habciak, CHARGE_TRAIL, STRIKE_TRAIL);
        } else if (state.rain == null && rains(weapon))
            state.rain = OnActionsTrigger.findNearest(habciak.level(), ParticleEntity.class, habciak.getBoundingBox().inflate(RAIN_STEP), habciak.position());
    }

    private static boolean rains(ItemStack weapon) {
        return weapon.getItem() instanceof Frostmourne && weapon.is(WrathyArmamentTags.Items.HABCIAK_CAN_USE);
    }

    private static void renderRain(FxContext context, Vec3 feet, float progress) {
        Vec3 center = context.local(feet).add(0.0D, 0.05D, 0.0D);
        WAFxShapes.squareBand(context.consumer(), context.pose(), center, RAIN_HALF_SIDE, 0.3F, FxColor.argb(HB_ACCENT, 0.5F), FxColor.argb(HB_PRIMARY, 0.9F));
        WAFxShapes.squareFill(context.consumer(), context.pose(), center, RAIN_HALF_SIDE, FxColor.argb(HB_ACCENT, 0.08F + 0.25F * progress), FxColor.argb(HB_ACCENT, 0.05F + 0.15F * progress));
    }

    private static Vec3 aimedEnd(FxContext context, Habciak habciak, Vec3 source, double length) {
        Vec3 far = source.add(habciak.getViewVector(context.partialTick()).scale(length));
        return habciak.level().clip(new ClipContext(source, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, habciak)).getLocation();
    }

    private static void renderLane(FxContext context, Habciak habciak, Vec3 source, Vec3 end, Vec3 direction, double width, boolean aimLocked, float progress) {
        int edge = FxColor.argb(aimLocked ? HB_PRIMARY : HB_ACCENT, 0.9F);
        int fill = FxColor.argb(HB_ACCENT, 0.35F + 0.4F * progress);
        FxDraw.beam(context.consumer(), context.pose(), context.local(source.add(direction.scale(BEAM_START))), context.local(end), aimLocked ? 0.03F : 0.012F, edge, edge);
        Vec3 flat = new Vec3(direction.x, 0.0D, direction.z);
        double length = end.subtract(source).horizontalDistance();
        if (flat.length() < 0.1D)
            return;
        Vec3 side = new Vec3(-flat.z, 0.0D, flat.x).normalize().scale(width * 0.5D);
        Vec3 inner = side.scale(1.0D - 0.06F / side.length());
        double slope = direction.y / flat.length();
        Vec3 along = flat.normalize();
        for (double start = BEAM_START; start < length; start += LANE_STEP) {
            double stop = Math.min(length, start + LANE_STEP);
            double middle = (start + stop) * 0.5D;
            Vec3 above = source.add(along.scale(middle)).add(0.0D, slope * middle, 0.0D);
            BlockHitResult ground = habciak.level().clip(new ClipContext(above, above.subtract(0.0D, 3.0D, 0.0D), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, habciak));
            if (ground.getType() != HitResult.Type.BLOCK)
                continue;
            double height = ground.getLocation().y + 0.04D;
            Vec3 near = context.local(new Vec3(source.x + along.x * start, height, source.z + along.z * start));
            Vec3 far = context.local(new Vec3(source.x + along.x * stop, height, source.z + along.z * stop));
            FxDraw.quad(context.consumer(), context.pose(), near.add(side), far.add(side), far.add(inner), near.add(inner), edge, edge, edge, edge);
            FxDraw.quad(context.consumer(), context.pose(), near.subtract(side), far.subtract(side), far.subtract(inner), near.subtract(inner), edge, edge, edge, edge);
            if (aimLocked)
                FxDraw.quad(context.consumer(), context.pose(), near.add(inner), far.add(inner), far.subtract(inner), near.subtract(inner), fill, fill, fill, fill);
        }
    }

    private static void renderLanding(FxContext context, Habciak habciak, AttackState state, Habciak.HabciakPose pose, float poseTicks, boolean telegraphs, boolean decoration) {
        Vec3 landing = habciak.getActionPoint();
        float warned = -1.0F;
        if (pose == Habciak.HabciakPose.WALL_CLINGING)
            warned = poseTicks - Habciak.WALL_CLING_LOCK;
        else if (pose == Habciak.HabciakPose.WALL_LEAPING)
            warned = poseTicks + Habciak.WALL_CLING_TICKS - Habciak.WALL_CLING_LOCK;
        if (warned < 0.0F || landing.equals(Vec3.ZERO))
            return;
        if (warned < LANDING_WARNING_TICKS) {
            if (telegraphs)
                FxEffects.landingTelegraph(context.consumer(), context.pose(), context.local(landing).add(0.0D, 0.02D, 0.0D), warned / LANDING_WARNING_TICKS, context.time(), LANDING);
        } else if (habciak.position().distanceToSqr(landing) < 2.25D && WAFxTriggers.once(habciak, "landing", WAFxTriggers.poseStamp(context, poseTicks))) {
            state.startImpact(LANDING_IMPACT, landing, context.time());
            if (decoration)
                ParticleShapes.ring(habciak.level(), ParticleTypes.CLOUD, landing.add(0.0D, 0.1D, 0.0D), LANDING_RADIUS * 0.5D, 28, 0.15D, 0.05D);
        }
    }

    private static void renderStrikes(FxContext context, Habciak habciak, Habciak.HabciakPose pose, float poseTicks) {
        SwingArc arc;
        int strike;
        switch (pose) {
            case ATTACKING -> {
                arc = FIRST_TRAIL;
                strike = Habciak.COMBO_FIRST_STRIKE;
            }
            case STEPPING_IN -> {
                arc = FIRST_TRAIL;
                strike = Habciak.STEP_STRIKE;
            }
            case COUNTERING -> {
                arc = FIRST_TRAIL;
                strike = Habciak.COUNTER_STRIKE;
            }
            case COMBO_SECOND -> {
                arc = SECOND_TRAIL;
                strike = Habciak.COMBO_SECOND_STRIKE;
            }
            case COMBO_THIRD -> {
                arc = THIRD_TRAIL;
                strike = Habciak.COMBO_THIRD_STRIKE;
            }
            default -> {
                return;
            }
        }
        boolean heavy = habciak.isHeavyWeapon();
        float strikeTick = heavy ? strike * Habciak.HEAVY_FACTOR : strike;
        if (poseTicks >= strikeTick - 2.0F && WAFxTriggers.once(habciak, "combo_" + pose.ordinal(), WAFxTriggers.poseStamp(context, poseTicks)))
            EntityTrails.play(habciak, arc.withRadii(0.7F, (float) (heavy ? Habciak.HEAVY_REACH : Habciak.LIGHT_REACH)), STRIKE_TRAIL, habciak.isLeftHanded());
    }

    private static void renderDecoration(FxContext context, Habciak habciak, Habciak.HabciakPose pose, float poseTicks) {
        renderStrikes(context, habciak, pose, poseTicks);
        if (pose == Habciak.HabciakPose.BACKFLIPPING && poseTicks >= Habciak.FLIP_TAKEOFF && WAFxTriggers.once(habciak, "backflip", WAFxTriggers.poseStamp(context, poseTicks)))
            EntityTrails.play(habciak, FLIP_TRAIL, MOVE_TRAIL);
        if (pose == Habciak.HabciakPose.JUMPING && poseTicks >= Habciak.LEAP_TAKEOFF && WAFxTriggers.once(habciak, "leap", WAFxTriggers.poseStamp(context, poseTicks)))
            ParticleShapes.ring(habciak.level(), ParticleTypes.CLOUD, habciak.position().add(0.0D, 0.1D, 0.0D), 0.5D, 5, 0.1D, 0.02D);
        if (pose == Habciak.HabciakPose.WALL_CLINGING && poseTicks >= 0.0F && WAFxTriggers.once(habciak, "cling", WAFxTriggers.poseStamp(context, poseTicks)))
            renderGripDust(habciak);
        if (pose == Habciak.HabciakPose.DASHING_LEFT || pose == Habciak.HabciakPose.DASHING_RIGHT || pose == Habciak.HabciakPose.DASHING_FORWARD || pose == Habciak.HabciakPose.WALL_LEAPING && poseTicks < Habciak.WALL_LEAP_LANDING) {
            Vec3 feet = habciak.position();
            WAFxTriggers.sampleRibbon(habciak, "habciak_dash", 12, 8.0F, MOVE_TRAIL, feet.add(0.0D, 0.3D, 0.0D), feet.add(0.0D, habciak.getBbHeight() * 0.9D, 0.0D));
        }
    }

    private static void renderGripDust(Habciak habciak) {
        Vec3 outward = Vec3.directionFromRotation(0.0F, habciak.getYRot());
        Vec3 hand = habciak.position().add(0.0D, habciak.getBbHeight() + 0.2D, 0.0D);
        BlockState wall = habciak.level().getBlockState(BlockPos.containing(hand.subtract(outward.scale(0.7D))));
        if (!wall.isAir())
            ParticleShapes.burst(habciak.level(), habciak.getRandom(), new BlockParticleOption(ParticleTypes.BLOCK, wall), hand.subtract(outward.scale(0.2D)), 12, 0.1D);
    }

    private static class AttackState {
        boolean guarding;
        ParticleEntity rain;
        Vec3 stepStart;
        Vec3 impactCenter;
        float impactTime;
        FxEffects.ShockwaveStyle impactStyle;

        void startImpact(FxEffects.ShockwaveStyle style, Vec3 center, float time) {
            this.impactStyle = style;
            this.impactCenter = center;
            this.impactTime = time;
        }
    }
}