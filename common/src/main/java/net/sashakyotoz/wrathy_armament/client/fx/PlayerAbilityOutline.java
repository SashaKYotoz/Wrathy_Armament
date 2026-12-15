package net.sashakyotoz.wrathy_armament.client.fx;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.sashakyotoz.wrathy_armament.common.items.data.SwordsData;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentItems;

public class PlayerAbilityOutline {
    public static final int ADRENALIN_COLOR = 0xFFFF00;
    public static final int BOTH_COLOR = 0xFFFFFF;
    public static final int AIR_COLOR = 0xFFFFFF;
    public static final int EARTH_COLOR = 0x33E626;
    public static final int ELEMENTAL_COLOR = 0xFF00FF;
    public static final int WATER_COLOR = 0x0000FF;
    public static final int FIRE_COLOR = 0xFF4000;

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
            return BOTH_COLOR;
        if (adrenalin)
            return ADRENALIN_COLOR;
        return switch (SwordsData.getDefenceType(player.getMainHandItem())) {
            case "air" -> AIR_COLOR;
            case "earth" -> EARTH_COLOR;
            case "elemental" -> ELEMENTAL_COLOR;
            case "water" -> WATER_COLOR;
            default -> FIRE_COLOR;
        };
    }
}
