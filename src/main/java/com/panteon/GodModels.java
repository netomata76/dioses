package com.panteon;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Generado: formas de cada dios. */
public final class GodModels {
    private GodModels() {}

    static LayerDefinition tlaloc() {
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
        PartDefinition p_skirt = p_body.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(68, 16).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 8.0F, 1.0F)
                .texOffs(40, 16).addBox(-2.0F, 0.0F, 2.0F, 4.0F, 9.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_headband = p_head.addOrReplaceChild("headband", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 2.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_crown = p_head.addOrReplaceChild("crown", CubeListBuilder.create()
                .texOffs(78, 16).addBox(-7.0F, -8.0F, 0.0F, 14.0F, 8.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -9.0F, -1.0F, -0.15F, 0.0F, 0.0F));
        PartDefinition p_plumes = p_head.addOrReplaceChild("plumes", CubeListBuilder.create()
                .texOffs(50, 16).addBox(-4.0F, -13.0F, 0.0F, 8.0F, 9.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -9.0F, 1.0F, -0.3F, 0.0F, 0.0F));
        PartDefinition p_paper_fan = p_head.addOrReplaceChild("paper_fan", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-8.0F, -4.0F, 0.0F, 16.0F, 8.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 4.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_ear_r = p_head.addOrReplaceChild("ear_r", CubeListBuilder.create()
                .texOffs(52, 28).addBox(-2.0F, -1.5F, -1.5F, 2.0F, 3.0F, 3.0F)
                .texOffs(72, 28).addBox(-1.5F, 1.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-4.0F, -3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_ear_l = p_head.addOrReplaceChild("ear_l", CubeListBuilder.create()
                .texOffs(62, 28).addBox(0.0F, -1.5F, -1.5F, 2.0F, 3.0F, 3.0F)
                .texOffs(76, 28).addBox(0.5F, 1.5F, -0.5F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(4.0F, -3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_fang_r = p_head.addOrReplaceChild("fang_r", CubeListBuilder.create()
                .texOffs(88, 28).addBox(-0.5F, 0.0F, -0.7F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-2.5F, -1.0F, -4.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_fang_l = p_head.addOrReplaceChild("fang_l", CubeListBuilder.create()
                .texOffs(92, 28).addBox(-0.5F, 0.0F, -0.7F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(2.5F, -1.0F, -4.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_bolt = p_right_arm.addOrReplaceChild("bolt", CubeListBuilder.create()
                .texOffs(34, 28).addBox(-0.5F, -0.5F, -6.0F, 1.0F, 1.0F, 8.0F)
                .texOffs(80, 28).addBox(-0.5F, -3.5F, -7.0F, 1.0F, 4.0F, 1.0F)
                .texOffs(96, 28).addBox(-0.5F, -3.5F, -10.0F, 1.0F, 1.0F, 3.0F)
                .texOffs(84, 28).addBox(-0.5F, -7.0F, -11.0F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-1.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition huitzilopochtli() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(22, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(54, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(78, 0).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(94, 0).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(110, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(-1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_skirt = p_body.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(92, 36).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 8.0F, 1.0F)
                .texOffs(36, 36).addBox(-2.0F, 0.0F, 2.0F, 4.0F, 9.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_bird_head = p_head.addOrReplaceChild("bird_head", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-4.5F, -4.0F, -5.0F, 9.0F, 4.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_bird_eyes = p_head.addOrReplaceChild("bird_eyes", CubeListBuilder.create()
                .texOffs(118, 36).addBox(-5.0F, -3.0F, -3.0F, 1.0F, 2.0F, 2.0F)
                .texOffs(0, 49).addBox(4.0F, -3.0F, -3.0F, 1.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_beak = p_head.addOrReplaceChild("beak", CubeListBuilder.create()
                .texOffs(46, 36).addBox(-0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, -10.0F, -5.0F, 0.15F, 0.0F, 0.0F));
        PartDefinition p_crest = p_head.addOrReplaceChild("crest", CubeListBuilder.create()
                .texOffs(66, 36).addBox(-6.0F, -9.0F, 0.0F, 12.0F, 9.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -12.0F, 2.0F, -0.25F, 0.0F, 0.0F));
        PartDefinition p_back_banner = p_body.addOrReplaceChild("back_banner", CubeListBuilder.create()
                .texOffs(16, 20).addBox(-9.0F, -6.0F, 0.0F, 18.0F, 14.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, 2.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_shield = p_left_arm.addOrReplaceChild("shield", CubeListBuilder.create()
                .texOffs(0, 0).addBox(0.0F, -5.0F, -5.0F, 1.0F, 10.0F, 10.0F),
                PartPose.offsetAndRotation(3.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_shield_feathers = p_left_arm.addOrReplaceChild("shield_feathers", CubeListBuilder.create()
                .texOffs(84, 20).addBox(0.0F, 0.0F, -5.0F, 1.0F, 4.0F, 10.0F),
                PartPose.offsetAndRotation(3.0F, 11.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_xiuhcoatl = p_right_arm.addOrReplaceChild("xiuhcoatl", CubeListBuilder.create()
                .texOffs(54, 20).addBox(-1.0F, -1.0F, -10.0F, 2.0F, 2.0F, 13.0F)
                .texOffs(102, 36).addBox(-1.5F, -2.0F, -13.0F, 3.0F, 3.0F, 3.0F)
                .texOffs(114, 36).addBox(-0.5F, -6.0F, -13.0F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-1.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition kukulkan() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p_coil_back = root.addOrReplaceChild("coil_back", CubeListBuilder.create()
                .texOffs(0, 64).addBox(-10.0F, -3.0F, -3.0F, 20.0F, 6.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 21.0F, 7.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_coil_left = root.addOrReplaceChild("coil_left", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-3.0F, -3.0F, -6.0F, 6.0F, 6.0F, 11.0F),
                PartPose.offsetAndRotation(8.0F, 21.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_coil_right = root.addOrReplaceChild("coil_right", CubeListBuilder.create()
                .texOffs(0, 19).addBox(-3.0F, -3.0F, -6.0F, 6.0F, 6.0F, 11.0F),
                PartPose.offsetAndRotation(-8.0F, 21.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_coil_front = root.addOrReplaceChild("coil_front", CubeListBuilder.create()
                .texOffs(52, 64).addBox(-9.0F, -3.0F, -3.0F, 16.0F, 6.0F, 6.0F),
                PartPose.offsetAndRotation(2.0F, 21.0F, -7.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_tail = root.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(40, 50).addBox(-2.0F, -2.0F, -8.0F, 4.0F, 4.0F, 9.0F),
                PartPose.offsetAndRotation(-7.0F, 20.0F, -7.0F, -0.45F, 0.6F, 0.0F));
        PartDefinition p_rattle = root.addOrReplaceChild("rattle", CubeListBuilder.create()
                .texOffs(40, 76).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(-11.0F, 16.0F, -13.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_rattle_feathers = root.addOrReplaceChild("rattle_feathers", CubeListBuilder.create()
                .texOffs(96, 64).addBox(-4.0F, -8.0F, 0.0F, 8.0F, 8.0F, 1.0F),
                PartPose.offsetAndRotation(-12.0F, 14.0F, -15.0F, -0.3F, 0.6F, 0.0F));
        PartDefinition p_neck0 = root.addOrReplaceChild("neck0", CubeListBuilder.create()
                .texOffs(52, 19).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 7.0F, 7.0F)
                .texOffs(114, 64).addBox(-0.5F, -3.0F, 3.5F, 1.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 17.0F, 4.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_neck1 = root.addOrReplaceChild("neck1", CubeListBuilder.create()
                .texOffs(80, 19).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 7.0F, 7.0F)
                .texOffs(0, 76).addBox(-0.5F, -3.0F, 3.5F, 1.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 3.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_wing1 = p_neck1.addOrReplaceChild("wing1", CubeListBuilder.create()
                .texOffs(18, 85).addBox(-11.0F, -3.0F, 0.0F, 7.0F, 5.0F, 1.0F)
                .texOffs(34, 85).addBox(4.0F, -3.0F, 0.0F, 7.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_neck2 = root.addOrReplaceChild("neck2", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 7.0F, 7.0F)
                .texOffs(8, 76).addBox(-0.5F, -3.0F, 3.5F, 1.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 1.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_neck3 = root.addOrReplaceChild("neck3", CubeListBuilder.create()
                .texOffs(28, 36).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 7.0F, 7.0F)
                .texOffs(16, 76).addBox(-0.5F, -3.0F, 3.5F, 1.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 2.0F, -1.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_wing3 = p_neck3.addOrReplaceChild("wing3", CubeListBuilder.create()
                .texOffs(50, 85).addBox(-11.0F, -3.0F, 0.0F, 7.0F, 5.0F, 1.0F)
                .texOffs(66, 85).addBox(4.0F, -3.0F, 0.0F, 7.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_neck4 = root.addOrReplaceChild("neck4", CubeListBuilder.create()
                .texOffs(56, 36).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 7.0F, 7.0F)
                .texOffs(24, 76).addBox(-0.5F, -3.0F, 3.5F, 1.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, -2.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_neck5 = root.addOrReplaceChild("neck5", CubeListBuilder.create()
                .texOffs(84, 36).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 7.0F, 7.0F)
                .texOffs(32, 76).addBox(-0.5F, -3.0F, 3.5F, 1.0F, 6.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, -2.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_wing5 = p_neck5.addOrReplaceChild("wing5", CubeListBuilder.create()
                .texOffs(82, 85).addBox(-11.0F, -3.0F, 0.0F, 7.0F, 5.0F, 1.0F)
                .texOffs(98, 85).addBox(4.0F, -3.0F, 0.0F, 7.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.0F, -6.0F, -9.0F, 10.0F, 6.0F, 13.0F),
                PartPose.offsetAndRotation(0.0F, -13.0F, -3.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_snout = p_head.addOrReplaceChild("snout", CubeListBuilder.create()
                .texOffs(74, 76).addBox(-4.0F, -2.0F, -4.0F, 8.0F, 3.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, -9.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(0, 50).addBox(-4.0F, 0.0F, -11.0F, 8.0F, 2.0F, 12.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, 0.38F, 0.0F, 0.0F));
        PartDefinition p_fangs = p_head.addOrReplaceChild("fangs", CubeListBuilder.create()
                .texOffs(114, 85).addBox(-3.5F, -1.0F, -1.0F, 1.0F, 4.0F, 1.0F)
                .texOffs(118, 85).addBox(2.5F, -1.0F, -1.0F, 1.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_tongue = p_jaw.addOrReplaceChild("tongue", CubeListBuilder.create()
                .texOffs(56, 76).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 1.0F, 7.0F)
                .texOffs(0, 92).addBox(-2.0F, -1.0F, -8.0F, 1.0F, 1.0F, 3.0F)
                .texOffs(8, 92).addBox(1.0F, -1.0F, -8.0F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -9.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_brow = p_head.addOrReplaceChild("brow", CubeListBuilder.create()
                .texOffs(98, 76).addBox(-6.0F, -2.0F, -1.0F, 4.0F, 2.0F, 5.0F)
                .texOffs(0, 85).addBox(2.0F, -2.0F, -1.0F, 4.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, -5.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_mane = p_head.addOrReplaceChild("mane", CubeListBuilder.create()
                .texOffs(46, 0).addBox(-11.0F, -11.0F, 0.0F, 22.0F, 17.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 4.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_mane_inner = p_head.addOrReplaceChild("mane_inner", CubeListBuilder.create()
                .texOffs(66, 50).addBox(-8.0F, -8.0F, 0.0F, 16.0F, 12.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 3.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_plume = p_head.addOrReplaceChild("plume", CubeListBuilder.create()
                .texOffs(34, 19).addBox(-0.5F, -9.0F, -1.0F, 1.0F, 9.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 2.0F, -0.3F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    static LayerDefinition ahpuch() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(4, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(60, 0).addBox(-1.5F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(68, 0).addBox(-0.5F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(76, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(-1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(84, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_skirt = p_body.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(66, 27).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 8.0F, 1.0F)
                .texOffs(56, 27).addBox(-2.0F, 0.0F, 2.0F, 4.0F, 9.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_owl_crest = p_head.addOrReplaceChild("owl_crest", CubeListBuilder.create()
                .texOffs(76, 27).addBox(-6.0F, -7.0F, 0.0F, 12.0F, 7.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 1.0F, -0.2F, 0.0F, 0.0F));
        PartDefinition p_hair = p_head.addOrReplaceChild("hair", CubeListBuilder.create()
                .texOffs(92, 0).addBox(-5.0F, -1.0F, 0.0F, 10.0F, 11.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 4.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_headband = p_head.addOrReplaceChild("headband", CubeListBuilder.create()
                .texOffs(0, 27).addBox(-4.5F, -8.5F, -4.5F, 9.0F, 2.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_bells_head = p_head.addOrReplaceChild("bells_head", CubeListBuilder.create()
                .texOffs(34, 38).addBox(-4.0F, 0.0F, -0.5F, 2.0F, 2.0F, 1.0F)
                .texOffs(40, 38).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F)
                .texOffs(46, 38).addBox(2.0F, 0.0F, -0.5F, 2.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -9.0F, -4.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_eye_collar = p_body.addOrReplaceChild("eye_collar", CubeListBuilder.create()
                .texOffs(52, 38).addBox(-5.0F, 0.0F, -0.5F, 2.0F, 2.0F, 1.0F)
                .texOffs(58, 38).addBox(-2.5F, 1.5F, -0.5F, 2.0F, 2.0F, 1.0F)
                .texOffs(64, 38).addBox(0.5F, 1.5F, -0.5F, 2.0F, 2.0F, 1.0F)
                .texOffs(70, 38).addBox(3.0F, 0.0F, -0.5F, 2.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, -2.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_pelvis = p_body.addOrReplaceChild("pelvis", CubeListBuilder.create()
                .texOffs(0, 38).addBox(-4.5F, 0.0F, -2.5F, 9.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition p_scythe = p_right_arm.addOrReplaceChild("scythe", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.5F, -18.0F, -2.0F, 1.0F, 26.0F, 1.0F)
                .texOffs(36, 27).addBox(-0.5F, -18.0F, -11.0F, 1.0F, 2.0F, 9.0F)
                .texOffs(28, 38).addBox(-0.5F, -16.0F, -11.0F, 1.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

}
