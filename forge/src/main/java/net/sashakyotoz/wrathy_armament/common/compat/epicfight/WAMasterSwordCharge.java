package net.sashakyotoz.wrathy_armament.common.compat.epicfight;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.sashakyotoz.wrathy_armament.common.items.swords.MasterSword;
import org.jetbrains.annotations.Nullable;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.types.StaticAnimation;

public class WAMasterSwordCharge implements WAChargeableInnateSkill.ChargeHandler {
    public static final int SPIN_SLASH = 1;
    public static final int WIND_SLASH = 2;
    public static final int AURA_TICKS = 10;

    @Override
    public void holdTick(Player player, ItemStack stack, int chargeTicks) {
        if (stack.getItem() instanceof MasterSword masterSword)
            masterSword.onUseTick(player.level(), player, stack, masterSword.getUseDuration(stack) - chargeTicks);
    }

    @Override
    public int release(Player player, ItemStack stack, int chargeTicks, boolean sneaking) {
        if (!(stack.getItem() instanceof MasterSword masterSword))
            return WAChargeableInnateSkill.NO_OUTCOME;
        if (!sneaking) {
            masterSword.rightClick(player, stack);
            return SPIN_SLASH;
        }
        if (chargeTicks < AURA_TICKS) {
            masterSword.rightClickOnShiftClick(player, stack);
            return WIND_SLASH;
        }
        return WAChargeableInnateSkill.NO_OUTCOME;
    }

    @Override
    public void releaseClient(Player player, ItemStack stack, int chargeTicks, int outcome) {
        if (!(stack.getItem() instanceof MasterSword masterSword))
            return;
        player.getCooldowns().removeCooldown(masterSword);
        if (outcome == SPIN_SLASH)
            masterSword.rightClick(player, stack);
        else if (outcome == WIND_SLASH)
            masterSword.rightClickOnShiftClick(player, stack);
    }

    @Override
    public @Nullable AnimationManager.AnimationAccessor<? extends StaticAnimation> clip(int outcome) {
        return switch (outcome) {
            case SPIN_SLASH -> WAEpicFightAnimations.MASTER_SWORD_SPIN_SLASH;
            case WIND_SLASH -> WAEpicFightAnimations.MASTER_SWORD_WIND_SLASH;
            default -> null;
        };
    }
}
