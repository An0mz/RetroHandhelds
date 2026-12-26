package dev.anomz.retrohandhelds.fabric;

import dev.anomz.retrohandhelds.RetroHandhelds;
import dev.anomz.retrohandhelds.RetroServerConfig;
import dev.anomz.retrohandhelds.network.AssignRomPayload;
import dev.anomz.retrohandhelds.network.AudioChunkPayload;
import dev.anomz.retrohandhelds.network.ScreenStripPayload;
import dev.anomz.retrohandhelds.network.ShareAudioPayload;
import dev.anomz.retrohandhelds.network.ShareStripPayload;
import fuzs.forgeconfigapiport.fabric.api.v5.ConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.neoforged.fml.config.ModConfig;

public final class RetroHandheldsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ConfigRegistry.INSTANCE.register(RetroHandhelds.MODID, ModConfig.Type.SERVER, RetroServerConfig.SPEC);
        RetroHandhelds.init();
        registerPayloads();
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                server.execute(() -> RetroHandhelds.onLoggedOut(handler.player)));
    }

    /** Payload handlers run on the server thread. */
    private static void registerPayloads() {
        PayloadTypeRegistry.serverboundPlay().register(AssignRomPayload.TYPE, AssignRomPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ShareStripPayload.TYPE, ShareStripPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ShareAudioPayload.TYPE, ShareAudioPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ScreenStripPayload.TYPE, ScreenStripPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(AudioChunkPayload.TYPE, AudioChunkPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(AssignRomPayload.TYPE,
                (payload, context) -> AssignRomPayload.handle(payload, context.player()));
        ServerPlayNetworking.registerGlobalReceiver(ShareStripPayload.TYPE,
                (payload, context) -> ShareStripPayload.handle(payload, context.player()));
        ServerPlayNetworking.registerGlobalReceiver(ShareAudioPayload.TYPE,
                (payload, context) -> ShareAudioPayload.handle(payload, context.player()));
    }
}
