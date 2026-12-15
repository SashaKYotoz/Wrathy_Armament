package net.sashakyotoz.wrathy_armament.client.fx.boss;

import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.fx.FxColor;
import net.sashakyotoz.anitexlib.api.client.fx.FxContext;
import net.sashakyotoz.anitexlib.api.client.fx.FxDraw;
import net.sashakyotoz.anitexlib.api.client.fx.FxEffects;
import net.sashakyotoz.anitexlib.api.client.particle.options.GroundFlashParticleOption;
import net.sashakyotoz.anitexlib.api.common.utils.MathUtils;
import net.sashakyotoz.wrathy_armament.Config;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.MoonLord;
import net.sashakyotoz.wrathy_armament.common.entities.technical.HarmfulProjectileEntity;

import java.util.Map;
import java.util.WeakHashMap;

public class MoonLordFx {
    public static final int ML_PRIMARY = 0xA0E8D0;
    public static final int ML_SHADE = 0x78B098;
    public static final int ML_HIGHLIGHT = 0xE0E0E0;
    public static final int ML_BEAM = 0x98F8F0;

    public static final double LASER_RANGE = 32.0D;
    public static final double LASER_ORIGIN_ABOVE_EYE = 1.0D;
    public static final float LASER_DAMAGE_PERIOD = 5.0F;
    public static final float LASER_FLARE_TICKS = 20.0F;
    public static final float VOLLEY_DELAY = 14.0F;
    public static final double VOLLEY_ORIGIN_BELOW_EYE = 0.1D;
    public static final float EYE_BLADE_REACH = 5.0F;
    public static final double EYE_BLADE_GROUND_SCAN = 16.0D;
    public static final String EYE_BLADE_TYPE = "vertical_circle";
    public static final double CAMERA_GAP_RADIUS = 1.5D;
    public static final double CAMERA_GAP_HALF_LENGTH = 2.0D;
    public static final float SPHERE_CORE_RADIUS = 0.22F;
    public static final float SPHERE_BODY_RADIUS = 0.42F;
    public static final float SPHERE_HALO_RADIUS = 0.65F;
    public static final int SPHERE_AFTERIMAGES = 3;
    public static final double SPHERE_AFTERIMAGE_SPACING = 1.6D;
    public static final double TELEPORT_MIN_JUMP_SQR = 64.0D;
    public static final float TELEPORT_PILLAR_TICKS = 10.0F;
    public static final float TELEPORT_FLASH_SIZE = 4.0F;
    public static final int TELEPORT_FLASH_LIFETIME = 20;

    private static final FxEffects.LayeredBeamStyle LASER = new FxEffects.LayeredBeamStyle(FxEffects.WHITE, ML_BEAM, ML_SHADE, 0.6F);
    private static final FxEffects.ShockwaveStyle LASER_IMPACT = new FxEffects.ShockwaveStyle(ML_BEAM, FxEffects.WHITE, 0.2F, 1.5F, LASER_DAMAGE_PERIOD, 0.5F, 0.15F, 0.8F, 0.8F, true, 24);
    private static final FxEffects.ChargeOrbStyle EYE_CHARGE = FxEffects.ChargeOrbStyle.orb(ML_PRIMARY, 0.3F, 0.6F, 0.25F, 0.55F, 0.4F)
            .withRays(ML_HIGHLIGHT, 2, 6.0F, 0.5F, 1.0F, 0.3F, 0.5F, 0.02F);
    private static final FxEffects.TelegraphStyle EYE_BLADE_TELEGRAPH = FxEffects.TelegraphStyle.of(ML_PRIMARY, ML_SHADE, EYE_BLADE_REACH);

    private static final Map<HarmfulProjectileEntity, Double> EYE_BLADE_START_HEIGHTS = new WeakHashMap<>();
    private static final Map<MoonLord, TeleportState> TELEPORTS = new WeakHashMap<>();
    private static final FxEffects.PillarStyle TELEPORT_PILLAR = new FxEffects.PillarStyle(ML_PRIMARY, ML_SHADE, 10.0F, 1.2F, 0.7F);
    private static final FxEffects.ShockwaveStyle TELEPORT_RING = FxEffects.ShockwaveStyle.expandingRing(6.0F, ML_PRIMARY);

    public static void render(FxContext context, MoonLord lord) {
        float poseTicks = lord.clientPoseTicks(context.partialTick());
        if (Config.fxBossTelegraphs.get()) {
            switch (lord.getLordPose()) {
                case LASERING -> renderLaser(context, lord, poseTicks);
                case SHOOTING -> renderVolleyCharge(context, lord, poseTicks);
            }
        }
        if (Config.fxBossDecoration.get())
            renderTeleport(context, lord);
    }

