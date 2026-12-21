package net.sashakyotoz.wrathy_armament.common.compat.epicfight;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.sashakyotoz.wrathy_armament.common.entities.technical.BladeOfChaosEntity;
import net.sashakyotoz.wrathy_armament.common.items.data.SwordsData;
import net.sashakyotoz.wrathy_armament.common.items.swords.BladeOfChaos;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import org.jetbrains.annotations.Nullable;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.types.StaticAnimation;

public class WABladeOfChaosCharge implements WAChargeableInnateSkill.ChargeHandler {
    public static final int THROW_CRUSH = 1;
    public static final int THROW_SWEEP = 2;
    public static final int CYCLONE = 3;
    public static final int SWITCH = 4;
    public static final float CYCLONE_POWER = 0.9F;
    public static final float SWITCH_POWER = 0.8F;

    @Override
    public void holdTick(Player player, ItemStack stack, int chargeTicks) {
        if (stack.getItem() instanceof BladeOfChaos blade)
            blade.onUseTick(player.level(), player, stack, blade.getUseDuration(stack) - chargeTicks);
    }

    @Override
    public int release(Player player, ItemStack stack, int chargeTicks, boolean sneaking) {
        if (!(stack.getItem() instanceof BladeOfChaos blade) || !(player.getOffhandItem().getItem() instanceof BladeOfChaos))
            return WAChargeableInnateSkill.NO_OUTCOME;
        float power = OnActionsTrigger.getPowerOverTime(chargeTicks);
        if (!sneaking) {
            int outcome = isCrush(stack) ? THROW_CRUSH : THROW_SWEEP;
            blade.rightClick(player, stack);
            return outcome;
        }
        blade.releaseCharge(stack, player.level(), player, chargeTicks);
        if (power > CYCLONE_POWER)
            return CYCLONE;
        if (power < SWITCH_POWER)
            return SWITCH;
        return WAChargeableInnateSkill.NO_OUTCOME;
    }

    @Override
    public void releaseClient(Player player, ItemStack stack, int chargeTicks, int outcome) {
        if (!(stack.getItem() instanceof BladeOfChaos blade))
            return;
        if (outcome == THROW_CRUSH || outcome == THROW_SWEEP)
            blade.rightClick(player, stack);
        else if (outcome == CYCLONE)
            blade.releaseCharge(stack, player.level(), player, chargeTicks);
    }

    @Override
    public @Nullable AnimationManager.AnimationAccessor<? extends StaticAnimation> clip(int outcome) {
        return switch (outcome) {
            case THROW_CRUSH -> WAEpicFightAnimations.BLADE_OF_CHAOS_CRUSH_THROW;
            case THROW_SWEEP -> WAEpicFightAnimations.BLADE_OF_CHAOS_SWEEP_THROW;
            case CYCLONE -> WAEpicFightAnimations.BLADE_OF_CHAOS_CYCLONE;
            default -> null;
        };
    }

    public static boolean isCrush(ItemStack stack) {
        return BladeOfChaosEntity.PossibleBehavior.values()[SwordsData.getStateIndex(stack)] == BladeOfChaosEntity.PossibleBehavior.CRUSH;
    }
}
