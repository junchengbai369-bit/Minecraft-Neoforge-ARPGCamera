package com.arpgcamera.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

public final class ArpgKeyMappings {
    public static final String CATEGORY = "key.categories.arpgcamera";

    public static final KeyMapping TOGGLE_ENABLED = new KeyMapping(
            "key.arpgcamera.toggle_enabled",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            CATEGORY
    );
    public static final KeyMapping TOGGLE_PROJECTION = new KeyMapping(
            "key.arpgcamera.toggle_projection",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY
    );
    public static final KeyMapping CYCLE_CONTROL_MODE = new KeyMapping(
            "key.arpgcamera.cycle_control_mode",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY
    );
    public static final KeyMapping TOGGLE_DEBUG = new KeyMapping(
            "key.arpgcamera.toggle_debug",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN,
            CATEGORY
    );
    public static final KeyMapping OPEN_SETTINGS = new KeyMapping(
            "key.arpgcamera.open_settings",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_O,
            CATEGORY
    );

    private ArpgKeyMappings() {
    }

    public static void register(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_ENABLED);
        event.register(TOGGLE_PROJECTION);
        event.register(CYCLE_CONTROL_MODE);
        event.register(TOGGLE_DEBUG);
        event.register(OPEN_SETTINGS);
    }
}
