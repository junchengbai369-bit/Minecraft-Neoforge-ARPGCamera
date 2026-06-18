package com.arpgcamera.config;

public enum ProjectionMode {
    PERSPECTIVE,
    ORTHOGRAPHIC;

    public ProjectionMode next() {
        return this == PERSPECTIVE ? ORTHOGRAPHIC : PERSPECTIVE;
    }
}
