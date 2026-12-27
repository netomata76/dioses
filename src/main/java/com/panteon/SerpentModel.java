package com.panteon;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Kukulkan: serpiente emplumada que se ondula y abre las fauces. */
public class SerpentModel extends HierarchicalModel<GodBoss> {
    private final ModelPart root;

    public SerpentModel(ModelPart root) {
        this.root = root;
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(GodBoss boss, float limbSwing, float limbSwingAmount, float age,
                          float headYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);

        float speed = age * 0.1F + limbSwing * 0.4F;
        for (int i = 0; i < 6; i++) {
            root.getChild("neck" + i).x += Mth.sin(speed + i * 0.7F) * i * 0.5F;
        }

        ModelPart head = root.getChild("head");
        head.x += Mth.sin(speed + 6 * 0.7F) * 3.0F;
        head.yRot = headYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        head.getChild("jaw").xRot += Mth.sin(age * 0.15F) * 0.12F + attackTime;

        root.getChild("rattle").x += Mth.sin(age * 0.8F) * 0.6F;
    }
}
