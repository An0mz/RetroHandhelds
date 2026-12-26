package dev.anomz.retrohandhelds.client.render;

import net.minecraft.client.model.HumanoidModel;

/**
 * Players seen from outside hold a handheld in front of their chest with both hands, like the
 * first-person view. The item's thirdperson display transform (models/item/handheld.json) is solved
 * for these arm angles, so change both together.
 */
public final class HandheldArmPose {
    /** Arms raised forward (negative is up). */
    private static final float ARM_PITCH = -0.9f;
    /** Arms turned in so the hands meet in the middle. */
    private static final float ARM_YAW = 0.5f;

    private HandheldArmPose() {
    }

    public static void apply(HumanoidModel<?> model) {
        model.rightArm.xRot = ARM_PITCH;
        model.rightArm.yRot = -ARM_YAW;
        model.rightArm.zRot = 0;
        model.leftArm.xRot = ARM_PITCH;
        model.leftArm.yRot = ARM_YAW;
        model.leftArm.zRot = 0;
    }
}
