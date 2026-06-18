package com.arpgcamera.client.input;

import com.arpgcamera.api.ArpgCameraApi;
import com.arpgcamera.api.CameraSnapshot;
import com.arpgcamera.ArpgCameraMod;
import com.arpgcamera.config.ArpgCameraClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;

public final class ArpgMovementController {
    private static long lastDebugLogTick = -1L;

    private ArpgMovementController() {
    }

    public static void clientTick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null
                || !ArpgCameraClientConfig.ENABLED.get()
                || !shouldApplyArpgMovement()) {
            ArpgMovementState.clear();
        }
    }

    public static void clientTickPost() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !shouldApplyArpgMovement()) {
            return;
        }

        if (ArpgMovementState.hasMovement()) {
            alignFlatFacing(minecraft.player, ArpgMovementState.targetYaw());
        }
    }

    public static void movementInputUpdate(MovementInputUpdateEvent event) {
        Player eventPlayer = event.getEntity();
        Minecraft minecraft = Minecraft.getInstance();
        if (!(eventPlayer instanceof LocalPlayer player)
                || player != minecraft.player
                || !shouldApplyArpgMovement()) {
            ArpgMovementState.clear();
            return;
        }

        Input input = event.getInput();
        applyCameraRelativeMovement(player, input);
    }

    public static void applyCameraRelativeMovement(LocalPlayer player, Input input) {
        if (!shouldApplyArpgMovement()) {
            return;
        }

        double screenX = 0.0D;
        double screenZ = 0.0D;
        if (input.up) {
            screenZ += 1.0D;
        }
        if (input.down) {
            screenZ -= 1.0D;
        }
        if (input.left) {
            screenX -= 1.0D;
        }
        if (input.right) {
            screenX += 1.0D;
        }
        if (screenX != 0.0D || screenZ != 0.0D) {
            ClickMoveController.stopClickSprint(player);
            ClickMoveState.clear();
        }
        if (screenX == 0.0D && screenZ == 0.0D) {
            if (!applyClickMove(player, input)) {
                ArpgMovementState.clear();
                ClickMoveController.stopClickSprint(player);
                input.forwardImpulse = 0.0F;
                input.leftImpulse = 0.0F;
            }
            return;
        }

        float cameraYawDegrees = ArpgCameraApi.getCameraSnapshot()
                .map(CameraSnapshot::yaw)
                .orElse(ArpgCameraClientConfig.YAW.get().floatValue());
        double cameraYaw = Math.toRadians(cameraYawDegrees);
        Vec3 screenUp = new Vec3(-Math.sin(cameraYaw), 0.0D, Math.cos(cameraYaw)).normalize();
        Vec3 screenRight = new Vec3(-screenUp.z, 0.0D, screenUp.x).normalize();
        Vec3 desired = screenUp.scale(screenZ).add(screenRight.scale(screenX));
        double desiredLength = Math.min(1.0D, desired.length());
        desired = desired.normalize();

        float yaw = (float) (Mth.atan2(desired.z, desired.x) * Mth.RAD_TO_DEG) - 90.0F;
        float movementStrength = (float) desiredLength;
        alignFlatFacing(player, yaw);
        input.forwardImpulse = movementStrength;
        input.leftImpulse = 0.0F;
        ArpgMovementState.set(yaw, movementStrength, cameraYawDegrees, desired, input.forwardImpulse, input.leftImpulse);
        logDebugInfo(player, input);
    }

    private static boolean applyClickMove(LocalPlayer player, Input input) {
        if (!ClickMoveState.hasTarget()) {
            return false;
        }

        Vec3 target = ClickMoveState.target().orElseThrow();
        Vec3 delta = target.subtract(player.position());
        Vec3 horizontal = new Vec3(delta.x, 0.0D, delta.z);
        double distance = horizontal.length();
        if (distance <= ArpgCameraClientConfig.CLICK_MOVE_STOP_DISTANCE.get()) {
            ClickMoveController.stopClickSprint(player);
            ClickMoveState.clear();
            return false;
        }

        Vec3 desired = horizontal.normalize();
        float yaw = (float) (Mth.atan2(desired.z, desired.x) * Mth.RAD_TO_DEG) - 90.0F;
        alignFlatFacing(player, yaw);
        input.forwardImpulse = 1.0F;
        input.leftImpulse = 0.0F;
        if (ArpgCameraClientConfig.CLICK_MOVE_SPRINT.get()) {
            player.setSprinting(true);
            ClickMoveState.setSprinting(true);
        } else {
            ClickMoveController.stopClickSprint(player);
        }
        float cameraYawDegrees = ArpgCameraApi.getCameraSnapshot()
                .map(CameraSnapshot::yaw)
                .orElse(ArpgCameraClientConfig.YAW.get().floatValue());
        ArpgMovementState.set(yaw, 1.0F, cameraYawDegrees, desired, input.forwardImpulse, input.leftImpulse);
        logDebugInfo(player, input);
        return true;
    }

    public static boolean shouldApplyArpgMovement() {
        return ArpgCameraClientConfig.ENABLED.get()
                && ArpgCameraClientConfig.CAMERA_RELATIVE_MOVEMENT.get();
    }

    private static void alignFlatFacing(LocalPlayer player, float yaw) {
        player.setYRot(yaw);
        player.setYHeadRot(yaw);
        player.setYBodyRot(yaw);
        player.setXRot(0.0F);
    }

    private static void logDebugInfo(LocalPlayer player, Input input) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!ArpgCameraClientConfig.DEBUG_CAMERA_LOG.get() || minecraft.level == null) {
            return;
        }

        long gameTime = minecraft.level.getGameTime();
        if (gameTime == lastDebugLogTick || gameTime % 20L != 0L) {
            return;
        }

        lastDebugLogTick = gameTime;
        ArpgCameraMod.LOGGER.info(
                "ARPG movement debug: active={} cameraYaw={} targetYaw={} playerYaw={} headYaw={} bodyYaw={} inputForward={} inputLeft={} desiredDir={}",
                ArpgMovementState.hasMovement(),
                ArpgMovementState.cameraYaw(),
                ArpgMovementState.targetYaw(),
                player.getYRot(),
                player.getYHeadRot(),
                player.yBodyRot,
                input.forwardImpulse,
                input.leftImpulse,
                shortVec(ArpgMovementState.desiredWorldDirection())
        );
    }

    private static String shortVec(Vec3 vec) {
        return String.format("(%.2f, %.2f, %.2f)", vec.x, vec.y, vec.z);
    }
}
