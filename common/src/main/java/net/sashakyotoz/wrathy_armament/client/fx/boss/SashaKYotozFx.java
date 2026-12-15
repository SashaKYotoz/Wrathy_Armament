package net.sashakyotoz.wrathy_armament.client.fx.boss;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.fx.FxColor;
import net.sashakyotoz.anitexlib.api.client.fx.FxContext;
import net.sashakyotoz.anitexlib.api.client.fx.FxDraw;
import net.sashakyotoz.anitexlib.api.client.fx.FxEffects;
import net.sashakyotoz.anitexlib.api.client.fx.trail.EntityTrails;
import net.sashakyotoz.anitexlib.api.client.fx.trail.SwingArc;
import net.sashakyotoz.anitexlib.api.client.fx.trail.SwingArcs;
import net.sashakyotoz.anitexlib.api.client.fx.trail.TrailStyle;
import net.sashakyotoz.anitexlib.api.client.particle.options.GroundFlashParticleOption;
import net.sashakyotoz.wrathy_armament.Config;
import net.sashakyotoz.wrathy_armament.client.fx.WAFxShapes;
import net.sashakyotoz.wrathy_armament.client.fx.WAFxTriggers;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.SashaKYotoz;

import java.util.List;

public class SashaKYotozFx {
    public static final int SK_PRIMARY = 0x405088;
    public static final int SK_SHADE = 0x182038;
    public static final int SK_HIGHLIGHT = 0x58C8F8;

    public static final float SHOCK_HIT_TICK = 30.0F;
    public static final float SHOCK_RADIUS = 7.0F;
    public static final float RAY_HIT_TICK = 10.0F;
    public static final double RAY_HALF_SIDE = 4.0D;
    public static final double RAY_ORB_FORWARD = 0.6D;
    public static final float RAY_EDGE_RADIUS = 0.05F;
    public static final float SCYTHE_HIT_TICK = 20.0F;
    public static final double SCYTHE_FLASH_FORWARD = 2.0D;
    public static final float DEATH_START = -10.0F;
    public static final float DEATH_TICKS = 29.0F;

    private static final SwingArc CIRCLE_ARC = SwingArcs.CIRCULAR.withRadii(1.0F, 3.5F);
    private static final SwingArc SCYTHE_ARC = SwingArcs.HORIZONTAL.withRadii(1.0F, 4.0F);
    private static final TrailStyle BOSS_TRAIL = TrailStyle.tint(SK_HIGHLIGHT);
    private static final FxEffects.DeathRaysStyle DEATH_RAYS = FxEffects.DeathRaysStyle.of(SK_HIGHLIGHT, 0.6F);
    private static final FxEffects.TelegraphStyle SHOCK = FxEffects.TelegraphStyle.of(SK_HIGHLIGHT, SK_PRIMARY, SHOCK_RADIUS);
    private static final FxEffects.ShockwaveStyle SHOCK_IMPACT = FxEffects.ShockwaveStyle.of(SHOCK_RADIUS, SK_HIGHLIGHT);
    private static final FxEffects.ChargeOrbStyle RAY_CHARGE = FxEffects.ChargeOrbStyle.orb(SK_HIGHLIGHT, 0.12F, 0.3F, 0.3F, 0.6F, 0.6F)
            .withRays(SK_PRIMARY, 3, 6.0F, 0.3F, 0.6F, 0.3F, 0.5F, 0.04F);

    public static void render(FxContext context, SashaKYotoz boss) {
        float poseTicks = boss.clientPoseTicks(context.partialTick());
        if (Config.fxBossDecoration.get())
            renderDecoration(context, boss, poseTicks);
        if (!Config.fxBossTelegraphs.get() || poseTicks < 0.0F)
            return;
        switch (boss.getSashaKYotozPhase()) {
            case MELEE_CIRCLE_ATTACKING -> {
                Vec3 feet = new Vec3(0.0D, 0.02D, 0.0D);
                if (poseTicks < SHOCK_HIT_TICK)
                    FxEffects.areaTelegraph(context.consumer(), context.pose(), feet, poseTicks / SHOCK_HIT_TICK, context.time(), SHOCK);
                else
                    FxEffects.shockwave(context.consumer(), context.pose(), feet, poseTicks - SHOCK_HIT_TICK, SHOCK_IMPACT);
            }
            case RANGED_ATTACKING -> {
                if (poseTicks < RAY_HIT_TICK)
                    renderRayCorridor(context, boss, poseTicks / RAY_HIT_TICK);
            }
            default -> {
            }
        }
    }

