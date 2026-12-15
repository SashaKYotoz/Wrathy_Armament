package net.sashakyotoz.wrathy_armament.client.fx.boss;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.fx.FxColor;
import net.sashakyotoz.anitexlib.api.client.fx.FxContext;
import net.sashakyotoz.anitexlib.api.client.fx.FxDraw;
import net.sashakyotoz.anitexlib.api.client.fx.FxEffects;
import net.sashakyotoz.anitexlib.api.client.fx.trail.EntityTrails;
import net.sashakyotoz.anitexlib.api.client.fx.trail.SwingArc;
import net.sashakyotoz.anitexlib.api.client.fx.trail.SwingArcs;
import net.sashakyotoz.anitexlib.api.client.fx.trail.TrailStyle;
import net.sashakyotoz.wrathy_armament.Config;
import net.sashakyotoz.wrathy_armament.client.fx.WAFxShapes;
import net.sashakyotoz.wrathy_armament.client.fx.WAFxTriggers;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.LichKing;
import net.sashakyotoz.wrathy_armament.common.entities.technical.ParticleEntity;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegistries;

import java.util.Map;
import java.util.WeakHashMap;

public class LichKingFx {
    public static final int LK_PRIMARY = 0x30E8F8;
    public static final int LK_FROST = 0x58C8F8;
    public static final int LK_SHADE = 0x1890B8;
    public static final int LK_DEFILE = 0x8FBF3F;
    public static final int LK_DEFILE_SHADE = 0x3F5F1F;

    public static final float DEFILE_HIT_TICK = 20.0F;
    public static final float DEFILE_RADIUS = 5.0F;
    public static final float BREEZE_PERIOD = 20.0F;
    public static final float BREEZE_RADIUS = 5.0F;
    public static final float REAPER_CAST_TICKS = 60.0F;
    public static final double REAPER_ORB_ABOVE_HEAD = 0.6D;
    public static final float FURY_PERIOD = 20.0F;
    public static final float FURY_PULL_HALF_EXTENT = 32.0F;
    public static final float FURY_PULL_SHRINK_TICKS = 10.0F;
    public static final float FURY_DOME_RADIUS = 2.2F;
    public static final float FURY_DOME_APPEAR_TICKS = 6.0F;
    public static final float RAIN_HALF_SIDE = 5.0F;
    public static final double RAIN_DAMAGE_BELOW = 1.0D;
    public static final double RAIN_JUMP_DISTANCE_SQR = 4.0D;
    public static final float RAIN_FLASH_TICKS = 6.0F;
    public static final float SUMMON_SPAWN_TICK = 30.0F;
    public static final float SUMMON_FADE_TICKS = 10.0F;
    public static final float SUMMON_PILLAR_TICKS = 10.0F;

    private static final FxEffects.TelegraphStyle DEFILE = FxEffects.TelegraphStyle.of(LK_DEFILE, LK_DEFILE_SHADE, DEFILE_RADIUS);
    private static final FxEffects.ShockwaveStyle DEFILE_IMPACT = FxEffects.ShockwaveStyle.of(DEFILE_RADIUS, LK_DEFILE);
    private static final FxEffects.TelegraphStyle BREEZE = FxEffects.TelegraphStyle.of(LK_FROST, LK_SHADE, BREEZE_RADIUS);
    private static final FxEffects.RingTrainStyle BREEZE_RINGS = new FxEffects.RingTrainStyle(LK_FROST, FxEffects.WHITE, LK_SHADE, new int[]{20, 40, 60, 80}, 0.5D, 0.45D, BREEZE_RADIUS);
    private static final FxEffects.ChargeOrbStyle REAPER_CHARGE = FxEffects.ChargeOrbStyle.orb(LK_PRIMARY, 0.2F, 0.5F, 0.3F, 0.55F, 0.4F)
            .withRays(LK_FROST, 3, 7.0F, 0.4F, 0.9F, 0.3F, 0.5F, 0.02F);
    private static final FxEffects.ShieldStyle FURY_SHIELD = new FxEffects.ShieldStyle(LK_FROST, LK_SHADE);

