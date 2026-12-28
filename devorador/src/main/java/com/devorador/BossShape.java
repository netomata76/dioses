package com.devorador;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Generado. */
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
                .texOffs(72, 42).addBox(-4.0F, -2.0F, -1.0F, 4.0F, 3.0F, 3.0F)
                .texOffs(70, 31).addBox(-4.0F, -9.0F, -1.0F, 2.0F, 7.0F, 2.0F)
                .texOffs(64, 51).addBox(-3.0F, -13.0F, -1.0F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-4.0F, -7.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_horn_l = p_head.addOrReplaceChild("horn_l", CubeListBuilder.create()
                .texOffs(86, 42).addBox(0.0F, -2.0F, -1.0F, 4.0F, 3.0F, 3.0F)
                .texOffs(78, 31).addBox(2.0F, -9.0F, -1.0F, 2.0F, 7.0F, 2.0F)
                .texOffs(68, 51).addBox(2.0F, -13.0F, -1.0F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(4.0F, -7.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_crown = p_head.addOrReplaceChild("crown", CubeListBuilder.create()
                .texOffs(26, 42).addBox(-1.0F, -6.0F, -4.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_pauldron_r = p_body.addOrReplaceChild("pauldron_r", CubeListBuilder.create()
                .texOffs(0, 31).addBox(-4.0F, -3.0F, -3.0F, 6.0F, 5.0F, 6.0F)
                .texOffs(100, 42).addBox(-3.0F, -7.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_pauldron_l = p_body.addOrReplaceChild("pauldron_l", CubeListBuilder.create()
                .texOffs(24, 31).addBox(-2.0F, -3.0F, -3.0F, 6.0F, 5.0F, 6.0F)
                .texOffs(108, 42).addBox(1.0F, -7.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_wing_right = p_body.addOrReplaceChild("wing_right", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-18.0F, -10.0F, 0.0F, 18.0F, 14.0F, 1.0F)
                .texOffs(86, 31).addBox(-14.0F, 4.0F, 0.0F, 12.0F, 8.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, 2.0F, 2.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_wing_left = p_body.addOrReplaceChild("wing_left", CubeListBuilder.create()
                .texOffs(38, 16).addBox(0.0F, -10.0F, 0.0F, 18.0F, 14.0F, 1.0F)
                .texOffs(0, 42).addBox(2.0F, 4.0F, 0.0F, 12.0F, 8.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, 2.0F, 2.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_orbs = p_body.addOrReplaceChild("orbs", CubeListBuilder.create()
                .texOffs(116, 42).addBox(-13.0F, -1.0F, -1.0F, 3.0F, 3.0F, 3.0F)
                .texOffs(0, 51).addBox(10.0F, -1.0F, -1.0F, 3.0F, 3.0F, 3.0F)
                .texOffs(12, 51).addBox(-1.0F, -1.0F, 11.0F, 3.0F, 3.0F, 3.0F)
                .texOffs(24, 51).addBox(-1.0F, -1.0F, -14.0F, 3.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_chest_core = p_body.addOrReplaceChild("chest_core", CubeListBuilder.create()
                .texOffs(36, 51).addBox(-2.0F, -2.0F, -1.5F, 4.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, -2.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_chest_frame = p_body.addOrReplaceChild("chest_frame", CubeListBuilder.create()
                .texOffs(0, 61).addBox(-3.5F, -3.5F, -0.6F, 7.0F, 1.0F, 1.0F)
                .texOffs(16, 61).addBox(-3.5F, 2.5F, -0.6F, 7.0F, 1.0F, 1.0F)
                .texOffs(48, 51).addBox(-3.5F, -2.5F, -0.6F, 1.0F, 5.0F, 1.0F)
                .texOffs(52, 51).addBox(2.5F, -2.5F, -0.6F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 5.0F, -2.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_robe = p_body.addOrReplaceChild("robe", CubeListBuilder.create()
                .texOffs(50, 42).addBox(-5.0F, 0.0F, -3.0F, 10.0F, 6.0F, 1.0F)
                .texOffs(48, 31).addBox(-5.0F, 0.0F, 2.0F, 10.0F, 10.0F, 1.0F)
                .texOffs(88, 16).addBox(-5.0F, 0.0F, -2.0F, 1.0F, 8.0F, 4.0F)
                .texOffs(98, 16).addBox(4.0F, 0.0F, -2.0F, 1.0F, 8.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_halo = p_head.addOrReplaceChild("halo", CubeListBuilder.create()
                .texOffs(84, 57).addBox(-9.0F, -9.0F, 0.0F, 18.0F, 2.0F, 1.0F)
                .texOffs(76, 16).addBox(-11.0F, -7.0F, 0.0F, 2.0F, 12.0F, 1.0F)
                .texOffs(82, 16).addBox(9.0F, -7.0F, 0.0F, 2.0F, 12.0F, 1.0F)
                .texOffs(72, 51).addBox(-2.0F, -13.0F, 0.0F, 4.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -9.0F, 6.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_bone_r = p_body.addOrReplaceChild("bone_r", CubeListBuilder.create()
                .texOffs(0, 57).addBox(-20.0F, -13.0F, -0.5F, 19.0F, 2.0F, 2.0F)
                .texOffs(34, 42).addBox(-22.0F, -17.0F, -0.5F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(-2.0F, 2.0F, 2.0F, 0.0F, 0.35F, 0.0F));
        PartDefinition p_bone_l = p_body.addOrReplaceChild("bone_l", CubeListBuilder.create()
                .texOffs(42, 57).addBox(1.0F, -13.0F, -0.5F, 19.0F, 2.0F, 2.0F)
                .texOffs(42, 42).addBox(20.0F, -17.0F, -0.5F, 2.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(2.0F, 2.0F, 2.0F, 0.0F, -0.35F, 0.0F));
        PartDefinition p_claws_r = p_right_arm.addOrReplaceChild("claws_r", CubeListBuilder.create()
                .texOffs(82, 51).addBox(-2.0F, 0.0F, -2.5F, 1.0F, 4.0F, 1.0F)
                .texOffs(56, 51).addBox(0.0F, 0.0F, -2.5F, 1.0F, 5.0F, 1.0F)
                .texOffs(86, 51).addBox(1.5F, 0.0F, -2.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-1.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_claws_l = p_left_arm.addOrReplaceChild("claws_l", CubeListBuilder.create()
                .texOffs(90, 51).addBox(-2.5F, 0.0F, -2.5F, 1.0F, 4.0F, 1.0F)
                .texOffs(60, 51).addBox(-1.0F, 0.0F, -2.5F, 1.0F, 5.0F, 1.0F)
                .texOffs(94, 51).addBox(1.0F, 0.0F, -2.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(1.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

}
