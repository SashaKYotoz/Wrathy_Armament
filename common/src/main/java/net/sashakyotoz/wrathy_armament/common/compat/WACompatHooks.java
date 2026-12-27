package net.sashakyotoz.wrathy_armament.common.compat;

import net.minecraft.world.entity.player.Player;

import java.util.function.Consumer;
import java.util.function.Predicate;

public class WACompatHooks {
    public static Predicate<Player> abilityInputTakenOver = player -> false;
    public static Predicate<Player> compatDrivenAttack = player -> false;
    public static Predicate<Player> compatAnimating = player -> false;
    public static Consumer<Player> compatAttackEnder = player -> {
    };

    public static boolean isAbilityInputTakenOver(Player player) {
        return abilityInputTakenOver.test(player);
    }

    public static boolean isCompatDrivenAttack(Player player) {
        return compatDrivenAttack.test(player);
    }

    public static boolean isCompatAnimating(Player player) {
        return compatAnimating.test(player);
    }

    public static void endCompatAttack(Player player) {
        compatAttackEnder.accept(player);
    }
}
