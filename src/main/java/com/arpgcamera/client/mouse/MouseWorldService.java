package com.arpgcamera.client.mouse;

import com.arpgcamera.api.MouseWorldHit;
import com.arpgcamera.api.MouseWorldRay;

import java.util.Optional;

public final class MouseWorldService {
    private MouseWorldService() {
    }

    public static Optional<MouseWorldRay> getMouseRay() {
        return MouseRaycaster.createMouseRay();
    }

    public static Optional<MouseWorldHit> getGroundHit() {
        return MouseRaycaster.getGroundHit();
    }

    public static Optional<MouseWorldHit> getBlockHit() {
        return MouseRaycaster.getBlockHit();
    }
}
