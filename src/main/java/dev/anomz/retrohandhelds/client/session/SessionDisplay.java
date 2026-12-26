package dev.anomz.retrohandhelds.client.session;

import com.mojang.blaze3d.platform.NativeImage;

import dev.anomz.retrohandhelds.RetroHandhelds;
import dev.anomz.retrohandhelds.client.emu.EmulatorSession;
import dev.anomz.retrohandhelds.client.emu.FrameBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/**
 * GPU texture showing a session's latest frame. Render thread only: created, updated and closed
 * there, so the emulator thread never touches it.
 */
public final class SessionDisplay implements ScreenImage, AutoCloseable {
    private static final Identifier TEXTURE_ID =
            Identifier.fromNamespaceAndPath(RetroHandhelds.MODID, "dynamic/emulator_screen");

    private final EmulatorSession session;
    private final FrameBuffer frames;
    private final int[] pixels = new int[FrameBuffer.PIXELS];
    private final int[] size = { FrameBuffer.WIDTH, FrameBuffer.HEIGHT };
    private ScreenTexture texture;
    private final boolean smooth;
    private long lastFrame;

    SessionDisplay(EmulatorSession session) {
        this.session = session;
        this.frames = session.frames();
        this.smooth = session.system().smoothPicture();
        this.texture = new ScreenTexture("Retro Handhelds screen", FrameBuffer.WIDTH, FrameBuffer.HEIGHT, smooth);
        Minecraft.getInstance().getTextureManager().register(TEXTURE_ID, texture);
    }

    public Identifier textureId() {
        return TEXTURE_ID;
    }

    /** Width of the game's picture in the texture's top-left corner (240 for GBA, 160 for Game Boy, 320 for Genesis). */
    public int width() {
        return size[0];
    }

    public int height() {
        return size[1];
    }

    /** The buttons the player is pressing, as a mask of libretro joypad ids. */
    public int buttons() {
        return session.joypad().buttons();
    }

    @Override
    public int textureWidth() {
        return FrameBuffer.WIDTH;
    }

    @Override
    public int textureHeight() {
        return FrameBuffer.HEIGHT;
    }

    @Override
    public float aspectRatio() {
        float core = session.aspectRatio();
        return core > 0 ? core : ScreenImage.super.aspectRatio();
    }

    /** Uploads the newest frame if there is one. Cheap to call several times per frame. */
    public void update() {
        if (texture == null) {
            return;
        }
        long frame = frames.copyIfNewer(pixels, lastFrame, size);
        if (frame == lastFrame) {
            return;
        }
        lastFrame = frame;
        NativeImage image = texture.getPixels();
        int width = size[0];
        int height = size[1];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setPixelABGR(x, y, pixels[y * FrameBuffer.WIDTH + x]);
            }
        }
        int uploadWidth = width;
        int uploadHeight = height;
        if (smooth) {
            // Linear filtering blends the edge pixels with the texel beyond them: repeat the last
            // column and row there, so the picture's right and bottom edges don't fade into old pixels.
            if (width < FrameBuffer.WIDTH) {
                for (int y = 0; y < height; y++) {
                    image.setPixelABGR(width, y, pixels[y * FrameBuffer.WIDTH + width - 1]);
                }
                uploadWidth++;
            }
            if (height < FrameBuffer.HEIGHT) {
                for (int x = 0; x < uploadWidth; x++) {
                    image.setPixelABGR(x, height, pixels[(height - 1) * FrameBuffer.WIDTH + Math.min(x, width - 1)]);
                }
                uploadHeight++;
            }
        }
        texture.upload(uploadWidth, uploadHeight);
    }

    @Override
    public void close() {
        if (texture != null) {
            Minecraft.getInstance().getTextureManager().release(TEXTURE_ID);
            texture = null;
        }
    }
}