    private static void renderTeleport(FxContext context, MoonLord lord) {
        TeleportState state = TELEPORTS.computeIfAbsent(lord, key -> new TeleportState(lord.position()));
        Vec3 position = lord.position();
        if (state.lastPosition.distanceToSqr(position) > TELEPORT_MIN_JUMP_SQR && lord.getLordPose() == MoonLord.LordPose.TELEPORTING) {
            state.arrival = position;
            state.arrivalTime = context.time();
            lord.level().addParticle(GroundFlashParticleOption.of(ML_PRIMARY, TELEPORT_FLASH_SIZE, TELEPORT_FLASH_LIFETIME), state.lastPosition.x, state.lastPosition.y + 0.05D, state.lastPosition.z, 0.0D, 0.0D, 0.0D);
            lord.level().addParticle(GroundFlashParticleOption.of(ML_PRIMARY, TELEPORT_FLASH_SIZE, TELEPORT_FLASH_LIFETIME), position.x, position.y + 0.05D, position.z, 0.0D, 0.0D, 0.0D);
        }
        state.lastPosition = position;
        if (state.arrival == null)
            return;
        float age = context.time() - state.arrivalTime;
        if (age < 0.0F || age >= TELEPORT_RING.durationTicks()) {
            state.arrival = null;
            return;
        }
        Vec3 base = context.local(state.arrival);
        if (age < TELEPORT_PILLAR_TICKS)
            FxEffects.pillarFlash(context.consumer(), context.pose(), base, age / TELEPORT_PILLAR_TICKS, TELEPORT_PILLAR);
        FxEffects.shockwave(context.consumer(), context.pose(), base.add(0.0D, 0.03D, 0.0D), age, TELEPORT_RING);
    }

    private static class TeleportState {
        Vec3 lastPosition;
        Vec3 arrival;
        float arrivalTime;

        TeleportState(Vec3 lastPosition) {
            this.lastPosition = lastPosition;
        }
    }

