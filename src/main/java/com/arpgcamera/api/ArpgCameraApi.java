package com.arpgcamera.api;

import com.arpgcamera.client.camera.ArpgCameraController;
import com.arpgcamera.client.mouse.MouseWorldService;
import com.arpgcamera.config.ArpgCameraClientConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.Optional;

@OnlyIn(Dist.CLIENT)
public final class ArpgCameraApi {
    private ArpgCameraApi() {
    }

    public static boolean isEnabled() {
        return ArpgCameraClientConfig.ENABLED.get();
    }

    public static Optional<CameraSnapshot> getCameraSnapshot() {
        return ArpgCameraController.getSnapshot();
    }

    public static Optional<MouseWorldRay> getMouseRay() {
        return MouseWorldService.getMouseRay();
    }

    public static Optional<MouseWorldHit> getMouseGroundHit() {
        return MouseWorldService.getGroundHit();
    }

    public static Optional<MouseWorldHit> getMouseBlockHit() {
        return MouseWorldService.getBlockHit();
    }

    public static boolean isMouseModeEnabled() {
        return ArpgCameraClientConfig.RELEASE_MOUSE_IN_ARPG_MODE.get();
    }

    public static void setMouseModeEnabled(boolean enabled) {
        ArpgCameraClientConfig.RELEASE_MOUSE_IN_ARPG_MODE.set(enabled);
    }

    public static boolean toggleMouseMode() {
        boolean enabled = !isMouseModeEnabled();
        setMouseModeEnabled(enabled);
        return enabled;
    }
}
