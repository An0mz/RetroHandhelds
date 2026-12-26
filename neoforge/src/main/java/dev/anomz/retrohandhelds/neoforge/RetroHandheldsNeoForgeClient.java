package dev.anomz.retrohandhelds.neoforge;

import dev.anomz.retrohandhelds.RetroHandhelds;
import dev.anomz.retrohandhelds.RetroRegistries;
import dev.anomz.retrohandhelds.client.RetroClientConfig;
import dev.anomz.retrohandhelds.client.RetroHandheldsClient;
import dev.anomz.retrohandhelds.client.command.RetroHandheldsCommand;
import dev.anomz.retrohandhelds.client.input.EmulatorKeys;
import dev.anomz.retrohandhelds.client.input.GamepadInput;
import dev.anomz.retrohandhelds.client.render.ConsoleRenderer;
import dev.anomz.retrohandhelds.client.render.HeldHandheldLayer;
import dev.anomz.retrohandhelds.client.render.TvRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.PlayerModelType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.GameShuttingDownEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Client entry point. Only constructed on the physical client. */
@Mod(value = RetroHandhelds.MODID, dist = Dist.CLIENT)
public final class RetroHandheldsNeoForgeClient {
    private static final RetroHandheldsCommand.Feedback<CommandSourceStack> FEEDBACK = new RetroHandheldsCommand.Feedback<>() {
        @Override
        public void success(CommandSourceStack source, Component message) {
            source.sendSuccess(() -> message, false);
        }

        @Override
        public void failure(CommandSourceStack source, Component message) {
            source.sendFailure(message);
        }
    };

    public RetroHandheldsNeoForgeClient(IEventBus modEventBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, RetroClientConfig.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        modEventBus.addListener(RetroHandheldsNeoForgeClient::onClientSetup);
        modEventBus.addListener((RegisterKeyMappingsEvent event) -> {
            event.registerCategory(EmulatorKeys.CATEGORY);
            EmulatorKeys.ALL.forEach(event::register);
        });
        modEventBus.addListener(RetroHandheldsNeoForgeClient::onRegisterRenderers);
        modEventBus.addListener(RetroHandheldsNeoForgeClient::onAddLayers);
        modEventBus.addListener((RegisterClientExtensionsEvent event) ->
                event.registerItem(NeoForgeArmPose.EXTENSIONS, RetroRegistries.HANDHELD.get()));

        IEventBus bus = NeoForge.EVENT_BUS;
        bus.addListener((RegisterClientCommandsEvent event) -> RetroHandheldsCommand.register(event.getDispatcher(), FEEDBACK));
        bus.addListener((ClientTickEvent.Post event) -> RetroHandheldsClient.onClientTick(Minecraft.getInstance()));
        bus.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> RetroHandheldsClient.onLoggingOut());
        bus.addListener((GameShuttingDownEvent event) -> RetroHandheldsClient.onShutdown());
        bus.addListener((PlayerInteractEvent.RightClickBlock event) -> RetroHandheldsClient.onRightClickBlock(
                event.getEntity(), event.getLevel(), event.getHand(), event.getPos()));
        bus.addListener((PlayerInteractEvent.RightClickItem event) -> RetroHandheldsClient.onRightClickItem(
                event.getEntity(), event.getLevel(), event.getHand()));
        bus.addListener(RetroHandheldsNeoForgeClient::onRenderHand);
        bus.addListener((RenderGuiEvent.Pre event) -> cancelIfHudHidden(event));
        bus.addListener((ExtractBlockOutlineRenderStateEvent event) -> cancelIfHudHidden(event));
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        RetroHandheldsClient.onSetup();
        // GLFW joystick calls must run on the main thread; enqueued work runs there during loading.
        event.enqueueWork(GamepadInput::warmUp);
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(RetroRegistries.CONSOLE_BLOCK_ENTITY.get(), ConsoleRenderer::new);
        event.registerBlockEntityRenderer(RetroRegistries.TV_BLOCK_ENTITY.get(), TvRenderer::new);
    }

    /** The game on handhelds held by players seen from outside. */
    private static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerModelType skin : event.getSkins()) {
            AvatarRenderer<AbstractClientPlayer> renderer = event.getPlayerRenderer(skin);
            if (renderer != null) {
                renderer.addLayer(new HeldHandheldLayer(renderer));
            }
        }
    }

    private static void onRenderHand(RenderHandEvent event) {
        if (RetroHandheldsClient.onRenderHand(event.getHand(), event.getItemStack(), event.getPoseStack(),
                event.getSubmitNodeCollector(), event.getPackedLight(), event.getInterpolatedPitch(),
                event.getEquipProgress(), event.getSwingProgress())) {
            event.setCanceled(true);
        }
    }

    private static void cancelIfHudHidden(ICancellableEvent event) {
        if (RetroHandheldsClient.hidesHud()) {
            event.setCanceled(true);
        }
    }
}
