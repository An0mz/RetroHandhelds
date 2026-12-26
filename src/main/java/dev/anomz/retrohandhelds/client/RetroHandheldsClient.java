package dev.anomz.retrohandhelds.client;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.anomz.retrohandhelds.RetroHandhelds;
import dev.anomz.retrohandhelds.RetroRegistries;
import dev.anomz.retrohandhelds.RetroServerConfig;
import dev.anomz.retrohandhelds.block.ConsoleBlockEntity;
import dev.anomz.retrohandhelds.block.TvBlockEntity;
import dev.anomz.retrohandhelds.block.TvLayout;
import dev.anomz.retrohandhelds.client.emu.EmulatorSession;
import dev.anomz.retrohandhelds.client.input.EmulatorKeys;
import dev.anomz.retrohandhelds.client.libretro.NativeLoader;
import dev.anomz.retrohandhelds.client.render.HandheldInHandRenderer;
import dev.anomz.retrohandhelds.client.screen.EmulatorScreen;
import dev.anomz.retrohandhelds.client.screen.RomPickerScreen;
import dev.anomz.retrohandhelds.client.session.ConsoleSessions;
import dev.anomz.retrohandhelds.client.share.RemoteAudio;
import dev.anomz.retrohandhelds.client.share.RemoteScreens;
import dev.anomz.retrohandhelds.client.share.ScreenBroadcaster;
import dev.anomz.retrohandhelds.item.CartridgeData;
import dev.anomz.retrohandhelds.item.HandheldItem;
import dev.anomz.retrohandhelds.item.RemoteItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * What the client does on each event. The loaders' client entry points call these; they are only
 * loaded on the physical client, so nothing under {@code client} is reached from common code.
 */
public final class RetroHandheldsClient {
    private RetroHandheldsClient() {
    }

    public static void onSetup() {
        RetroPaths.roms();
        NativeLoader.preloadAsync();
    }

    public static void onClientTick(Minecraft minecraft) {
        EmulatorKeys.handleInWorld(minecraft);
        ConsoleSessions.tick(minecraft);
        ScreenBroadcaster.tick(minecraft);
        RemoteScreens.tick();
        RemoteAudio.tick(minecraft);
    }

    public static void onLoggingOut() {
        ConsoleSessions.stop();
        RemoteScreens.clear();
        RemoteAudio.clear();
    }

    /**
     * Empty hand (or a remote) on a console, or on a TV screen touching one, powers it on.
     * Inserting and ejecting are handled by the block on the server.
     */
    public static void onRightClickBlock(Player player, Level level, InteractionHand hand, BlockPos pos) {
        ItemStack held = player.getMainHandItem();
        if (!level.isClientSide() || hand != InteractionHand.MAIN_HAND
                || !(held.isEmpty() || held.is(RetroRegistries.REMOTE.get())) || player.isShiftKeyDown()) {
            return;
        }
        if (level.getBlockEntity(pos) instanceof TvBlockEntity tv) {
            if (!held.isEmpty()) {
                // The TV doesn't take the click, so the remote's own right-click handles it.
                return;
            }
            TvLayout layout = tv.layout(level.getGameTime());
            if (layout.invalid()) {
                player.displayClientMessage(Component.translatable("message.retrohandhelds.tv_shape", TvLayout.MAX_SIZE), true);
                return;
            }
            BlockPos found = layout.findConsole(level);
            if (found == null) {
                player.displayClientMessage(Component.translatable("message.retrohandhelds.no_console"), true);
                return;
            }
            pos = found;
        }
        if (level.getBlockEntity(pos) instanceof ConsoleBlockEntity) {
            powerOnConsole(player, level, pos);
        }
    }

    private static void powerOnConsole(Player player, Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof ConsoleBlockEntity console)) {
            player.displayClientMessage(Component.translatable("message.retrohandhelds.remote_lost"), true);
            return;
        }
        if (!RetroServerConfig.consolesEnabled()) {
            player.displayClientMessage(Component.translatable("message.retrohandhelds.consoles_disabled"), true);
            return;
        }
        CartridgeData cartridge = console.cartridgeData();
        if (cartridge == null) {
            player.displayClientMessage(Component.translatable("message.retrohandhelds.no_cartridge"), true);
            return;
        }
        ConsoleSessions.powerOn(pos, cartridge);
    }

    public static void onRightClickItem(Player player, Level level, InteractionHand hand) {
        if (!level.isClientSide()) {
            return;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(RetroRegistries.CARTRIDGE.get())) {
            Minecraft.getInstance().setScreen(new RomPickerScreen(hand));
        } else if (stack.is(RetroRegistries.HANDHELD.get())) {
            HandheldInHandRenderer.noteUsed(hand, level.getGameTime());
            CartridgeData cartridge = HandheldItem.cartridgeData(stack);
            if (!RetroServerConfig.handheldsEnabled()) {
                player.displayClientMessage(Component.translatable("message.retrohandhelds.handhelds_disabled"), true);
            } else if (cartridge == null) {
                player.displayClientMessage(Component.translatable("message.retrohandhelds.handheld_empty"), true);
            } else {
                ConsoleSessions.powerOnHandheld(cartridge);
            }
        } else if (stack.is(RetroRegistries.REMOTE.get()) && !player.isSecondaryUseActive()) {
            useRemote(player, level, RemoteItem.link(stack));
        }
    }

    private static void useRemote(Player player, Level level, @Nullable GlobalPos link) {
        if (link == null) {
            player.displayClientMessage(Component.translatable("item.retrohandhelds.remote.unlinked"), true);
        } else if (!link.dimension().equals(level.dimension())
                || player.distanceToSqr(Vec3.atCenterOf(link.pos())) > ConsoleSessions.STOP_RANGE * ConsoleSessions.STOP_RANGE
                || !level.isLoaded(link.pos())) {
            player.displayClientMessage(Component.translatable("message.retrohandhelds.remote_too_far"), true);
        } else {
            powerOnConsole(player, level, link.pos());
        }
    }

    /**
     * While the game is watched in the world, the HUD (like F1) and the selection box on the console
     * or TV are hidden, so nothing covers it.
     */
    public static boolean hidesHud() {
        return worldView() != null;
    }

    /**
     * Draws or hides one first-person hand; returns whether vanilla should skip it. A handheld is drawn
     * with its game; other hands are hidden in front of a console or TV being watched.
     */
    public static boolean onRenderHand(InteractionHand hand, ItemStack stack, PoseStack poseStack, MultiBufferSource buffers,
            int light, float pitch, float equipProgress, float swingProgress) {
        if (HandheldInHandRenderer.render(hand, stack, poseStack, buffers, light, pitch, equipProgress, swingProgress)) {
            return true;
        }
        EmulatorScreen screen = worldView();
        return screen != null && !screen.showsHandheld();
    }

    @Nullable
    private static EmulatorScreen worldView() {
        return Minecraft.getInstance().screen instanceof EmulatorScreen screen && screen.inWorldView() ? screen : null;
    }

    public static void onShutdown() {
        EmulatorSession.stopActive();
    }
}
