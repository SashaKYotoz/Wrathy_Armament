package net.sashakyotoz.wrathy_armament.client.fx.boss;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.fx.FxContext;
import net.sashakyotoz.anitexlib.api.client.fx.FxEffects;
import net.sashakyotoz.anitexlib.api.client.fx.trail.EntityTrails;
import net.sashakyotoz.anitexlib.api.client.fx.trail.SwingArcs;
import net.sashakyotoz.anitexlib.api.client.fx.trail.TrailStyle;
import net.sashakyotoz.anitexlib.api.common.particle.ParticleShapes;
import net.sashakyotoz.wrathy_armament.Config;
import net.sashakyotoz.wrathy_armament.client.fx.WAFxTriggers;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.Habciak;

import java.util.Map;
import java.util.WeakHashMap;

public class HabciakFx {
    public static final int HB_PRIMARY = 0xF0F0F0;
    public static final int HB_ACCENT = 0x993333;
    public static final int HB_SHADE = 0x4C1A1A;

    public static final float SPLASH_HIT_TICK = 40.0F;
    public static final float SPLASH_RADIUS = 7.0F;
    public static final float MIRROR_HIT_TICK = 50.0F;
    public static final float MIRROR_RADIUS = 9.0F;
    public static final float IMPACT_TICKS = 12.0F;
    public static final float HIT_TICK_TOLERANCE = 2.0F;
    public static final int SPLASH_CLOUD_COUNT = 48;

    private static final FxEffects.TelegraphStyle SPLASH = FxEffects.TelegraphStyle.of(HB_PRIMARY, HB_ACCENT, SPLASH_RADIUS);
    private static final FxEffects.ShockwaveStyle SPLASH_IMPACT = FxEffects.ShockwaveStyle.of(SPLASH_RADIUS, HB_PRIMARY);
    private static final FxEffects.TelegraphStyle MIRROR = FxEffects.TelegraphStyle.of(HB_ACCENT, HB_SHADE, MIRROR_RADIUS);
    private static final FxEffects.ShockwaveStyle MIRROR_IMPACT = FxEffects.ShockwaveStyle.of(MIRROR_RADIUS, HB_ACCENT);

    private static final FxEffects.SummoningCircleStyle MIRROR_CIRCLE = new FxEffects.SummoningCircleStyle(HB_PRIMARY, HB_ACCENT, FxEffects.WHITE, 1.6F, 8, 12, 0.04F);
    private static final TrailStyle MOVE_TRAIL = TrailStyle.tint(HB_PRIMARY);
    private static final Map<Habciak, AttackState> STATES = new WeakHashMap<>();

    public static void render(FxContext context, Habciak habciak) {
        boolean telegraphs = Config.fxBossTelegraphs.get();
        boolean decoration = Config.fxBossDecoration.get();
        if (!telegraphs && !decoration)
            return;
        AttackState state = STATES.computeIfAbsent(habciak, key -> new AttackState());
        float poseTicks = habciak.clientPoseTicks(context.partialTick());
        Habciak.HabciakPose pose = habciak.getHabciakPose();
        if (pose != state.pose) {
            if (state.pose != null && state.lastPoseTicks >= state.hitTick - HIT_TICK_TOLERANCE && state.lastCenter != null) {
                state.impactStyle = state.pose == Habciak.HabciakPose.SPLASH ? SPLASH_IMPACT : MIRROR_IMPACT;
                state.impactCenter = state.lastCenter;
                state.impactTime = context.time();
                if (decoration && state.pose == Habciak.HabciakPose.SPLASH)
                    ParticleShapes.ring(habciak.level(), ParticleTypes.CLOUD, state.lastCenter.add(0.0D, 0.1D, 0.0D), SPLASH_RADIUS, SPLASH_CLOUD_COUNT, 0.15D, 0.05D);
            }
            state.pose = pose == Habciak.HabciakPose.SPLASH || pose == Habciak.HabciakPose.MIRROR_CASTING ? pose : null;
            state.hitTick = pose == Habciak.HabciakPose.SPLASH ? SPLASH_HIT_TICK : MIRROR_HIT_TICK;
            state.lastPoseTicks = -1.0F;
            state.lastCenter = null;
        }
        if (state.pose != null && poseTicks >= 0.0F) {
            Vec3 world = state.pose == Habciak.HabciakPose.SPLASH ? groundBelow(habciak, context.partialTick()) : habciak.getPosition(context.partialTick());
            if (world != null) {
                Vec3 center = context.local(world).add(0.0D, 0.02D, 0.0D);
                float progress = Math.min(1.0F, poseTicks / state.hitTick);
                if (state.pose == Habciak.HabciakPose.SPLASH) {
                    if (telegraphs)
                        FxEffects.landingTelegraph(context.consumer(), context.pose(), center, progress, context.time(), SPLASH);
                } else {
                    if (decoration)
                        FxEffects.summoningCircle(context.consumer(), context.pose(), center.add(0.0D, 0.01D, 0.0D), Math.min(1.0F, poseTicks / 10.0F), context.time(), MIRROR_CIRCLE);
                    if (telegraphs)
                        FxEffects.areaTelegraph(context.consumer(), context.pose(), center, progress, context.time(), MIRROR);
                }
            }
            state.lastPoseTicks = poseTicks;
            state.lastCenter = world;
        }
        if (state.impactCenter != null) {
            float age = context.time() - state.impactTime;
            if (age >= 0.0F && age < IMPACT_TICKS) {
                if (telegraphs)
                    FxEffects.shockwave(context.consumer(), context.pose(), context.local(state.impactCenter).add(0.0D, 0.02D, 0.0D), age, state.impactStyle);
            } else {
                state.impactCenter = null;
            }
        }
        if (decoration)
            renderMovement(context, habciak, pose, poseTicks);
    }

    private static void renderMovement(FxContext context, Habciak habciak, Habciak.HabciakPose pose, float poseTicks) {
        if (pose == Habciak.HabciakPose.BACKFLIPPING && poseTicks >= 0.0F && WAFxTriggers.once(habciak, "backflip", WAFxTriggers.poseStamp(context, poseTicks)))
            EntityTrails.play(habciak, SwingArcs.SOMERSAULT, MOVE_TRAIL);
        if (pose == Habciak.HabciakPose.BYPASSING) {
            Vec3 feet = habciak.position();
            WAFxTriggers.sampleRibbon(habciak, "habciak_bypass", 12, 10.0F, MOVE_TRAIL, feet.add(0.0D, 0.3D, 0.0D), feet.add(0.0D, habciak.getBbHeight(), 0.0D));
        }
    }

    private static Vec3 groundBelow(Habciak habciak, float partialTick) {
        Vec3 position = habciak.getPosition(partialTick);
        BlockHitResult hit = habciak.level().clip(new ClipContext(position.add(0.0D, 0.1D, 0.0D), position.subtract(0.0D, SPLASH_RADIUS, 0.0D), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, habciak));
        return hit.getType() == HitResult.Type.BLOCK ? hit.getLocation() : null;
    }

    private static class AttackState {
        Habciak.HabciakPose pose;
        float hitTick;
        float lastPoseTicks = -1.0F;
        Vec3 lastCenter;
        Vec3 impactCenter;
        float impactTime;
        FxEffects.ShockwaveStyle impactStyle;
    }
}
