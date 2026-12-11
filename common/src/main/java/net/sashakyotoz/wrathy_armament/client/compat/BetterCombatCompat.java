package net.sashakyotoz.wrathy_armament.client.compat;

import net.bettercombat.api.MinecraftClient_BetterCombat;
import net.minecraft.client.Minecraft;

public class BetterCombatCompat {

    public static boolean isWeaponSwingInProgress() {
        return Minecraft.getInstance() instanceof MinecraftClient_BetterCombat bcPlayer && bcPlayer.isWeaponSwingInProgress();
    }
}