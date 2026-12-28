package com.devorador;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Devorador.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Devorador.BOSS.get(), BossRenderer::new);
        for (Minion.Kind kind : Minion.Kind.values()) {
            event.registerEntityRenderer(Devorador.MINIONS.get(kind).get(), ctx -> new MinionRenderer(ctx, kind));
        }
    }

    /** Capa que brilla en la oscuridad (ojos, runas y nucleos). */
    private static class Glow<T extends LivingEntity, M extends EntityModel<T>> extends EyesLayer<T, M> {
        private final RenderType type;

        Glow(RenderLayerParent<T, M> parent, String name) {
            super(parent);
            type = RenderType.eyes(new ResourceLocation(Devorador.MODID, "textures/entity/" + name + "_brillo.png"));
        }

        @Override
        public RenderType renderType() {
            return type;
        }
    }

    private static class MinionRenderer extends HumanoidMobRenderer<Minion, HumanoidModel<Minion>> {
        private final ResourceLocation texture;
        private final float size;

        MinionRenderer(EntityRendererProvider.Context ctx, Minion.Kind kind) {
            super(ctx, new HumanoidModel<>(MinionShapes.create(kind).bakeRoot()), kind.width * 0.6F);
            texture = new ResourceLocation(Devorador.MODID, "textures/entity/" + kind.id + ".png");
            size = kind == Minion.Kind.GUARDIAN ? 1.45F : kind == Minion.Kind.ACECHADOR ? 1.15F : 1.0F;
            addLayer(new Glow<>(this, kind.id));
        }

        @Override
        protected void scale(Minion minion, PoseStack pose, float partialTick) {
            pose.scale(size, size, size);
        }

        @Override
        public ResourceLocation getTextureLocation(Minion minion) {
            return texture;
        }
    }

    /** Humanoide con alas que aletean y esferas que giran a su alrededor. */
    private static class BossModel extends HumanoidModel<Boss> {
        private final ModelPart wingRight, wingLeft, orbs;

        BossModel(ModelPart root) {
            super(root);
            wingRight = body.getChild("wing_right");
            wingLeft = body.getChild("wing_left");
            orbs = body.getChild("orbs");
        }

        @Override
        public void setupAnim(Boss boss, float swing, float amount, float age, float yaw, float pitch) {
            super.setupAnim(boss, swing, amount, age, yaw, pitch);
            float flap = Mth.sin(age * 0.12F) * 0.35F;
            wingRight.yRot = 0.35F + flap;
            wingLeft.yRot = -0.35F - flap;
            orbs.yRot = age * 0.08F;
        }
    }

    private static class BossRenderer extends HumanoidMobRenderer<Boss, BossModel> {
        private static final ResourceLocation TEXTURE =
                new ResourceLocation(Devorador.MODID, "textures/entity/devorador.png");

        BossRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new BossModel(BossShape.create().bakeRoot()), 2.8F);
            addLayer(new Glow<>(this, "devorador"));
        }

        @Override
        protected void scale(Boss boss, PoseStack pose, float partialTick) {
            pose.scale(3.5F, 3.5F, 3.5F);
        }

        @Override
        protected void setupRotations(Boss boss, PoseStack pose, float age, float yaw, float partialTick) {
            super.setupRotations(boss, pose, age, yaw, partialTick);
            if (boss.deathTime <= 0) return;
            float p = Math.min(1.0F, (boss.deathTime + partialTick) / Boss.DEATH_TICKS);
            pose.translate(Mth.sin(age * 3.0F) * 0.1F * p, p * 4.0F, 0.0F);
            pose.mulPose(Axis.YP.rotationDegrees(p * p * 1440.0F));
            float s = p < 0.8F ? 1.0F : 1.0F - (p - 0.8F) * 4.5F;
            pose.scale(s, s, s);
        }

        @Override
        protected float getFlipDegrees(Boss boss) {
            return 0.0F;
        }

        @Override
        public ResourceLocation getTextureLocation(Boss boss) {
            return TEXTURE;
        }
    }
}
