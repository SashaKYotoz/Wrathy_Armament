package net.sashakyotoz.wrathy_armament.client.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.common.network.packets.UpdateGroupedParticlePacket;

public final class WAClientPacketHandlers {
    private WAClientPacketHandlers() {
    }

    public static void handleGroupedParticle(UpdateGroupedParticlePacket packet) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null)
            return;

        if (packet.count() == 0) {
            try {
                level.addAlwaysVisibleParticle((ParticleOptions) packet.particle(), true, packet.x(), packet.y(), packet.z(), packet.xSpeed(), packet.ySpeed(), packet.zSpeed());
            } catch (Throwable throwable) {
                WrathyArmament.log().warn("Could not spawn particle effect " + packet.particle());
            }
        } else {
            for (int i = 0; i < packet.count(); ++i) {
                double xOffset = level.random.nextGaussian() * packet.xDist();
                double yOffset = level.random.nextGaussian() * packet.yDist();
                double zOffset = level.random.nextGaussian() * packet.zDist();
                try {
                    level.addAlwaysVisibleParticle((ParticleOptions) packet.particle(), true, packet.x() + xOffset, packet.y() + yOffset, packet.z() + zOffset, packet.xSpeed(), packet.ySpeed(), packet.zSpeed());
                } catch (Throwable throwable) {
                    WrathyArmament.log().warn("Could not spawn particle effect " + packet.particle());
                }
            }
        }
    }
}
