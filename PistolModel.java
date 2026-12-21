package com.example.pixelpistol.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Геометрия пистолета. Ось Y вверх, дуло смотрит в -Z. */
public final class PistolModel {
    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1F, 0F, -11F, 2F, 1.5F, 15.6F)
                .texOffs(37, 0).addBox(-0.5F, 2.2F, -12F, 1F, 1.2F, 11.5F)
                .texOffs(63, 0).addBox(-0.25F, -2.4F, -3.4F, 0.5F, 0.4F, 4.8F)
                .texOffs(75, 0).addBox(-0.25F, -2F, -3.4F, 0.5F, 2F, 0.4F)
                .texOffs(78, 0).addBox(-1.05F, 0F, -4F, 2.1F, 1.2F, 5F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("slide", CubeListBuilder.create()
                .texOffs(94, 0).addBox(-1.15F, 1.5F, -11F, 2.3F, 3F, 8F)
                .texOffs(116, 0).addBox(-1.15F, 1.5F, -3F, 1.7F, 2.4F, 2.5F)
                .texOffs(0, 19).addBox(-1.15F, 1.5F, -0.5F, 2.3F, 3F, 5.5F)
                .texOffs(17, 19).addBox(-0.3F, 4.5F, -10.5F, 0.6F, 0.7F, 1F)
                .texOffs(22, 19).addBox(-0.9F, 4.5F, 3.8F, 0.55F, 0.6F, 0.8F)
                .texOffs(26, 19).addBox(0.35F, 4.5F, 3.8F, 0.55F, 0.6F, 0.8F),
                PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        root.addOrReplaceChild("grip", CubeListBuilder.create()
                .texOffs(30, 19).addBox(-0.95F, -7F, -1.7F, 1.9F, 7F, 3.4F)
                .texOffs(42, 19).addBox(-1.15F, -1.8F, -1.3F, 2.3F, 0.9F, 1F),
                PartPose.offsetAndRotation(0F, 0.3F, 2.6F, -0.21F, 0F, 0F));
        root.addOrReplaceChild("magazine", CubeListBuilder.create()
                .texOffs(50, 19).addBox(-0.6F, -6.9F, -1.1F, 1.2F, 6.7F, 2.2F)
                .texOffs(58, 19).addBox(-1.05F, -7.6F, -1.85F, 2.1F, 0.6F, 3.7F),
                PartPose.offsetAndRotation(0F, 0.3F, 2.6F, -0.21F, 0F, 0F));
        root.addOrReplaceChild("trigger", CubeListBuilder.create()
                .texOffs(71, 19).addBox(-0.25F, -1.5F, -0.25F, 0.5F, 1.5F, 0.6F),
                PartPose.offsetAndRotation(0F, 0F, -0.8F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
