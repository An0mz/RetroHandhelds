package dev.anomz.retrohandhelds.client.render;

import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import dev.anomz.retrohandhelds.RetroRegistries;
import dev.anomz.retrohandhelds.client.session.ConsoleSessions;
import dev.anomz.retrohandhelds.client.session.ScreenImage;
import dev.anomz.retrohandhelds.client.share.RemoteScreens;
import dev.anomz.retrohandhelds.item.HandheldItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Draws the game on the screen of a handheld held by a player seen from outside (other players, or
 * this player in third person). The item itself is drawn by vanilla; this repeats its hand and item
 * transforms (ItemInHandLayer, ItemStackRenderState) and adds the picture over the icon's screen pixels.
 */
public final class HeldHandheldLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    // The screen in the item icon: columns 5..10, rows 6..9 of 16 (y up in item space).
    private static final float SCREEN_X0 = 5 / 16f;
    private static final float SCREEN_X1 = 11 / 16f;
    private static final float SCREEN_Y0 = 6 / 16f;
    private static final float SCREEN_Y1 = 10 / 16f;
    // The flat item spans z 7.5..8.5 px; the picture sits just outside both faces.
    private static final float FRONT_Z = 8.5f / 16 + 0.002f;
    private static final float BACK_Z = 7.5f / 16 - 0.002f;

    /** The thirdperson_righthand transform of models/item/handheld.json; change both together. */
    private static final ItemTransform IN_HAND = new ItemTransform(new Vector3f(-17.7f, -16.9f, -23.5f),
            new Vector3f(-0.35f / 16, 3.26f / 16, -0.65f / 16), new Vector3f(0.5f, 0.5f, 0.5f));

    public HeldHandheldLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, AvatarRenderState player, float yRot, float xRot) {
        // The shared picture belongs to one handheld; draw it on the main hand's if both hold one.
        if (!submitArm(poseStack, collector, player, player.mainArm)) {
            submitArm(poseStack, collector, player, player.mainArm.getOpposite());
        }
    }

    private boolean submitArm(PoseStack poseStack, SubmitNodeCollector collector, AvatarRenderState player, HumanoidArm arm) {
        boolean left = arm == HumanoidArm.LEFT;
        ItemStack stack = left ? player.leftHandItemStack : player.rightHandItemStack;
        if (!stack.is(RetroRegistries.HANDHELD.get()) || HandheldItem.cartridgeData(stack) == null) {
            return false;
        }
        ScreenImage image = imageFor(player, stack);
        if (image == null) {
            return false;
        }
        poseStack.pushPose();
        // ItemInHandLayer.submitArmWithItem
        getParentModel().translateToHand(player, arm, poseStack);
        poseStack.mulPose(Axis.XP.rotationDegrees(-90));
        poseStack.mulPose(Axis.YP.rotationDegrees(180));
        poseStack.translate((left ? -1 : 1) / 16f, 0.125f, -0.625f);
        // ItemStackRenderState.LayerRenderState.applyTransform
        IN_HAND.apply(left, poseStack.last());
        drawScreen(poseStack, collector, image);
        poseStack.popPose();
        return true;
    }

    @Nullable
    private static ScreenImage imageFor(AvatarRenderState player, ItemStack stack) {
        Player self = Minecraft.getInstance().player;
        if (self != null && player.id == self.getId()) {
            return ConsoleSessions.displayForHandheld(HandheldItem.cartridgeData(stack));
        }
        return RemoteScreens.forPlayer(player.id);
    }

    /** The picture fitted into the screen pixels (Game Boy games get side bars), readable from both sides. */
    private static void drawScreen(PoseStack poseStack, SubmitNodeCollector collector, ScreenImage image) {
        image.update();
        float aspect = image.aspectRatio();
        float areaW = SCREEN_X1 - SCREEN_X0;
        float areaH = SCREEN_Y1 - SCREEN_Y0;
        float w = Math.min(areaW, areaH * aspect);
        float h = w / aspect;
        float x0 = (SCREEN_X0 + SCREEN_X1 - w) / 2;
        float x1 = x0 + w;
        float y0 = (SCREEN_Y0 + SCREEN_Y1 - h) / 2;
        float y1 = y0 + h;
        float u1 = image.width() / (float) image.textureWidth();
        float v1 = image.height() / (float) image.textureHeight();
        int light = LightCoordsUtil.FULL_BRIGHT;
        collector.submitCustomGeometry(poseStack, RenderTypes.text(image.textureId()), (pose, consumer) -> {
            // Front, seen from +z: left edge is x0.
            consumer.addVertex(pose, x0, y0, FRONT_Z).setColor(-1).setUv(0, v1).setLight(light);
            consumer.addVertex(pose, x1, y0, FRONT_Z).setColor(-1).setUv(u1, v1).setLight(light);
            consumer.addVertex(pose, x1, y1, FRONT_Z).setColor(-1).setUv(u1, 0).setLight(light);
            consumer.addVertex(pose, x0, y1, FRONT_Z).setColor(-1).setUv(0, 0).setLight(light);
            // Back, seen from -z: left edge is x1.
            consumer.addVertex(pose, x1, y0, BACK_Z).setColor(-1).setUv(0, v1).setLight(light);
            consumer.addVertex(pose, x0, y0, BACK_Z).setColor(-1).setUv(u1, v1).setLight(light);
            consumer.addVertex(pose, x0, y1, BACK_Z).setColor(-1).setUv(u1, 0).setLight(light);
            consumer.addVertex(pose, x1, y1, BACK_Z).setColor(-1).setUv(0, 0).setLight(light);
        });
    }
}
