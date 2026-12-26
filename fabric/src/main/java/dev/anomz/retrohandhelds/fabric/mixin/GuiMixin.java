package dev.anomz.retrohandhelds.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.anomz.retrohandhelds.client.RetroHandheldsClient;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;

/** Hides the HUD while a game is watched in the world. */
@Mixin(Gui.class)
abstract class GuiMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void retrohandhelds$hideHud(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (RetroHandheldsClient.hidesHud()) {
            ci.cancel();
        }
    }
}
