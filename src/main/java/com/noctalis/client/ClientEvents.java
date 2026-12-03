package com.noctalis.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.noctalis.EclipseGuardian;
import com.noctalis.ModEntities;
import com.noctalis.Noctalis;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = Noctalis.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(EclipseGuardianModel.LAYER, EclipseGuardianModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.ECLIPSE_GUARDIAN.get(), GuardianRenderer::new);
    }

    /** Rendu du Gardien Eclipse avec son modele personnalise. */
    static class GuardianRenderer extends MobRenderer<EclipseGuardian, EclipseGuardianModel> {
        private static final ResourceLocation TEXTURE =
                ResourceLocation.fromNamespaceAndPath(Noctalis.MODID, "textures/entity/eclipse_guardian.png");

        GuardianRenderer(EntityRendererProvider.Context context) {
            super(context, new EclipseGuardianModel(context.bakeLayer(EclipseGuardianModel.LAYER)), 0.9f);
        }

        @Override
        public ResourceLocation getTextureLocation(EclipseGuardian entity) {
            return TEXTURE;
        }

        @Override
        protected void scale(EclipseGuardian entity, PoseStack poseStack, float partialTickTime) {
            poseStack.scale(1.8f, 1.8f, 1.8f);
        }
    }
}
