package net.sashakyotoz.wrathy_armament.client.compat;

import net.bettercombat.api.MinecraftClient_BetterCombat;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public class BetterCombatCompat {

    public static boolean isWeaponSwingInProgress() {
        return Minecraft.getInstance() instanceof MinecraftClient_BetterCombat bcPlayer && bcPlayer.isWeaponSwingInProgress();
    }

    public static void cancelUpswing(Player player) {
        Minecraft minecraft = Minecraft.getInstance();
        if (player == minecraft.player && minecraft instanceof MinecraftClient_BetterCombat client && client.isWeaponSwingInProgress())
            client.cancelUpswing();
    }
}
