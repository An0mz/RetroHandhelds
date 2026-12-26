package dev.anomz.retrohandhelds.neoforge;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;

import dev.anomz.retrohandhelds.Platform;
import dev.anomz.retrohandhelds.RetroHandhelds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class NeoForgePlatform implements Platform {
    private static final Map<Registry<?>, DeferredRegister<?>> REGISTERS = new LinkedHashMap<>();

    static void registerAll(IEventBus modEventBus) {
        REGISTERS.values().forEach(register -> register.register(modEventBus));
    }

    @Override
    public Path gameDir() {
        return FMLPaths.GAMEDIR.get();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R, T extends R> Supplier<T> register(Registry<R> registry, String name, Supplier<T> factory) {
        DeferredRegister<R> register = (DeferredRegister<R>) REGISTERS.computeIfAbsent(registry,
                key -> DeferredRegister.create(registry, RetroHandhelds.MODID));
        return register.register(name, factory);
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> blockEntityType(BiFunction<BlockPos, BlockState, T> factory, Block... blocks) {
        return new BlockEntityType<>(factory::apply, blocks);
    }

    @Override
    public CreativeModeTab creativeTab(Component title, Supplier<? extends Item> icon, List<Supplier<? extends Item>> items) {
        return CreativeModeTab.builder().withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
                .title(title)
                .icon(() -> new ItemStack(icon.get()))
                .displayItems((parameters, output) -> items.forEach(item -> output.accept(item.get())))
                .build();
    }

    @Override
    public void sendToPlayersNear(ServerLevel level, ServerPlayer except, Vec3 center, double radius, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayersNear(level, except, center.x, center.y, center.z, radius, payload);
    }
}
