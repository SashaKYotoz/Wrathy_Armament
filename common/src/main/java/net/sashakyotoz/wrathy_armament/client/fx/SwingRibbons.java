package net.sashakyotoz.wrathy_armament.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.fx.trail.EntityTrails;
import net.sashakyotoz.anitexlib.api.client.fx.trail.TrailStyle;
import net.sashakyotoz.wrathy_armament.Config;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.items.SwingParticleHolder;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

public class SwingRibbons {
    public static final int SAMPLES = 32;
    public static final float LIFETIME_TICKS = 5.0F;
    public static final float BASE_FRACTION = 0.25F;
    public static final float TIP_FRACTION = 0.8F;
    public static long lastAccentTick = -1;
    public static final Map<HumanoidArm, Vec3> LAST_TIPS = new EnumMap<>(HumanoidArm.class);

    public static void sample(Player player, HumanoidArm arm, PoseStack poseStack, SwingParticleHolder holder, float partialTick) {
        Vec3 base = SwingParticleAnchor.toWorld(player, poseStack, 0.0F, holder.ribbonLength() * BASE_FRACTION, 0.0F);
        Vec3 tip = SwingParticleAnchor.toWorld(player, poseStack, 0.0F, holder.ribbonLength() * TIP_FRACTION, 0.0F);
        if (base == null || tip == null)
            return;
        if (Config.fxWeaponTrails.get()) {
            TrailStyle style = holder.ribbonGlow() ? TrailStyle.glow(holder.ribbonColor()) : TrailStyle.tint(holder.ribbonColor());
            ResourceLocation key = new ResourceLocation(WrathyArmament.MOD_ID, "swing_" + arm.name().toLowerCase(Locale.ROOT) + "_" + Integer.toHexString(holder.ribbonColor()) + (holder.ribbonGlow() ? "_glow" : "_tint"));
            EntityTrails.ribbon(player, key, SAMPLES, LIFETIME_TICKS, style).sample(base, tip, player.level().getGameTime() + partialTick);
        }
        Vec3 lastTip = LAST_TIPS.put(arm, tip);
        if (holder.particleType() instanceof ParticleOptions options && holder.accentInterval() > 0) {
            long tick = player.level().getGameTime();
            if (tick != lastAccentTick && tick % holder.accentInterval() == 0) {
                lastAccentTick = tick;
                Vec3 at = base.lerp(tip, 0.3D + player.getRandom().nextDouble() * 0.7D);
                Vec3 motion = Vec3.ZERO;
                if (holder.accentStreak())
                    motion = lastTip != null && lastTip.distanceToSqr(tip) > 1.0E-4D && lastTip.distanceToSqr(tip) < 16.0D ? tip.subtract(lastTip) : tip.subtract(base).scale(0.3D);
                player.level().addParticle(options, at.x(), at.y(), at.z(), motion.x(), motion.y(), motion.z());
            }
        }
    }
}
