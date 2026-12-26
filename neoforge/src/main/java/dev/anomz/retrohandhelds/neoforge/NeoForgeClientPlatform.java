package dev.anomz.retrohandhelds.neoforge;

import com.mojang.blaze3d.platform.InputConstants;

import dev.anomz.retrohandhelds.client.ClientPlatform;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public final class NeoForgeClientPlatform implements ClientPlatform {
    @Override
    public void sendToServer(CustomPacketPayload payload) {
        ClientPacketDistributor.sendToServer(payload);
    }

    @Override
    public KeyMapping screenKey(String name, int key, KeyMapping.Category category) {
        return new KeyMapping(name, KeyConflictContext.GUI, InputConstants.Type.KEYSYM, key, category);
    }
}
