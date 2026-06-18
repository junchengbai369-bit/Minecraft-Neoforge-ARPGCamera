package com.arpgcamera.config;

import org.lwjgl.glfw.GLFW;

public enum ClickMoveButton {
    LEFT(GLFW.GLFW_MOUSE_BUTTON_LEFT),
    RIGHT(GLFW.GLFW_MOUSE_BUTTON_RIGHT);

    private final int glfwButton;

    ClickMoveButton(int glfwButton) {
        this.glfwButton = glfwButton;
    }

    public int glfwButton() {
        return glfwButton;
    }

    public ClickMoveButton next() {
        return this == LEFT ? RIGHT : LEFT;
    }
}
