package com.panteon;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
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

    private static void deathPose(GodBoss boss, PoseStack pose, float partialTick) {
        if (boss.deathTime <= 0) return;
        float t = boss.deathTime + partialTick;
        float p = Math.min(1.0F, t / GodBoss.DEATH_TICKS);
        switch (boss.getGod()) {
            case TLALOC -> { // se derrite en un charco que gira
                pose.mulPose(Axis.YP.rotationDegrees(p * p * 360.0F));
                pose.scale(1.0F + p * 0.6F, 1.0F - p * 0.92F, 1.0F + p * 0.6F);
            }
            case HUITZILOPOCHTLI -> { // asciende girando hasta volverse luz
                pose.translate(0.0D, p * p * 3.5D, 0.0D);
                pose.mulPose(Axis.YP.rotationDegrees(p * p * 1440.0F));
                float s = p < 0.75F ? 1.0F : 1.0F - (p - 0.75F) * 3.6F;
                pose.scale(s, s, s);
            }
            case KUKULKAN -> { // vuela en espiral hacia el cielo
                pose.translate(Mth.sin(t * 0.2F) * p, p * p * 5.0D, Mth.cos(t * 0.2F) * p);
                pose.mulPose(Axis.YP.rotationDegrees(p * 1080.0F));
                float s = 1.0F - p * p * p * 0.85F;
                pose.scale(s, s, s);
            }
            case AH_PUCH -> // tiembla y se hunde en el inframundo
                pose.translate(Mth.sin(t * 2.5F) * 0.12D, -p * p * 4.5D, Mth.cos(t * 3.1F) * 0.12D);
            case THOR -> { // nueve pasos hacia atras y cae
                float walk = Math.min(1.0F, p / 0.72F);
                float fall = Mth.clamp((p - 0.72F) / 0.18F, 0.0F, 1.0F);
                pose.translate(0.0D, Math.abs(Mth.sin(walk * 9.0F * Mth.PI)) * 0.15D, walk * 2.5D);
                pose.mulPose(Axis.XP.rotationDegrees(fall * fall * 90.0F));
            }
            case ODIN -> { // lo succiona el torbellino
                pose.translate(0.0D, p * p * 1.5D, 0.0D);
                pose.mulPose(Axis.YP.rotationDegrees(p * p * p * 1800.0F));
                float s = 1.0F - p * p * 0.95F;
                pose.scale(s, s * (1.0F + p), s);
            }
            case LOKI -> { // salta de un lado a otro entre ilusiones
                int step = (int) (t / 5.0F);
                pose.translate(Mth.sin(step * 2.4F) * p * 2.0D, 0.0D, Mth.cos(step * 2.4F) * p * 2.0D);
                float s = step % 2 == 0 ? 1.0F : 1.0F - p * 0.8F;
                pose.scale(s, s, s);
            }
            case HEL -> { // se queda rigida, tiembla y estalla
                pose.translate(Mth.sin(t * 4.0F) * p * p * 0.15D, p * 0.4D, 0.0D);
                if (p > 0.9F) pose.scale(1.0F + (p - 0.9F) * 3.0F, 1.0F - (p - 0.9F) * 9.0F, 1.0F + (p - 0.9F) * 3.0F);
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
                case THOR -> GodModels.thor();
                case ODIN -> GodModels.odin();
                case LOKI -> GodModels.loki();
                case HEL -> GodModels.hel();
                default -> GodModels.ahpuch();
            }).bakeRoot()), 0.8F);
            this.texture = texture(god);
        }

        @Override
        protected void setupRotations(GodBoss boss, PoseStack pose, float age, float yaw, float partialTick) {
            super.setupRotations(boss, pose, age, yaw, partialTick);
            deathPose(boss, pose, partialTick);
        }

        /** Los dioses no caen de lado como un mob normal. */
        @Override
        protected float getFlipDegrees(GodBoss boss) {
            return 0.0F;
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
        protected void setupRotations(GodBoss boss, PoseStack pose, float age, float yaw, float partialTick) {
            super.setupRotations(boss, pose, age, yaw, partialTick);
            deathPose(boss, pose, partialTick);
        }

        /** Los dioses no caen de lado como un mob normal. */
        @Override
        protected float getFlipDegrees(GodBoss boss) {
            return 0.0F;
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
