package com.arpgcamera.client.input;

import com.arpgcamera.config.ArpgCameraClientConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

public final class ClickMoveTargetRenderer {
    private ClickMoveTargetRenderer() {
    }

    public static void render(RenderLevelStageEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES
                || !ArpgCameraClientConfig.SHOW_MOVE_TARGET_CURSOR.get()
                || !ClickMoveState.hasTarget()
                || minecraft.level == null
                || minecraft.player == null) {
            return;
        }

        Vec3 target = ClickMoveState.target().orElse(null);
        if (target == null) {
            return;
        }

        Vec3 camera = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(target.x - camera.x, target.y + 0.06D - camera.y, target.z - camera.z);

        MultiBufferSource.BufferSource buffer = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer consumer = buffer.getBuffer(RenderType.lines());
        drawLine(poseStack, consumer, -0.35F, 0.0F, 0.0F, 0.35F, 0.0F, 0.0F);
        drawLine(poseStack, consumer, 0.0F, 0.0F, -0.35F, 0.0F, 0.0F, 0.35F);
        drawLine(poseStack, consumer, 0.0F, 0.0F, 0.0F, 0.0F, 0.5F, 0.0F);
        buffer.endBatch(RenderType.lines());

        poseStack.popPose();
    }

    private static void drawLine(PoseStack poseStack, VertexConsumer consumer, float x1, float y1, float z1, float x2, float y2, float z2) {
        PoseStack.Pose pose = poseStack.last();
        consumer.addVertex(pose, x1, y1, z1).setColor(0.15F, 0.85F, 1.0F, 1.0F).setNormal(pose, 0.0F, 1.0F, 0.0F);
        consumer.addVertex(pose, x2, y2, z2).setColor(0.15F, 0.85F, 1.0F, 1.0F).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
