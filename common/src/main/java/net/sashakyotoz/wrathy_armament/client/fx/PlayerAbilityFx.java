package net.sashakyotoz.wrathy_armament.client.fx;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.anitexlib.api.client.fx.FxColor;
import net.sashakyotoz.anitexlib.api.client.fx.FxContext;
import net.sashakyotoz.anitexlib.api.client.fx.FxDraw;
import net.sashakyotoz.anitexlib.api.client.fx.FxEffects;
import net.sashakyotoz.wrathy_armament.Config;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;

import java.util.Map;
import java.util.WeakHashMap;

public class PlayerAbilityFx {
    public static final int FLAME = 0xFF7020;
    public static final int FLAME_SHADE = 0x8A2A00;
    public static final int FLAME_HIGHLIGHT = 0xFFD080;
    public static final int MIST = 0x8040FF;
    public static final int MIST_SHADE = 0x301060;
    public static final int MIST_HIGHLIGHT = 0xD0B0FF;

    public static final float CHAOS_READY_CHARGE = 0.9F;
    public static final float CHAOS_BASE_REACH = 9.0F;
    public static final float CHAOS_HIT_DELAY = 10.0F;
    public static final float CHAOS_IMPACT_TICKS = 14.0F;
    public static final float CHAOS_CIRCLE_MIN = 1.0F;
    public static final float CHAOS_CIRCLE_GAIN = 0.8F;
    public static final float RECHARGE_TICKS = 16.0F;
    public static final float RECHARGE_RING_START = 1.8F;
    public static final float RECHARGE_RING_END = 0.25F;
    public static final double CHEST_HEIGHT = 1.0D;
    public static final double ORB_FORWARD = 0.5D;

    private static final FxEffects.ChargeOrbStyle CHAOS_ORB = FxEffects.ChargeOrbStyle.orb(FLAME, 0.12F, 0.3F, 0.3F, 0.6F, 0.6F)
            .withRays(FLAME_HIGHLIGHT, 3, 7.0F, 0.3F, 0.7F, 0.3F, 0.5F, 0.04F);
    private static final FxEffects.ChargeOrbStyle MIST_ORB = FxEffects.ChargeOrbStyle.orb(MIST, 0.1F, 0.25F, 0.3F, 0.6F, 0.5F)
            .withRays(MIST_HIGHLIGHT, 2, 5.0F, 0.25F, 0.5F, 0.3F, 0.5F, 0.03F);

    private static final Map<Player, State> STATES = new WeakHashMap<>();

    public static void mistsplitterRecharge(Player player) {
        STATES.computeIfAbsent(player, key -> new State()).rechargeTick = player.tickCount;
    }

    public static void render(FxContext context, Player player) {
        if (!Config.fxWeaponTrails.get())
            return;
        State state = STATES.computeIfAbsent(player, key -> new State());
        float now = player.tickCount + context.partialTick();
        renderBladeOfChaos(context, player, state, now);
        renderRecharge(context, player, state, now);
    }

    private static void renderBladeOfChaos(FxContext context, Player player, State state, float now) {
        boolean using = player.isUsingItem()
                && player.getMainHandItem().is(WrathyArmamentItems.BLADE_OF_CHAOS.get())
                && player.getOffhandItem().is(WrathyArmamentItems.BLADE_OF_CHAOS.get())
                && player.getUseItem().is(WrathyArmamentItems.BLADE_OF_CHAOS.get());
        if (using) {
            float charge = OnActionsTrigger.getPowerOverTime(player.getTicksUsingItem());
            state.chaosCharge = charge;
            state.chaosCrouching = player.isCrouching();
            if (state.chaosCrouching) {
                float shown = Math.min(1.0F, charge / CHAOS_READY_CHARGE);
                float radius = CHAOS_CIRCLE_MIN + CHAOS_CIRCLE_GAIN * shown;
                FxEffects.summoningCircle(context.consumer(), context.pose(), new Vec3(0.0D, 0.03D, 0.0D), shown, context.time(),
                        new FxEffects.SummoningCircleStyle(FLAME, FLAME_SHADE, FLAME_HIGHLIGHT, radius, 6, 8, charge >= CHAOS_READY_CHARGE ? 0.08F : 0.03F));
                Vec3 look = player.getViewVector(context.partialTick());
                Vec3 orb = new Vec3(look.x * ORB_FORWARD, CHEST_HEIGHT, look.z * ORB_FORWARD);
                FxEffects.chargeOrb(context.consumer(), context.pose(), orb, shown, context.time(), player.getId(), CHAOS_ORB);
            }
        } else if (state.chaosCharge > 0.0F) {
            if (state.chaosCrouching && state.chaosCharge > CHAOS_READY_CHARGE) {
                state.chaosReleaseTick = now;
                state.chaosReach = CHAOS_BASE_REACH + state.chaosCharge;
            }
            state.chaosCharge = 0.0F;
        }
        if (state.chaosReleaseTick >= 0.0F) {
            float age = now - state.chaosReleaseTick - CHAOS_HIT_DELAY;
            if (age >= CHAOS_IMPACT_TICKS) {
                state.chaosReleaseTick = -1.0F;
            } else if (age >= 0.0F) {
                FxEffects.shockwave(context.consumer(), context.pose(), new Vec3(0.0D, 0.03D, 0.0D), age,
                        new FxEffects.ShockwaveStyle(FLAME, FxEffects.WHITE, 0.5F, state.chaosReach, CHAOS_IMPACT_TICKS, 0.8F, 0.25F, 0.8F, 0.9F, true, 64));
            }
        }
    }

    private static void renderRecharge(FxContext context, Player player, State state, float now) {
        if (state.rechargeTick < 0)
            return;
        float age = now - state.rechargeTick;
        if (age < 0.0F || age >= RECHARGE_TICKS) {
            if (age >= RECHARGE_TICKS)
                state.rechargeTick = -1;
            return;
        }
        float t = age / RECHARGE_TICKS;
        float radius = Mth.lerp(t, RECHARGE_RING_START, RECHARGE_RING_END);
        float alpha = 1.0F - t * 0.5F;
        FxDraw.flatRing(context.consumer(), context.pose(), new Vec3(0.0D, 0.03D, 0.0D), Math.max(0.0F, radius - 0.15F), radius, 48,
                FxColor.argb(MIST_SHADE, 0.3F * alpha), FxColor.argb(MIST, 0.85F * alpha), context.time() * 0.05F);
        FxEffects.chargeOrb(context.consumer(), context.pose(), new Vec3(0.0D, CHEST_HEIGHT, 0.0D), t < 0.75F ? t / 0.75F : (1.0F - t) * 4.0F,
                context.time(), player.getId(), MIST_ORB);
    }

    private static class State {
        int rechargeTick = -1;
        float chaosCharge;
        boolean chaosCrouching;
        float chaosReleaseTick = -1.0F;
        float chaosReach;
    }
}