    private static void renderDecoration(FxContext context, SashaKYotoz boss, float poseTicks) {
        if (boss.isDeadOrDying()) {
            float progress = Math.min(1.0F, (boss.deathTime + context.partialTick() - DEATH_START) / DEATH_TICKS);
            if (progress > 0.0F)
                FxEffects.deathRays(context.consumer(), context.pose(), new Vec3(0.0D, boss.getBbHeight() * 0.55D, 0.0D), progress, boss.getId(), context.time(), DEATH_RAYS);
            return;
        }
        if (poseTicks < 0.0F)
            return;
        long stamp = WAFxTriggers.poseStamp(context, poseTicks);
        switch (boss.getSashaKYotozPhase()) {
            case MELEE_CIRCLE_ATTACKING -> {
                if (poseTicks >= SHOCK_HIT_TICK - CIRCLE_ARC.durationTicks() && WAFxTriggers.once(boss, "circle", stamp))
                    EntityTrails.play(boss, CIRCLE_ARC, BOSS_TRAIL);
            }
            case MELEE_SCYTHE_ATTACKING -> {
                if (poseTicks >= SCYTHE_HIT_TICK - SCYTHE_ARC.durationTicks() && WAFxTriggers.once(boss, "scythe", stamp))
                    EntityTrails.play(boss, SCYTHE_ARC, BOSS_TRAIL);
                if (poseTicks >= SCYTHE_HIT_TICK && WAFxTriggers.once(boss, "scythe_flash", stamp)) {
                    Vec3 front = boss.position().add(boss.getXVector(SCYTHE_FLASH_FORWARD, boss.getYRot()), 0.05D, boss.getZVector(SCYTHE_FLASH_FORWARD, boss.getYRot()));
                    boss.level().addParticle(GroundFlashParticleOption.of(SK_HIGHLIGHT, 3.0F, 16), front.x, front.y, front.z, 0.0D, 0.0D, 0.0D);
                }
            }
            default -> {
            }
        }
    }

    private static void renderRayCorridor(FxContext context, SashaKYotoz boss, float charge) {
        float partialTick = context.partialTick();
        Vec3 orb = context.local(boss.getEyePosition(partialTick)).add(boss.getViewVector(partialTick).scale(RAY_ORB_FORWARD));
        FxEffects.chargeOrb(context.consumer(), context.pose(), orb, charge, context.time(), boss.getId(), RAY_CHARGE);
        List<BlockPos> steps = boss.rayAttackPositions();
        if (steps.isEmpty())
            return;
        Vec3 first = Vec3.atLowerCornerOf(steps.get(0));
        Vec3 last = Vec3.atLowerCornerOf(steps.get(steps.size() - 1));
        Vec3 horizontal = new Vec3(last.x - first.x, 0.0D, last.z - first.z);
        if (horizontal.lengthSqr() < 1.0E-4D) {
            Vec3 view = boss.getViewVector(1.0F);
            horizontal = new Vec3(view.x, 0.0D, view.z);
        }
        if (horizontal.lengthSqr() < 1.0E-4D) {
            WAFxShapes.squareBand(context.consumer(), context.pose(), context.local(first), (float) RAY_HALF_SIDE, 0.3F, FxColor.argb(SK_PRIMARY, 0.4F * charge), FxColor.argb(SK_HIGHLIGHT, 0.8F * charge));
            return;
        }
        Vec3 direction = horizontal.normalize();
        double extent = RAY_HALF_SIDE * (Math.abs(direction.x) + Math.abs(direction.z));
        Vec3 side = new Vec3(-direction.z, 0.0D, direction.x).scale(extent);
        Vec3 start = context.local(first.subtract(direction.scale(extent)));
        Vec3 end = context.local(last.add(direction.scale(extent)));
        int fillNear = FxColor.argb(SK_HIGHLIGHT, 0.08F + 0.22F * charge);
        int fillFar = FxColor.argb(SK_PRIMARY, 0.05F + 0.15F * charge);
        FxDraw.quad(context.consumer(), context.pose(), start.add(side), start.subtract(side), end.subtract(side), end.add(side), fillNear, fillNear, fillFar, fillFar);
        int edge = FxColor.argb(SK_HIGHLIGHT, 0.85F * charge);
        int edgeFade = FxColor.argb(SK_PRIMARY, 0.5F * charge);
        FxDraw.beam(context.consumer(), context.pose(), start.add(side), end.add(side), RAY_EDGE_RADIUS, edge, edgeFade);
        FxDraw.beam(context.consumer(), context.pose(), start.subtract(side), end.subtract(side), RAY_EDGE_RADIUS, edge, edgeFade);
    }
}
