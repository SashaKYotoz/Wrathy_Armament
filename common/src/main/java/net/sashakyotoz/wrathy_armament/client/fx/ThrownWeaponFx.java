package net.sashakyotoz.wrathy_armament.client.fx;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.fx.FxContext;
import net.sashakyotoz.anitexlib.api.client.fx.trail.TrailStyle;
import net.sashakyotoz.wrathy_armament.Config;
import net.sashakyotoz.wrathy_armament.common.entities.technical.BladeOfChaosEntity;
import net.sashakyotoz.wrathy_armament.common.entities.technical.ZenithEntity;

public class ThrownWeaponFx {
    public static final double RIBBON_HEIGHT = 0.4D;

    private static final TrailStyle BLADE_OF_CHAOS_TRAIL = TrailStyle.tint(0xB07040);
    private static final TrailStyle COPPER_SWORD_TRAIL = TrailStyle.tint(0xA1501D);
    private static final TrailStyle TERRABLADE_TRAIL = TrailStyle.tint(0x3F4F06);
    private static final TrailStyle MEOWMERE_TRAIL = TrailStyle.tint(0xFF6FFF);
    private static final TrailStyle ZENITH_TRAIL = TrailStyle.tint(0x604CBD);

    public static void renderBladeOfChaos(FxContext context, BladeOfChaosEntity blade) {
        sample(blade, "blade_of_chaos", BLADE_OF_CHAOS_TRAIL, 0.0D);
    }

    public static void renderZenith(FxContext context, ZenithEntity zenith) {
        sample(zenith, "zenith", zenithTrail(zenith.getIndex()), -0.2D);
    }

    public static TrailStyle zenithTrail(int index) {
        return switch (index) {
            case 1 -> TERRABLADE_TRAIL;
            case 2 -> MEOWMERE_TRAIL;
            case 3 -> ZENITH_TRAIL;
            default -> COPPER_SWORD_TRAIL;
        };
    }

    private static void sample(Entity entity, String key, TrailStyle style, double yOffset) {
        if (!Config.fxWeaponTrails.get())
            return;
        Vec3 position = entity.position();
        if (position.distanceToSqr(entity.xo, entity.yo, entity.zo) < 1.0E-4D)
            return;
        Vec3 base = position.add(0.0D, entity.getBbHeight() * 0.5D - RIBBON_HEIGHT * 0.5D + yOffset, 0.0D);
        WAFxTriggers.sampleRibbon(entity, key, 10, 8.0F, style, base, base.add(0.0D, RIBBON_HEIGHT, 0.0D));
    }
}