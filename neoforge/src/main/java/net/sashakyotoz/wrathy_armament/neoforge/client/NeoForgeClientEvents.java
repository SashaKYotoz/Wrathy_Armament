package net.sashakyotoz.wrathy_armament.neoforge.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.utils.OnClientActionsTrigger;

@EventBusSubscriber(modid = WrathyArmament.MOD_ID, value = Dist.CLIENT)
public class NeoForgeClientEvents {
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        OnClientActionsTrigger.onClientTick();
    }

    @SubscribeEvent
    public static void onCameraSetup(ViewportEvent.ComputeCameraAngles event) {
        OnClientActionsTrigger.CameraAngles angles = OnClientActionsTrigger.computeCameraAngles(event.getYaw(), event.getPitch(), event.getRoll());
        event.setYaw(angles.yaw());
        event.setPitch(angles.pitch());
        event.setRoll(angles.roll());
    }

    @SubscribeEvent
    public static void onFogColorSetup(ViewportEvent.ComputeFogColor event) {
        if (OnClientActionsTrigger.shouldWhitenFog(event.getCamera())) {
            event.setRed(1);
            event.setGreen(1);
            event.setBlue(1);
        }
    }
}
