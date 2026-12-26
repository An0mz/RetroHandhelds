package dev.anomz.retrohandhelds.neoforge;

import dev.anomz.retrohandhelds.client.render.HandheldArmPose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Adds {@link HandheldArmPose} as an arm pose of the handheld item. */
public final class NeoForgeArmPose {
    private static final IArmPoseTransformer TRANSFORM = (model, entity, arm) -> HandheldArmPose.apply(model);

    /** Constructor arguments of the RETROHANDHELDS_HANDHELD arm pose (META-INF/enumextensions.json). */
    public static final EnumProxy<HumanoidModel.ArmPose> POSE = new EnumProxy<>(HumanoidModel.ArmPose.class, true, true, TRANSFORM);

    static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
            return POSE.getValue();
        }
    };

    private NeoForgeArmPose() {
    }
}
