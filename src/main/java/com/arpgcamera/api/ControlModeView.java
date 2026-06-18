package com.arpgcamera.api;

import com.arpgcamera.config.ControlMode;

public enum ControlModeView {
    VANILLA,
    DECOUPLED,
    FULL_ARPG;

    public static ControlModeView fromInternal(ControlMode mode) {
        return switch (mode) {
            case DECOUPLED -> DECOUPLED;
            case FULL_ARPG -> FULL_ARPG;
            case VANILLA -> VANILLA;
        };
    }
}
