package com.fdimo.mappreviews.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.maps.MapId;

public final class MapPreviewItemRenderer {

    private static final float Z_BACK = 7.5F / 16.0F;
    private static final float Z_FRONT = 8.5F / 16.0F;

    private MapPreviewItemRenderer() {
    }

    public static boolean tryRenderPreview(
            ItemStack stack,
            ItemDisplayContext displayContext,
            boolean leftHand,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int combinedLight,
            int combinedOverlay,
            BakedModel model
    ) {
        if (!MapIconHelper.isNormalFilledMap(stack)) {
            return false;
        }
        MapId mapId = stack.get(DataComponents.MAP_ID);
        if (mapId == null) {
            return false;
        }
        ResourceLocation textureId = MapPreviewTextureCache.getOrCreateTexture(mapId.id());
        if (textureId == null) {
            return false;
        }

        poseStack.pushPose();
        model.getTransforms().getTransform(displayContext).apply(leftHand, poseStack);
        poseStack.translate(-0.5F, -0.5F, -0.5F);

        VertexConsumer consumer = ItemRenderer.getFoilBufferDirect(
                buffer, RenderType.entityCutoutNoCull(textureId), true, stack.hasFoil()
        );
        renderExtrudedItem(poseStack.last(), consumer, combinedLight, combinedOverlay);

        poseStack.popPose();
        return true;
    }

    private static void renderExtrudedItem(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay) {
        putVertex(pose, consumer, 0.0F, 0.0F, Z_FRONT, 0.0F, 1.0F, 0.0F, 0.0F, 1.0F, light, overlay);
        putVertex(pose, consumer, 1.0F, 0.0F, Z_FRONT, 1.0F, 1.0F, 0.0F, 0.0F, 1.0F, light, overlay);
        putVertex(pose, consumer, 1.0F, 1.0F, Z_FRONT, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F, light, overlay);
        putVertex(pose, consumer, 0.0F, 1.0F, Z_FRONT, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, light, overlay);

        putVertex(pose, consumer, 0.0F, 1.0F, Z_BACK, 0.0F, 0.0F, 0.0F, 0.0F, -1.0F, light, overlay);
        putVertex(pose, consumer, 1.0F, 1.0F, Z_BACK, 1.0F, 0.0F, 0.0F, 0.0F, -1.0F, light, overlay);
        putVertex(pose, consumer, 1.0F, 0.0F, Z_BACK, 1.0F, 1.0F, 0.0F, 0.0F, -1.0F, light, overlay);
        putVertex(pose, consumer, 0.0F, 0.0F, Z_BACK, 0.0F, 1.0F, 0.0F, 0.0F, -1.0F, light, overlay);

        int size = MapPreviewGenerator.ICON_SIZE;
        float step = 1.0F / size;
        for (int py = 0; py < size; py++) {
            float v0 = py * step;
            float v1 = (py + 1) * step;
            float yTop = 1.0F - v0;
            float yBot = 1.0F - v1;

            for (int px = 0; px < size; px++) {
                if (!MapPreviewGenerator.isOpaque(px, py)) {
                    continue;
                }
                float u0 = px * step;
                float u1 = (px + 1) * step;
                float x0 = u0;
                float x1 = u1;

                if (!MapPreviewGenerator.isOpaque(px, py - 1)) {
                    putVertex(pose, consumer, x0, yTop, Z_BACK, u0, v0, 0.0F, 1.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x0, yTop, Z_FRONT, u0, v1, 0.0F, 1.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x1, yTop, Z_FRONT, u1, v1, 0.0F, 1.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x1, yTop, Z_BACK, u1, v0, 0.0F, 1.0F, 0.0F, light, overlay);
                }
                if (!MapPreviewGenerator.isOpaque(px, py + 1)) {
                    putVertex(pose, consumer, x0, yBot, Z_FRONT, u0, v0, 0.0F, -1.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x0, yBot, Z_BACK, u0, v1, 0.0F, -1.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x1, yBot, Z_BACK, u1, v1, 0.0F, -1.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x1, yBot, Z_FRONT, u1, v0, 0.0F, -1.0F, 0.0F, light, overlay);
                }
                if (!MapPreviewGenerator.isOpaque(px - 1, py)) {
                    putVertex(pose, consumer, x0, yBot, Z_BACK, u0, v1, -1.0F, 0.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x0, yBot, Z_FRONT, u1, v1, -1.0F, 0.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x0, yTop, Z_FRONT, u1, v0, -1.0F, 0.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x0, yTop, Z_BACK, u0, v0, -1.0F, 0.0F, 0.0F, light, overlay);
                }
                if (!MapPreviewGenerator.isOpaque(px + 1, py)) {
                    putVertex(pose, consumer, x1, yBot, Z_FRONT, u0, v1, 1.0F, 0.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x1, yBot, Z_BACK, u1, v1, 1.0F, 0.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x1, yTop, Z_BACK, u1, v0, 1.0F, 0.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x1, yTop, Z_FRONT, u0, v0, 1.0F, 0.0F, 0.0F, light, overlay);
                }
            }
        }
    }

    private static void putVertex(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            float x, float y, float z,
            float u, float v,
            float nx, float ny, float nz,
            int light, int overlay
    ) {
        consumer.addVertex(pose, x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }
}