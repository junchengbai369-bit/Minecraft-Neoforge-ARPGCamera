package com.arpgcamera.client.input;

import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public final class ClickMoveState {
    private static Vec3 target;
    private static boolean sprinting;

    private ClickMoveState() {
    }

    public static void setTarget(Vec3 value) {
        target = value;
    }

    public static Optional<Vec3> target() {
        return Optional.ofNullable(target);
    }

    public static boolean hasTarget() {
        return target != null;
    }

    public static void clear() {
        target = null;
        sprinting = false;
    }

    public static boolean sprinting() {
        return sprinting;
    }

    public static void setSprinting(boolean value) {
        sprinting = value;
    }
}
