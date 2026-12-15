package net.sashakyotoz.wrathy_armament.client.fx.boss;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.fx.FxColor;
import net.sashakyotoz.anitexlib.api.client.fx.FxContext;
import net.sashakyotoz.anitexlib.api.client.fx.FxEffects;
import net.sashakyotoz.anitexlib.api.client.fx.trail.EntityTrails;
import net.sashakyotoz.anitexlib.api.client.fx.trail.SwingArc;
import net.sashakyotoz.anitexlib.api.client.fx.trail.SwingArcs;
import net.sashakyotoz.anitexlib.api.client.fx.trail.TrailStyle;
import net.sashakyotoz.wrathy_armament.Config;
import net.sashakyotoz.wrathy_armament.client.fx.WAFxShapes;
import net.sashakyotoz.wrathy_armament.client.fx.WAFxTriggers;
import net.sashakyotoz.wrathy_armament.common.entities.bosses.JohannesKnight;
import net.sashakyotoz.wrathy_armament.common.entities.technical.HarmfulProjectileEntity;
import net.sashakyotoz.wrathy_armament.common.entities.technical.JohannesSpearEntity;

import java.util.Map;
import java.util.WeakHashMap;

public class JohannesFx {
    public static final int JK_CYAN = 0x00F8F8;
    public static final int JK_MAGENTA = 0xD000A0;
    public static final int JK_SHADE = 0x781860;
    public static final int JK_STEEL = 0xC8D0D8;

    public static final float SPEAR_HALF_SIDE = 0.55F;
    public static final float SPEAR_DAMAGE_DELAY = 7.0F;
    public static final float SPEAR_FLASH_TICKS = 5.0F;
    public static final String HUGE_SWORD_TYPE = "huge_sword";
    public static final float HUGE_SWORD_HALF_SIDE = 1.25F;
    public static final double HUGE_SWORD_DANGER_RISE = 1.8D;
    public static final String KNIGHT_AXE_TYPE = "knight_axe";
    public static final String KNIGHT_DAGGER_TYPE = "knight_dagger";
    public static final float TRANSITION_TICKS = 40.0F;
    public static final int TRANSITION_PILLARS = 4;
    public static final float TRANSITION_PILLAR_GAP = 10.0F;
    public static final float TRANSITION_PILLAR_TICKS = 10.0F;
    public static final double TRANSITION_PILLAR_RADIUS = 2.5D;
    public static final float MELEE_HIT_TICK = 15.0F;

    private static final Map<HarmfulProjectileEntity, Double> SWORD_START_HEIGHTS = new WeakHashMap<>();
    private static final FxEffects.SummoningCircleStyle TRANSITION_CIRCLE = FxEffects.SummoningCircleStyle.of(JK_CYAN, JK_MAGENTA, FxEffects.WHITE);
    private static final FxEffects.PillarStyle TRANSITION_PILLAR = new FxEffects.PillarStyle(JK_MAGENTA, JK_SHADE, 4.0F, 0.35F, 0.7F);
    private static final SwingArc KNIGHT_ARC = SwingArcs.HORIZONTAL;
    private static final SwingArc FOUNTAIN_ARC = SwingArcs.BACKHAND.withPivot(0.0F, 1.9F, 0.2F).withRadii(1.0F, 3.2F);
    private static final TrailStyle KNIGHT_TRAIL = TrailStyle.tint(JK_STEEL);
    private static final TrailStyle FOUNTAIN_TRAIL = TrailStyle.tint(JK_CYAN);

    public static void renderSpear(FxContext context, JohannesSpearEntity spear) {
        if (!Config.fxBossTelegraphs.get())
            return;
        Vec3 center = new Vec3(0.0D, 0.03D, 0.0D);
        float sinceSpike = spear.clientTicksSinceSpike(context.partialTick());
        if (sinceSpike < 0.0F) {
            float pulse = 0.6F + 0.4F * Mth.sin(context.time() * 0.6F);
            WAFxShapes.squareBand(context.consumer(), context.pose(), center, SPEAR_HALF_SIDE, 0.12F, FxColor.argb(JK_SHADE, 0.3F * pulse), FxColor.argb(JK_CYAN, 0.7F * pulse));
            return;
        }
        if (sinceSpike < SPEAR_DAMAGE_DELAY) {
            float countdown = sinceSpike / SPEAR_DAMAGE_DELAY;
            WAFxShapes.squareBand(context.consumer(), context.pose(), center, SPEAR_HALF_SIDE, 0.12F, FxColor.argb(JK_SHADE, 0.4F), FxColor.argb(JK_MAGENTA, 0.9F));
            WAFxShapes.squareFill(context.consumer(), context.pose(), center, SPEAR_HALF_SIDE * countdown, FxColor.argb(JK_MAGENTA, 0.45F), FxColor.argb(JK_CYAN, 0.3F));
            return;
        }
        float flash = sinceSpike - SPEAR_DAMAGE_DELAY;
        if (flash < SPEAR_FLASH_TICKS) {
            float fade = 1.0F - flash / SPEAR_FLASH_TICKS;
            WAFxShapes.squareFill(context.consumer(), context.pose(), center, SPEAR_HALF_SIDE, FxColor.argb(FxEffects.WHITE, 0.6F * fade), FxColor.argb(JK_MAGENTA, 0.4F * fade));
        }
    }

