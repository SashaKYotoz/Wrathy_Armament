package net.sashakyotoz.wrathy_armament.utils;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegistries;

import java.util.HashMap;

public class OnClientActionsTrigger {
    public static HashMap<String, Triple<Integer, Integer, Integer>> playerCameraData = new HashMap<>();
    public static Vec3 vec3 = new Vec3(0, -256, 0);

    public static void onClientPlayerTick() {
        playerCameraData.replaceAll((uuid, triple) -> {
            int shakingTime = triple.a > 0 ? triple.a - 1 : 0;
            int rollingTime = triple.b > 0 ? triple.b - 15 : 0;
            int rotatingTime = triple.c > 0 ? triple.c - 15 : 0;
            return new Triple<>(shakingTime, rollingTime, rotatingTime);
        });
    }

    public static CameraAngles computeCameraAngles(float yaw, float pitch, float roll) {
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
                    pitch = (float) (pitch + intensity * Math.cos(ticksExistedDelta * 3 + 2) * 25);
                    yaw = (float) (yaw + intensity * Math.cos(ticksExistedDelta * 5 + 1) * 25);
                    roll = (float) (roll + intensity * Math.cos(ticksExistedDelta * 4) * 25);
                }
            }
            if (!minecraft.isPaused()) {
                if (minecraft.options.getCameraType().isFirstPerson() && rollingTime > 0)
                    pitch = -(pitch + rollingTime);
                if (minecraft.options.getCameraType().isFirstPerson() && rotatingTime > 0)
                    yaw = yaw + rotatingTime;
            }
        }
        return new CameraAngles(yaw, pitch, roll);
    }

    public static boolean shouldWhitenFog(Camera camera) {
        return camera.getEntity() instanceof LivingEntity entity && entity.hasEffect(WrathyArmamentMiscRegistries.BRIGHTNESS.get());
    }

    public record CameraAngles(float yaw, float pitch, float roll) {
    }
}
