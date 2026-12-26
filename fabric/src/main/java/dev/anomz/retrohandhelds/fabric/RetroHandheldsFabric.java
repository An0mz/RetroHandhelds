package dev.anomz.retrohandhelds.fabric;

import dev.anomz.retrohandhelds.RetroHandhelds;
import dev.anomz.retrohandhelds.RetroServerConfig;
import dev.anomz.retrohandhelds.network.AssignRomPayload;
import dev.anomz.retrohandhelds.network.AudioChunkPayload;
import dev.anomz.retrohandhelds.network.ScreenStripPayload;
import dev.anomz.retrohandhelds.network.ShareAudioPayload;
import dev.anomz.retrohandhelds.network.ShareStripPayload;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.neoforged.fml.config.ModConfig;

public final class RetroHandheldsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        NeoForgeConfigRegistry.INSTANCE.register(RetroHandhelds.MODID, ModConfig.Type.SERVER, RetroServerConfig.SPEC);
        RetroHandhelds.init();
        registerPayloads();
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                server.execute(() -> RetroHandhelds.onLoggedOut(handler.player)));
    }

    /** Payload handlers run on the server thread. */
    private static void registerPayloads() {
        PayloadTypeRegistry.playC2S().register(AssignRomPayload.TYPE, AssignRomPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(ShareStripPayload.TYPE, ShareStripPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(ShareAudioPayload.TYPE, ShareAudioPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(ScreenStripPayload.TYPE, ScreenStripPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(AudioChunkPayload.TYPE, AudioChunkPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(AssignRomPayload.TYPE,
                (payload, context) -> AssignRomPayload.handle(payload, context.player()));
        ServerPlayNetworking.registerGlobalReceiver(ShareStripPayload.TYPE,
                (payload, context) -> ShareStripPayload.handle(payload, context.player()));
        ServerPlayNetworking.registerGlobalReceiver(ShareAudioPayload.TYPE,
                (payload, context) -> ShareAudioPayload.handle(payload, context.player()));
    }
}
