package com.duende;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = Duende.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Duende.GOBLIN.get(), GoblinRenderer::new);
        event.registerEntityRenderer(Duende.WARRIOR.get(), WarriorRenderer::new);
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        // permite que el escudo cambie de postura al bloquear
        event.enqueueWork(() -> ItemProperties.register(Duende.SHIELD.get(), new ResourceLocation("blocking"),
                (stack, level, user, seed) -> user != null && user.isUsingItem() && user.getUseItem() == stack ? 1.0F : 0.0F));
    }

    private static class GoblinRenderer extends HumanoidMobRenderer<Goblin, HumanoidModel<Goblin>> {
        private static final ResourceLocation TEXTURE = Duende.id("textures/entity/duende.png");

        GoblinRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new HumanoidModel<>(Shapes.duende().bakeRoot()), 0.4F);
        }

        @Override
        public ResourceLocation getTextureLocation(Goblin goblin) {
            return TEXTURE;
        }
    }

    private static class WarriorModel extends HumanoidModel<Warrior> {
        WarriorModel(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(Warrior warrior, float swing, float amount, float age, float yaw, float pitch) {
            super.setupAnim(warrior, swing, amount, age, yaw, pitch);
            if (warrior.isGuarding()) { // escudo en alto, delante del cuerpo
                leftArm.xRot = -1.0F;
                leftArm.yRot = 0.5F;
                leftArm.zRot = 0.0F;
            }
        }
    }

    private static class WarriorRenderer extends HumanoidMobRenderer<Warrior, WarriorModel> {
        private static final ResourceLocation TEXTURE = Duende.id("textures/entity/guerrero_negro.png");
        private static final RenderType GLOW = RenderType.eyes(Duende.id("textures/entity/guerrero_negro_brillo.png"));

        WarriorRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new WarriorModel(Shapes.guerrero().bakeRoot()), 2.0F);
            addLayer(new EyesLayer<Warrior, WarriorModel>(this) {
                @Override
                public RenderType renderType() {
                    return GLOW;
                }
            });
        }

        @Override
        protected void scale(Warrior warrior, PoseStack pose, float partialTick) {
            pose.scale(3.0F, 3.0F, 3.0F);
        }

        @Override
        public ResourceLocation getTextureLocation(Warrior warrior) {
            return TEXTURE;
        }
    }
}
