package com.fdimo.mappreviews.client;

import com.fdimo.mappreviews.Constants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.maps.MapId;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public class MapPreviewSpecialRenderer implements SpecialModelRenderer<MapPreviewSpecialRenderer.PreviewArg> {

    private static final Identifier FALLBACK_TEXTURE = Identifier.withDefaultNamespace("textures/item/filled_map.png");
    private static final float Z_BACK = 7.5F / 16.0F;
    private static final float Z_FRONT = 8.5F / 16.0F;

    public record PreviewArg(int mapId, @Nullable Identifier textureId, int contentHash) {
    }

    @Override
    public @Nullable PreviewArg extractArgument(ItemStack stack) {
        if (!MapIconHelper.isNormalFilledMap(stack)) {
            return null;
        }
        MapId mapId = stack.get(DataComponents.MAP_ID);
        if (mapId == null) {
            return null;
        }
        Identifier textureId = MapPreviewTextureCache.getOrCreateTexture(mapId.id());
        int hash = MapPreviewTextureCache.getCachedHash(mapId.id());
        return new PreviewArg(mapId.id(), textureId, hash);
    }

    @Override
    public void submit(
            @Nullable PreviewArg argument,
            ItemDisplayContext displayContext,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int lightCoords,
            int overlayCoords,
            boolean hasFoil,
            int outlineColor
    ) {
        Identifier textureId = (argument != null && argument.textureId() != null)
                ? argument.textureId()
                : FALLBACK_TEXTURE;

        submitNodeCollector.submitCustomGeometry(
                poseStack,
                RenderTypes.entityCutoutNoCull(textureId),
                (pose, consumer) -> renderExtrudedItem(pose, consumer, lightCoords, overlayCoords)
        );
        if (hasFoil) {
            submitNodeCollector.submitCustomGeometry(
                    poseStack,
                    RenderTypes.entityGlint(),
                    (pose, consumer) -> renderExtrudedItem(pose, consumer, lightCoords, overlayCoords)
            );
        }
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        output.accept(new Vector3f(0.0F, 0.0F, Z_BACK));
        output.accept(new Vector3f(1.0F, 0.0F, Z_BACK));
        output.accept(new Vector3f(1.0F, 1.0F, Z_BACK));
        output.accept(new Vector3f(0.0F, 1.0F, Z_BACK));
        output.accept(new Vector3f(0.0F, 0.0F, Z_FRONT));
        output.accept(new Vector3f(1.0F, 0.0F, Z_FRONT));
        output.accept(new Vector3f(1.0F, 1.0F, Z_FRONT));
        output.accept(new Vector3f(0.0F, 1.0F, Z_FRONT));
    }

    private static void renderExtrudedItem(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay) {
        // Front face (+Z)
        putVertex(pose, consumer, 0.0F, 0.0F, Z_FRONT, 0.0F, 1.0F, 0.0F, 0.0F, 1.0F, light, overlay);
        putVertex(pose, consumer, 1.0F, 0.0F, Z_FRONT, 1.0F, 1.0F, 0.0F, 0.0F, 1.0F, light, overlay);
        putVertex(pose, consumer, 1.0F, 1.0F, Z_FRONT, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F, light, overlay);
        putVertex(pose, consumer, 0.0F, 1.0F, Z_FRONT, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, light, overlay);

        // Back face (-Z)
        putVertex(pose, consumer, 0.0F, 1.0F, Z_BACK, 0.0F, 0.0F, 0.0F, 0.0F, -1.0F, light, overlay);
        putVertex(pose, consumer, 1.0F, 1.0F, Z_BACK, 1.0F, 0.0F, 0.0F, 0.0F, -1.0F, light, overlay);
        putVertex(pose, consumer, 1.0F, 0.0F, Z_BACK, 1.0F, 1.0F, 0.0F, 0.0F, -1.0F, light, overlay);
        putVertex(pose, consumer, 0.0F, 0.0F, Z_BACK, 0.0F, 1.0F, 0.0F, 0.0F, -1.0F, light, overlay);

        // 1-pixel extruded side edges around the opaque 16x16 silhouette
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

                // Top edge (+Y)
                if (!MapPreviewGenerator.isOpaque(px, py - 1)) {
                    putVertex(pose, consumer, x0, yTop, Z_BACK, u0, v0, 0.0F, 1.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x0, yTop, Z_FRONT, u0, v1, 0.0F, 1.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x1, yTop, Z_FRONT, u1, v1, 0.0F, 1.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x1, yTop, Z_BACK, u1, v0, 0.0F, 1.0F, 0.0F, light, overlay);
                }
                // Bottom edge (-Y)
                if (!MapPreviewGenerator.isOpaque(px, py + 1)) {
                    putVertex(pose, consumer, x0, yBot, Z_FRONT, u0, v0, 0.0F, -1.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x0, yBot, Z_BACK, u0, v1, 0.0F, -1.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x1, yBot, Z_BACK, u1, v1, 0.0F, -1.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x1, yBot, Z_FRONT, u1, v0, 0.0F, -1.0F, 0.0F, light, overlay);
                }
                // Left edge (-X)
                if (!MapPreviewGenerator.isOpaque(px - 1, py)) {
                    putVertex(pose, consumer, x0, yBot, Z_BACK, u0, v1, -1.0F, 0.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x0, yBot, Z_FRONT, u1, v1, -1.0F, 0.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x0, yTop, Z_FRONT, u1, v0, -1.0F, 0.0F, 0.0F, light, overlay);
                    putVertex(pose, consumer, x0, yTop, Z_BACK, u0, v0, -1.0F, 0.0F, 0.0F, light, overlay);
                }
                // Right edge (+X)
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

    public record Unbaked() implements SpecialModelRenderer.Unbaked {
        public static final Unbaked INSTANCE = new Unbaked();
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(INSTANCE);

        @Override
        public SpecialModelRenderer<PreviewArg> bake(SpecialModelRenderer.BakingContext context) {
            return new MapPreviewSpecialRenderer();
        }

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }
    }
}
