package com.duende;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Generado: formas del duende y del guerrero. */
public final class Shapes {
    private Shapes() {}

    static LayerDefinition duende() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 8.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(74, 0).addBox(-2.0F, -1.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(-4.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(82, 0).addBox(0.0F, -1.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(4.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(68, 16).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F),
                PartPose.offsetAndRotation(-1.5F, 17.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(80, 16).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F),
                PartPose.offsetAndRotation(1.5F, 17.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_nose = p_head.addOrReplaceChild("nose", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-1.0F, -1.0F, -3.0F, 2.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, -4.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_ear_r = p_head.addOrReplaceChild("ear_r", CubeListBuilder.create()
                .texOffs(24, 27).addBox(-5.0F, -2.0F, 0.0F, 5.0F, 3.0F, 1.0F)
                .texOffs(36, 27).addBox(-7.0F, -4.0F, 0.0F, 3.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-4.0F, -4.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_ear_l = p_head.addOrReplaceChild("ear_l", CubeListBuilder.create()
                .texOffs(44, 27).addBox(0.0F, -2.0F, 0.0F, 5.0F, 3.0F, 1.0F)
                .texOffs(56, 27).addBox(4.0F, -4.0F, 0.0F, 3.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(4.0F, -4.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_beard = p_head.addOrReplaceChild("beard", CubeListBuilder.create()
                .texOffs(10, 27).addBox(-3.0F, -1.0F, -0.6F, 6.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_hat = p_head.addOrReplaceChild("hat", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-5.0F, -1.0F, -5.0F, 10.0F, 1.0F, 10.0F)
                .texOffs(40, 16).addBox(-3.5F, -5.0F, -3.5F, 7.0F, 4.0F, 7.0F)
                .texOffs(92, 16).addBox(-2.0F, -9.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_hat_tip = p_head.addOrReplaceChild("hat_tip", CubeListBuilder.create()
                .texOffs(108, 16).addBox(-1.0F, -4.0F, 0.0F, 2.0F, 5.0F, 2.0F)
                .texOffs(116, 16).addBox(-1.5F, -7.0F, 0.5F, 3.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -17.0F, 0.0F, -0.5F, 0.0F, 0.0F));
        PartDefinition p_bag = p_body.addOrReplaceChild("bag", CubeListBuilder.create()
                .texOffs(52, 0).addBox(-3.5F, -3.0F, -1.0F, 7.0F, 8.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, 3.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition guerrero() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 23).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(32, 23).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(56, 23).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(72, 23).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(88, 23).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(-1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(104, 23).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_horn_r = p_head.addOrReplaceChild("horn_r", CubeListBuilder.create()
                .texOffs(54, 53).addBox(-4.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F)
                .texOffs(70, 39).addBox(-5.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(66, 53).addBox(-4.0F, -9.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-4.0F, -6.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_horn_l = p_head.addOrReplaceChild("horn_l", CubeListBuilder.create()
                .texOffs(70, 53).addBox(0.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F)
                .texOffs(78, 39).addBox(3.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F)
                .texOffs(82, 53).addBox(3.0F, -9.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(4.0F, -6.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_crest = p_head.addOrReplaceChild("crest", CubeListBuilder.create()
                .texOffs(0, 39).addBox(-0.5F, -4.0F, -4.0F, 1.0F, 4.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_pauldron_r = p_body.addOrReplaceChild("pauldron_r", CubeListBuilder.create()
                .texOffs(22, 39).addBox(-4.0F, -3.0F, -3.0F, 6.0F, 5.0F, 6.0F)
                .texOffs(38, 53).addBox(-3.0F, -6.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_pauldron_l = p_body.addOrReplaceChild("pauldron_l", CubeListBuilder.create()
                .texOffs(46, 39).addBox(-2.0F, -3.0F, -3.0F, 6.0F, 5.0F, 6.0F)
                .texOffs(46, 53).addBox(1.0F, -6.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_belt = p_body.addOrReplaceChild("belt", CubeListBuilder.create()
                .texOffs(86, 39).addBox(-4.5F, 0.0F, -2.5F, 9.0F, 3.0F, 5.0F)
                .texOffs(0, 53).addBox(-3.0F, 3.0F, -3.0F, 6.0F, 6.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_cape = p_body.addOrReplaceChild("cape", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.0F, 0.0F, 0.0F, 14.0F, 22.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.14F, 0.0F, 0.0F));
        PartDefinition p_sword = p_right_arm.addOrReplaceChild("sword", CubeListBuilder.create()
                .texOffs(14, 53).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 5.0F)
                .texOffs(114, 39).addBox(-1.0F, -3.5F, -3.0F, 2.0F, 7.0F, 1.0F)
                .texOffs(30, 0).addBox(-0.5F, -1.5F, -20.0F, 1.0F, 3.0F, 17.0F)
                .texOffs(86, 53).addBox(-0.5F, -0.5F, -22.0F, 1.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-1.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_shield = p_left_arm.addOrReplaceChild("shield", CubeListBuilder.create()
                .texOffs(66, 0).addBox(-6.0F, -9.0F, -1.0F, 12.0F, 18.0F, 1.0F)
                .texOffs(92, 53).addBox(-7.0F, -10.0F, -1.2F, 14.0F, 1.0F, 1.0F)
                .texOffs(0, 60).addBox(-7.0F, 9.0F, -1.2F, 14.0F, 1.0F, 1.0F)
                .texOffs(92, 0).addBox(-7.0F, -9.0F, -1.2F, 1.0F, 18.0F, 1.0F)
                .texOffs(96, 0).addBox(6.0F, -9.0F, -1.2F, 1.0F, 18.0F, 1.0F)
                .texOffs(26, 53).addBox(-2.0F, -2.0F, -2.5F, 4.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(1.0F, 7.0F, -3.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

}
