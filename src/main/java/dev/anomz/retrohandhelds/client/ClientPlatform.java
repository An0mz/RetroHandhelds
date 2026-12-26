package dev.anomz.retrohandhelds.client;

import java.util.ServiceLoader;

import net.minecraft.client.KeyMapping;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** The client-only part of {@link dev.anomz.retrohandhelds.Platform}. */
public interface ClientPlatform {
    ClientPlatform INSTANCE = ServiceLoader.load(ClientPlatform.class, ClientPlatform.class.getClassLoader()).findFirst().orElseThrow();

    void sendToServer(CustomPacketPayload payload);

    /** A key that only works in the emulator screen, so it may share a key with one used in the world (F5, Tab). */
    KeyMapping screenKey(String name, int key, KeyMapping.Category category);
}
