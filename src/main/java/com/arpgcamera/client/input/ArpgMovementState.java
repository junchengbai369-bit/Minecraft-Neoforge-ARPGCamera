package com.arpgcamera.client.input;

import net.minecraft.world.phys.Vec3;

public final class ArpgMovementState {
    private static boolean hasMovement;
    private static float targetYaw;
    private static float movementStrength;
    private static float cameraYaw;
    private static Vec3 desiredWorldDirection = Vec3.ZERO;
    private static float forwardImpulse;
    private static float leftImpulse;

    private ArpgMovementState() {
    }

    public static void clear() {
        hasMovement = false;
        movementStrength = 0.0F;
        desiredWorldDirection = Vec3.ZERO;
        forwardImpulse = 0.0F;
        leftImpulse = 0.0F;
    }

    public static void set(float yaw, float strength, float cameraYawDegrees, Vec3 desiredDirection, float forward, float left) {
        hasMovement = true;
        targetYaw = yaw;
        movementStrength = strength;
        cameraYaw = cameraYawDegrees;
        desiredWorldDirection = desiredDirection;
        forwardImpulse = forward;
        leftImpulse = left;
    }

    public static boolean hasMovement() {
        return hasMovement;
    }

    public static float targetYaw() {
        return targetYaw;
    }

    public static float movementStrength() {
        return movementStrength;
    }

    public static float cameraYaw() {
        return cameraYaw;
    }

    public static Vec3 desiredWorldDirection() {
        return desiredWorldDirection;
    }

    public static float forwardImpulse() {
        return forwardImpulse;
    }

    public static float leftImpulse() {
        return leftImpulse;
    }
}
