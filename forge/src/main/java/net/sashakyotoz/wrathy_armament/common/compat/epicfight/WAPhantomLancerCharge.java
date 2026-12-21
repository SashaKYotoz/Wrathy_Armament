package net.sashakyotoz.wrathy_armament.common.compat.epicfight;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.sashakyotoz.wrathy_armament.common.items.swords.PhantomLancer;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import org.jetbrains.annotations.Nullable;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.types.StaticAnimation;

public class WAPhantomLancerCharge implements WAChargeableInnateSkill.ChargeHandler {
    public static final int PHANTOM_RAY = 1;
    public static final int SHOCKWAVE = 2;
    public static final int RAY_AND_SHOCKWAVE = 3;
    public static final float RAY_POWER = 0.75F;
    public static final double SHOCKWAVE_RADIUS = 3.0D;

    @Override
    public void holdTick(Player player, ItemStack stack, int chargeTicks) {
    }

    @Override
    public int release(Player player, ItemStack stack, int chargeTicks, boolean sneaking) {
        if (!(stack.getItem() instanceof PhantomLancer lancer))
            return WAChargeableInnateSkill.NO_OUTCOME;
        boolean ray = OnActionsTrigger.getPowerOverTime(chargeTicks) >= RAY_POWER;
        lancer.releaseCharge(stack, player.level(), player, chargeTicks);
        boolean shockwave = !player.getCooldowns().isOnCooldown(lancer) && hasTargetsAround(player);
        lancer.onStopUsing(stack, player, 0);
        if (ray && shockwave)
            return RAY_AND_SHOCKWAVE;
        if (ray)
            return PHANTOM_RAY;
        return shockwave ? SHOCKWAVE : WAChargeableInnateSkill.NO_OUTCOME;
    }

    @Override
    public void releaseClient(Player player, ItemStack stack, int chargeTicks, int outcome) {
        if (!(stack.getItem() instanceof PhantomLancer lancer))
            return;
        player.getCooldowns().removeCooldown(lancer);
        if (outcome == PHANTOM_RAY || outcome == RAY_AND_SHOCKWAVE)
            lancer.releaseCharge(stack, player.level(), player, chargeTicks);
        lancer.onStopUsing(stack, player, 0);
    }

    @Override
    public @Nullable AnimationManager.AnimationAccessor<? extends StaticAnimation> clip(int outcome) {
        return switch (outcome) {
            case PHANTOM_RAY, RAY_AND_SHOCKWAVE -> WAEpicFightAnimations.PHANTOM_LANCER_THRUST;
            case SHOCKWAVE -> WAEpicFightAnimations.PHANTOM_LANCER_SHOCKWAVE;
            default -> null;
        };
    }

    public static boolean hasTargetsAround(Player player) {
        AABB box = new AABB(player.position(), player.position()).inflate(SHOCKWAVE_RADIUS);
        return !player.level().getEntities(player, box).isEmpty();
    }
}
