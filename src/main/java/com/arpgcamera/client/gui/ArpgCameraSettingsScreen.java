package com.arpgcamera.client.gui;

import com.arpgcamera.config.ArpgCameraClientConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ArpgCameraSettingsScreen extends Screen {
    private static final int COLUMN_WIDTH = 220;
    private static final int ROW_HEIGHT = 24;
    private final Screen previous;

    public ArpgCameraSettingsScreen(Screen previous) {
        super(Component.translatable("screen.arpgcamera.settings"));
        this.previous = previous;
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int leftX = center - COLUMN_WIDTH - 10;
        int rightX = center + 10;
        int y = 42;

        addToggle(leftX, y, "screen.arpgcamera.enabled", ArpgCameraClientConfig.ENABLED.get(), () -> ArpgCameraClientConfig.ENABLED.set(!ArpgCameraClientConfig.ENABLED.get()));
        y += ROW_HEIGHT;
        addToggle(leftX, y, "screen.arpgcamera.mouse_mode", ArpgCameraClientConfig.RELEASE_MOUSE_IN_ARPG_MODE.get(), () -> ArpgCameraClientConfig.RELEASE_MOUSE_IN_ARPG_MODE.set(!ArpgCameraClientConfig.RELEASE_MOUSE_IN_ARPG_MODE.get()));
        y += ROW_HEIGHT;
        addButton(leftX, y, Component.translatable("screen.arpgcamera.projection", ArpgCameraClientConfig.PROJECTION_MODE.get()), () -> ArpgCameraClientConfig.PROJECTION_MODE.set(ArpgCameraClientConfig.PROJECTION_MODE.get().next()));
        y += ROW_HEIGHT;
        addToggle(leftX, y, "screen.arpgcamera.click_to_move", ArpgCameraClientConfig.CLICK_TO_MOVE_ENABLED.get(), () -> ArpgCameraClientConfig.CLICK_TO_MOVE_ENABLED.set(!ArpgCameraClientConfig.CLICK_TO_MOVE_ENABLED.get()));
        y += ROW_HEIGHT;
        addButton(leftX, y, Component.translatable("screen.arpgcamera.click_move_button", ArpgCameraClientConfig.CLICK_TO_MOVE_BUTTON.get()), () -> ArpgCameraClientConfig.CLICK_TO_MOVE_BUTTON.set(ArpgCameraClientConfig.CLICK_TO_MOVE_BUTTON.get().next()));
        y += ROW_HEIGHT;
        addToggle(leftX, y, "screen.arpgcamera.click_move_sprint", ArpgCameraClientConfig.CLICK_MOVE_SPRINT.get(), () -> ArpgCameraClientConfig.CLICK_MOVE_SPRINT.set(!ArpgCameraClientConfig.CLICK_MOVE_SPRINT.get()));
        y += ROW_HEIGHT;
        addToggle(leftX, y, "screen.arpgcamera.show_move_target", ArpgCameraClientConfig.SHOW_MOVE_TARGET_CURSOR.get(), () -> ArpgCameraClientConfig.SHOW_MOVE_TARGET_CURSOR.set(!ArpgCameraClientConfig.SHOW_MOVE_TARGET_CURSOR.get()));

        y = 42;
        addNumber(rightX, y, "screen.arpgcamera.yaw", ArpgCameraClientConfig.YAW.get(), -180.0D, 180.0D, 5.0D, ArpgCameraClientConfig.YAW::set);
        y += ROW_HEIGHT;
        addNumber(rightX, y, "screen.arpgcamera.pitch", ArpgCameraClientConfig.PITCH.get(), 10.0D, 89.0D, 1.0D, ArpgCameraClientConfig.PITCH::set);
        y += ROW_HEIGHT;
        addNumber(rightX, y, "screen.arpgcamera.distance", ArpgCameraClientConfig.DISTANCE.get(), 1.0D, 128.0D, 1.0D, ArpgCameraClientConfig.DISTANCE::set);
        y += ROW_HEIGHT;
        addNumber(rightX, y, "screen.arpgcamera.target_y", ArpgCameraClientConfig.TARGET_Y_OFFSET.get(), -8.0D, 8.0D, 0.1D, ArpgCameraClientConfig.TARGET_Y_OFFSET::set);
        y += ROW_HEIGHT;
        addNumber(rightX, y, "screen.arpgcamera.smoothing", ArpgCameraClientConfig.SMOOTHING.get(), 0.0D, 1.0D, 0.05D, ArpgCameraClientConfig.SMOOTHING::set);
        y += ROW_HEIGHT;
        addNumber(rightX, y, "screen.arpgcamera.fov", ArpgCameraClientConfig.PERSPECTIVE_FOV.get(), 1.0D, 170.0D, 1.0D, ArpgCameraClientConfig.PERSPECTIVE_FOV::set);
        y += ROW_HEIGHT;
        addNumber(rightX, y, "screen.arpgcamera.ortho_height", ArpgCameraClientConfig.ORTHO_HEIGHT.get(), 1.0D, 256.0D, 1.0D, ArpgCameraClientConfig.ORTHO_HEIGHT::set);
        y += ROW_HEIGHT;
        addNumber(rightX, y, "screen.arpgcamera.click_stop_distance", ArpgCameraClientConfig.CLICK_MOVE_STOP_DISTANCE.get(), 0.05D, 8.0D, 0.05D, ArpgCameraClientConfig.CLICK_MOVE_STOP_DISTANCE::set);

        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose())
                .bounds(center - 50, this.height - 32, 100, 20)
                .build());
    }

    private void addToggle(int x, int y, String key, boolean value, Runnable toggle) {
        addButton(x, y, Component.translatable(key, value ? Component.translatable("options.on") : Component.translatable("options.off")), toggle);
    }

    private void addButton(int x, int y, Component label, Runnable action) {
        this.addRenderableWidget(Button.builder(label, button -> {
            action.run();
            rebuild();
        }).bounds(x, y, COLUMN_WIDTH, 20).build());
    }

    private void addNumber(int x, int y, String key, double value, double min, double max, double step, DoubleSetter setter) {
        this.addRenderableWidget(Button.builder(Component.literal("-"), button -> {
            setter.set(clamp(value - step, min, max));
            rebuild();
        }).bounds(x, y, 28, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable(key, format(value)), button -> {
        }).bounds(x + 32, y, COLUMN_WIDTH - 64, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("+"), button -> {
            setter.set(clamp(value + step, min, max));
            rebuild();
        }).bounds(x + COLUMN_WIDTH - 28, y, 28, 20).build());
    }

    private void rebuild() {
        this.clearWidgets();
        this.init();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 18, 0xFFFFFFFF);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.previous);
        }
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static String format(double value) {
        return String.format("%.2f", value);
    }

    @FunctionalInterface
    private interface DoubleSetter {
        void set(Double value);
    }
}
