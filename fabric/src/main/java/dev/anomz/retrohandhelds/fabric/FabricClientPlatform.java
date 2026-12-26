package dev.anomz.retrohandhelds.fabric;

import dev.anomz.retrohandhelds.client.ClientPlatform;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class FabricClientPlatform implements ClientPlatform {
    @Override
    public void sendToServer(CustomPacketPayload payload) {
        // Fabric lets a client with the mod join a server without it.
        if (ClientPlayNetworking.canSend(payload.type())) {
            ClientPlayNetworking.send(payload);
        }
    }

    @Override
    public KeyMapping screenKey(String name, int key, KeyMapping.Category category) {
        return new KeyMapping(name, key, category);
    }
}
