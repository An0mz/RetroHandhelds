package dev.anomz.retrohandhelds.client.render;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import dev.anomz.retrohandhelds.block.ConsoleBlockEntity;
import dev.anomz.retrohandhelds.block.TvBlockEntity;
import dev.anomz.retrohandhelds.client.session.ScreenImage;
import dev.anomz.retrohandhelds.client.share.RemoteScreens;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.Vec3;

/**
 * Draws the game on the console's screen: this client's own game, or one another player shares.
 * When a TV screen touching the console shows the game, the console only says so.
 */
public final class ConsoleRenderer implements BlockEntityRenderer<ConsoleBlockEntity, ConsoleRenderer.State> {
    // Screen area of the front texture, in block pixels: x 2..14, y 5..13 (3:2 like the GBA),
    // as half-sizes around its center, relative to the block center.
    private static final float AREA_HALF_WIDTH = 6 / 16f;
    private static final float AREA_HALF_HEIGHT = 4 / 16f;
    private static final float AREA_CENTER_Y = 1 / 16f;
    // Just in front of the block face, to avoid z-fighting.
    private static final float FRONT = -0.5f - 0.002f;
    private static final Component ON_TV = Component.translatable("screen.retrohandhelds.playing_on_tv");
    /** The text fills this much of the screen area's width. */
    private static final float TEXT_WIDTH = 2 * AREA_HALF_WIDTH * 0.8f;
    private static final int TEXT_COLOR = 0xFF8CE08C;
    private static final Direction[] DIRECTIONS = Direction.values();

    private final Font font;
    private final BlockPos.MutableBlockPos neighbor = new BlockPos.MutableBlockPos();

    public ConsoleRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.font();
    }

    /** What a console shows; {@code image} is null when nothing plays on it. */
    public static final class State extends BlockEntityRenderState {
        @Nullable
        private ScreenImage image;
        private Direction facing;
        private boolean onTv;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ConsoleBlockEntity console, State state, float partialTick, Vec3 camera,
            @Nullable ModelFeatureRenderer.CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(console, state, partialTick, camera, breaking);
        state.image = RemoteScreens.imageFor(console.getBlockPos());
        state.facing = console.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        state.onTv = state.image != null && onTv(console);
        if (state.image != null && !state.onTv) {
            state.image.update();
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        ScreenImage display = state.image;
        if (display == null) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        // Turn so the front face is at -Z, matching the model's north-facing front.
        poseStack.mulPose(Axis.YP.rotationDegrees(180 - state.facing.toYRot()));
        if (state.onTv) {
            drawOnTv(poseStack, collector);
            poseStack.popPose();
            return;
        }
        // Fit the picture inside the area: GBA fills it, Game Boy (10:9) gets black bars at the sides.
        float aspect = display.aspectRatio();
        float halfWidth = Math.min(AREA_HALF_WIDTH, AREA_HALF_HEIGHT * aspect);
        float halfHeight = halfWidth / aspect;
        float left = halfWidth;
        float right = -halfWidth;
        float top = AREA_CENTER_Y + halfHeight;
        float bottom = AREA_CENTER_Y - halfHeight;
        float u1 = display.width() / (float) display.textureWidth();
        float v1 = display.height() / (float) display.textureHeight();
        // Counter-clockwise as seen from the front (the viewer's left is +X here).
        // The screen glows, so it ignores world light.
        collector.submitCustomGeometry(poseStack, RenderTypes.text(display.textureId()), (pose, consumer) -> {
            vertex(consumer, pose, left, top, 0, 0);
            vertex(consumer, pose, left, bottom, 0, v1);
            vertex(consumer, pose, right, bottom, u1, v1);
            vertex(consumer, pose, right, top, u1, 0);
        });
        poseStack.popPose();
    }

    /** Whether a TV screen touching this console shows its game. */
    private boolean onTv(ConsoleBlockEntity console) {
        Level level = console.getLevel();
        if (level == null) {
            return false;
        }
        for (Direction direction : DIRECTIONS) {
            neighbor.setWithOffset(console.getBlockPos(), direction);
            if (level.getBlockEntity(neighbor) instanceof TvBlockEntity tv && !tv.layout(level.getGameTime()).invalid()) {
                return true;
            }
        }
        return false;
    }

    /** "Playing on TV", centered in the screen area. Font space is x right, y down; here the viewer's right is -X. */
    private void drawOnTv(PoseStack poseStack, SubmitNodeCollector collector) {
        int width = font.width(ON_TV);
        float scale = TEXT_WIDTH / width;
        poseStack.translate(0, AREA_CENTER_Y, FRONT);
        poseStack.scale(-scale, -scale, scale);
        collector.submitText(poseStack, -width / 2f, -font.lineHeight / 2f, ON_TV.getVisualOrderText(), false,
                Font.DisplayMode.NORMAL, LightCoordsUtil.FULL_BRIGHT, TEXT_COLOR, 0, 0);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float u, float v) {
        consumer.addVertex(pose, x, y, FRONT).setColor(255, 255, 255, 255).setUv(u, v).setLight(LightCoordsUtil.FULL_BRIGHT);
    }
}
