package dev.anomz.retrohandhelds.fabric.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.anomz.retrohandhelds.RetroRegistries;
import dev.anomz.retrohandhelds.client.render.HandheldArmPose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

/**
 * Players hold a handheld with both hands. Fabric can't add an arm pose, so this overrides the arms
 * after vanilla posed them, in the cases where a two-handed pose would win.
 */
@Mixin(HumanoidModel.class)
abstract class HumanoidModelMixin {
    @Shadow
    public HumanoidModel.ArmPose leftArmPose;
    @Shadow
    public HumanoidModel.ArmPose rightArmPose;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/HumanoidModel;setupAttackAnimation(Lnet/minecraft/world/entity/LivingEntity;F)V"))
    private void retrohandhelds$holdHandheld(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!(entity instanceof Player player) || player.isUsingItem()) {
            return;
        }
        Item handheld = RetroRegistries.HANDHELD.get();
        HumanoidModel.ArmPose mainPose = player.getMainArm() == HumanoidArm.RIGHT ? rightArmPose : leftArmPose;
        if (player.getMainHandItem().is(handheld) || player.getOffhandItem().is(handheld) && !mainPose.isTwoHanded()) {
            HandheldArmPose.apply((HumanoidModel<?>) (Object) this);
        }
    }
}
