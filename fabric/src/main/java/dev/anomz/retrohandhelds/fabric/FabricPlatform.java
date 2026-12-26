package dev.anomz.retrohandhelds.fabric;

import java.nio.file.Path;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;

import dev.anomz.retrohandhelds.Platform;
import dev.anomz.retrohandhelds.RetroHandhelds;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class FabricPlatform implements Platform {
    @Override
    public Path gameDir() {
        return FabricLoader.getInstance().getGameDir();
    }

    @Override
    public <R, T extends R> Supplier<T> register(Registry<R> registry, String name, Supplier<T> factory) {
        T entry = Registry.register(registry, Identifier.fromNamespaceAndPath(RetroHandhelds.MODID, name), factory.get());
        return () -> entry;
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> blockEntityType(BiFunction<BlockPos, BlockState, T> factory, Block... blocks) {
        return FabricBlockEntityTypeBuilder.create(factory::apply, blocks).build();
    }

    @Override
    public CreativeModeTab creativeTab(Component title, Supplier<? extends Item> icon, List<Supplier<? extends Item>> items) {
        return FabricCreativeModeTab.builder()
                .title(title)
                .icon(() -> new ItemStack(icon.get()))
                .displayItems((parameters, output) -> items.forEach(item -> output.accept(item.get())))
                .build();
    }

    @Override
    public void sendToPlayersNear(ServerLevel level, ServerPlayer except, Vec3 center, double radius, CustomPacketPayload payload) {
        for (ServerPlayer player : level.players()) {
            if (player != except && player.distanceToSqr(center) < radius * radius
                    && ServerPlayNetworking.canSend(player, payload.type())) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }
}