    private static final Map<ParticleEntity, RainState> RAIN_STATES = new WeakHashMap<>();
    private static final FxEffects.SummoningCircleStyle SUMMON_CIRCLE = new FxEffects.SummoningCircleStyle(LK_PRIMARY, LK_SHADE, LK_FROST, 0.9F, 6, 8, 0.03F);
    private static final FxEffects.PillarStyle SUMMON_PILLAR = new FxEffects.PillarStyle(LK_FROST, LK_SHADE, 3.0F, 0.3F, 0.7F);
    private static final SwingArc MELEE_ARC = SwingArcs.HORIZONTAL.withPivot(0.0F, 1.9F, 0.2F).withRadii(1.0F, 3.2F);
    private static final TrailStyle MELEE_TRAIL = TrailStyle.tint(LK_FROST);

    public static void render(FxContext context, LichKing lich) {
        float poseTicks = lich.clientPoseTicks(context.partialTick());
        if (Config.fxBossDecoration.get())
            renderDecoration(context, lich, poseTicks);
        if (!Config.fxBossTelegraphs.get())
            return;
        Vec3 feet = new Vec3(0.0D, 0.02D, 0.0D);
        switch (lich.getKingPose()) {
            case DEFILE -> {
                if (poseTicks < 0.0F)
                    return;
                if (poseTicks < DEFILE_HIT_TICK)
                    FxEffects.areaTelegraph(context.consumer(), context.pose(), feet, poseTicks / DEFILE_HIT_TICK, context.time(), DEFILE);
                else
                    FxEffects.shockwave(context.consumer(), context.pose(), feet, poseTicks - DEFILE_HIT_TICK, DEFILE_IMPACT);
            }
            case WINTER_BREEZE -> {
                if (poseTicks < 0.0F)
                    return;
                FxEffects.landingTelegraph(context.consumer(), context.pose(), feet, (poseTicks % BREEZE_PERIOD) / BREEZE_PERIOD, context.time(), BREEZE);
                FxEffects.ringTrain(context.consumer(), context.pose(), feet, poseTicks, BREEZE_RINGS);
            }
            case SOUL_REAPER -> {
                if (poseTicks < 0.0F || poseTicks >= REAPER_CAST_TICKS)
                    return;
                Vec3 orb = new Vec3(0.0D, lich.getBbHeight() + REAPER_ORB_ABOVE_HEAD, 0.0D);
                FxEffects.chargeOrb(context.consumer(), context.pose(), orb, poseTicks / REAPER_CAST_TICKS, context.time(), lich.getId(), REAPER_CHARGE);
            }
            case FROSTMOURNE_FURY -> {
                float appear = poseTicks < 0.0F ? 1.0F : Mth.clamp(poseTicks / FURY_DOME_APPEAR_TICKS, 0.0F, 1.0F);
                FxEffects.shieldDome(context.consumer(), context.pose(), feet, FURY_DOME_RADIUS, appear, context.time(), context.eye(), FURY_SHIELD);
                if (poseTicks >= FURY_PERIOD) {
                    float sincePulse = poseTicks % FURY_PERIOD;
                    if (sincePulse < FURY_PULL_SHRINK_TICKS) {
                        float halfExtent = FURY_PULL_HALF_EXTENT + lich.getBbWidth() * 0.5F;
                        float fade = 1.0F - sincePulse / FURY_PULL_SHRINK_TICKS;
                        float size = Mth.lerp(sincePulse / FURY_PULL_SHRINK_TICKS, halfExtent, FURY_DOME_RADIUS);
                        WAFxShapes.squareBand(context.consumer(), context.pose(), feet, size, 0.6F, FxColor.argb(LK_SHADE, 0.0F), FxColor.argb(LK_FROST, 0.7F * fade));
                    }
                }
            }
            default -> {
            }
        }
    }

