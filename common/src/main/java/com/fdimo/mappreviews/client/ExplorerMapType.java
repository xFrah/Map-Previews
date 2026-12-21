package com.fdimo.mappreviews.client;

import java.util.HashMap;
import java.util.Map;

public enum ExplorerMapType {
    OCEAN_MONUMENT("monument", "ocean_monument_map", 1),
    WOODLAND_MANSION("mansion", "woodland_mansion_map", 2),
    BURIED_TREASURE("red_x", "buried_treasure_map", 3),
    TRIAL_CHAMBERS("trial_chambers", "buried_trial_chambers_map", 4),
    JUNGLE_PYRAMID("jungle_temple", "jungle_pyramid_map", 5),
    SWAMP_HUT("swamp_hut", "swamp_hut_map", 6),
    DESERT_VILLAGE("village_desert", "desert_village_map", 7),
    PLAINS_VILLAGE("village_plains", "plains_village_map", 8),
    SAVANNA_VILLAGE("village_savanna", "savanna_village_map", 9),
    SNOWY_VILLAGE("village_snowy", "snowy_village_map", 10),
    TAIGA_VILLAGE("village_taiga", "taiga_village_map", 11);

    private static final Map<String, ExplorerMapType> BY_DECORATION_PATH = new HashMap<>();

    static {
        for (ExplorerMapType type : values()) {
            BY_DECORATION_PATH.put(type.decorationPath, type);
        }
    }

    private final String decorationPath;
    private final String modelName;
    private final int predicateIndex;

    ExplorerMapType(String decorationPath, String modelName, int predicateIndex) {
        this.decorationPath = decorationPath;
        this.modelName = modelName;
        this.predicateIndex = predicateIndex;
    }

    public String decorationPath() {
        return this.decorationPath;
    }

    public String modelName() {
        return this.modelName;
    }

    public float predicateValue() {
        return this.predicateIndex / 16.0F;
    }

    public static ExplorerMapType fromDecorationPath(String path) {
        if (path == null) {
            return null;
        }
        int colon = path.indexOf(':');
        String normalized = colon >= 0 ? path.substring(colon + 1) : path;
        return BY_DECORATION_PATH.get(normalized);
    }
}