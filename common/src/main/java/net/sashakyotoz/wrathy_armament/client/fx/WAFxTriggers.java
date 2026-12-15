package net.sashakyotoz.wrathy_armament.client.fx;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.fx.FxContext;
import net.sashakyotoz.anitexlib.api.client.fx.trail.EntityTrails;
import net.sashakyotoz.anitexlib.api.client.fx.trail.TrailStyle;
import net.sashakyotoz.wrathy_armament.WrathyArmament;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

public class WAFxTriggers {
    private static final Map<Entity, Map<String, Long>> FIRED = new WeakHashMap<>();
    private static final Map<Entity, Map<String, Boolean>> STATES = new WeakHashMap<>();

    public static boolean once(Entity entity, String key, long stamp) {
        Map<String, Long> fired = FIRED.computeIfAbsent(entity, k -> new HashMap<>(4));
        Long last = fired.get(key);
        if (last != null && last == stamp)
            return false;
        fired.put(key, stamp);
        return true;
    }

    public static long poseStamp(FxContext context, float poseTicks) {
        return Math.round(context.time() - poseTicks);
    }

    public static boolean risingEdge(Entity entity, String key, boolean value) {
        Map<String, Boolean> states = STATES.computeIfAbsent(entity, k -> new HashMap<>(4));
        Boolean previous = states.put(key, value);
        return value && (previous == null || !previous);
    }

    public static void sampleRibbon(Entity entity, String key, int samples, float lifetimeTicks, TrailStyle style, Vec3 base, Vec3 tip) {
        long gameTime = entity.level().getGameTime();
        if (!once(entity, "ribbon/" + key, gameTime))
            return;
        EntityTrails.ribbon(entity, new ResourceLocation(WrathyArmament.MOD_ID, key), samples, lifetimeTicks, style).sample(base, tip, gameTime);
    }
}
