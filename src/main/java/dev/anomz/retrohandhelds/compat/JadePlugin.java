package dev.anomz.retrohandhelds.compat;

import org.jetbrains.annotations.Nullable;

import dev.anomz.retrohandhelds.RetroHandhelds;
import dev.anomz.retrohandhelds.RomNames;
import dev.anomz.retrohandhelds.block.ConsoleBlock;
import dev.anomz.retrohandhelds.block.ConsoleBlockEntity;
import dev.anomz.retrohandhelds.block.TvBlock;
import dev.anomz.retrohandhelds.block.TvBlockEntity;
import dev.anomz.retrohandhelds.block.TvLayout;
import dev.anomz.retrohandhelds.item.CartridgeData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/**
 * Jade's tooltip names the game in a console, also when looking at a TV showing it. Only loaded by Jade:
 * NeoForge finds it by the annotation, Fabric by the entrypoint in fabric.mod.json.
 */
@WailaPlugin
public final class JadePlugin implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(CartridgeProvider.INSTANCE, ConsoleBlock.class);
        registration.registerBlockComponent(CartridgeProvider.INSTANCE, TvBlock.class);
    }

    private enum CartridgeProvider implements IBlockComponentProvider {
        INSTANCE;

        /** Also names its switch in Jade's settings (config.jade.plugin_retrohandhelds.cartridge). */
        private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(RetroHandhelds.MODID, "cartridge");

        @Override
        public ResourceLocation getUid() {
            return ID;
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            ConsoleBlockEntity console = console(accessor);
            if (console == null) {
                return;
            }
            // Clients know every console's cartridge, so this needs nothing from the server.
            CartridgeData cartridge = console.cartridgeData();
            tooltip.add(cartridge == null
                    ? Component.translatable("jade.retrohandhelds.no_cartridge")
                    : Component.translatable("item.retrohandhelds.cartridge.named", RomNames.displayName(cartridge.romFile())));
        }

        /** The console looked at, or the one touching the TV looked at. */
        @Nullable
        private static ConsoleBlockEntity console(BlockAccessor accessor) {
            if (accessor.getBlockEntity() instanceof ConsoleBlockEntity console) {
                return console;
            }
            if (accessor.getBlockEntity() instanceof TvBlockEntity tv) {
                Level level = accessor.getLevel();
                TvLayout layout = tv.layout(level.getGameTime());
                BlockPos pos = layout.invalid() ? null : layout.findConsole(level);
                if (pos != null && level.getBlockEntity(pos) instanceof ConsoleBlockEntity console) {
                    return console;
                }
            }
            return null;
        }
    }
}
