package net.sashakyotoz.wrathy_armament.client.fx;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.sashakyotoz.anitexlib.api.client.fx.trail.EntityTrails;
import net.sashakyotoz.anitexlib.api.client.fx.trail.SwingArc;
import net.sashakyotoz.anitexlib.api.client.fx.trail.SwingArcs;
import net.sashakyotoz.anitexlib.api.client.fx.trail.TrailStyle;
import net.sashakyotoz.wrathy_armament.Config;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public class WeaponTrailHooks {
    public static final int MURASAMA_CRIMSON = 0xC8102E;
    public static final int ZENITH_BLUE = 0x604CBD;
    public static final int MASTER_SWORD_CIRCULAR = 0x80C0C0;
    public static final int MASTER_SWORD_WIND = 0xB0E0E0;
    public static final int MIRROR_SWORD_WHITE = 0xF0F0F0;
    public static final int FROSTMOURNE_FROST = 0x70F0F0;
    public static final int JOHANNES_SWORD_DARK_RED = 0x8B0000;
    public static final int BLADE_OF_CHAOS_CYCLONE = 0xE0A060;
    public static final int BLADE_OF_CHAOS_CRUSH = 0xB07040;
    public static final int PHANTOM_LANCER_BLUE = 0x405088;

    public static final float ZENITH_WHEEL_DISTANCE = 1.2F;
    public static final float ZENITH_WHEEL_HEIGHT = 1.45F;
    public static final SwingArc OVERHEAD_FACING = new SwingArc(0.3F, 1.4F, 0.6F, 0.8F, 2.4F, 30.0F, -160.0F, 100.0F, 90.0F, 50.0F, 7, 4, SwingArc.Easing.EASE_OUT_QUAD, 48);
    public static final SwingArc SOMERSAULT_FACING = new SwingArc(0.3F, 1.0F, 0.2F, 0.6F, 2.0F, 0.0F, -360.0F, 200.0F, 90.0F, 75.0F, 12, 5, SwingArc.Easing.EASE_IN_OUT_QUAD, 64);
    public static final SwingArc ZENITH_WHEEL = new SwingArc(0.0F, ZENITH_WHEEL_HEIGHT, ZENITH_WHEEL_DISTANCE, 0.5F, 1.5F, -90.0F, 720.0F, 270.0F, 90.0F, 0.0F, 16, 5, SwingArc.Easing.EASE_IN_OUT_QUAD, 64);

    public static final int MURASAMA_HITS = 4;
    public static final int MURASAMA_HIT_INTERVAL = 14;
    public static final float MURASAMA_REACH = 5.0F;
    public static final SwingArc MURASAMA_SPIN = SwingArcs.SPIN_CCW.withRadii(1.0F, MURASAMA_REACH);

    private static final Map<String, Entry> TRAILS = new LinkedHashMap<>();

    static {
        add("zenith_turn", player -> MURASAMA_SPIN, TrailStyle.tint(MURASAMA_CRIMSON), false, false, murasamaDelays());
        add("zenith_in_hand_rolling", WeaponTrailHooks::zenithWheel, TrailStyle.tint(ZENITH_BLUE), false, false);
        add("right_handed_circular_swing", SwingArcs.CIRCULAR, TrailStyle.tint(MASTER_SWORD_CIRCULAR), false, false);
        add("left_handed_circular_swing", SwingArcs.CIRCULAR, TrailStyle.tint(MASTER_SWORD_CIRCULAR), true, false);
        add("right_handed_wind_swing", SwingArcs.HORIZONTAL, TrailStyle.tint(MASTER_SWORD_WIND), false, false);
        add("left_handed_wind_swing", SwingArcs.HORIZONTAL, TrailStyle.tint(MASTER_SWORD_WIND), true, false);
        add("right_arm_mirror_swing", SwingArcs.HORIZONTAL, TrailStyle.tint(MIRROR_SWORD_WHITE), false, false);
        add("left_arm_mirror_swing", SwingArcs.HORIZONTAL, TrailStyle.tint(MIRROR_SWORD_WHITE), true, false);
        add("mirror_sword_wind_swinging", SwingArcs.HORIZONTAL, TrailStyle.tint(MIRROR_SWORD_WHITE), false, false);
        add("frostmourne_somersault", SOMERSAULT_FACING, TrailStyle.tint(FROSTMOURNE_FROST), false, false);
        add("johannes_sword_knockback", OVERHEAD_FACING, TrailStyle.tint(JOHANNES_SWORD_DARK_RED), false, false);
        add("nemean_crush", OVERHEAD_FACING, TrailStyle.tint(BLADE_OF_CHAOS_CRUSH), false, true);
        add("cyclone_ability", SwingArcs.CYCLONE, TrailStyle.tint(BLADE_OF_CHAOS_CYCLONE), false, false);
        add("crooked_throw_of_blades", SwingArcs.HORIZONTAL, TrailStyle.tint(BLADE_OF_CHAOS_CRUSH), false, true);
        add("phantom_lancer_swinging", SwingArcs.THRUST, TrailStyle.tint(PHANTOM_LANCER_BLUE), false, false);
    }

    public static void add(String animation, SwingArc arc, TrailStyle style, boolean mirrored, boolean bothArms) {
        add(animation, player -> arc, style, mirrored, bothArms);
    }

    public static void add(String animation, Function<Player, SwingArc> arc, TrailStyle style, boolean mirrored, boolean bothArms) {
        add(animation, arc, style, mirrored, bothArms, new int[]{0});
    }

    public static void add(String animation, Function<Player, SwingArc> arc, TrailStyle style, boolean mirrored, boolean bothArms, int[] delays) {
        TRAILS.put(animation, new Entry(arc, style, mirrored, bothArms, delays));
    }

    public static int[] murasamaDelays() {
        int[] delays = new int[MURASAMA_HITS];
        for (int i = 0; i < MURASAMA_HITS; i++)
            delays[i] = Math.max(0, MURASAMA_HIT_INTERVAL * (i + 1) - MURASAMA_SPIN.durationTicks());
        return delays;
    }

    public static SwingArc zenithWheel(Player player) {
        float lookDown = player.getXRot() * Mth.DEG_TO_RAD;
        return ZENITH_WHEEL
                .withPivot(0.0F, ZENITH_WHEEL_HEIGHT - ZENITH_WHEEL_DISTANCE * Mth.sin(lookDown), ZENITH_WHEEL_DISTANCE * Mth.cos(lookDown))
                .withTilt(90.0F - player.getXRot(), 0.0F);
    }

    public static Entry get(String animation) {
        return TRAILS.get(animation);
    }

    public static void play(Player player, String animation) {
        if (Config.fxWeaponTrails.get())
            start(player, animation);
    }

    public static void playForOtherPlayer(Player player, String animation) {
        if (Config.fxOtherPlayerTrails.get())
            start(player, animation);
    }

    private static void start(Player player, String animation) {
        Entry entry = TRAILS.get(animation);
        if (entry == null)
            return;
        SwingArc arc = entry.arc().apply(player);
        SwingArc otherArm = otherArm(arc);
        for (int delay : entry.delays()) {
            EntityTrails.play(player, arc, entry.style(), entry.mirrored(), delay);
            if (entry.bothArms())
                EntityTrails.play(player, otherArm, entry.style(), !entry.mirrored(), delay);
        }
    }

    public static SwingArc otherArm(SwingArc arc) {
        return arc.withTilt(arc.pitch(), -arc.roll());
    }

    public record Entry(Function<Player, SwingArc> arc, TrailStyle style, boolean mirrored, boolean bothArms, int[] delays) {
    }
}