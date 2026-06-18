package com.arpgcamera.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ArpgCameraClientConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue ENABLED;
    public static final ModConfigSpec.EnumValue<ProjectionMode> PROJECTION_MODE;
    public static final ModConfigSpec.DoubleValue YAW;
    public static final ModConfigSpec.DoubleValue PITCH;
    public static final ModConfigSpec.DoubleValue DISTANCE;
    public static final ModConfigSpec.DoubleValue TARGET_Y_OFFSET;
    public static final ModConfigSpec.DoubleValue SMOOTHING;
    public static final ModConfigSpec.DoubleValue PERSPECTIVE_FOV;
    public static final ModConfigSpec.DoubleValue ORTHO_HEIGHT;
    public static final ModConfigSpec.EnumValue<ControlMode> CONTROL_MODE;
    public static final ModConfigSpec.BooleanValue RELEASE_MOUSE_IN_ARPG_MODE;
    public static final ModConfigSpec.BooleanValue CAMERA_RELATIVE_MOVEMENT;
    public static final ModConfigSpec.BooleanValue FACE_MOUSE_TARGET;
    public static final ModConfigSpec.BooleanValue CLICK_TO_MOVE_ENABLED;
    public static final ModConfigSpec.EnumValue<ClickMoveButton> CLICK_TO_MOVE_BUTTON;
    public static final ModConfigSpec.DoubleValue CLICK_MOVE_STOP_DISTANCE;
    public static final ModConfigSpec.BooleanValue CLICK_MOVE_SPRINT;
    public static final ModConfigSpec.BooleanValue SHOW_MOVE_TARGET_CURSOR;
    public static final ModConfigSpec.DoubleValue MOUSE_RAY_DISTANCE;
    public static final ModConfigSpec.BooleanValue DEBUG_OVERLAY;
    public static final ModConfigSpec.BooleanValue DEBUG_CAMERA_LOG;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("camera");
        ENABLED = builder.comment("Enable the ARPG camera core.").define("enabled", true);
        YAW = builder.defineInRange("yaw", 45.0D, -180.0D, 180.0D);
        PITCH = builder.defineInRange("pitch", 62.0D, 10.0D, 89.0D);
        DISTANCE = builder.defineInRange("distance", 12.0D, 1.0D, 128.0D);
        TARGET_Y_OFFSET = builder.defineInRange("targetYOffset", 0.8D, -8.0D, 8.0D);
        SMOOTHING = builder.defineInRange("smoothing", 0.15D, 0.0D, 1.0D);
        builder.pop();

        builder.push("projection");
        PROJECTION_MODE = builder.defineEnum("projectionMode", ProjectionMode.PERSPECTIVE);
        PERSPECTIVE_FOV = builder.defineInRange("perspectiveFov", 55.0D, 1.0D, 170.0D);
        ORTHO_HEIGHT = builder.defineInRange("orthoHeight", 12.0D, 1.0D, 256.0D);
        builder.pop();

        builder.push("input");
        CONTROL_MODE = builder.defineEnum("controlMode", ControlMode.FULL_ARPG);
        RELEASE_MOUSE_IN_ARPG_MODE = builder.define("releaseMouseInArpgMode", true);
        CAMERA_RELATIVE_MOVEMENT = builder.define("cameraRelativeMovement", true);
        FACE_MOUSE_TARGET = builder.define("faceMouseTarget", true);
        CLICK_TO_MOVE_ENABLED = builder.define("clickToMoveEnabled", true);
        CLICK_TO_MOVE_BUTTON = builder.defineEnum("clickToMoveButton", ClickMoveButton.RIGHT);
        CLICK_MOVE_STOP_DISTANCE = builder.defineInRange("clickMoveStopDistance", 0.35D, 0.05D, 8.0D);
        CLICK_MOVE_SPRINT = builder.define("clickMoveSprint", true);
        SHOW_MOVE_TARGET_CURSOR = builder.define("showMoveTargetCursor", true);
        builder.pop();

        builder.push("mouse_world");
        MOUSE_RAY_DISTANCE = builder.defineInRange("mouseRayDistance", 128.0D, 1.0D, 1024.0D);
        builder.pop();

        builder.push("debug");
        DEBUG_OVERLAY = builder.define("debugOverlay", false);
        DEBUG_CAMERA_LOG = builder.comment("Log camera diagnostics once per second while the ARPG camera is active.").define("debugCameraLog", false);
        builder.pop();

        SPEC = builder.build();
    }

    private ArpgCameraClientConfig() {
    }
}
