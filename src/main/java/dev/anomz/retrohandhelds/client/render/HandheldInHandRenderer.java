package dev.anomz.retrohandhelds.client.render;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import dev.anomz.retrohandhelds.RetroHandhelds;
import dev.anomz.retrohandhelds.RetroRegistries;
import dev.anomz.retrohandhelds.client.libretro.LibretroConstants;
import dev.anomz.retrohandhelds.client.session.ConsoleSessions;
import dev.anomz.retrohandhelds.client.session.SessionDisplay;
import dev.anomz.retrohandhelds.item.HandheldItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemStack;

/**
 * First-person view of a held handheld, posed like a map: two-handed when the off hand is empty,
 * one-handed otherwise. The transforms mirror vanilla's map rendering in ItemInHandRenderer
 * (whose methods are private), drawing the handheld's face and live screen instead of paper.
 */
public final class HandheldInHandRenderer {
    private static final Identifier FACE = texture("handheld_face");
    /** The same face with every button pressed and the power light on; parts of it are drawn over the face. */
    private static final Identifier FACE_PRESSED = texture("handheld_face_pressed");
    /** The outline of the face in plain plastic, stacked behind it to give the handheld its thickness. */
    private static final Identifier SIDE = texture("handheld_side");
    // Face texture is 128x80 px; its screen cutout is x 34..93, y 12..51 (60x40 px, 3:2).
    private static final float FACE_PX_W = 128;
    private static final float FACE_PX_H = 80;
    private static final float SCREEN_PX_X = 34;
    private static final float SCREEN_PX_Y = 12;
    private static final float SCREEN_PX_W = 60;
    private static final float SCREEN_PX_H = 40;
    /** Where the power light is on the face: left, top, right, bottom. */
    private static final int[] LIGHT = {28, 53, 34, 59};
    /** Each button on the face: the libretro buttons that press it (as a mask), then left, top, right, bottom. */
    private static final int[][] BUTTONS = {
            {1 << LibretroConstants.DEVICE_ID_JOYPAD_UP, 11, 21, 18, 27},
            {1 << LibretroConstants.DEVICE_ID_JOYPAD_DOWN, 11, 34, 18, 42},
            {1 << LibretroConstants.DEVICE_ID_JOYPAD_LEFT, 5, 27, 11, 36},
            {1 << LibretroConstants.DEVICE_ID_JOYPAD_RIGHT, 18, 27, 24, 36},
            // Consoles with four face buttons share the two there are.
            {1 << LibretroConstants.DEVICE_ID_JOYPAD_A | 1 << LibretroConstants.DEVICE_ID_JOYPAD_X, 114, 20, 125, 33},
            {1 << LibretroConstants.DEVICE_ID_JOYPAD_B | 1 << LibretroConstants.DEVICE_ID_JOYPAD_Y, 104, 30, 114, 43},
            {1 << LibretroConstants.DEVICE_ID_JOYPAD_SELECT, 44, 61, 65, 75},
            {1 << LibretroConstants.DEVICE_ID_JOYPAD_START, 65, 61, 86, 75},
            {1 << LibretroConstants.DEVICE_ID_JOYPAD_L, 9, 0, 41, 5},
            {1 << LibretroConstants.DEVICE_ID_JOYPAD_R, 87, 0, 119, 5},
    };
    /** The handheld is less tall than a map: this much higher, the hands hold its lower corners. */
    private static final float HANDS_RAISED = 0.2f;
    /** Layers of the side, one map unit apart; close enough to look solid. */
    private static final int THICKNESS = 8;
    // Vanilla map space: -7..135 across, y down. The face spans the full width, centered vertically.
    private static final float MAP_MIN = -7;
    private static final float MAP_SIZE = 142;
    private static final float UNITS_PER_PX = MAP_SIZE / FACE_PX_W;
    private static final float FACE_TOP = 64 - FACE_PX_H * UNITS_PER_PX / 2;
    // In map space negative z faces the viewer; the screen sits just in front of the face.
    private static final float SCREEN_Z = -0.1f;

