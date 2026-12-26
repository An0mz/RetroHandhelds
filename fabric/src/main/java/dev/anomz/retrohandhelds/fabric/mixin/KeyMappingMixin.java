package dev.anomz.retrohandhelds.fabric.mixin;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

import dev.anomz.retrohandhelds.fabric.ScreenKeyMapping;
import net.minecraft.client.KeyMapping;

/** Keeps the emulator screen's keys from taking F5, Tab and others from vanilla in the world. */
@Mixin(KeyMapping.class)
abstract class KeyMappingMixin {
    @WrapWithCondition(method = "resetMapping",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
    private static boolean retrohandhelds$skipScreenKeys(Map<Object, Object> map, Object key, Object mapping) {
        return !(mapping instanceof ScreenKeyMapping);
    }
}
