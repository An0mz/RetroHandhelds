package dev.anomz.retrohandhelds.item;

import java.util.function.Consumer;

import dev.anomz.retrohandhelds.RetroRegistries;
import dev.anomz.retrohandhelds.RomNames;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** Right-clicking in the air opens the ROM picker (handled on the client). */
public class CartridgeItem extends Item {
    public CartridgeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return InteractionResult.SUCCESS;
    }

    @Override
    public Component getName(ItemStack stack) {
        CartridgeData data = stack.get(RetroRegistries.CARTRIDGE_DATA.get());
        return data == null
                ? super.getName(stack)
                : Component.translatable("item.retrohandhelds.cartridge.named", RomNames.displayName(data.romFile()));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
            Consumer<Component> tooltip, TooltipFlag flag) {
        CartridgeData data = stack.get(RetroRegistries.CARTRIDGE_DATA.get());
        if (data == null) {
            tooltip.accept(Component.translatable("item.retrohandhelds.cartridge.blank").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.accept(Component.literal(data.romFile()).withStyle(ChatFormatting.GRAY));
        }
    }
}
