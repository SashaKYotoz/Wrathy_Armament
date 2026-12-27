package net.sashakyotoz.wrathy_armament.client.fx;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.sashakyotoz.wrathy_armament.common.items.data.SwordsData;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;

public class PlayerAbilityOutline {
    public static boolean hasDefense(Player player) {
        ItemStack stack = player.getMainHandItem();
        return stack.is(WrathyArmamentItems.MISTSPLITTER_REFORGED.get()) && SwordsData.isDefenseModeOn(stack);
    }

    public static boolean hasAdrenalin(Player player) {
        ItemStack stack = player.getMainHandItem();
        return stack.is(WrathyArmamentItems.HALF_ZATOICHI.get()) && SwordsData.isInAdrenalinMode(stack);
    }

    public static boolean shouldRender(Player player) {
        return !player.isInvisible() && (hasDefense(player) || hasAdrenalin(player));
    }

    public static int color(Player player) {
        boolean defense = hasDefense(player);
        boolean adrenalin = hasAdrenalin(player);
        if (defense && adrenalin)
            return 0xFFFFFF;
        if (adrenalin)
            return 0xFFFF00;
        return switch (SwordsData.getDefenceType(player.getMainHandItem())) {
            case "air" -> 0xFFFFFF;
            case "earth" -> 0x33E626;
            case "elemental" -> 0xFF00FF;
            case "water" -> 0x0000FF;
            default -> 0xFF4000;
        };
    }
}