    private static void renderDecoration(FxContext context, LichKing lich, float poseTicks) {
        if (WAFxTriggers.risingEdge(lich, "melee", lich.isAttacking()))
            EntityTrails.play(lich, MELEE_ARC, MELEE_TRAIL);
        if (lich.getKingPose() != LichKing.KingPose.RISE_THE_DEAD || poseTicks < 0.0F)
            return;
        float alpha = poseTicks < SUMMON_SPAWN_TICK
                ? Math.min(1.0F, poseTicks / SUMMON_FADE_TICKS)
                : 1.0F - (poseTicks - SUMMON_SPAWN_TICK) / SUMMON_FADE_TICKS;
        for (int i = 1; i <= 3; i++) {
            Vec3 point = new Vec3(lich.getXVector(i, lich.getYRot()), 0.03D, lich.getZVector(i, lich.getYRot()));
            if (alpha > 0.0F)
                FxEffects.summoningCircle(context.consumer(), context.pose(), point, alpha, context.time(), SUMMON_CIRCLE);
            float pillar = poseTicks - SUMMON_SPAWN_TICK;
            if (pillar >= 0.0F && pillar < SUMMON_PILLAR_TICKS)
                FxEffects.pillarFlash(context.consumer(), context.pose(), point, pillar / SUMMON_PILLAR_TICKS, SUMMON_PILLAR);
        }
    }

    public static void renderDefileCloud(FxContext context, AreaEffectCloud cloud) {
        if (!Config.fxBossTelegraphs.get() || cloud.getParticle().getType() != WrathyArmamentMiscRegistries.FROST_SOUL_RAY.get())
            return;
        Vec3 center = new Vec3(0.0D, 0.03D, 0.0D);
        if (cloud.isWaiting()) {
            FxEffects.areaTelegraph(context.consumer(), context.pose(), center, 1.0F, context.time(), new FxEffects.TelegraphStyle(LK_FROST, LK_SHADE, cloud.getRadius()));
        } else {
            float r = cloud.getRadius();
            FxDraw.flatRing(context.consumer(), context.pose(), center, Math.max(0.0F, r - 0.2F), r, 64, FxColor.argb(LK_SHADE, 0.2F), FxColor.argb(LK_FROST, 0.35F), context.time() * 0.02F);
        }
    }

    public static void renderSoulRain(FxContext context, ParticleEntity rain) {
        if (!Config.fxBossTelegraphs.get() || !ParticleEntity.LICH_RAIN.equals(rain.getParticleType()))
            return;
        Vec3 position = rain.position();
        RainState state = RAIN_STATES.computeIfAbsent(rain, key -> new RainState(position));
        if (state.lastPosition.distanceToSqr(position) > RAIN_JUMP_DISTANCE_SQR) {
            state.lastPosition = position;
            state.flashTime = context.time();
        }
        Vec3 center = context.local(position.subtract(0.0D, RAIN_DAMAGE_BELOW, 0.0D)).add(0.0D, 0.03D, 0.0D);
        float sinceFlash = context.time() - state.flashTime;
        float flash = state.flashTime >= 0.0F && sinceFlash < RAIN_FLASH_TICKS ? 1.0F - sinceFlash / RAIN_FLASH_TICKS : 0.0F;
        WAFxShapes.squareBand(context.consumer(), context.pose(), center, RAIN_HALF_SIDE, 0.3F, FxColor.argb(LK_SHADE, 0.6F), FxColor.argb(LK_FROST, 0.85F));
        WAFxShapes.squareFill(context.consumer(), context.pose(), center, RAIN_HALF_SIDE, FxColor.argb(LK_FROST, 0.08F + 0.35F * flash), FxColor.argb(LK_SHADE, 0.05F + 0.2F * flash));
    }

    private static class RainState {
        Vec3 lastPosition;
        float flashTime = -1.0F;

        RainState(Vec3 lastPosition) {
            this.lastPosition = lastPosition;
        }
    }
}