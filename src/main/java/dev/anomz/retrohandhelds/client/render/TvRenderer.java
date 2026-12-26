package dev.anomz.retrohandhelds.client.render;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import dev.anomz.retrohandhelds.block.TvBlock;
import dev.anomz.retrohandhelds.block.TvBlockEntity;
import dev.anomz.retrohandhelds.block.TvLayout;
import dev.anomz.retrohandhelds.client.session.ConsoleSessions;
import dev.anomz.retrohandhelds.client.session.ScreenImage;
import dev.anomz.retrohandhelds.client.share.RemoteScreens;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Draws this TV's slice of a game when its screen touches a console being played, here or by another player.
 * Every TV of a screen computes the same letterboxed picture and draws only the part over itself.
 */
public final class TvRenderer implements BlockEntityRenderer<TvBlockEntity, TvRenderer.State> {
    /** Frame around the whole screen, matching the bezel in the TV texture. */
    private static final float BEZEL = 1 / 16f;
    /** Just in front of the screen, to avoid z-fighting. */
    private static final float GAP = 0.002f;

    public TvRenderer(BlockEntityRendererProvider.Context context) {
    }

    /** What a TV shows; {@code image} is null when it is off. */
    public static final class State extends BlockEntityRenderState {
        @Nullable
        private ScreenImage image;
        private Direction facing;
        private float screenOffset;
        private TvLayout layout;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(TvBlockEntity tv, State state, float partialTick, Vec3 camera,
            @Nullable ModelFeatureRenderer.CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(tv, state, partialTick, camera, breaking);
        state.image = null;
        if (tv.getLevel() == null) {
            return;
        }
        BlockState block = tv.getBlockState();
        state.facing = block.getValue(HorizontalDirectionalBlock.FACING);
        state.screenOffset = ((TvBlock) block.getBlock()).screenOffset();
        state.layout = tv.layout(tv.getLevel().getGameTime());
        if (state.layout.invalid()) {
            return;
        }
        state.image = source(state.layout);
        if (state.image != null) {
            state.image.update();
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        ScreenImage display = state.image;
        if (display == null) {
            return;
        }
        TvLayout layout = state.layout;

        // Picture rectangle in screen coordinates (blocks; x from the viewer's left, y up), letterboxed.
        float areaW = layout.cols() - 2 * BEZEL;
        float areaH = layout.rows() - 2 * BEZEL;
        float aspect = display.aspectRatio();
        float picW = Math.min(areaW, areaH * aspect);
        float picH = picW / aspect;
        float picX0 = (layout.cols() - picW) / 2;
        float picY0 = (layout.rows() - picH) / 2;

        // The part of the picture over this TV's cell.
        float x0 = Math.max(picX0, layout.col());
        float x1 = Math.min(picX0 + picW, layout.col() + 1);
        float y0 = Math.max(picY0, layout.row());
        float y1 = Math.min(picY0 + picH, layout.row() + 1);
        if (x0 >= x1 || y0 >= y1) {
            return;
        }
        float uMax = display.width() / (float) display.textureWidth();
        float vMax = display.height() / (float) display.textureHeight();
        float u0 = (x0 - picX0) / picW * uMax;
        float u1 = (x1 - picX0) / picW * uMax;
        float vTop = (picY0 + picH - y1) / picH * vMax;
        float vBottom = (picY0 + picH - y0) / picH * vMax;

        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        // Same frame as the console: front face at -Z, the viewer's left is +X.
        poseStack.mulPose(Axis.YP.rotationDegrees(180 - state.facing.toYRot()));
        float z = -state.screenOffset - GAP;
        float left = 0.5f - (x0 - layout.col());
        float right = 0.5f - (x1 - layout.col());
        float top = y1 - layout.row() - 0.5f;
        float bottom = y0 - layout.row() - 0.5f;
        collector.submitCustomGeometry(poseStack, RenderTypes.text(display.textureId()), (pose, consumer) -> {
            vertex(consumer, pose, left, top, z, u0, vTop);
            vertex(consumer, pose, left, bottom, z, u0, vBottom);
            vertex(consumer, pose, right, bottom, z, u1, vBottom);
            vertex(consumer, pose, right, top, z, u1, vTop);
        });
        poseStack.popPose();
    }

    /** The game this screen shows: a touching console running here, else one shared by another player. */
    private static ScreenImage source(TvLayout layout) {
        BlockPos local = ConsoleSessions.activeConsolePos();
        if (local != null && layout.touches(local)) {
            return ConsoleSessions.displayAt(local);
        }
        for (BlockPos remote : RemoteScreens.positions()) {
            if (layout.touches(remote)) {
                return RemoteScreens.imageFor(remote);
            }
        }
        return null;
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z, float u, float v) {
        consumer.addVertex(pose, x, y, z).setColor(255, 255, 255, 255).setUv(u, v).setLight(LightCoordsUtil.FULL_BRIGHT);
    }
}
