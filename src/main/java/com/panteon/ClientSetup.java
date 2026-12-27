package com.panteon;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Panteon.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        for (God god : God.values()) {
            if (god == God.KUKULKAN) {
                event.registerEntityRenderer(Panteon.BOSSES.get(god).get(), SerpentRenderer::new);
            } else {
                event.registerEntityRenderer(Panteon.BOSSES.get(god).get(), ctx -> new GodRenderer(ctx, god));
            }
        }
    }

    private static ResourceLocation texture(God god) {
        return new ResourceLocation(Panteon.MODID, "textures/entity/" + god.id + ".png");
    }

    private static class GodRenderer extends HumanoidMobRenderer<GodBoss, HumanoidModel<GodBoss>> {
        private final ResourceLocation texture;

        GodRenderer(EntityRendererProvider.Context ctx, God god) {
            super(ctx, new HumanoidModel<>((switch (god) {
                case TLALOC -> GodModels.tlaloc();
                case HUITZILOPOCHTLI -> GodModels.huitzilopochtli();
                default -> GodModels.ahpuch();
            }).bakeRoot()), 0.8F);
            this.texture = texture(god);
        }

        @Override
        protected void scale(GodBoss boss, PoseStack pose, float partialTick) {
            pose.scale(1.5F, 1.5F, 1.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(GodBoss boss) {
            return texture;
        }
    }

    private static class SerpentRenderer extends MobRenderer<GodBoss, SerpentModel> {
        private static final ResourceLocation TEXTURE = texture(God.KUKULKAN);

        SerpentRenderer(EntityRendererProvider.Context ctx) {
            super(ctx, new SerpentModel(GodModels.kukulkan().bakeRoot()), 1.2F);
        }

        @Override
        protected void scale(GodBoss boss, PoseStack pose, float partialTick) {
            pose.scale(1.5F, 1.5F, 1.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(GodBoss boss) {
            return TEXTURE;
        }
    }
}
