package com.arpgcamera.client.projection;

import org.joml.Matrix4f;

public final class OrthographicProjection {
    private OrthographicProjection() {
    }

    public static Matrix4f currentMatrix() {
        return ArpgProjectionController.createOrthographicMatrix();
    }
}
