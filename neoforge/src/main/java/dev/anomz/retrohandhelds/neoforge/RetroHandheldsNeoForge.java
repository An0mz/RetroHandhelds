package dev.anomz.retrohandhelds.neoforge;

import dev.anomz.retrohandhelds.RetroHandhelds;
import dev.anomz.retrohandhelds.RetroServerConfig;
import dev.anomz.retrohandhelds.network.AssignRomPayload;
import dev.anomz.retrohandhelds.network.AudioChunkPayload;
import dev.anomz.retrohandhelds.network.ScreenStripPayload;
import dev.anomz.retrohandhelds.network.ShareAudioPayload;
import dev.anomz.retrohandhelds.network.ShareStripPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(RetroHandhelds.MODID)
public final class RetroHandheldsNeoForge {
    public RetroHandheldsNeoForge(IEventBus modEventBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, RetroServerConfig.SPEC);
        RetroHandhelds.init();
        NeoForgePlatform.registerAll(modEventBus);
        modEventBus.addListener(RetroHandheldsNeoForge::onRegisterPayloads);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> RetroHandhelds.onLoggedOut(event.getEntity()));
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("2")
                .playToServer(AssignRomPayload.TYPE, AssignRomPayload.STREAM_CODEC,
                        (payload, context) -> AssignRomPayload.handle(payload, context.player()))
                .playToServer(ShareStripPayload.TYPE, ShareStripPayload.STREAM_CODEC,
                        (payload, context) -> ShareStripPayload.handle(payload, (ServerPlayer) context.player()))
                .playToClient(ScreenStripPayload.TYPE, ScreenStripPayload.STREAM_CODEC,
                        (payload, context) -> ScreenStripPayload.handle(payload))
                .playToServer(ShareAudioPayload.TYPE, ShareAudioPayload.STREAM_CODEC,
                        (payload, context) -> ShareAudioPayload.handle(payload, (ServerPlayer) context.player()))
                .playToClient(AudioChunkPayload.TYPE, AudioChunkPayload.STREAM_CODEC,
                        (payload, context) -> AudioChunkPayload.handle(payload));
    }
}
