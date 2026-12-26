package dev.anomz.retrohandhelds.fabric;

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
import dev.anomz.retrohandhelds.network.AudioChunkPayload;
import dev.anomz.retrohandhelds.network.ScreenStripPayload;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.client.ConfigScreenFactoryRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;

/** Client entry point. Hiding the HUD and hands, and the arm pose, have no Fabric event; see the mixins. */
public final class RetroHandheldsFabricClient implements ClientModInitializer {
    private static final RetroHandheldsCommand.Feedback<FabricClientCommandSource> FEEDBACK = new RetroHandheldsCommand.Feedback<>() {
        @Override
        public void success(FabricClientCommandSource source, Component message) {
            source.sendFeedback(message);
        }

        @Override
        public void failure(FabricClientCommandSource source, Component message) {
            source.sendError(message);
        }
    };

    @Override
    public void onInitializeClient() {
        NeoForgeConfigRegistry.INSTANCE.register(RetroHandhelds.MODID, ModConfig.Type.CLIENT, RetroClientConfig.SPEC);
        // Shown by Mod Menu, when installed.
        ConfigScreenFactoryRegistry.INSTANCE.register(RetroHandhelds.MODID, ConfigurationScreen::new);
        RetroHandheldsClient.onSetup();
        EmulatorKeys.ALL.forEach(KeyBindingHelper::registerKeyBinding);

        BlockEntityRenderers.register(RetroRegistries.CONSOLE_BLOCK_ENTITY.get(), ConsoleRenderer::new);
        BlockEntityRenderers.register(RetroRegistries.TV_BLOCK_ENTITY.get(), TvRenderer::new);
        // The game on handhelds held by players seen from outside.
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof PlayerRenderer playerRenderer) {
                helper.register(new HeldHandheldLayer(playerRenderer));
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(ScreenStripPayload.TYPE, (payload, context) -> ScreenStripPayload.handle(payload));
        ClientPlayNetworking.registerGlobalReceiver(AudioChunkPayload.TYPE, (payload, context) -> AudioChunkPayload.handle(payload));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registries) -> RetroHandheldsCommand.register(dispatcher, FEEDBACK));
        // GLFW joystick calls need the window, and the main thread.
        ClientLifecycleEvents.CLIENT_STARTED.register(minecraft -> GamepadInput.warmUp());
        ClientLifecycleEvents.CLIENT_STOPPING.register(minecraft -> RetroHandheldsClient.onShutdown());
        ClientTickEvents.END_CLIENT_TICK.register(RetroHandheldsClient::onClientTick);
        // A dropped connection can report this from the network thread.
        ClientPlayConnectionEvents.DISCONNECT.register((handler, minecraft) -> minecraft.execute(RetroHandheldsClient::onLoggingOut));

        // Both also fire on the integrated server.
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (level.isClientSide()) {
                RetroHandheldsClient.onRightClickBlock(player, level, hand, hit.getBlockPos());
            }
            return InteractionResult.PASS;
        });
        UseItemCallback.EVENT.register((player, level, hand) -> {
            // Unlike NeoForge's event, this one also fires for spectators.
            if (level.isClientSide() && !player.isSpectator()) {
                RetroHandheldsClient.onRightClickItem(player, level, hand);
            }
            return InteractionResultHolder.pass(player.getItemInHand(hand));
        });
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, hit) -> !RetroHandheldsClient.hidesHud());
    }
}
