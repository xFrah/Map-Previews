package com.fdimo.mappreviews.client;

import com.fdimo.mappreviews.Constants;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.material.MapColor;

public final class MapPreviewGenerator {

    public static final int ICON_SIZE = 16;
    private static final ResourceLocation EMPTY_MAP_TEXTURE = ResourceLocation.withDefaultNamespace("textures/item/map.png");

    private static boolean initialized = false;
    private static int[] basePixels = null;
    private static float[] shadeFactors = null;
    private static boolean[] terrainMask = null;
    private static boolean[] opaqueMask = null;
    private static int maskMinX = 2;
    private static int maskMaxX = 13;
    private static int maskMinY = 2;
    private static int maskMaxY = 13;

    private MapPreviewGenerator() {
    }

    public static void invalidateBaseTextures() {
        initialized = false;
        basePixels = null;
        shadeFactors = null;
        terrainMask = null;
        opaqueMask = null;
    }

    public static boolean ensureInitialized() {
        if (initialized) {
            return basePixels != null;
        }
        initialized = true;
        ResourceManager rm = Minecraft.getInstance().getResourceManager();
        try (NativeImage emptyImg = loadImage(rm, EMPTY_MAP_TEXTURE)) {
            if (emptyImg == null
                    || emptyImg.getWidth() != ICON_SIZE || emptyImg.getHeight() != ICON_SIZE) {
                return false;
            }

            int[] base = new int[ICON_SIZE * ICON_SIZE];
            boolean[] mask = new boolean[ICON_SIZE * ICON_SIZE];
            boolean[] opaque = new boolean[ICON_SIZE * ICON_SIZE];
            float[] luma = new float[ICON_SIZE * ICON_SIZE];

            for (int y = 0; y < ICON_SIZE; y++) {
                for (int x = 0; x < ICON_SIZE; x++) {
                    int idx = y * ICON_SIZE + x;
                    int ep = emptyImg.getPixelRGBA(x, y); // ABGR
                    base[idx] = ep;
                    opaque[idx] = ((ep >>> 24) & 0xFF) > 128;
                }
            }

            int minX = ICON_SIZE, maxX = -1, minY = ICON_SIZE, maxY = -1;
            float lumaSum = 0.0F;
            int lumaCount = 0;

            for (int y = 0; y < ICON_SIZE; y++) {
                for (int x = 0; x < ICON_SIZE; x++) {
                    int idx = y * ICON_SIZE + x;
                    if (!isInsideInset(opaque, x, y, 2)) {
                        continue;
                    }
                    mask[idx] = true;
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;

                    int ep = base[idx]; // ABGR
                    int r = ep & 0xFF;
                    int g = (ep >>> 8) & 0xFF;
                    int b = (ep >>> 16) & 0xFF;
                    float lum = 0.299F * r + 0.587F * g + 0.114F * b;
                    luma[idx] = lum;
                    lumaSum += lum;
                    lumaCount++;
                }
            }

            if (lumaCount == 0 || maxX < minX || maxY < minY) {
                return false;
            }

            float avgLuma = lumaSum / lumaCount;
            float[] shades = new float[ICON_SIZE * ICON_SIZE];
            for (int i = 0; i < shades.length; i++) {
                if (mask[i] && avgLuma > 0.01F) {
                    float ratio = luma[i] / avgLuma;
                    float blended = 1.0F + (ratio - 1.0F) * 0.55F;
                    shades[i] = Math.max(0.82F, Math.min(1.06F, blended));
                } else {
                    shades[i] = 1.0F;
                }
            }

            basePixels = base;
            terrainMask = mask;
            opaqueMask = opaque;
            shadeFactors = shades;
            maskMinX = minX;
            maskMaxX = maxX;
            maskMinY = minY;
            maskMaxY = maxY;
            return true;
        } catch (Exception e) {
            Constants.LOG.warn("Failed to load base map textures for previews", e);
            return false;
        }
    }

