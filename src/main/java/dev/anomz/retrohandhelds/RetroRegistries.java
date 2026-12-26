package dev.anomz.retrohandhelds;

import java.util.function.Supplier;

import dev.anomz.retrohandhelds.block.ConsoleBlock;
import dev.anomz.retrohandhelds.block.ConsoleBlockEntity;
import dev.anomz.retrohandhelds.block.FlatTvBlock;
import dev.anomz.retrohandhelds.block.TvBlock;
import dev.anomz.retrohandhelds.block.TvBlockEntity;
import dev.anomz.retrohandhelds.item.CartridgeData;
import dev.anomz.retrohandhelds.item.CartridgeItem;
import dev.anomz.retrohandhelds.item.HandheldItem;
import dev.anomz.retrohandhelds.item.RemoteItem;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class RetroRegistries {
    // Fabric registers each entry as it is declared here, so blocks come before what uses them.
    public static final Supplier<ConsoleBlock> CONSOLE = Platform.INSTANCE.register(BuiltInRegistries.BLOCK, "console", () -> new ConsoleBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.5f).sound(SoundType.METAL)));
    public static final Supplier<BlockItem> CONSOLE_ITEM = Platform.INSTANCE.register(BuiltInRegistries.ITEM, "console",
            () -> new BlockItem(CONSOLE.get(), new Item.Properties()));
    public static final Supplier<TvBlock> TV = Platform.INSTANCE.register(BuiltInRegistries.BLOCK, "tv", () -> new TvBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1.0f).sound(SoundType.METAL)));
    public static final Supplier<BlockItem> TV_ITEM = Platform.INSTANCE.register(BuiltInRegistries.ITEM, "tv",
            () -> new BlockItem(TV.get(), new Item.Properties()));
    public static final Supplier<FlatTvBlock> FLAT_TV = Platform.INSTANCE.register(BuiltInRegistries.BLOCK, "flat_tv", () -> new FlatTvBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1.0f).sound(SoundType.METAL)));
    public static final Supplier<BlockItem> FLAT_TV_ITEM = Platform.INSTANCE.register(BuiltInRegistries.ITEM, "flat_tv",
            () -> new BlockItem(FLAT_TV.get(), new Item.Properties()));
    public static final Supplier<CartridgeItem> CARTRIDGE = Platform.INSTANCE.register(BuiltInRegistries.ITEM, "cartridge",
            () -> new CartridgeItem(new Item.Properties().stacksTo(1)));
    public static final Supplier<HandheldItem> HANDHELD = Platform.INSTANCE.register(BuiltInRegistries.ITEM, "handheld",
            () -> new HandheldItem(new Item.Properties().stacksTo(1)));
    public static final Supplier<RemoteItem> REMOTE = Platform.INSTANCE.register(BuiltInRegistries.ITEM, "remote",
            () -> new RemoteItem(new Item.Properties().stacksTo(1)));

    public static final Supplier<BlockEntityType<ConsoleBlockEntity>> CONSOLE_BLOCK_ENTITY =
            Platform.INSTANCE.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, "console",
                    () -> Platform.INSTANCE.blockEntityType(ConsoleBlockEntity::new, CONSOLE.get()));
    public static final Supplier<BlockEntityType<TvBlockEntity>> TV_BLOCK_ENTITY =
            Platform.INSTANCE.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, "tv",
                    () -> Platform.INSTANCE.blockEntityType(TvBlockEntity::new, TV.get(), FLAT_TV.get()));

    public static final Supplier<DataComponentType<CartridgeData>> CARTRIDGE_DATA =
            Platform.INSTANCE.register(BuiltInRegistries.DATA_COMPONENT_TYPE, "cartridge",
                    () -> DataComponentType.<CartridgeData>builder().persistent(CartridgeData.CODEC).networkSynchronized(CartridgeData.STREAM_CODEC).build());
    /** The console a remote plays. */
    public static final Supplier<DataComponentType<GlobalPos>> REMOTE_LINK =
            Platform.INSTANCE.register(BuiltInRegistries.DATA_COMPONENT_TYPE, "remote_link",
                    () -> DataComponentType.<GlobalPos>builder().persistent(GlobalPos.CODEC).networkSynchronized(GlobalPos.STREAM_CODEC).build());

    private RetroRegistries() {
    }

    /** Everything the mod adds, in its own tab after the vanilla ones. */
    public static final Supplier<CreativeModeTab> TAB = Platform.INSTANCE.register(BuiltInRegistries.CREATIVE_MODE_TAB, RetroHandhelds.MODID,
            () -> Platform.INSTANCE.creativeTab()
                    .title(Component.translatable("itemGroup." + RetroHandhelds.MODID))
                    .icon(() -> new ItemStack(HANDHELD.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(CONSOLE_ITEM.get());
                        output.accept(TV_ITEM.get());
                        output.accept(FLAT_TV_ITEM.get());
                        output.accept(HANDHELD.get());
                        output.accept(CARTRIDGE.get());
                        output.accept(REMOTE.get());
                    })
                    .build());

    /** Loads this class, which declares everything above. */
    static void init() {
    }
}
