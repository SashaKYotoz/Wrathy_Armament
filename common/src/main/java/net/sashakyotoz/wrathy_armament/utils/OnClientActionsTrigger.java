package net.sashakyotoz.wrathy_armament.utils;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.sashakyotoz.wrathy_armament.client.compat.PlayerAnimationCompat;
import net.sashakyotoz.wrathy_armament.registers.WrathyArmamentMiscRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class OnClientActionsTrigger {
    private static Vec3 shakeCenter = Vec3.ZERO;
    private static int shakeTicks;
    private static final List<ClientWork> clientWorkQueue = new ArrayList<>();
    private static ClientLevel lastLevel;
    private static final HashMap<String, CameraSpin> cameraSpins = new HashMap<>();
    private static long clientTicks;

    public static void queueClientWork(int ticks, Runnable action) {
        clientWorkQueue.add(new ClientWork(action, ticks));
    }

    public static void shakeCamera(Vec3 center, int ticks) {
        shakeCenter = center;
        shakeTicks = ticks;
    }

    public static void playCameraSpins(Player player, int[] spinStarts, int spinTicks, float yawDegrees, float pitchDegrees) {
        playCameraSpins(player, spinStarts, spinTicks, yawDegrees, pitchDegrees, false);
    }

    public static void playCameraSpins(Player player, int[] spinStarts, int spinTicks, float yawDegrees, float pitchDegrees, boolean easeOut) {
        cameraSpins.put(player.getStringUUID(), new CameraSpin(clientTicks, spinStarts.clone(), spinTicks, yawDegrees, pitchDegrees, easeOut));
    }

    public static float cameraSpinProgress(CameraSpin spin, float partialTick) {
        float time = clientTicks - spin.startTick() + partialTick;
        for (int start : spin.starts()) {
            if (time >= start && time < start + spin.spinTicks()) {
                float progress = (time - start) / spin.spinTicks();
                float eased = spin.easeOut() ? 1.0F - (1.0F - progress) * (1.0F - progress) : progress < 0.5F ? 2.0F * progress * progress : 1.0F - (float) Math.pow(-2.0F * progress + 2.0F, 2) / 2.0F;
                return 1.0F - eased;
            }
        }
        return 0.0F;
    }

    public static void clearClientWork() {
        clientWorkQueue.clear();
    }

    public static void onClientTick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != lastLevel) {
            lastLevel = minecraft.level;
            clearClientWork();
            cameraSpins.clear();
            shakeTicks = 0;
        }
        if (minecraft.level == null || minecraft.isPaused())
            return;
        clientTicks++;
        cameraSpins.values().removeIf(spin -> clientTicks - spin.startTick() > spin.lastTick());
        if (shakeTicks > 0)
            shakeTicks--;
        runClientWork();
        if (OnActionsTrigger.isPlayerAnimatorIn())
            PlayerAnimationCompat.tick();
    }

    private static void runClientWork() {
        if (clientWorkQueue.isEmpty())
            return;
        List<ClientWork> due = new ArrayList<>();
        for (ClientWork work : clientWorkQueue) {
            work.ticks--;
            if (work.ticks <= 0)
                due.add(work);
        }
        clientWorkQueue.removeAll(due);
        due.forEach(work -> work.action.run());
    }

    public static CameraAngles computeCameraAngles(float yaw, float pitch, float roll) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getCameraEntity() instanceof Player player && !player.isSpectator()) {
            String playerUUID = player.getUUID().toString();
            if (player.distanceToSqr(shakeCenter) < 24) {
                float delta = minecraft.getTimer().getGameTimeDeltaPartialTick(true);
                float ticksExistedDelta = player.tickCount + delta;
                float intensity = 0.025f;
                if (!minecraft.isPaused() && shakeTicks > 0) {
                    pitch = (float) (pitch + intensity * Math.cos(ticksExistedDelta * 3 + 2) * 25);
                    yaw = (float) (yaw + intensity * Math.cos(ticksExistedDelta * 5 + 1) * 25);
                    roll = (float) (roll + intensity * Math.cos(ticksExistedDelta * 4) * 25);
                }
            }
            if (!minecraft.isPaused()) {
                CameraSpin spin = cameraSpins.get(playerUUID);
                if (minecraft.options.getCameraType().isFirstPerson() && spin != null) {
                    float remaining = cameraSpinProgress(spin, minecraft.getTimer().getGameTimeDeltaPartialTick(true));
                    yaw = yaw + spin.yawDegrees() * remaining;
                    pitch = pitch + spin.pitchDegrees() * remaining;
                }
            }
        }
        return new CameraAngles(yaw, pitch, roll);
    }

    public static boolean shouldWhitenFog(Camera camera) {
        return camera.getEntity() instanceof LivingEntity entity && entity.hasEffect(WrathyArmamentMiscRegistries.BRIGHTNESS.getAsHolder());
    }

    public record CameraAngles(float yaw, float pitch, float roll) {
    }

    public record CameraSpin(long startTick, int[] starts, int spinTicks, float yawDegrees, float pitchDegrees, boolean easeOut) {
        public int lastTick() {
            int last = 0;
            for (int start : starts)
                last = Math.max(last, start + spinTicks);
            return last;
        }
    }

    static class ClientWork {
        final Runnable action;
        int ticks;

        ClientWork(Runnable action, int ticks) {
            this.action = action;
            this.ticks = ticks;
        }
    }
}