    /** How long after a right-click Minecraft's "item used" dip is ignored (it settles in about 3 ticks). */
    private static final long USE_DIP_TICKS = 10;

    private static InteractionHand usedHand;
    private static long usedAt = Long.MIN_VALUE;

    private HandheldInHandRenderer() {
    }

    /**
     * Minecraft lowers and re-raises an item after every use. That suits maps but not a handheld
     * the player just turned on, so the next few ticks ignore it (switching to the item still animates).
     */
    public static void noteUsed(InteractionHand hand, long gameTime) {
        usedHand = hand;
        usedAt = gameTime;
    }

    /** Draws a held handheld in place of the vanilla item. Returns whether it did. */
    public static boolean render(InteractionHand hand, ItemStack stack, PoseStack poseStack, SubmitNodeCollector collector,
            int light, float pitch, float equip, float swingProgress) {
        Minecraft minecraft = Minecraft.getInstance();
        AbstractClientPlayer player = minecraft.player;
        if (!stack.is(RetroRegistries.HANDHELD.get()) || player == null || player.isScoping()) {
            return false;
        }
        boolean mainHand = hand == InteractionHand.MAIN_HAND;
        long now = minecraft.level == null ? 0 : minecraft.level.getGameTime();
        float equipProgress = hand == usedHand && now - usedAt < USE_DIP_TICKS ? 0 : equip;
        HumanoidArm arm = mainHand ? player.getMainArm() : player.getMainArm().getOpposite();

        poseStack.pushPose();
        if (mainHand && player.getOffhandItem().isEmpty()) {
            renderTwoHanded(minecraft, player, poseStack, collector, light, pitch, equipProgress, swingProgress, stack);
        } else {
            renderOneHanded(minecraft, player, poseStack, collector, light, equipProgress, arm, swingProgress, stack);
        }
        poseStack.popPose();
        return true;
    }

