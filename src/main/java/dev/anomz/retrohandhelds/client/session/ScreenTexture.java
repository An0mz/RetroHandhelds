package dev.anomz.retrohandhelds.client.session;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;

import net.minecraft.client.renderer.texture.DynamicTexture;

/**
 * A texture for a game's picture, which fills only its top-left corner. Clamped, so the left and top
 * edges of a smoothed picture don't blend with the far side of the texture. Starts out black.
 */
public final class ScreenTexture extends DynamicTexture {
    public ScreenTexture(String label, int width, int height, boolean smooth) {
        super(label, width, height, true);
        sampler = RenderSystem.getSamplerCache().getClampToEdge(smooth ? FilterMode.LINEAR : FilterMode.NEAREST);
        // The constructor allocates GPU memory without uploading anything, and drivers may hand back
        // a freed texture still showing its last frame. Start from black instead.
        getPixels().fillRect(0, 0, width, height, 0xFF000000);
        upload();
    }

    /** Uploads only the top-left {@code width} x {@code height} pixels. */
    public void upload(int width, int height) {
        RenderSystem.getDevice().createCommandEncoder().writeToTexture(getTexture(), getPixels(), 0, 0, 0, 0, width, height, 0, 0);
    }
}