    public static void renderKnight(FxContext context, JohannesKnight knight) {
        if (!Config.fxBossDecoration.get())
            return;
        float poseTicks = knight.clientPoseTicks(context.partialTick());
        if (poseTicks < 0.0F)
            return;
        long stamp = WAFxTriggers.poseStamp(context, poseTicks);
        boolean fountain = knight.isInSecondPhase();
        switch (knight.getKnightPose()) {
            case DYING -> {
                if (fountain || poseTicks >= TRANSITION_TICKS)
                    return;
                float alpha = Math.min(1.0F, poseTicks / 10.0F) * Math.min(1.0F, (TRANSITION_TICKS - poseTicks) / 5.0F);
                FxEffects.summoningCircle(context.consumer(), context.pose(), new Vec3(0.0D, 0.03D, 0.0D), alpha, context.time(), TRANSITION_CIRCLE);
                for (int i = 0; i < TRANSITION_PILLARS; i++) {
                    float pillar = poseTicks - i * TRANSITION_PILLAR_GAP;
                    if (pillar < 0.0F || pillar >= TRANSITION_PILLAR_TICKS)
                        continue;
                    double angle = i * Math.PI * 2.0D / TRANSITION_PILLARS;
                    Vec3 base = new Vec3(Math.cos(angle) * TRANSITION_PILLAR_RADIUS, 0.0D, Math.sin(angle) * TRANSITION_PILLAR_RADIUS);
                    FxEffects.pillarFlash(context.consumer(), context.pose(), base, pillar / TRANSITION_PILLAR_TICKS, TRANSITION_PILLAR);
                }
            }
            case MELEE_ATTACK -> {
                SwingArc arc = fountain ? FOUNTAIN_ARC : KNIGHT_ARC;
                if (poseTicks >= MELEE_HIT_TICK - arc.durationTicks() && WAFxTriggers.once(knight, "melee", stamp))
                    EntityTrails.play(knight, arc, fountain ? FOUNTAIN_TRAIL : KNIGHT_TRAIL);
            }
            default -> {
            }
        }
    }

    public static void renderProjectile(FxContext context, HarmfulProjectileEntity sword) {
        String type = sword.getProjectileType();
        if ((type.equals(KNIGHT_AXE_TYPE) || type.equals(KNIGHT_DAGGER_TYPE)) && Config.fxBossDecoration.get()) {
            Vec3 position = sword.position();
            if (position.distanceToSqr(sword.xo, sword.yo, sword.zo) > 1.0E-4D)
                WAFxTriggers.sampleRibbon(sword, "johannes_" + type, 10, 8.0F, KNIGHT_TRAIL, position, position.add(0.0D, 0.4D, 0.0D));
            return;
        }
        if (!Config.fxBossTelegraphs.get() || !HUGE_SWORD_TYPE.equals(type))
            return;
        double y = sword.getY();
        double startY = SWORD_START_HEIGHTS.computeIfAbsent(sword, key -> y);
        double risen = y - startY;
        if (risen >= HUGE_SWORD_DANGER_RISE)
            return;
        boolean rising = risen > 1.0E-3D;
        Vec3 center = context.local(new Vec3(sword.getX(), startY + 0.03D, sword.getZ()));
        float pulse = 0.6F + 0.4F * Mth.sin(context.time() * 0.5F);
        int edge = FxColor.argb(rising ? JK_MAGENTA : JK_CYAN, rising ? 0.9F : 0.7F * pulse);
        WAFxShapes.squareBand(context.consumer(), context.pose(), center, HUGE_SWORD_HALF_SIDE, 0.15F, FxColor.argb(JK_SHADE, 0.35F), edge);
        float fill = rising ? (float) (0.35D * (1.0D - risen / HUGE_SWORD_DANGER_RISE)) : 0.1F * pulse;
        WAFxShapes.squareFill(context.consumer(), context.pose(), center, HUGE_SWORD_HALF_SIDE, FxColor.argb(JK_MAGENTA, fill), FxColor.argb(JK_SHADE, fill * 0.6F));
    }
}
