package net.sashakyotoz.wrathy_armament.forge.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.utils.OnClientActionsTrigger;

@Mod.EventBusSubscriber(modid = WrathyArmament.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeClientEvents {
    @SubscribeEvent
    public static void onClientPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.side.isClient())
            OnClientActionsTrigger.onClientPlayerTick();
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
