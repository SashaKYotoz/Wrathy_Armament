package net.sashakyotoz.wrathy_armament.client.fx.boss;

import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.fx.FxColor;
import net.sashakyotoz.anitexlib.api.client.fx.FxContext;
import net.sashakyotoz.anitexlib.api.client.fx.FxDraw;
import net.sashakyotoz.anitexlib.api.client.fx.FxEffects;
import net.sashakyotoz.wrathy_armament.Config;
import net.sashakyotoz.wrathy_armament.common.entities.alive.TrueEyeOfCthulhu;

public class TrueEyeFx {
    public static final int TE_PRIMARY = 0x78B088;
    public static final int TE_BEAM = 0x98F8F0;
    public static final int TE_SHADE = 0x386850;
    public static final int TE_ANGRY = 0x900000;
    public static final int TE_ANGRY_EDGE = 0xFF4040;

    public static final float BEAM_FLASH_TICKS = 5.0F;
    public static final double ORB_FORWARD = 0.7D;
    public static final float AIM_RADIUS = 0.035F;
    public static final float AIM_ALPHA_TRACKING = 0.3F;
    public static final float AIM_ALPHA_LOCKED = 0.85F;

    private static final FxEffects.ChargeOrbStyle CHARGE = FxEffects.ChargeOrbStyle.orb(TE_BEAM, 0.15F, 0.35F, 0.3F, 0.6F, 0.5F)
            .withRays(FxEffects.WHITE, 2, 6.0F, 0.3F, 0.7F, 0.3F, 0.5F, 0.03F);

    public static void render(FxContext context, TrueEyeOfCthulhu eye) {
        float partialTick = context.partialTick();
        Vec3 worldEye = eye.getEyePosition(partialTick);
        Vec3 look = eye.getViewVector(partialTick);
        Vec3 localEye = context.local(worldEye);
        float sinceFire = eye.clientTicksSinceFire(partialTick);
        if (sinceFire >= 0.0F && sinceFire < BEAM_FLASH_TICKS) {
            Vec3 end = context.local(eye.beamEnd(worldEye, look));
            float width = 0.5F * (1.0F - sinceFire / BEAM_FLASH_TICKS);
            FxEffects.layeredBeam(context.consumer(), context.pose(), localEye, end, null, context.time(), eye.getId(),
                    new FxEffects.LayeredBeamStyle(FxEffects.WHITE, TE_BEAM, TE_SHADE, width));
        }
        if (!Config.fxBossTelegraphs.get())
            return;
        float sinceCharge = eye.clientTicksSinceCharge(partialTick);
        if (sinceCharge >= 0.0F && sinceCharge < TrueEyeOfCthulhu.CHARGE_TICKS) {
            Vec3 orb = localEye.add(look.scale(ORB_FORWARD));
            FxEffects.chargeOrb(context.consumer(), context.pose(), orb, sinceCharge / TrueEyeOfCthulhu.CHARGE_TICKS, context.time(), eye.getId(), CHARGE);
            float alpha = sinceCharge < TrueEyeOfCthulhu.AIM_LOCK_TICKS ? AIM_ALPHA_TRACKING : AIM_ALPHA_LOCKED;
            Vec3 end = context.local(eye.beamEnd(worldEye, look));
            FxDraw.beam(context.consumer(), context.pose(), orb, end, AIM_RADIUS, FxColor.argb(TE_BEAM, alpha), FxColor.argb(TE_PRIMARY, alpha * 0.6F));
        }
        float sinceDash = eye.clientTicksSinceDashWindup(partialTick);
        if (sinceDash >= 0.0F && sinceDash < TrueEyeOfCthulhu.DASH_WINDUP_TICKS) {
            boolean locked = sinceDash >= TrueEyeOfCthulhu.DASH_LOCK_TICKS;
            Vec3 center = worldEye.add(0.0D, eye.getBbHeight() * 0.5D - eye.getEyeHeight(), 0.0D);
            Vec3 dashEnd = eye.level().clip(new ClipContext(center, center.add(look.scale(TrueEyeOfCthulhu.DASH_SPEED * TrueEyeOfCthulhu.DASH_MAX_TICKS)),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, eye)).getLocation();
            Vec3 localCenter = context.local(center);
            Vec3 localEnd = context.local(dashEnd);
            float alpha = locked ? AIM_ALPHA_LOCKED : AIM_ALPHA_TRACKING;
            FxDraw.beam(context.consumer(), context.pose(), localCenter, localEnd, eye.getBbWidth() * 0.5F, FxColor.argb(TE_ANGRY, alpha * 0.25F), FxColor.argb(TE_ANGRY, alpha * 0.1F));
            FxDraw.beam(context.consumer(), context.pose(), localCenter, localEnd, AIM_RADIUS, FxColor.argb(TE_ANGRY_EDGE, alpha), FxColor.argb(TE_ANGRY, alpha * 0.6F));
        }
    }
}
