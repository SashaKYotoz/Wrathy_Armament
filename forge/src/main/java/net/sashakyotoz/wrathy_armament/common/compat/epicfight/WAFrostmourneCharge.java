package net.sashakyotoz.wrathy_armament.common.compat.epicfight;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.sashakyotoz.wrathy_armament.common.items.swords.Frostmourne;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import org.jetbrains.annotations.Nullable;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.types.StaticAnimation;

public class WAFrostmourneCharge implements WAChargeableInnateSkill.ChargeHandler {
    public static final int SOMERSAULT = 1;
    public static final int SOUL_RAIN = 2;
    public static final int RAISE_DEAD = 3;
    public static final float SOUL_RAIN_POWER = 0.9F;

    @Override
    public void holdTick(Player player, ItemStack stack, int chargeTicks) {
        if (stack.getItem() instanceof Frostmourne frostmourne)
            frostmourne.onUseTick(player.level(), player, stack, frostmourne.getUseDuration(stack) - chargeTicks);
    }

    @Override
    public int release(Player player, ItemStack stack, int chargeTicks, boolean sneaking) {
        if (!(stack.getItem() instanceof Frostmourne frostmourne))
            return WAChargeableInnateSkill.NO_OUTCOME;
        boolean wasOnCooldown = player.getCooldowns().isOnCooldown(frostmourne);
        if (player.isShiftKeyDown()) {
            frostmourne.rightClickOnShiftClick(player, stack);
            return !wasOnCooldown && player.getCooldowns().isOnCooldown(frostmourne) ? RAISE_DEAD : WAChargeableInnateSkill.NO_OUTCOME;
        }
        frostmourne.releaseCharge(stack, player.level(), player, chargeTicks);
        if (OnActionsTrigger.getPowerOverTime(chargeTicks) > SOUL_RAIN_POWER)
            return SOUL_RAIN;
        return !wasOnCooldown && player.getCooldowns().isOnCooldown(frostmourne) ? SOMERSAULT : WAChargeableInnateSkill.NO_OUTCOME;
    }

    @Override
    public void releaseClient(Player player, ItemStack stack, int chargeTicks, int outcome) {
        if (!(stack.getItem() instanceof Frostmourne frostmourne))
            return;
        if (outcome == SOMERSAULT) {
            player.getCooldowns().removeCooldown(frostmourne);
            frostmourne.releaseCharge(stack, player.level(), player, chargeTicks);
        } else if (outcome == SOUL_RAIN) {
            frostmourne.releaseCharge(stack, player.level(), player, chargeTicks);
        }
    }

    @Override
    public @Nullable AnimationManager.AnimationAccessor<? extends StaticAnimation> clip(int outcome) {
        return switch (outcome) {
            case SOMERSAULT -> WAEpicFightAnimations.FROSTMOURNE_SOMERSAULT;
            case SOUL_RAIN -> WAEpicFightAnimations.FROSTMOURNE_SOUL_RAIN;
            case RAISE_DEAD -> WAEpicFightAnimations.FROSTMOURNE_RAISE_DEAD;
            default -> null;
        };
    }
}
