package com.momosoftworks.coldsweat.mixin_api;

import net.minecraft.client.model.HumanoidModel;
import org.jetbrains.annotations.Nullable;

/**
 * Gives armor models access to the model of the entity they are rendered on, so their
 * limbs can follow the animated (modded) player/humanoid model instead of raw vanilla math.
 */
public interface ArmorRenderStateAccess
{
    void coldsweat$setArmorParentModel(@Nullable HumanoidModel<?> model);

    @Nullable
    HumanoidModel<?> coldsweat$getArmorParentModel();
}
