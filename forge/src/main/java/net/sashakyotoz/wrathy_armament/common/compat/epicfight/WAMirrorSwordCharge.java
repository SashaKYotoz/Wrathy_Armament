package net.sashakyotoz.wrathy_armament.common.compat.epicfight;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.sashakyotoz.wrathy_armament.common.items.data.SwordsData;
import net.sashakyotoz.wrathy_armament.common.items.swords.MirrorSword;
import net.sashakyotoz.wrathy_armament.utils.OnActionsTrigger;
import org.jetbrains.annotations.Nullable;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.types.StaticAnimation;

public class WAMirrorSwordCharge implements WAChargeableInnateSkill.ChargeHandler {
    public static final int MIRROR_PUSH = 1;
    public static final int MIRROR_BEAM = 2;
    public static final float BEAM_POWER = 0.5F;

    @Override
    public boolean canStart(Player player, ItemStack stack, boolean sneaking) {
        return sneaking || SwordsData.getDamageKeep(stack) > 0;
    }

    @Override
    public void holdTick(Player player, ItemStack stack, int chargeTicks) {
        if (stack.getItem() instanceof MirrorSword mirrorSword && !player.isShiftKeyDown())
            mirrorSword.onUseTick(player.level(), player, stack, mirrorSword.getUseDuration(stack) - chargeTicks);
    }

    @Override
    public int release(Player player, ItemStack stack, int chargeTicks, boolean sneaking) {
        if (!(stack.getItem() instanceof MirrorSword mirrorSword))
            return WAChargeableInnateSkill.NO_OUTCOME;
        if (player.isShiftKeyDown()) {
            mirrorSword.rightClickOnShiftClick(player, stack);
            return MIRROR_PUSH;
        }
        boolean beam = OnActionsTrigger.getPowerOverTime(chargeTicks) > BEAM_POWER && SwordsData.getDamageKeep(stack) > 0;
        mirrorSword.releaseCharge(stack, player.level(), player, chargeTicks);
        return beam ? MIRROR_BEAM : WAChargeableInnateSkill.NO_OUTCOME;
    }

    @Override
    public void releaseClient(Player player, ItemStack stack, int chargeTicks, int outcome) {
        if (!(stack.getItem() instanceof MirrorSword mirrorSword))
            return;
        if (outcome == MIRROR_PUSH) {
            player.getCooldowns().removeCooldown(mirrorSword);
            mirrorSword.rightClickOnShiftClick(player, stack);
        } else if (outcome == MIRROR_BEAM) {
            mirrorSword.releaseCharge(stack, player.level(), player, chargeTicks);
        }
    }

    @Override
    public @Nullable AnimationManager.AnimationAccessor<? extends StaticAnimation> clip(int outcome) {
        return switch (outcome) {
            case MIRROR_PUSH -> WAEpicFightAnimations.MIRROR_SWORD_PUSH;
            case MIRROR_BEAM -> WAEpicFightAnimations.MIRROR_SWORD_BEAM;
            default -> null;
        };
    }
}
