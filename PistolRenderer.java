package com.example.pixelpistol.client;

import com.example.pixelpistol.PistolItem;
import com.example.pixelpistol.PixelPistol;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class PistolRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(PixelPistol.MODID, "textures/entity/pistol.png");

    private final ModelPart root = PistolModel.create().bakeRoot();

    public PistolRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                             MultiBufferSource buffers, int light, int overlay) {
        ModelPart slide = root.getChild("slide");
        ModelPart magazine = root.getChild("magazine");
        ModelPart trigger = root.getChild("trigger");
        slide.resetPose();
        magazine.resetPose();
        trigger.resetPose();

        float partial = Minecraft.getInstance().getFrameTime();
        boolean firstPerson = context.firstPerson();
        boolean inHand = firstPerson
                || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;

        // выстрел: затвор назад, спуск нажат
        float kick = firstPerson ? ClientState.kick(partial) : 0;
        slide.z += kick * 3.0F;
        trigger.xRot -= kick * 0.5F;
        // пустой магазин: затвор остаётся в заднем положении
        boolean empty = stack.hasTag() && stack.getTag().contains("Ammo")
                && PistolItem.getAmmo(stack) == 0;
        if (empty && PistolItem.getReload(stack) == 0) slide.z = 3.0F;

        int reload = PistolItem.getReload(stack);
        if (inHand && reload > 0) {
            float p = 1.0F - Math.max(reload - partial, 0) / PistolItem.RELOAD_TICKS;
            // магазин выпадает и вставляется обратно
            float out = ClientState.ramp(p, 0.08F, 0.28F) - ClientState.ramp(p, 0.45F, 0.62F);
            magazine.y -= out * 9.0F * 0.98F;
            magazine.z += out * 9.0F * 0.21F;
            magazine.visible = p < 0.29F || p > 0.44F;
            // передёргивание затвора
            float rack = ClientState.ramp(p, 0.72F, 0.80F) - ClientState.ramp(p, 0.84F, 0.90F);
            slide.z = empty && p < 0.84F ? 3.0F : rack * 3.5F;
        } else {
            magazine.visible = true;
        }

        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        VertexConsumer consumer = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        root.render(pose, consumer, light, overlay);
        pose.popPose();
    }
}
