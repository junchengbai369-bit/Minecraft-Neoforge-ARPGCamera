package com.arpgcamera.client.camera;

import com.arpgcamera.config.ArpgCameraClientConfig;
import com.arpgcamera.config.ControlMode;
import com.arpgcamera.config.ProjectionMode;

public record CameraSettings(
        boolean enabled,
        ProjectionMode projectionMode,
        double yaw,
        double pitch,
        double distance,
        double targetYOffset,
        double smoothing,
        double perspectiveFov,
        double orthoHeight,
        ControlMode controlMode,
        double mouseRayDistance
) {
    public static CameraSettings current() {
        return new CameraSettings(
                ArpgCameraClientConfig.ENABLED.get(),
                ArpgCameraClientConfig.PROJECTION_MODE.get(),
                ArpgCameraClientConfig.YAW.get(),
                ArpgCameraClientConfig.PITCH.get(),
                ArpgCameraClientConfig.DISTANCE.get(),
                ArpgCameraClientConfig.TARGET_Y_OFFSET.get(),
                ArpgCameraClientConfig.SMOOTHING.get(),
                ArpgCameraClientConfig.PERSPECTIVE_FOV.get(),
                ArpgCameraClientConfig.ORTHO_HEIGHT.get(),
                ArpgCameraClientConfig.CONTROL_MODE.get(),
                ArpgCameraClientConfig.MOUSE_RAY_DISTANCE.get()
        );
    }
}
