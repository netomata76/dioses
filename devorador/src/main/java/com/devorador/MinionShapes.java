package com.devorador;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Generado. */
public final class MinionShapes {
    private MinionShapes() {}

    static LayerDefinition create(Minion.Kind kind) {
        return switch (kind) {
            case ACOLITO -> acolito();
            case GUARDIAN -> guardian();
            case ACECHADOR -> acechador();
        };
    }

    static LayerDefinition acolito() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(76, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-1.5F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(8, 27).addBox(-0.5F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(16, 27).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(-1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(24, 27).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_hood = p_head.addOrReplaceChild("hood", CubeListBuilder.create()
                .texOffs(32, 27).addBox(-5.0F, -10.0F, -4.0F, 10.0F, 2.0F, 9.0F)
                .texOffs(4, 0).addBox(-5.0F, -8.0F, -4.0F, 1.0F, 9.0F, 9.0F)
                .texOffs(24, 0).addBox(4.0F, -8.0F, -4.0F, 1.0F, 9.0F, 9.0F)
                .texOffs(70, 27).addBox(-4.0F, -8.0F, 4.0F, 8.0F, 9.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_skirt = p_body.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-4.5F, 0.0F, -2.5F, 9.0F, 11.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_staff = p_right_arm.addOrReplaceChild("staff", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5F, -16.0F, -4.0F, 1.0F, 26.0F, 1.0F)
                .texOffs(88, 27).addBox(-2.0F, -20.0F, -5.5F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition guardian() {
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
        PartDefinition p_shoulder_r = p_body.addOrReplaceChild("shoulder_r", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-6.0F, -4.0F, -4.0F, 8.0F, 7.0F, 8.0F)
                .texOffs(40, 31).addBox(-4.0F, -9.0F, -1.0F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_shoulder_l = p_body.addOrReplaceChild("shoulder_l", CubeListBuilder.create()
                .texOffs(32, 16).addBox(-2.0F, -4.0F, -4.0F, 8.0F, 7.0F, 8.0F)
                .texOffs(52, 31).addBox(1.0F, -9.0F, -1.0F, 3.0F, 5.0F, 3.0F),
                PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_fist_r = p_right_arm.addOrReplaceChild("fist_r", CubeListBuilder.create()
                .texOffs(64, 16).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 7.0F, 7.0F),
                PartPose.offsetAndRotation(-1.0F, 7.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_fist_l = p_left_arm.addOrReplaceChild("fist_l", CubeListBuilder.create()
                .texOffs(92, 16).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 7.0F, 7.0F),
                PartPose.offsetAndRotation(1.0F, 7.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_helm = p_head.addOrReplaceChild("helm", CubeListBuilder.create()
                .texOffs(0, 31).addBox(-5.0F, -2.0F, -5.0F, 10.0F, 3.0F, 10.0F)
                .texOffs(64, 31).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition acechador() {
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
                .texOffs(56, 0).addBox(-1.5F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(64, 0).addBox(-0.5F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(-1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 2.0F, 5.0F)
                .texOffs(36, 16).addBox(-3.0F, -1.0F, -2.0F, 1.0F, 1.0F, 1.0F)
                .texOffs(40, 16).addBox(2.0F, -1.0F, -2.0F, 1.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_ears = p_head.addOrReplaceChild("ears", CubeListBuilder.create()
                .texOffs(122, 0).addBox(-5.0F, -5.0F, 0.0F, 2.0F, 6.0F, 1.0F)
                .texOffs(0, 16).addBox(3.0F, -5.0F, 0.0F, 2.0F, 6.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_spines = p_body.addOrReplaceChild("spines", CubeListBuilder.create()
                .texOffs(6, 16).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 2.0F, 5.0F)
                .texOffs(18, 16).addBox(-0.5F, 4.0F, 0.0F, 1.0F, 2.0F, 4.0F)
                .texOffs(28, 16).addBox(-0.5F, 8.0F, 0.0F, 1.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, 2.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_blade_r = p_right_arm.addOrReplaceChild("blade_r", CubeListBuilder.create()
                .texOffs(88, 0).addBox(-0.5F, 0.0F, -2.0F, 1.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_blade_l = p_left_arm.addOrReplaceChild("blade_l", CubeListBuilder.create()
                .texOffs(94, 0).addBox(-0.5F, 0.0F, -2.0F, 1.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

}
