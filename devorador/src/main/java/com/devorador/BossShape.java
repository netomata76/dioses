package com.devorador;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Generado: forma del jefe. */
public final class BossShape {
    private BossShape() {}

    static LayerDefinition create() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(-1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(104, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_horn_r = p_head.addOrReplaceChild("horn_r", CubeListBuilder.create()
                .texOffs(76, 31).addBox(-4.0F, -2.0F, -1.0F, 4.0F, 3.0F, 3.0F)
                .texOffs(0, 31).addBox(-4.0F, -9.0F, -1.0F, 2.0F, 7.0F, 2.0F)
                .texOffs(48, 40).addBox(-3.0F, -13.0F, -1.0F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-4.0F, -7.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_horn_l = p_head.addOrReplaceChild("horn_l", CubeListBuilder.create()
                .texOffs(90, 31).addBox(0.0F, -2.0F, -1.0F, 4.0F, 3.0F, 3.0F)
                .texOffs(8, 31).addBox(2.0F, -9.0F, -1.0F, 2.0F, 7.0F, 2.0F)
                .texOffs(52, 40).addBox(2.0F, -13.0F, -1.0F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(4.0F, -7.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_crown = p_head.addOrReplaceChild("crown", CubeListBuilder.create()
                .texOffs(68, 31).addBox(-1.0F, -6.0F, -4.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_pauldron_r = p_body.addOrReplaceChild("pauldron_r", CubeListBuilder.create()
                .texOffs(76, 16).addBox(-4.0F, -3.0F, -3.0F, 6.0F, 5.0F, 6.0F)
                .texOffs(104, 31).addBox(-3.0F, -7.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_pauldron_l = p_body.addOrReplaceChild("pauldron_l", CubeListBuilder.create()
                .texOffs(100, 16).addBox(-2.0F, -3.0F, -3.0F, 6.0F, 5.0F, 6.0F)
                .texOffs(112, 31).addBox(1.0F, -7.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_wing_right = p_body.addOrReplaceChild("wing_right", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-18.0F, -10.0F, 0.0F, 18.0F, 14.0F, 1.0F)
                .texOffs(16, 31).addBox(-14.0F, 4.0F, 0.0F, 12.0F, 8.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, 2.0F, 2.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_wing_left = p_body.addOrReplaceChild("wing_left", CubeListBuilder.create()
                .texOffs(38, 16).addBox(0.0F, -10.0F, 0.0F, 18.0F, 14.0F, 1.0F)
                .texOffs(42, 31).addBox(2.0F, 4.0F, 0.0F, 12.0F, 8.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, 2.0F, 2.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_orbs = p_body.addOrReplaceChild("orbs", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-13.0F, -1.0F, -1.0F, 3.0F, 3.0F, 3.0F)
                .texOffs(12, 40).addBox(10.0F, -1.0F, -1.0F, 3.0F, 3.0F, 3.0F)
                .texOffs(24, 40).addBox(-1.0F, -1.0F, 11.0F, 3.0F, 3.0F, 3.0F)
                .texOffs(36, 40).addBox(-1.0F, -1.0F, -14.0F, 3.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
