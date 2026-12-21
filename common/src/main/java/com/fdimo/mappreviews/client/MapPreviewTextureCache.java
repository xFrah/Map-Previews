package com.fdimo.mappreviews.client;

import com.fdimo.mappreviews.Constants;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.LevelResource;

public final class MapPreviewTextureCache {

    private static final Map<Integer, CachedPreview> CACHE = new HashMap<>();
    private static String currentWorldKey = null;

    private MapPreviewTextureCache() {
    }

    public static Identifier getOrCreateTexture(int mapId) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            return null;
        }

        String worldKey = resolveWorldKey(mc);
        if (worldKey != null && !worldKey.equals(currentWorldKey)) {
            clear();
            currentWorldKey = worldKey;
        }

        MapItemSavedData data = level.getMapData(new MapId(mapId));
        if (data != null && data.colors != null) {
            int hash = Arrays.hashCode(data.colors);
            CachedPreview existing = CACHE.get(mapId);
            if (existing != null && existing.colorsHash == hash && !existing.fromDisk) {
                return existing.textureId;
            }

            byte[] grid = MapPreviewGenerator.downsampleTerrain(data.colors);
            if (grid == null) {
                return existing != null ? existing.textureId : null;
            }

            Identifier id = uploadOrUpdate(mc, mapId, grid, hash, false);
            saveToDisk(mc, worldKey, mapId, grid);
            return id;
        }

        CachedPreview existing = CACHE.get(mapId);
        if (existing != null) {
            return existing.textureId;
        }

        byte[] diskGrid = loadFromDisk(mc, worldKey, mapId);
        if (diskGrid != null) {
            return uploadOrUpdate(mc, mapId, diskGrid, 0, true);
        }

        CACHE.put(mapId, new CachedPreview(null, null, 0, true));
        return null;
    }

    public static int getCachedHash(int mapId) {
        CachedPreview entry = CACHE.get(mapId);
        return entry != null ? entry.colorsHash : 0;
    }

    public static void clear() {
        Minecraft mc = Minecraft.getInstance();
        TextureManager tm = mc != null ? mc.getTextureManager() : null;
        for (CachedPreview entry : CACHE.values()) {
            if (entry.textureId != null && tm != null) {
                tm.release(entry.textureId);
            }
            if (entry.resources != null) {
                entry.resources.close();
            }
        }
        CACHE.clear();
        currentWorldKey = null;
    }

    public static void onResourceReload() {
        MapPreviewGenerator.invalidateBaseTextures();
        clear();
    }

    private static Identifier uploadOrUpdate(Minecraft mc, int mapId, byte[] grid, int colorsHash, boolean fromDisk) {
        try (NativeImage image = MapPreviewGenerator.buildPreviewImage(grid)) {
            if (image == null) {
                return null;
            }

            GpuDevice device = RenderSystem.getDevice();
            CachedPreview existing = CACHE.get(mapId);
            if (existing != null && existing.resources != null && existing.textureId != null) {
                image.writeToGpuTexture(device.createCommandEncoder(), existing.resources.texture());
                existing.colorsHash = colorsHash;
                existing.fromDisk = fromDisk;
                return existing.textureId;
            }

            Identifier textureId = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "dynamic/map_preview_" + mapId);
            GpuTexture gpuTex = device.createTexture(
                    () -> "map_preview_" + mapId,
                    5,
                    GpuFormat.RGBA8_UNORM,
                    MapPreviewGenerator.ICON_SIZE,
                    MapPreviewGenerator.ICON_SIZE,
                    1,
                    1
            );
            GpuSampler sampler = RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST);
            GpuTextureView textureView = device.createTextureView(gpuTex);
            TextureResources resources = new TextureResources(gpuTex, textureView, sampler);
            image.writeToGpuTexture(device.createCommandEncoder(), resources.texture());
            mc.getTextureManager().registerProvider(textureId, new ExternalTextureProvider(resources));
            CACHE.put(mapId, new CachedPreview(textureId, resources, colorsHash, fromDisk));
            return textureId;
        }
    }

    private static String resolveWorldKey(Minecraft mc) {
        IntegratedServer server = mc.getSingleplayerServer();
        if (server != null) {
            Path root = server.getWorldPath(LevelResource.ROOT).normalize();
            Path name = root.getFileName();
            return "sp_" + sanitize(name != null ? name.toString() : "world");
        }
        ServerData serverData = mc.getCurrentServer();
        if (serverData != null && serverData.ip != null) {
            return "mp_" + sanitize(serverData.ip);
        }
        return "default";
    }

    private static String sanitize(String raw) {
        return raw.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private static Path getCacheFile(Minecraft mc, String worldKey, int mapId) {
        if (worldKey == null) {
            return null;
        }
        return mc.gameDirectory.toPath()
                .resolve("cache")
                .resolve(Constants.MOD_ID)
                .resolve(worldKey)
                .resolve("map_" + mapId + ".bin");
    }

    private static void saveToDisk(Minecraft mc, String worldKey, int mapId, byte[] grid) {
        Path file = getCacheFile(mc, worldKey, mapId);
        if (file == null) {
            return;
        }
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, grid);
        } catch (IOException ignored) {
        }
    }

    private static byte[] loadFromDisk(Minecraft mc, String worldKey, int mapId) {
        Path file = getCacheFile(mc, worldKey, mapId);
        if (file == null || !Files.isRegularFile(file)) {
            return null;
        }
        try {
            byte[] bytes = Files.readAllBytes(file);
            return bytes.length == MapPreviewGenerator.ICON_SIZE * MapPreviewGenerator.ICON_SIZE ? bytes : null;
        } catch (IOException ignored) {
            return null;
        }
    }

    private static final class CachedPreview {
        final Identifier textureId;
        final TextureResources resources;
        int colorsHash;
        boolean fromDisk;

        CachedPreview(Identifier textureId, TextureResources resources, int colorsHash, boolean fromDisk) {
            this.textureId = textureId;
            this.resources = resources;
            this.colorsHash = colorsHash;
            this.fromDisk = fromDisk;
        }
    }
}
