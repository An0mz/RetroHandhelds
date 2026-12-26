package dev.anomz.retrohandhelds;

import java.nio.file.Path;
import java.util.List;
import java.util.ServiceLoader;
import java.util.function.BiFunction;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** What the mod loader does for the mod; NeoForge and Fabric each have their own (found through META-INF/services). */
public interface Platform {
    Platform INSTANCE = ServiceLoader.load(Platform.class, Platform.class.getClassLoader()).findFirst().orElseThrow();

    /** The Minecraft folder. */
    Path gameDir();

    /** Adds an entry to a registry, now or when the loader is ready; don't call the result before then. */
    <R, T extends R> Supplier<T> register(Registry<R> registry, String name, Supplier<T> factory);

    <T extends BlockEntity> BlockEntityType<T> blockEntityType(BiFunction<BlockPos, BlockState, T> factory, Block... blocks);

    /** A creative tab placed after the vanilla ones, showing {@code items} in order. */
    CreativeModeTab creativeTab(Component title, Supplier<? extends Item> icon, List<Supplier<? extends Item>> items);

    /** Sends to everyone within {@code radius} of {@code center} except {@code except}. */
    void sendToPlayersNear(ServerLevel level, ServerPlayer except, Vec3 center, double radius, CustomPacketPayload payload);
}
