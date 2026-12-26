package dev.anomz.retrohandhelds.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.anomz.retrohandhelds.RetroRegistries;
import dev.anomz.retrohandhelds.client.render.HandheldArmPose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Players hold a handheld with both hands. Fabric can't add an arm pose, so this overrides the arms
 * after vanilla posed them, in the cases where a two-handed pose would win.
 */
@Mixin(HumanoidModel.class)
abstract class HumanoidModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/HumanoidModel;setupAttackAnimation(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V"))
    private void retrohandhelds$holdHandheld(HumanoidRenderState state, CallbackInfo ci) {
        if (!(state instanceof AvatarRenderState) || state.isUsingItem) {
            return;
        }
        Item handheld = RetroRegistries.HANDHELD.get();
        boolean rightHanded = state.mainArm == HumanoidArm.RIGHT;
        HumanoidModel.ArmPose mainPose = rightHanded ? state.rightArmPose : state.leftArmPose;
        ItemStack offhand = rightHanded ? state.leftHandItemStack : state.rightHandItemStack;
        if (state.getMainHandItemStack().is(handheld) || offhand.is(handheld) && !mainPose.isTwoHanded()) {
            HandheldArmPose.apply((HumanoidModel<?>) (Object) this);
        }
    }
}