    private static boolean isInsideInset(boolean[] opaque, int x, int y, int inset) {
        for (int d = -inset; d <= inset; d++) {
            int nx = x + d;
            int ny = y + d;
            if (nx < 0 || nx >= ICON_SIZE || !opaque[y * ICON_SIZE + nx]) {
                return false;
            }
            if (ny < 0 || ny >= ICON_SIZE || !opaque[ny * ICON_SIZE + x]) {
                return false;
            }
        }
        return true;
    }

    public static boolean isOpaque(int x, int y) {
        if (!ensureInitialized() || x < 0 || x >= ICON_SIZE || y < 0 || y >= ICON_SIZE) {
            return false;
        }
        return opaqueMask[y * ICON_SIZE + x];
    }

    public static byte[] downsampleTerrain(byte[] mapColors) {
        if (mapColors == null || mapColors.length < 128 * 128 || !ensureInitialized()) {
            return null;
        }

        byte[] grid = new byte[ICON_SIZE * ICON_SIZE];
        int spanX = maskMaxX - maskMinX + 1;
        int spanY = maskMaxY - maskMinY + 1;
        int[] freq = new int[256];
        boolean anyPainted = false;

        for (int py = maskMinY; py <= maskMaxY; py++) {
            int sy0 = ((py - maskMinY) * 128) / spanY;
            int sy1 = Math.max(sy0 + 1, ((py - maskMinY + 1) * 128) / spanY);

            for (int px = maskMinX; px <= maskMaxX; px++) {
                int idx = py * ICON_SIZE + px;
                if (!terrainMask[idx]) {
                    continue;
                }

                int sx0 = ((px - maskMinX) * 128) / spanX;
                int sx1 = Math.max(sx0 + 1, ((px - maskMinX + 1) * 128) / spanX);

                Arrays.fill(freq, 0);
                int total = 0;
                int explored = 0;
                int bestPacked = 0;
                int bestCount = 0;

                for (int sy = sy0; sy < sy1; sy++) {
                    int rowOffset = sy * 128;
                    for (int sx = sx0; sx < sx1; sx++) {
                        total++;
                        int packed = mapColors[rowOffset + sx] & 0xFF;
                        if (packed != 0) {
                            explored++;
                            int count = ++freq[packed];
                            if (count > bestCount) {
                                bestCount = count;
                                bestPacked = packed;
                            }
                        }
                    }
                }

                if (bestPacked != 0 && explored * 4 >= total) {
                    grid[idx] = (byte) bestPacked;
                    anyPainted = true;
                }
            }
        }
        return anyPainted ? grid : null;
    }

    public static NativeImage buildPreviewImage(byte[] downsampledGrid) {
        if (downsampledGrid == null || downsampledGrid.length < ICON_SIZE * ICON_SIZE || !ensureInitialized()) {
            return null;
        }

        NativeImage image = new NativeImage(ICON_SIZE, ICON_SIZE, false);
        for (int y = 0; y < ICON_SIZE; y++) {
            for (int x = 0; x < ICON_SIZE; x++) {
                int idx = y * ICON_SIZE + x;
                int packed = downsampledGrid[idx] & 0xFF;
                if (packed != 0 && terrainMask[idx]) {
                    int abgr = MapColor.getColorFromPackedId(packed);
                    float shade = shadeFactors[idx];
                    int r = clampByte(Math.round((abgr & 0xFF) * shade));
                    int g = clampByte(Math.round(((abgr >>> 8) & 0xFF) * shade));
                    int b = clampByte(Math.round(((abgr >>> 16) & 0xFF) * shade));
                    image.setPixelRGBA(x, y, 0xFF000000 | (b << 16) | (g << 8) | r);
                } else {
                    image.setPixelRGBA(x, y, basePixels[idx]);
                }
            }
        }
        return image;
    }

    private static int clampByte(int value) {
        return Math.max(0, Math.min(255, value));
    }

    private static NativeImage loadImage(ResourceManager rm, ResourceLocation id) {
        Optional<Resource> res = rm.getResource(id);
        if (res.isEmpty()) {
            return null;
        }
        try (InputStream in = res.get().open()) {
            return NativeImage.read(in);
        } catch (Exception e) {
            return null;
        }
    }
}