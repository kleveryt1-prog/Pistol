package com.example.pixelpistol.client;

import com.example.pixelpistol.PistolItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public class PistolClientExtensions implements IClientItemExtensions {
    private PistolRenderer renderer;

    @Override
    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        if (renderer == null) renderer = new PistolRenderer();
        return renderer;
    }

    /** Положение пистолета от первого лица: прицел, отдача, перезарядка, доставание. */
    @Override
    public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm,
                                           ItemStack stack, float partial, float equip, float swing) {
        float side = arm == HumanoidArm.RIGHT ? 1 : -1;
        float aim = ClientState.aim(partial);
        float kick = ClientState.kick(partial);

        pose.translate(side * Mth.lerp(aim, 0.34F, 0.0F),
                Mth.lerp(aim, -0.30F, -0.195F) - equip * 0.6F,
                Mth.lerp(aim, -0.70F, -0.58F) + kick * 0.10F);
        pose.mulPose(Axis.XP.rotationDegrees(kick * Mth.lerp(aim, 14.0F, 6.0F)));
        pose.mulPose(Axis.XP.rotationDegrees(-equip * 45.0F));

        int reload = PistolItem.getReload(stack);
        if (reload > 0) {
            float p = 1.0F - Math.max(reload - partial, 0) / PistolItem.RELOAD_TICKS;
            float tilt = ClientState.ramp(p, 0.0F, 0.15F) - ClientState.ramp(p, 0.85F, 1.0F);
            float bump = ClientState.ramp(p, 0.58F, 0.62F) - ClientState.ramp(p, 0.62F, 0.70F);
            pose.translate(-side * tilt * 0.12F, tilt * 0.10F + bump * 0.04F, 0);
            pose.mulPose(Axis.XP.rotationDegrees(tilt * 20.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(side * tilt * 35.0F));
        }
        pose.scale(0.6F, 0.6F, 0.6F);
        return true;
    }

    @Override
    public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
        return HumanoidModel.ArmPose.BOW_AND_ARROW;
    }
}