    private static void renderTwoHanded(Minecraft minecraft, AbstractClientPlayer player, PoseStack poseStack,
            SubmitNodeCollector collector, int light, float pitch, float equipProgress, float swingProgress, ItemStack stack) {
        float swingRoot = Mth.sqrt(swingProgress);
        float lift = -0.2f * Mth.sin(swingProgress * Mth.PI);
        float push = -0.4f * Mth.sin(swingRoot * Mth.PI);
        poseStack.translate(0, -lift / 2, push);
        float tilt = mapTilt(pitch);
        poseStack.translate(0, 0.04f + equipProgress * -1.2f + tilt * -0.5f, -0.72f);
        poseStack.mulPose(Axis.XP.rotationDegrees(tilt * -85));
        if (!player.isInvisible()) {
            poseStack.pushPose();
            poseStack.translate(0, HANDS_RAISED, 0);
            poseStack.mulPose(Axis.YP.rotationDegrees(90));
            renderHoldingHand(minecraft, player, poseStack, collector, light, HumanoidArm.RIGHT);
            renderHoldingHand(minecraft, player, poseStack, collector, light, HumanoidArm.LEFT);
            poseStack.popPose();
        }
        poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(swingRoot * Mth.PI) * 20));
        poseStack.scale(2, 2, 2);
        renderFace(poseStack, collector, light, stack);
    }

    private static void renderOneHanded(Minecraft minecraft, AbstractClientPlayer player, PoseStack poseStack,
            SubmitNodeCollector collector, int light, float equipProgress, HumanoidArm arm, float swingProgress, ItemStack stack) {
        float side = arm == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.translate(side * 0.125f, -0.125f, 0);
        if (!player.isInvisible()) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.ZP.rotationDegrees(side * 10));
            renderArm(minecraft, player, poseStack, collector, light, equipProgress, swingProgress, arm);
            poseStack.popPose();
        }
        poseStack.pushPose();
        poseStack.translate(side * 0.51f, -0.08f + equipProgress * -1.2f, -0.75f);
        float swingRoot = Mth.sqrt(swingProgress);
        float swing = Mth.sin(swingRoot * Mth.PI);
        poseStack.translate(side * -0.5f * swing, 0.4f * Mth.sin(swingRoot * Mth.TWO_PI) - 0.3f * swing,
                -0.3f * Mth.sin(swingProgress * Mth.PI));
        poseStack.mulPose(Axis.XP.rotationDegrees(swing * -45));
        poseStack.mulPose(Axis.YP.rotationDegrees(side * swing * -30));
        renderFace(poseStack, collector, light, stack);
        poseStack.popPose();
    }

    private static float mapTilt(float pitch) {
        float f = Mth.clamp(1 - pitch / 45 + 0.1f, 0, 1);
        return -Mth.cos(f * Mth.PI) * 0.5f + 0.5f;
    }

    /** A hand gripping the side of the handheld (two-handed pose). */
    private static void renderHoldingHand(Minecraft minecraft, AbstractClientPlayer player, PoseStack poseStack,
            SubmitNodeCollector collector, int light, HumanoidArm arm) {
        float side = arm == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(92));
        poseStack.mulPose(Axis.XP.rotationDegrees(45));
        poseStack.mulPose(Axis.ZP.rotationDegrees(side * -41));
        poseStack.translate(side * 0.3f, -1.1f, 0.45f);
        drawArm(minecraft, player, poseStack, collector, light, arm);
        poseStack.popPose();
    }

    /** The holding arm in the one-handed pose. */
    private static void renderArm(Minecraft minecraft, AbstractClientPlayer player, PoseStack poseStack,
            SubmitNodeCollector collector, int light, float equipProgress, float swingProgress, HumanoidArm arm) {
        float side = arm == HumanoidArm.RIGHT ? 1 : -1;
        float swingRoot = Mth.sqrt(swingProgress);
        poseStack.translate(side * (-0.3f * Mth.sin(swingRoot * Mth.PI) + 0.64f),
                0.4f * Mth.sin(swingRoot * Mth.TWO_PI) - 0.6f + equipProgress * -0.6f,
                -0.4f * Mth.sin(swingProgress * Mth.PI) - 0.72f);
        poseStack.mulPose(Axis.YP.rotationDegrees(side * 45));
        poseStack.mulPose(Axis.YP.rotationDegrees(side * Mth.sin(swingRoot * Mth.PI) * 70));
        poseStack.mulPose(Axis.ZP.rotationDegrees(side * Mth.sin(swingProgress * swingProgress * Mth.PI) * -20));
        poseStack.translate(side * -1, 3.6f, 3.5f);
        poseStack.mulPose(Axis.ZP.rotationDegrees(side * 120));
        poseStack.mulPose(Axis.XP.rotationDegrees(200));
        poseStack.mulPose(Axis.YP.rotationDegrees(side * -135));
        poseStack.translate(side * 5.6f, 0, 0);
        drawArm(minecraft, player, poseStack, collector, light, arm);
    }

    private static void drawArm(Minecraft minecraft, AbstractClientPlayer player, PoseStack poseStack,
            SubmitNodeCollector collector, int light, HumanoidArm arm) {
        AvatarRenderer<AbstractClientPlayer> renderer = minecraft.getEntityRenderDispatcher().getPlayerRenderer(player);
        Identifier skin = player.getSkin().body().texturePath();
        if (arm == HumanoidArm.RIGHT) {
            renderer.renderRightHand(poseStack, collector, light, skin, player.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE));
        } else {
            renderer.renderLeftHand(poseStack, collector, light, skin, player.isModelPartShown(PlayerModelPart.LEFT_SLEEVE));
        }
    }

    /** The handheld's face in map space, with the live game on its screen if it is running. */
    private static void renderFace(PoseStack poseStack, SubmitNodeCollector collector, int light, ItemStack stack) {
        poseStack.mulPose(Axis.YP.rotationDegrees(180));
        poseStack.mulPose(Axis.ZP.rotationDegrees(180));
        poseStack.scale(0.38f, 0.38f, 0.38f);
        poseStack.translate(-0.5f, -0.5f, 0);
        poseStack.scale(1 / 128f, 1 / 128f, 1 / 128f);

        float faceBottom = FACE_TOP + FACE_PX_H * UNITS_PER_PX;
        collector.submitCustomGeometry(poseStack, RenderTypes.text(SIDE), (pose, consumer) -> {
            for (int layer = THICKNESS; layer > 0; layer--) {
                // Darker towards the back.
                int shade = 0xFF - layer * 10;
                quad(consumer, pose, MAP_MIN, FACE_TOP, MAP_MIN + MAP_SIZE, faceBottom, 0, 0, 1, 1, layer,
                        0xFF000000 | shade << 16 | shade << 8 | shade, light);
            }
        });
        collector.submitCustomGeometry(poseStack, RenderTypes.text(FACE), (pose, consumer) ->
                quad(consumer, pose, MAP_MIN, FACE_TOP, MAP_MIN + MAP_SIZE, faceBottom, 0, 0, 1, 1, 0, -1, light));

        SessionDisplay display = ConsoleSessions.displayForHandheld(HandheldItem.cartridgeData(stack));
        if (display == null) {
            return;
        }
        display.update();
        int held = display.buttons();
        collector.submitCustomGeometry(poseStack, RenderTypes.text(FACE_PRESSED), (pose, consumer) -> {
            facePart(consumer, pose, LIGHT[0], LIGHT[1], LIGHT[2], LIGHT[3], LightCoordsUtil.FULL_BRIGHT);
            for (int[] button : BUTTONS) {
                if ((held & button[0]) != 0) {
                    facePart(consumer, pose, button[1], button[2], button[3], button[4], light);
                }
            }
        });
        // Fit the picture in the screen cutout: GBA fills it, Game Boy gets side bars.
        float screenW = SCREEN_PX_W * UNITS_PER_PX;
        float screenH = SCREEN_PX_H * UNITS_PER_PX;
        float centerX = MAP_MIN + (SCREEN_PX_X + SCREEN_PX_W / 2) * UNITS_PER_PX;
        float centerY = FACE_TOP + (SCREEN_PX_Y + SCREEN_PX_H / 2) * UNITS_PER_PX;
        float aspect = display.aspectRatio();
        float w = Math.min(screenW, screenH * aspect);
        float h = w / aspect;
        float u1 = display.width() / (float) display.textureWidth();
        float v1 = display.height() / (float) display.textureHeight();
        collector.submitCustomGeometry(poseStack, RenderTypes.text(display.textureId()), (pose, consumer) ->
                quad(consumer, pose, centerX - w / 2, centerY - h / 2, centerX + w / 2, centerY + h / 2,
                        0, 0, u1, v1, SCREEN_Z, -1, LightCoordsUtil.FULL_BRIGHT));
    }

    /** A rectangle of the pressed face, in face pixels, over the same place on the face. */
    private static void facePart(VertexConsumer consumer, PoseStack.Pose pose, int left, int top, int right, int bottom, int light) {
        quad(consumer, pose, MAP_MIN + left * UNITS_PER_PX, FACE_TOP + top * UNITS_PER_PX,
                MAP_MIN + right * UNITS_PER_PX, FACE_TOP + bottom * UNITS_PER_PX,
                left / FACE_PX_W, top / FACE_PX_H, right / FACE_PX_W, bottom / FACE_PX_H, SCREEN_Z, -1, light);
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(RetroHandhelds.MODID, "textures/gui/" + name + ".png");
    }

    /** An axis-aligned quad in map space (y down), wound like vanilla's map quad. */
    private static void quad(VertexConsumer consumer, PoseStack.Pose pose, float x0, float y0, float x1, float y1,
            float u0, float v0, float u1, float v1, float z, int color, int light) {
        consumer.addVertex(pose, x0, y1, z).setColor(color).setUv(u0, v1).setLight(light);
        consumer.addVertex(pose, x1, y1, z).setColor(color).setUv(u1, v1).setLight(light);
        consumer.addVertex(pose, x1, y0, z).setColor(color).setUv(u1, v0).setLight(light);
        consumer.addVertex(pose, x0, y0, z).setColor(color).setUv(u0, v0).setLight(light);
    }
}
