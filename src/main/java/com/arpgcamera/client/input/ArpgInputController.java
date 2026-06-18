package com.arpgcamera.client.input;

import com.arpgcamera.client.gui.ArpgCameraSettingsScreen;
import com.arpgcamera.config.ArpgCameraClientConfig;
import com.arpgcamera.config.ControlMode;
import com.arpgcamera.config.ProjectionMode;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class ArpgInputController {
    private static boolean mouseReleasedByMod;

    private ArpgInputController() {
    }

    public static void clientTick() {
        handleKeyMappings();
        updateMouseMode();
        ArpgMovementController.clientTick();
    }

    private static void handleKeyMappings() {
        while (ArpgKeyMappings.TOGGLE_ENABLED.consumeClick()) {
            boolean enabled = !ArpgCameraClientConfig.ENABLED.get();
            ArpgCameraClientConfig.ENABLED.set(enabled);
            if (enabled) {
                ensureThirdPersonBack();
            }
            showToggleMessage(enabled);
        }
        while (ArpgKeyMappings.TOGGLE_PROJECTION.consumeClick()) {
            ProjectionMode mode = ArpgCameraClientConfig.PROJECTION_MODE.get();
            ArpgCameraClientConfig.PROJECTION_MODE.set(mode.next());
        }
        while (ArpgKeyMappings.CYCLE_CONTROL_MODE.consumeClick()) {
            ControlMode mode = ArpgCameraClientConfig.CONTROL_MODE.get();
            ArpgCameraClientConfig.CONTROL_MODE.set(mode.next());
        }
        while (ArpgKeyMappings.TOGGLE_DEBUG.consumeClick()) {
            ArpgCameraClientConfig.DEBUG_OVERLAY.set(!ArpgCameraClientConfig.DEBUG_OVERLAY.get());
        }
        while (ArpgKeyMappings.OPEN_SETTINGS.consumeClick()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level != null) {
                minecraft.setScreen(new ArpgCameraSettingsScreen(minecraft.screen));
            }
        }
    }

    private static void updateMouseMode() {
        Minecraft minecraft = Minecraft.getInstance();
        if (ArpgCameraClientConfig.ENABLED.get()) {
            ensureThirdPersonBack();
        }
        boolean shouldRelease = shouldKeepMouseReleased();

        if (shouldRelease) {
            if (!mouseReleasedByMod || minecraft.mouseHandler.isMouseGrabbed()) {
                minecraft.mouseHandler.releaseMouse();
            }
            mouseReleasedByMod = true;
        } else if (!shouldRelease && mouseReleasedByMod) {
            if (minecraft.screen == null && minecraft.level != null) {
                minecraft.mouseHandler.grabMouse();
            }
            mouseReleasedByMod = false;
        }
    }

    private static void showToggleMessage(boolean enabled) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.player.displayClientMessage(Component.literal(enabled ? "ARPG Camera: ON" : "ARPG Camera: OFF"), true);
        }
    }

    public static boolean shouldKeepMouseReleased() {
        Minecraft minecraft = Minecraft.getInstance();
        return ArpgCameraClientConfig.ENABLED.get()
                && ArpgCameraClientConfig.RELEASE_MOUSE_IN_ARPG_MODE.get()
                && minecraft.level != null
                && minecraft.player != null
                && minecraft.screen == null;
    }

    private static void ensureThirdPersonBack() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null && minecraft.player != null && minecraft.options.getCameraType().isFirstPerson()) {
            minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        }
    }
}
