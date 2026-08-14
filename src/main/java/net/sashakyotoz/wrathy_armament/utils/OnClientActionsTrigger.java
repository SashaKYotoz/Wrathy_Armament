package net.sashakyotoz.wrathy_armament.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.sashakyotoz.wrathy_armament.WrathyArmament;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegistries;
import org.antlr.v4.runtime.misc.Triple;

import java.util.HashMap;

@Mod.EventBusSubscriber(modid = WrathyArmament.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class OnClientActionsTrigger {
    public static HashMap<String, Triple<Integer, Integer, Integer>> playerCameraData = new HashMap<>();
    public static Vec3 vec3 = new Vec3(0, -256, 0);

    @SubscribeEvent
    public static void onClientPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.side.isClient()) {
            playerCameraData.replaceAll((uuid, triple) -> {
                int shakingTime = triple.a > 0 ? triple.a - 1 : 0;
                int rollingTime = triple.b > 0 ? triple.b - 15 : 0;
                int rotatingTime = triple.c > 0 ? triple.c - 15 : 0;
                return new Triple<>(shakingTime, rollingTime, rotatingTime);
            });
        }
    }

    @SubscribeEvent
    public static void onCameraSetup(ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getCameraEntity() instanceof Player player && !player.isSpectator()) {
            String playerUUID = player.getUUID().toString();
            playerCameraData.computeIfAbsent(playerUUID, k -> new Triple<>(0, 0, 0));
            Triple<Integer, Integer, Integer> cameraData = playerCameraData.get(playerUUID);
            int shakingTime = cameraData.a;
            int rollingTime = cameraData.b;
            int rotatingTime = cameraData.c;

            if (player.distanceToSqr(vec3) < 24) {
                float delta = minecraft.getFrameTime();
                float ticksExistedDelta = player.tickCount + delta;
                float intensity = 0.025f;
                if (!minecraft.isPaused() && shakingTime > 0) {
                    event.setPitch((float) (event.getPitch() + intensity * Math.cos(ticksExistedDelta * 3 + 2) * 25));
                    event.setYaw((float) (event.getYaw() + intensity * Math.cos(ticksExistedDelta * 5 + 1) * 25));
                    event.setRoll((float) (event.getRoll() + intensity * Math.cos(ticksExistedDelta * 4) * 25));
                }
            }
            if (!minecraft.isPaused()) {
                if (minecraft.options.getCameraType().isFirstPerson() && rollingTime > 0)
                    event.setPitch(-(event.getPitch() + rollingTime));
                if (minecraft.options.getCameraType().isFirstPerson() && rotatingTime > 0)
                    event.setYaw(event.getYaw() + rotatingTime);
            }
        }
    }

    @SubscribeEvent
    public static void onFogColorSetup(ViewportEvent.ComputeFogColor event) {
        if (event.getCamera().getEntity() instanceof LivingEntity entity && entity.hasEffect(WrathyArmamentMiscRegistries.BRIGHTNESS.get())) {
            event.setRed(1);
            event.setGreen(1);
            event.setBlue(1);
        }
    }
}