package com.arpgcamera.api;

import net.minecraft.world.phys.Vec3;

public record CameraSnapshot(
        Vec3 position,
        Vec3 target,
        float yaw,
        float pitch,
        double distance,
        ProjectionModeView projectionMode,
        double perspectiveFov,
        double orthoHeight,
        ControlModeView controlMode
) {
}
