package com.arpgcamera.config;

public enum ControlMode {
    VANILLA,
    DECOUPLED,
    FULL_ARPG;

    public ControlMode next() {
        return switch (this) {
            case VANILLA -> DECOUPLED;
            case DECOUPLED -> FULL_ARPG;
            case FULL_ARPG -> VANILLA;
        };
    }

    public boolean releasesMouse() {
        return this == DECOUPLED || this == FULL_ARPG;
    }
}
