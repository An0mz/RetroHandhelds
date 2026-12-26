package dev.anomz.retrohandhelds.client.input;

import java.util.List;

import org.lwjgl.glfw.GLFW;

import dev.anomz.retrohandhelds.RetroHandhelds;
import dev.anomz.retrohandhelds.client.ClientPlatform;
import dev.anomz.retrohandhelds.client.session.ConsoleSessions;
import dev.anomz.retrohandhelds.client.share.RemoteAudio;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/**
 * Emulator controls that are not handheld buttons. Save states only apply in the emulator screen;
 * the volume keys also work in the world. Your own game and other players' games have separate
 * mute and volume keys, so silencing one never touches the other.
 */
public final class EmulatorKeys {
    public static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(RetroHandhelds.MODID, "keys"));
    /** Turns mouse look off (and on again) while a game is open, to click the screen's buttons. */
    public static final KeyMapping FREE_MOUSE = ClientPlatform.INSTANCE.screenKey("key.retrohandhelds.free_mouse",
            GLFW.GLFW_KEY_LEFT_ALT, CATEGORY);
    public static final KeyMapping SAVE_STATE = ClientPlatform.INSTANCE.screenKey("key.retrohandhelds.save_state",
            GLFW.GLFW_KEY_F5, CATEGORY);
    public static final KeyMapping LOAD_STATE = ClientPlatform.INSTANCE.screenKey("key.retrohandhelds.load_state",
            GLFW.GLFW_KEY_F9, CATEGORY);
    public static final KeyMapping FAST_FORWARD = ClientPlatform.INSTANCE.screenKey("key.retrohandhelds.fast_forward",
            GLFW.GLFW_KEY_TAB, CATEGORY);
    public static final KeyMapping TOGGLE_VIEW = ClientPlatform.INSTANCE.screenKey("key.retrohandhelds.toggle_view",
            GLFW.GLFW_KEY_V, CATEGORY);
    public static final KeyMapping MUTE = new KeyMapping("key.retrohandhelds.mute",
            GLFW.GLFW_KEY_M, CATEGORY);
    public static final KeyMapping VOLUME_DOWN = new KeyMapping("key.retrohandhelds.volume_down",
            GLFW.GLFW_KEY_MINUS, CATEGORY);
    public static final KeyMapping VOLUME_UP = new KeyMapping("key.retrohandhelds.volume_up",
            GLFW.GLFW_KEY_EQUAL, CATEGORY);
    public static final KeyMapping MUTE_OTHERS = new KeyMapping("key.retrohandhelds.mute_others",
            GLFW.GLFW_KEY_N, CATEGORY);
    public static final KeyMapping OTHERS_VOLUME_DOWN = new KeyMapping("key.retrohandhelds.others_volume_down",
            GLFW.GLFW_KEY_LEFT_BRACKET, CATEGORY);
    public static final KeyMapping OTHERS_VOLUME_UP = new KeyMapping("key.retrohandhelds.others_volume_up",
            GLFW.GLFW_KEY_RIGHT_BRACKET, CATEGORY);

    /** Every key above, for the loaders to register along with {@link #CATEGORY}. */
    public static final List<KeyMapping> ALL = List.of(SAVE_STATE, LOAD_STATE, FAST_FORWARD, TOGGLE_VIEW, FREE_MOUSE,
            MUTE, VOLUME_DOWN, VOLUME_UP, MUTE_OTHERS, OTHERS_VOLUME_DOWN, OTHERS_VOLUME_UP);

    private EmulatorKeys() {
    }

    /**
     * In-world handling, called every client tick. Minecraft only counts clicks while no screen is
     * open; the emulator screen handles these keys itself. Clicks are always drained, so presses
     * made while nothing plays do nothing, now or later.
     */
    public static void handleInWorld(Minecraft minecraft) {
        boolean own = ConsoleSessions.isRunning() && minecraft.player != null;
        boolean others = RemoteAudio.isPlaying() && minecraft.player != null;
        while (MUTE.consumeClick()) {
            if (own) {
                minecraft.player.sendOverlayMessage(ConsoleSessions.toggleMute());
            }
        }
        while (VOLUME_DOWN.consumeClick()) {
            if (own) {
                minecraft.player.sendOverlayMessage(ConsoleSessions.changeVolume(-1));
            }
        }
        while (VOLUME_UP.consumeClick()) {
            if (own) {
                minecraft.player.sendOverlayMessage(ConsoleSessions.changeVolume(1));
            }
        }
        while (MUTE_OTHERS.consumeClick()) {
            if (others) {
                minecraft.player.sendOverlayMessage(ConsoleSessions.toggleOtherPlayersMute());
            }
        }
        while (OTHERS_VOLUME_DOWN.consumeClick()) {
            if (others) {
                minecraft.player.sendOverlayMessage(ConsoleSessions.changeOtherPlayersVolume(-1));
            }
        }
        while (OTHERS_VOLUME_UP.consumeClick()) {
            if (others) {
                minecraft.player.sendOverlayMessage(ConsoleSessions.changeOtherPlayersVolume(1));
            }
        }
    }
}
