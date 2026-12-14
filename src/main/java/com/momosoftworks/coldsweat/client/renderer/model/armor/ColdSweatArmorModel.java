package com.momosoftworks.coldsweat.client.renderer.model.armor;

import com.momosoftworks.coldsweat.mixin_api.ArmorRenderStateAccess;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

/**
 * Base class for the mod's armor models.
 * <p>
 * Armor is rendered from a deferred submit with the entity render state, so a plain
 * {@code HumanoidModel.setupAnim} would only replay vanilla walk math. The entity model
 * (player model) can be animated by other mods (animation smoothing etc.), so the armor
 * has to follow <b>its</b> pose, otherwise sleeves/leggings move at their own speed.
 * We copy the pose of the entity model that is stored in the render state every frame.
 */
public abstract class ColdSweatArmorModel extends HumanoidModel<HumanoidRenderState>
{
    protected ColdSweatArmorModel(ModelPart root)
    {   super(root);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void setupAnim(HumanoidRenderState state)
    {
        super.setupAnim(state);

        HumanoidModel<HumanoidRenderState> parent =
                (HumanoidModel<HumanoidRenderState>) ((ArmorRenderStateAccess) state).coldsweat$getArmorParentModel();
        if (parent == null || parent == this)
        {   return;
        }

        // Make sure the entity model pose is up to date even if its own render comes later in the frame
        parent.setupAnim(state);

        copyPose(parent.head, this.head);
        copyPose(parent.hat, this.hat);
        copyPose(parent.body, this.body);
        copyPose(parent.rightArm, this.rightArm);
        copyPose(parent.leftArm, this.leftArm);
        copyPose(parent.rightLeg, this.rightLeg);
        copyPose(parent.leftLeg, this.leftLeg);
    }

    private static void copyPose(ModelPart source, ModelPart target)
    {
        target.loadPose(source.storePose());
    }
}
