package dev.anomz.retrohandhelds.block;

import org.jetbrains.annotations.Nullable;

import dev.anomz.retrohandhelds.RetroRegistries;
import dev.anomz.retrohandhelds.item.CartridgeData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Holds the inserted cartridge. Synced to clients so they know which ROM to run. */
public class ConsoleBlockEntity extends BlockEntity {
    private static final String CARTRIDGE_KEY = "cartridge";

    private ItemStack cartridge = ItemStack.EMPTY;

    public ConsoleBlockEntity(BlockPos pos, BlockState state) {
        super(RetroRegistries.CONSOLE_BLOCK_ENTITY.get(), pos, state);
    }

    public ItemStack cartridge() {
        return cartridge;
    }

    @Nullable
    public CartridgeData cartridgeData() {
        return cartridge.get(RetroRegistries.CARTRIDGE_DATA.get());
    }

    /** Server side. Returns the cartridge that was inside before, if any. */
    public ItemStack swapCartridge(ItemStack newCartridge) {
        ItemStack old = cartridge;
        cartridge = newCartridge;
        setChanged();
        if (level != null) {
            BlockState state = getBlockState();
            boolean inserted = !newCartridge.isEmpty();
            if (state.hasProperty(ConsoleBlock.CARTRIDGE) && state.getValue(ConsoleBlock.CARTRIDGE) != inserted) {
                // Same block, so this block entity is kept; only the model changes.
                level.setBlock(worldPosition, state.setValue(ConsoleBlock.CARTRIDGE, inserted), Block.UPDATE_ALL);
            }
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
        return old;
    }

    /** Drops the cartridge when the console is broken. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level != null) {
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, cartridge);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        // Always written, even when empty: NeoForge drops update packets whose tag is empty,
        // so an ejection would otherwise never reach the client.
        output.store(CARTRIDGE_KEY, ItemStack.OPTIONAL_CODEC, cartridge);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        cartridge = input.read(CARTRIDGE_KEY, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
