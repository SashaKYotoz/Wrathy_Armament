package net.sashakyotoz.wrathy_armament.common.compat.epicfight;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.sashakyotoz.wrathy_armament.common.items.swords.PureNail;
import org.jetbrains.annotations.Nullable;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.types.StaticAnimation;

public class WAPureNailCharge implements WAChargeableInnateSkill.ChargeHandler {

    @Override
    public void holdTick(Player player, ItemStack stack, int chargeTicks) {
        if (stack.getItem() instanceof PureNail nail)
            nail.chargeTick(player, stack, chargeTicks - 1);
    }

    @Override
    public int release(Player player, ItemStack stack, int chargeTicks, boolean sneaking) {
        if (sneaking || !(stack.getItem() instanceof PureNail nail))
            return WAChargeableInnateSkill.NO_OUTCOME;
        PureNail.NailArt art = nail.releaseNailArt(player, stack, chargeTicks);
        return art == PureNail.NailArt.NONE ? WAChargeableInnateSkill.NO_OUTCOME : art.ordinal();
    }

    @Override
    public void releaseClient(Player player, ItemStack stack, int chargeTicks, int outcome) {
        PureNail.NailArt art = artOf(outcome);
        if (art == PureNail.NailArt.NONE || !(stack.getItem() instanceof PureNail nail))
            return;
        player.getCooldowns().removeCooldown(nail);
        nail.performNailArt(player, stack, art);
    }

    @Override
    public @Nullable AnimationManager.AnimationAccessor<? extends StaticAnimation> clip(int outcome) {
        return switch (artOf(outcome)) {
            case PALE_ARC -> WAEpicFightAnimations.PURE_NAIL_PALE_ARC;
            case DASH_SLASH -> WAEpicFightAnimations.PURE_NAIL_DASH_SLASH;
            case CYCLONE_SLASH -> WAEpicFightAnimations.PURE_NAIL_CYCLONE_SLASH;
            default -> null;
        };
    }

    @Override
    public @Nullable AnimationManager.AnimationAccessor<? extends StaticAnimation> chargingClip(boolean sneaking) {
        return sneaking ? WAEpicFightAnimations.PURE_NAIL_MEND : WAEpicFightAnimations.PURE_NAIL_CHARGE;
    }

    public static PureNail.NailArt artOf(int outcome) {
        PureNail.NailArt[] arts = PureNail.NailArt.values();
        return outcome > 0 && outcome < arts.length ? arts[outcome] : PureNail.NailArt.NONE;
    }
}
