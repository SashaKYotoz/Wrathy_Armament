package net.sashakyotoz.wrathy_armament.client.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.sashakyotoz.wrathy_armament.client.fx.WeaponTrailHooks;
import net.sashakyotoz.wrathy_armament.common.network.packets.AbilityStartedPacket;

public class WAClientPacketHandlers {
    public static void handleAbilityStarted(AbilityStartedPacket packet) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null)
            return;
        Entity entity = level.getEntity(packet.entityId());
        if (entity instanceof Player player && player != minecraft.player)
            WeaponTrailHooks.playForOtherPlayer(player, packet.animation());
    }
}
