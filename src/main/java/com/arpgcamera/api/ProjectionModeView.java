package com.arpgcamera.api;

import com.arpgcamera.config.ProjectionMode;

public enum ProjectionModeView {
    PERSPECTIVE,
    ORTHOGRAPHIC;

    public static ProjectionModeView fromInternal(ProjectionMode mode) {
        return mode == ProjectionMode.ORTHOGRAPHIC ? ORTHOGRAPHIC : PERSPECTIVE;
    }
}