    private static void renderLaser(FxContext context, MoonLord lord, float poseTicks) {
        float partialTick = context.partialTick();
        Vec3 start = lord.getEyePosition(partialTick).add(0.0D, LASER_ORIGIN_ABOVE_EYE, 0.0D);
        Vec3 look = lord.getViewVector(partialTick);
        BlockHitResult hit = lord.level().clip(new ClipContext(start, start.add(look.scale(LASER_RANGE)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, lord));
        Vec3 localStart = context.local(start);
        Vec3 localEnd = context.local(hit.getLocation());
        float pulse = MathUtils.pulse(context.time(), 1.7F, 0.8F, 1.0F);
        Vec3 axis = localEnd.subtract(localStart);
        double length = axis.length();
        if (length > 1.0E-3D) {
            Vec3 direction = axis.scale(1.0D / length);
            Vec3 eye = context.eye();
            double along = Mth.clamp(eye.subtract(localStart).dot(direction), 0.0D, length);
            double offLine = eye.distanceTo(localStart.add(direction.scale(along)));
            if (offLine < CAMERA_GAP_RADIUS) {
                double gapStart = along - CAMERA_GAP_HALF_LENGTH;
                double gapEnd = along + CAMERA_GAP_HALF_LENGTH;
                if (gapStart > 0.0D)
                    laserSegment(context, localStart, localStart.add(direction.scale(gapStart)), pulse);
                if (gapEnd < length)
                    laserSegment(context, localStart.add(direction.scale(gapEnd)), localEnd, pulse);
            } else {
                laserSegment(context, localStart, localEnd, pulse);
            }
        }
        if (context.eye().distanceTo(localEnd) > CAMERA_GAP_HALF_LENGTH) {
            FxDraw.sphere(context.consumer(), context.pose(), localEnd, 0.45F * LASER.widthScale() * pulse, 8, 12, FxColor.argb(LASER.corona(), 0.5F), context.time(), false);
            FxDraw.rays(context.consumer(), context.pose(), localEnd, 8, 1.4F * LASER.widthScale(), 1.0F, FxColor.argb(LASER.corona(), 0.6F), lord.getId(), 0.0F);
        }
        if (poseTicks >= 0.0F && poseTicks < LASER_FLARE_TICKS) {
            FxEffects.chargeOrb(context.consumer(), context.pose(), localStart, 1.0F - poseTicks / LASER_FLARE_TICKS, context.time(), lord.getId(), EYE_CHARGE);
        }
        if (hit.getType() == HitResult.Type.BLOCK && hit.getDirection() == Direction.UP) {
            FxEffects.shockwave(context.consumer(), context.pose(), localEnd.add(0.0D, 0.02D, 0.0D), context.time() % LASER_DAMAGE_PERIOD, LASER_IMPACT);
        }
    }

    private static void laserSegment(FxContext context, Vec3 from, Vec3 to, float pulse) {
        float w = LASER.widthScale();
        FxDraw.beam(context.consumer(), context.pose(), from, to, 0.09F * w * pulse, FxColor.argb(LASER.core(), 0.95F), FxColor.argb(LASER.corona(), 0.9F));
        FxDraw.beam(context.consumer(), context.pose(), from, to, 0.28F * w * pulse, FxColor.argb(LASER.corona(), 0.55F), FxColor.argb(LASER.shade(), 0.5F));
        FxDraw.beam(context.consumer(), context.pose(), from, to, 0.6F * w * pulse, FxColor.argb(LASER.shade(), 0.22F), FxColor.argb(LASER.shade(), 0.15F));
    }

    private static void renderVolleyCharge(FxContext context, MoonLord lord, float poseTicks) {
        if (poseTicks < 0.0F || poseTicks >= VOLLEY_DELAY * 2.0F)
            return;
        float charge = (poseTicks % VOLLEY_DELAY) / VOLLEY_DELAY;
        Vec3 origin = new Vec3(0.0D, lord.getEyeHeight() - VOLLEY_ORIGIN_BELOW_EYE, 0.0D);
        FxEffects.chargeOrb(context.consumer(), context.pose(), origin, charge, context.time(), lord.getId(), EYE_CHARGE);
    }

    public static void renderEyeBlade(FxContext context, HarmfulProjectileEntity projectile) {
        if (!EYE_BLADE_TYPE.equals(projectile.getProjectileType()))
            return;
        renderPhantasmalSphere(context, projectile);
        if (!Config.fxBossTelegraphs.get())
            return;
        Vec3 position = projectile.getPosition(context.partialTick());
        BlockHitResult ground = projectile.level().clip(new ClipContext(position, position.subtract(0.0D, EYE_BLADE_GROUND_SCAN, 0.0D), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, projectile));
        if (ground.getType() != HitResult.Type.BLOCK)
            return;
        double height = Math.max(0.0D, position.y - ground.getLocation().y);
        double startHeight = EYE_BLADE_START_HEIGHTS.computeIfAbsent(projectile, key -> height);
        float progress = startHeight <= 0.0D ? 1.0F : Mth.clamp((float) (1.0D - height / startHeight), 0.0F, 1.0F);
        Vec3 center = context.local(new Vec3(position.x, ground.getLocation().y + 0.02D, position.z));
        FxEffects.landingTelegraph(context.consumer(), context.pose(), center, progress, context.time(), EYE_BLADE_TELEGRAPH);
    }

    private static void renderPhantasmalSphere(FxContext context, HarmfulProjectileEntity projectile) {
        Vec3 center = new Vec3(0.0D, projectile.getBbHeight() * 0.5D, 0.0D);
        float time = context.time();
        float pulse = MathUtils.pulse(time + projectile.getId(), 2.2F, 0.9F, 1.1F);
        Vec3 motion = new Vec3(projectile.getX() - projectile.xo, projectile.getY() - projectile.yo, projectile.getZ() - projectile.zo);
        if (motion.lengthSqr() > 1.0E-4D) {
            Vec3 back = motion.normalize().scale(-SPHERE_AFTERIMAGE_SPACING * Math.min(1.0D, motion.length() * 4.0D));
            for (int i = SPHERE_AFTERIMAGES; i >= 1; i--) {
                float fade = 1.0F - i / (float) (SPHERE_AFTERIMAGES + 1);
                Vec3 ghost = center.add(back.scale(i / (double) SPHERE_AFTERIMAGES));
                FxDraw.sphere(context.consumer(), context.pose(), ghost, SPHERE_BODY_RADIUS * (0.55F + 0.45F * fade), 6, 10, FxColor.argb(ML_SHADE, 0.35F * fade), time, false);
            }
        }
        FxDraw.sphere(context.consumer(), context.pose(), center, SPHERE_HALO_RADIUS * pulse, 6, 10, FxColor.argb(ML_SHADE, 0.2F), time, false);
        FxDraw.sphere(context.consumer(), context.pose(), center, SPHERE_BODY_RADIUS * pulse, 8, 12, FxColor.argb(ML_BEAM, 0.55F), time, false);
        FxDraw.sphere(context.consumer(), context.pose(), center, SPHERE_CORE_RADIUS, 6, 10, FxColor.argb(FxEffects.WHITE, 0.9F), time, false);
    }
}
