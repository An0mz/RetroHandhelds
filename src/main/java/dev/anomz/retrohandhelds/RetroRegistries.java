package dev.anomz.retrohandhelds;

import java.util.List;
import java.util.function.Function;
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
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class RetroRegistries {
    // Fabric registers each entry as it is declared here, so blocks come before what uses them.
    public static final Supplier<ConsoleBlock> CONSOLE = block("console", ConsoleBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.5f).sound(SoundType.METAL));
    public static final Supplier<BlockItem> CONSOLE_ITEM = item("console",
            properties -> new BlockItem(CONSOLE.get(), properties.useBlockDescriptionPrefix()));
    public static final Supplier<TvBlock> TV = block("tv", TvBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1.0f).sound(SoundType.METAL));
    public static final Supplier<BlockItem> TV_ITEM = item("tv",
            properties -> new BlockItem(TV.get(), properties.useBlockDescriptionPrefix()));
    public static final Supplier<FlatTvBlock> FLAT_TV = block("flat_tv", FlatTvBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1.0f).sound(SoundType.METAL));
    public static final Supplier<BlockItem> FLAT_TV_ITEM = item("flat_tv",
            properties -> new BlockItem(FLAT_TV.get(), properties.useBlockDescriptionPrefix()));
    public static final Supplier<CartridgeItem> CARTRIDGE = item("cartridge", properties -> new CartridgeItem(properties.stacksTo(1)));
    public static final Supplier<HandheldItem> HANDHELD = item("handheld", properties -> new HandheldItem(properties.stacksTo(1)));
    public static final Supplier<RemoteItem> REMOTE = item("remote", properties -> new RemoteItem(properties.stacksTo(1)));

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

    /** Blocks and items have to know their own id before they are created. */
    private static <T extends Block> Supplier<T> block(String name, Function<BlockBehaviour.Properties, T> factory,
            Supplier<BlockBehaviour.Properties> properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id(name));
        return Platform.INSTANCE.register(BuiltInRegistries.BLOCK, name, () -> factory.apply(properties.get().setId(key)));
    }

    private static <T extends Item> Supplier<T> item(String name, Function<Item.Properties, T> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
        return Platform.INSTANCE.register(BuiltInRegistries.ITEM, name, () -> factory.apply(new Item.Properties().setId(key)));
    }

    private static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(RetroHandhelds.MODID, name);
    }

    /** Everything the mod adds, in its own tab after the vanilla ones. */
    public static final Supplier<CreativeModeTab> TAB = Platform.INSTANCE.register(BuiltInRegistries.CREATIVE_MODE_TAB, RetroHandhelds.MODID,
            () -> Platform.INSTANCE.creativeTab(Component.translatable("itemGroup." + RetroHandhelds.MODID), HANDHELD,
                    List.of(CONSOLE_ITEM, TV_ITEM, FLAT_TV_ITEM, HANDHELD, CARTRIDGE, REMOTE)));

    /** Loads this class, which declares everything above. */
    static void init() {
    }
}
